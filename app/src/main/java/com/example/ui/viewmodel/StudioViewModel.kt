fun registerDynamicServer(
        model: AiModelSpec,
        useGpu: Boolean,
        rawUrl: String,
        customModelLabel: String = ""
    ) {
        val normalized = apiClient.normalizeBaseUrl(rawUrl)
        if (normalized == null) {
            emitMessage("لطفاً آدرس معتبر https://....trycloudflare.com را وارد کنید.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingServerUrl = true) }
            val healthRes = apiClient.checkHealth(normalized)
            healthRes.onSuccess {
                val currentList = _uiState.value.dynamicServers
                val nextNum = (currentList.maxOfOrNull { s -> s.serverNumber } ?: 0) + 1
                val finalModelName = customModelLabel.trim().ifBlank { model.name }

                val newServer = DynamicServer(
                    id = UUID.randomUUID().toString(),
                    serverNumber = nextNum,
                    category = model.category,
                    modelId = model.id,
                    modelName = finalModelName,
                    useGpu = useGpu,
                    url = normalized
                )
                val updatedList = currentList + newServer
                val newSelText = if (model.category == GeneratorCategory.TEXT) newServer.id else _uiState.value.selectedTextServerId
                val newSelImage = if (model.category == GeneratorCategory.IMAGE) newServer.id else _uiState.value.selectedImageServerId
                val newSelVideo = if (model.category == GeneratorCategory.VIDEO) newServer.id else _uiState.value.selectedVideoServerId

                val targetTab = when (model.category) {
                    GeneratorCategory.TEXT -> StudioTab.CHAT
                    GeneratorCategory.IMAGE -> StudioTab.IMAGE
                    GeneratorCategory.VIDEO -> StudioTab.VIDEO
                }

                _uiState.update {
                    it.copy(
                        isVerifyingServerUrl = false,
                        pendingServerUrlInput = "",
                        dynamicServers = updatedList,
                        selectedTextServerId = newSelText,
                        selectedImageServerId = newSelImage,
                        selectedVideoServerId = newSelVideo,
                        currentTab = targetTab,
                        connectionMessage = "✅ ${newServer.getBadgeTitle()} متصل شد!"
                    )
                }
                preferences.saveDynamicServers(updatedList, newSelText, newSelImage, newSelVideo)
                syncDynamicServersToCategoryUrls()
                emitMessage("✅ ${newServer.getBadgeTitle()} فعال شد!")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isVerifyingServerUrl = false,
                        connectionMessage = "اتصال به آدرس واردشده برقرار نشد: ${err.message}"
                    )
                }
                emitMessage("سرور در دسترس نیست؛ مطمئن شوید کد در کگل اجرا شده و لینک سبز ظاهر شده است.")
            }
        }
    }
