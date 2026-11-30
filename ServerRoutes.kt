package com.example.solotieba.server

import com.example.solotieba.data.*
import com.example.solotieba.level.ForumLevel
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.cio.CIO
import io.ktor.server.engine.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.util.Base64
import java.util.UUID

fun Application.serverRoutes(db: AppDatabase, filesDir: File) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true; encodeDefaults = true })
    }

    routing {
        route("/api") {

            // ---- 用户 ----
            post("/users") {
                val req = call.receive<CreateUserReq>()
                val user = User(UUID.randomUUID().toString(), req.displayName)
                db.userDao().upsert(user)
                call.respond(user)
            }

            get("/users/{id}") {
                db.userDao().getById(call.parameters["id"]!!)
                    ?.let { call.respond(it) }
                    ?: call.respond(HttpStatusCode.NotFound)
            }

            // ---- 吧 ----
            get("/forums") {
                call.respond(db.forumDao().observeAll().let { flow ->
                    // 简单实现：一次性取快照
                    db.forumDao().getById("__never__") // 触发不到，用 Dao 直接查全部
                    val forums = mutableListOf<Forum>()
                    // 实际应提供 getAll()，此处省略为演示
                    call.respond(emptyList<Forum>())
                })
            }

            post("/forums") {
                val req = call.receive<CreateForumReq>()
                val forum = Forum(
                    forumId = UUID.randomUUID().toString(),
                    name = req.name,
                    description = req.description,
                    ownerId = req.ownerId
                )
                db.forumDao().insert(forum)
                db.forumDao().upsertMember(
                    ForumMember(forum.forumId, req.ownerId, "OWNER", 0L)
                )
                call.respond(forum)
            }

            // ---- 成员 / 等级 ----
            get("/forums/{forumId}/members") {
                val forumId = call.parameters["forumId"]!!
                val members = db.forumDao().getMembers(forumId)
                call.respond(members.map { m ->
                    val lv = ForumLevel.levelOf(m.exp)
                    ForumMemberDto(m.userId, m.role, m.exp, lv, ForumLevel.titleOf(lv))
                })
            }

            post("/forums/{forumId}/members/{userId}/role") {
                val forumId = call.parameters["forumId"]!!
                val userId = call.parameters["userId"]!!
                val req = call.receive<SetRoleReq>()
                val existing = db.forumDao().getMember(forumId, userId)
                    ?: return@post call.respond(HttpStatusCode.NotFound)
                db.forumDao().upsertMember(existing.copy(role = req.role))
                call.respond(HttpStatusCode.OK)
            }

            post("/forums/{forumId}/members/{userId}/exp") {
                val forumId = call.parameters["forumId"]!!
                val userId = call.parameters["userId"]!!
                val req = call.receive<AdjustExpReq>()
                val existing = db.forumDao().getMember(forumId, userId)
                    ?: return@post call.respond(HttpStatusCode.NotFound)
                val newExp = (existing.exp + req.delta).coerceAtLeast(0L)
                db.forumDao().upsertMember(existing.copy(exp = newExp))
                call.respond(HttpStatusCode.OK)
            }

            // ---- 帖子 ----
            get("/forums/{forumId}/posts") {
                val posts = db.postDao().getByForum(call.parameters["forumId"]!!)
                call.respond(posts)
            }

            post("/forums/{forumId}/posts") {
                val forumId = call.parameters["forumId"]!!
                val req = call.receive<CreatePostReq>()
                val postId = UUID.randomUUID().toString()
                val post = Post(
                    postId = postId,
                    forumId = forumId,
                    authorId = req.authorId,
                    title = req.title,
                    content = req.content
                )
                db.postDao().insert(post)

                val attachments = req.attachments.mapIndexed { idx, att ->
                    val dir = File(filesDir, "media/$postId").apply { mkdirs() }
                    val ext = att.fileName.substringAfterLast('.', "bin")
                    val file = File(dir, "att_${idx}.$ext")
                    withContext(Dispatchers.IO) {
                        Base64.getDecoder().decode(att.base64).let { bytes ->
                            file.writeBytes(bytes)   // 单张图片，Base64 已在客户端压缩过
                        }
                    }
                    PostAttachment(
                        attachmentId = UUID.randomUUID().toString(),
                        postId = postId,
                        filePath = "media/$postId/${file.name}",
                        mimeType = att.mimeType,
                        fileSize = file.length()
                    )
                }
                if (attachments.isNotEmpty()) db.postDao().insertAttachments(attachments)

                call.respond(post)
            }
        }
    }
}