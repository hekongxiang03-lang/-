package com.example.solotieba.backup

import android.content.Context
import android.net.Uri
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupManager {

    private const val BUFFER_SIZE = 16 * 1024

    suspend fun export(context: Context, targetUri: Uri, onProgress: (Float) -> Unit) {
        context.contentResolver.openOutputStream(targetUri)?.use { os ->
            ZipOutputStream(BufferedOutputStream(os)).use { zip ->
                // 1. 数据库（小，直接写入）
                val dbFile = context.getDatabasePath("solotieba.db")
                if (dbFile.exists()) {
                    zip.putNextEntry(ZipEntry("database/solotieba.db"))
                    dbFile.inputStream().use { it.copyTo(zip, BUFFER_SIZE) }
                    zip.closeEntry()
                }

                // 2. media 目录（大，流式逐文件）
                val mediaRoot = File(context.filesDir, "media")
                if (mediaRoot.exists()) {
                    val all = mediaRoot.walkTopDown().filter { it.isFile }.toList()
                    val total = all.sumOf { it.length() }.coerceAtLeast(1L)
                    var written = 0L
                    val buf = ByteArray(BUFFER_SIZE)

                    for (file in all) {
                        val entryName = "files/" + file.relativeTo(context.filesDir).path
                        zip.putNextEntry(ZipEntry(entryName))
                        file.inputStream().use { input ->
                            var n: Int
                            while (input.read(buf).also { n = it } != -1) {
                                zip.write(buf, 0, n)
                                written += n
                                onProgress(written.toFloat() / total)
                            }
                        }
                        zip.closeEntry()
                    }
                }
            }
        }
    }

    suspend fun import(context: Context, sourceUri: Uri, onProgress: (Float) -> Unit) {
        context.contentResolver.openInputStream(sourceUri)?.use { is ->
            ZipInputStream(BufferedInputStream(is)).use { zip ->
                val buf = ByteArray(BUFFER_SIZE)
                var entry: ZipEntry? = zip.nextEntry
                while (entry != null) {
                    val name = entry.name
                    val target = when {
                        name == "database/solotieba.db" ->
                            context.getDatabasePath("solotieba.db")
                        name.startsWith("files/") ->
                            File(context.filesDir, name.removePrefix("files/"))
                        else -> null
                    }
                    if (target != null) {
                        target.parentFile?.mkdirs()
                        target.outputStream().use { os ->
                            var n: Int
                            while (zip.read(buf).also { n = it } != -1) {
                                os.write(buf, 0, n)
                            }
                        }
                    }
                    zip.closeEntry()
                    onProgress(0f) // 真实场景可按条目数估算进度
                    entry = zip.nextEntry
                }
            }
        }
    }
}