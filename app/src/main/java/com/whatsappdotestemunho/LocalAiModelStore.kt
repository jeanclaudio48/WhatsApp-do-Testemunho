package com.whatsappdotestemunho

import android.content.Context
import java.io.File

/**
 * Mantém os modelos LiteRT-LM instalados no armazenamento privado do aplicativo.
 * O modelo antigo na raiz de filesDir continua sendo reconhecido para preservar
 * instalações já existentes.
 */
object LocalAiModelStore {
    private const val PREFS = "local_ai_models"
    private const val KEY_SELECTED = "selected_model_file"
    private const val LEGACY_FILE = "LFM2.5-VL-450M_int4_fixB.litertlm"
    private const val MODEL_EXTENSION = ".litertlm"

    data class InstalledModel(
        val file: File,
        val displayName: String,
        val sizeBytes: Long
    ) {
        val sizeMb: Long get() = sizeBytes / (1024L * 1024L)
        val isSelected: Boolean get() = false
    }

    private fun modelDirectory(context: Context): File =
        File(context.applicationContext.filesDir, "models")

    fun listInstalled(context: Context): List<InstalledModel> {
        val appContext = context.applicationContext
        val files = mutableListOf<File>()
        val legacy = File(appContext.filesDir, LEGACY_FILE)
        if (legacy.isFile) files.add(legacy)

        modelDirectory(appContext).listFiles()
            ?.filter { it.isFile && it.name.endsWith(MODEL_EXTENSION, ignoreCase = true) }
            ?.let { files.addAll(it) }

        return files.distinctBy { it.absolutePath }
            .sortedBy { it.name.lowercase() }
            .map { file ->
                InstalledModel(
                    file = file,
                    displayName = file.name.removeSuffix(MODEL_EXTENSION)
                        .replace('_', ' ').replace('-', ' '),
                    sizeBytes = file.length()
                )
            }
    }

    fun selectedModelFile(context: Context): File? {
        val appContext = context.applicationContext
        val installed = listInstalled(appContext)
        val selectedName = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED, null)

        return installed.firstOrNull { it.file.name == selectedName }?.file
            ?: installed.firstOrNull { it.file.name == LEGACY_FILE }?.file
            ?: installed.firstOrNull()?.file
    }

    fun select(context: Context, fileName: String): Boolean {
        val model = listInstalled(context).firstOrNull { it.file.name == fileName }
            ?: return false
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_SELECTED, model.file.name).apply()
        return true
    }

    fun createImportDestination(context: Context, originalName: String): File {
        val directory = modelDirectory(context)
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Não foi possível criar a pasta de modelos.")
        }

        var safeName = originalName.substringAfterLast('/')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        if (!safeName.endsWith(MODEL_EXTENSION, ignoreCase = true)) {
            throw IllegalArgumentException("Selecione um arquivo com extensão .litertlm.")
        }
        if (safeName.length < MODEL_EXTENSION.length + 1) {
            safeName = "modelo$MODEL_EXTENSION"
        }

        val base = safeName.removeSuffix(MODEL_EXTENSION)
        var destination = File(directory, safeName)
        var suffix = 2
        while (destination.exists()) {
            destination = File(directory, "${base}_${suffix++}$MODEL_EXTENSION")
        }
        return destination
    }

    fun delete(context: Context, fileName: String): Boolean {
        val model = listInstalled(context).firstOrNull { it.file.name == fileName }
            ?: return false
        val deleted = model.file.delete()
        if (deleted) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (prefs.getString(KEY_SELECTED, null) == fileName) {
                prefs.edit().remove(KEY_SELECTED).apply()
            }
        }
        return deleted
    }

    fun isUsableModel(file: File?): Boolean =
        file != null && file.isFile && file.length() >= 50L * 1024L * 1024L
}
