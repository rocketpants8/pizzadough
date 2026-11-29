package com.rrp.pizzadough

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.rrp.pizzadough.calculator.Recipe
import com.rrp.pizzadough.calculator.RecipeFile
import com.rrp.pizzadough.calculator.RecipeFileResult
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

object RecipeSharing {
    const val MIME_TYPE: String = "application/vnd.pizzadough.recipe+json"
    private const val MAX_BYTES = 64 * 1024

    fun share(context: Context, recipe: Recipe) {
        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(directory, "pizza-dough.pizzadough")
        file.writeText(RecipeFile.encode(recipe))
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Pizza dough recipe")
            clipData = ClipData.newUri(context.contentResolver, "Pizza dough recipe", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Share recipe")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(chooser)
    }

    fun uriFrom(intent: Intent?): Uri? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> streamExtra(intent) ?: intent.clipData?.firstUri()
            else -> null
        }
    }

    fun read(context: Context, uri: Uri): RecipeFileResult {
        return try {
            context.contentResolver.openInputStream(uri).use { stream ->
                if (stream == null) {
                    RecipeFileResult.Failure("Couldn't read the shared recipe.")
                } else {
                    val bytes = stream.readAtMost(MAX_BYTES + 1)
                    if (bytes.size > MAX_BYTES) {
                        RecipeFileResult.Failure("This file isn't a pizza dough recipe.")
                    } else {
                        RecipeFile.decode(bytes.toString(Charsets.UTF_8))
                    }
                }
            }
        } catch (_: Exception) {
            RecipeFileResult.Failure("Couldn't read the shared recipe.")
        }
    }

    private fun streamExtra(intent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }
    }

    private fun ClipData.firstUri(): Uri? =
        if (itemCount > 0) getItemAt(0).uri else null

    private fun InputStream.readAtMost(limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val chunk = ByteArray(4096)
        var total = 0
        while (total < limit) {
            val read = read(chunk, 0, minOf(chunk.size, limit - total))
            if (read < 0) break
            output.write(chunk, 0, read)
            total += read
        }
        return output.toByteArray()
    }
}
