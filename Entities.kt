package com.example.solotieba.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val userId: String,
    var displayName: String,
    var avatarPath: String? = null,
    var isGlobalAdmin: Boolean = false
)

@Entity(tableName = "forums")
data class Forum(
    @PrimaryKey val forumId: String,
    var name: String,
    var description: String = "",
    var ownerId: String,
    var createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "forum_members", primaryKeys = ["forumId", "userId"])
data class ForumMember(
    val forumId: String,
    val userId: String,
    var role: String = "MEMBER",   // OWNER / MODERATOR / MEMBER
    var exp: Long = 0L
)

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey val postId: String,
    val forumId: String,
    val authorId: String,
    var title: String,
    var content: String,
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "post_attachments")
data class PostAttachment(
    @PrimaryKey val attachmentId: String,
    val postId: String,
    val filePath: String,          // 相对路径，如 "media/{postId}/img.jpg"
    val mimeType: String,
    val fileSize: Long
)