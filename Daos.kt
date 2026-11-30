package com.example.solotieba.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :id")
    suspend fun getById(id: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: User)

    @Query("SELECT * FROM users")
    suspend fun getAll(): List<User>
}

@Dao
interface ForumDao {
    @Query("SELECT * FROM forums ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Forum>>

    @Query("SELECT * FROM forums WHERE forumId = :id")
    suspend fun getById(id: String): Forum?

    @Insert
    suspend fun insert(forum: Forum)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: ForumMember)

    @Query("SELECT * FROM forum_members WHERE forumId = :forumId AND userId = :userId")
    suspend fun getMember(forumId: String, userId: String): ForumMember?

    @Query("SELECT * FROM forum_members WHERE forumId = :forumId")
    suspend fun getMembers(forumId: String): List<ForumMember>
}

@Dao
interface PostDao {
    @Query("SELECT * FROM posts WHERE forumId = :forumId ORDER BY createdAt DESC")
    suspend fun getByForum(forumId: String): List<Post>

    @Query("SELECT * FROM posts WHERE postId = :id")
    suspend fun getById(id: String): Post?

    @Insert
    suspend fun insert(post: Post)

    @Insert
    suspend fun insertAttachments(attachments: List<PostAttachment>)

    @Query("SELECT * FROM post_attachments WHERE postId = :postId")
    suspend fun getAttachments(postId: String): List<PostAttachment>

    @Query("SELECT * FROM post_attachments")
    suspend fun getAllAttachments(): List<PostAttachment>
}