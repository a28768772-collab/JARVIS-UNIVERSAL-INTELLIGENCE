package com.jarvis.universal

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object JarvisModelImporter {

    fun importModel(
        context: Context,
        uri: Uri
    ): Boolean {

        return try {
            val fileName = "jarvis.litertlm"

            val modelFolder = File(
                context.filesDir,
                "models"
            )

            if (!modelFolder.exists()) {
                modelFolder.mkdirs()
            }

            val destination = File(
                modelFolder,
                fileName
            )

            val temporaryFile = File(
                modelFolder,
                "$fileName.tmp"
            )

            context.contentResolver
                .openInputStream(uri)?.use { input ->

                    FileOutputStream(temporaryFile).use { output ->
                        input.copyTo(output)
                        output.flush()
                    }

                } ?: return false

            if (!temporaryFile.exists() ||
                temporaryFile.length() == 0L
            ) {
                temporaryFile.delete()
                return false
            }

            if (destination.exists()) {
                destination.delete()
            }

            val renamed = temporaryFile.renameTo(destination)

            if (!renamed) {
                temporaryFile.copyTo(destination, overwrite = true)
                temporaryFile.delete()
            }

            destination.exists() && destination.length() > 0L

        } catch (e: Exception) {
            false
        }
    }
}
