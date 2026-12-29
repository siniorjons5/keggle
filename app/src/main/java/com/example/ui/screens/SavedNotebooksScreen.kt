package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiModelEntry
import org.json.JSONArray
import org.json.JSONObject

data class SavedNotebookItem(
    val id: String,
    val modelId: String,
    val title: String,
    val url: String
)

object NotebookStorage {
    private const val PREF_NAME = "kaggle_saved_notebooks_pref"
    private const val KEY_LIST = "notebooks_json"

    fun load(context: Context): List<SavedNotebookItem> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LIST, "[]") ?: "[]"
        val list = mutableListOf<SavedNotebookItem>()
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                SavedNotebookItem(
                    id = obj.optString("id"),
                    modelId = obj.optString("modelId", ""),
                    title = obj.optString("title"),
                    url = obj.optString("url")
                )
            )
        }
        return list
    }

    fun findUrlForModel(context: Context, modelId: String): String? {
        return load(context).firstOrNull { it.modelId == modelId }?.url
    }

    fun save(context: Context, items: List<SavedNotebookItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("modelId", item.modelId)
                put("title", item.title)
                put("url", item.url)
            })
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LIST, arr.toString())
            .apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedNotebooksScreen(
    aiModels: List<AiModelEntry> = emptyList(),
    onAddNewModel: () -> Unit = {}
) {
    val context = LocalContext.current
    var notebooks by remember { mutableStateOf(NotebookStorage.load(context)) }
    var selectedModel by remember(aiModels) { mutableStateOf<AiModelEntry?>(aiModels.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var notebookUrlInput by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF12151E)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdded,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "نوت‌بوک‌های اختصاصی Kaggle",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "موتور هوش مصنوعی را از لیست انتخاب کنید و لینک نوت‌بوک آن را ذخیره کنید تا در صفحه تولید عکس با یک کلیک باز شود.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E222D))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (aiModels.isEmpty()) {
                            Text(
                                text = "هنوز هیچ مدل هوش مصنوعی‌ای تعریف نشده است.",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                            OutlinedButton(
                                onClick = onAddNewModel,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("افزودن هوش مصنوعی جدید")
                            }
                        } else {
                            ExposedDropdownMenuBox(
                                expanded = dropdownExpanded,
                                onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedModel?.name.orEmpty(),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("انتخاب مدل هوش مصنوعی از لیست", fontSize = 12.sp) },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false }
                                ) {
                                    aiModels.forEach { model ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = model.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Text(
                                                        text = model.purpose.label,
                                                        fontSize = 11.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                            },
                                            onClick = {
                                                selectedModel = model
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = notebookUrlInput,
                            onValueChange = { notebookUrlInput = it },
                            label = { Text("آدرس لینک نوت‌بوک Kaggle", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                val target = selectedModel ?: return@Button
                                var cleanUrl = notebookUrlInput.trim()
                                if (cleanUrl.isNotEmpty()) {
                                    if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
                                        cleanUrl = "https://$cleanUrl"
                                    }
                                    val filtered = notebooks.filterNot { it.modelId == target.id }
                                    val updated = listOf(
                                        SavedNotebookItem(
                                            id = System.currentTimeMillis().toString(),
                                            modelId = target.id,
                                            title = target.name,
                                            url = cleanUrl
                                        )
                                    ) + filtered
                                    notebooks = updated
                                    NotebookStorage.save(context, updated)
                                    notebookUrlInput = ""
                                    Toast.makeText(context, "نوت‌بوک برای ${target.name} ذخیره شد", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = notebookUrlInput.isNotBlank() && selectedModel != null,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ذخیره نوت‌بوک برای این مدل", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (notebooks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "هنوز نوت‌بوکی ذخیره نکرده‌اید.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(notebooks, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E222D)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.url,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
                                            context.startActivity(intent)
                                        }.onFailure {
                                            Toast.makeText(context, "آدرس لینک معتبر نیست", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                                ) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("باز کردن", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = {
                                        val updated = notebooks.filterNot { it.id == item.id }
                                        notebooks = updated
                                        NotebookStorage.save(context, updated)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "حذف",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
