package com.example.solotieba.server

import kotlinx.serialization.Serializable

@Serializable data class CreateUserReq(val displayName: String)
@Serializable data class CreateForumReq(val name: String, val description: String, val ownerId: String)
@Serializable data class CreatePostReq(
    val authorId: String,
    val title: String,
    val content: String,
    val attachments: List<AttachmentReq> = emptyList()
)
@Serializable data class AttachmentReq(val fileName: String, val mimeType: String, val base64: String)
@Serializable data class SetRoleReq(val role: String)
@Serializable data class AdjustExpReq(val delta: Long)
@Serializable data class ForumMemberDto(
    val userId: String,
    val role: String,
    val exp: Long,
    val level: Int,
    val title: String
)