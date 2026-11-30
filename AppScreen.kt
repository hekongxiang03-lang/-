package com.example.solotieba.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.launch

private val client = HttpClient(CIO)

@Composable
fun AppScreen() {
    var forumId by remember { mutableStateOf<String?>(null) }

    if (forumId == null) {
        ForumListScreen(onOpenForum = { forumId = it })
    } else {
        ForumScreen(forumId = forumId!!, onBack = { forumId = null })
    }
}

@Composable
fun ForumListScreen(onOpenForum: (String) -> Unit) {
    var forumsText by remember { mutableStateOf("加载中…") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            forumsText = try {
                client.get("http://127.0.0.1:18080/api/forums").bodyAsText()
            } catch (e: Exception) {
                "加载失败: ${e.message}"
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("贴吧列表", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(forumsText)
        // 实际项目中应解析为 List<Forum> 并渲染 LazyColumn
    }
}