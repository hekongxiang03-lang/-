package com.example.solotieba.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
private data class PostDto(
    val postId: String,
    val title: String,
    val content: String,
    val authorId: String
)

@Composable
fun ForumScreen(forumId: String, onBack: () -> Unit) {
    var posts by remember { mutableStateOf<List<PostDto>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(forumId) {
        scope.launch {
            posts = try {
                client.get("http://127.0.0.1:18080/api/forums/$forumId/posts")
                    .body<List<PostDto>>()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row {
            TextButton(onClick = onBack) { Text("← 返回") }
            Spacer(Modifier.width(8.dp))
            Text("吧内帖子", style = MaterialTheme.typography.headlineSmall)
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(posts) { post ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(post.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(post.content, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "作者: ${post.authorId.take(8)}…",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("标题") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("正文") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    try {
                        val created: PostDto = client.post(
                            "http://127.0.0.1:18080/api/forums/$forumId/posts"
                        ) {
                            header("Content-Type", "application/json")
                            setBody(
                                """{"authorId":"local-user","title":"${title.escape()}","content":"${content.escape()}"}"""
                            )
                        }.body()
                        posts = listOf(created) + posts
                        title = ""; content = ""
                    } catch (_: Exception) {}
                }
            },
            enabled = title.isNotBlank() && content.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("发帖")
        }
    }
}

private fun String.escape() = replace("\\", "\\\\").replace("\"", "\\\"")