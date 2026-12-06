package com.example.payamakyar.data


import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class DynamicServer(
    val id: String,
    val serverNumber: Int,
    val category: String,       // "text" | "image" | "video"
    val modelId: String,
    val modelName: String,
    val useGpu: Boolean,
    val url: String
) {
    fun getDisplayLabel(): String {
        val hw = if (useGpu) "GPU" else "CPU"
        return "سرور $serverNumber + $modelName + $hw"
    }
}

class ServerManager(context: Context) {
    private val prefs = context.getSharedPreferences("dynamic_servers_prefs", Context.MODE_PRIVATE)

    fun getAllServers(): MutableList<DynamicServer> {
        val raw = prefs.getString("servers_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<DynamicServer>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                DynamicServer(
                    id = obj.getString("id"),
                    serverNumber = obj.getInt("serverNumber"),
                    category = obj.getString("category"),
                    modelId = obj.getString("modelId"),
                    modelName = obj.getString("modelName"),
                    useGpu = obj.getBoolean("useGpu"),
                    url = obj.getString("url")
                )
            )
        }
        return list
    }

    fun getServersByCategory(category: String): List<DynamicServer> {
        return getAllServers().filter { it.category == category }
    }

    fun addServer(
        category: String,
        modelId: String,
        modelName: String,
        useGpu: Boolean,
        url: String
    ): DynamicServer {
        val current = getAllServers()
        val nextNumber = (current.maxOfOrNull { it.serverNumber } ?: 0) + 1
        val cleanUrl = url.trim().removeSuffix("/")

        val newServer = DynamicServer(
            id = UUID.randomUUID().toString(),
            serverNumber = nextNumber,
            category = category,
            modelId = modelId,
            modelName = modelName,
            useGpu = useGpu,
            url = cleanUrl
        )
        current.add(newServer)
        saveAll(current)
        setSelectedServerId(category, newServer.id)
        return newServer
    }

    fun removeServer(serverId: String) {
        val updated = getAllServers().filter { it.id != serverId }
        saveAll(updated)
    }

    fun setSelectedServerId(category: String, serverId: String) {
        prefs.edit().putString("selected_$category", serverId).apply()
    }

    fun getSelectedServer(category: String): DynamicServer? {
        val list = getServersByCategory(category)
        if (list.isEmpty()) return null
        val savedId = prefs.getString("selected_$category", null)
        return list.find { it.id == savedId } ?: list.last()
    }

    private fun saveAll(list: List<DynamicServer>) {
        val arr = JSONArray()
        for (s in list) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("serverNumber", s.serverNumber)
                put("category", s.category)
                put("modelId", s.modelId)
                put("modelName", s.modelName)
                put("useGpu", s.useGpu)
                put("url", s.url)
            }
            arr.put(obj)
        }
        prefs.edit().putString("servers_json", arr.toString()).apply()
    }
}
