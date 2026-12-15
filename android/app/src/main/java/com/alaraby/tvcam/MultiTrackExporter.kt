package com.alaraby.tvcam

import android.content.ContentValues
import android.content.Context
import android.graphics.Typeface
import android.os.Environment
import android.provider.MediaStore
import java.io.File

class MultiTrackExporter(private val context: Context) {

    fun availableFonts(): Map<String, Typeface?> {
        val candidates = listOf(
            "AlarabyTVBold.ttf",
            "AlarabyTVMedium.ttf",
            "AlarabyTelevision-Bold.ttf"
        )
        return candidates.associateWith { fileName ->
            runCatching {
                Typeface.createFromAsset(context.assets, fileName)
            }.getOrNull()
        }
    }

    fun resolveAssetFile(relativePath: String): File? {
        val assetManager = context.assets
        val exists = runCatching {
            assetManager.open(relativePath).use { true }
        }.getOrDefault(false)
        if (!exists) return null

        val target = File(context.cacheDir, "exported_assets/$relativePath")
        target.parentFile?.mkdirs()
        if (!target.exists()) {
            assetManager.open(relativePath).use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        return target
    }

    fun createExportOutputUri(fileName: String = "alaraby_1080p_30fps.mp4") =
        context.contentResolver.insert(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_MOVIES}/AlarabyTVEdit"
                )
            }
        )
}
