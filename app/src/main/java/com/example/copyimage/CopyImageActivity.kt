package com.example.copyimage

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class CopyImageActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            val sourceUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }

            if (sourceUri != null) {
                val copiedUri = copyToCacheAndGetUri(sourceUri)
                if (copiedUri != null) {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newUri(contentResolver, "Copied Image", copiedUri)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(this, "이미지를 클립보드에 복사했습니다", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "이미지 캐시 복사에 실패했습니다", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "이미지 경로를 가져오지 못했습니다", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }

    private fun copyToCacheAndGetUri(sourceUri: Uri): Uri? {
        return try {
            val dir = File(cacheDir, "shared_images").apply { mkdirs() }
            val ext = contentResolver.getType(sourceUri)?.substringAfter('/')?.substringBefore(';') ?: "png"
            val outFile = File(dir, "clip_image.$ext")

            contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            FileProvider.getUriForFile(this, "${packageName}.fileprovider", outFile)
        } catch (_: Exception) {
            null
        }
    }
}
