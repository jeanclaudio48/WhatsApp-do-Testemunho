package com.whatsappdotestemunho

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

class LocalAiSettingsActivity : Activity() {
    private lateinit var statusView: TextView
    private lateinit var progressBar: ProgressBar
    private val worker = Executors.newSingleThreadExecutor()

    companion object { private const val REQUEST_MODEL = 4102 }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
            setBackgroundColor(android.graphics.Color.WHITE)
        }

        content.addView(TextView(this).apply {
            text = "Gerenciador de modelos de IA"
            textSize = 23f
            setTextColor(android.graphics.Color.rgb(0, 105, 88))
            setPadding(0, 0, 0, dp(14))
        })

        content.addView(TextView(this).apply {
            text = "Instale mais de um modelo LiteRT-LM e escolha qual deseja usar nas próximas conversas. Depois de instalado, o modelo funciona offline, sem cobrança por mensagem."
            textSize = 15f
            setTextColor(android.graphics.Color.DKGRAY)
            setPadding(0, 0, 0, dp(18))
        })

        statusView = TextView(this).apply {
            textSize = 15f
            setTextColor(android.graphics.Color.rgb(55, 70, 62))
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(android.graphics.Color.rgb(241, 247, 243))
        }
        content.addView(statusView, LinearLayout.LayoutParams(-1, -2))

        progressBar = ProgressBar(this).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        content.addView(progressBar)

        addActionButton(content, "Selecionar modelo instalado") {
            chooseInstalledModel()
        }
        addActionButton(content, "Importar outro modelo (.litertlm)") {
            chooseModelFile()
        }
        addActionButton(content, "Remover modelo selecionado") {
            confirmDeleteSelectedModel()
        }
        addActionButton(content, "Baixar modelo LFM2.5 atual") {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LocalAiManager.MODEL_URL)))
        }

        content.addView(TextView(this).apply {
            text = "Para adicionar outro modelo: baixe um arquivo compatível com LiteRT-LM no formato .litertlm e depois toque em Importar. Nem todo arquivo .litertlm é compatível com esta versão do aplicativo; um modelo incompatível apresentará erro ao iniciar a conversa."
            textSize = 13f
            setTextColor(android.graphics.Color.GRAY)
            setPadding(0, dp(18), 0, 0)
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }
        setContentView(scroll)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun addActionButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }
        val params = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(9)
        }
        parent.addView(button, params)
    }

    private fun refreshStatus() {
        val models = LocalAiModelStore.listInstalled(this)
        val selected = LocalAiModelStore.selectedModelFile(this)
        statusView.text = if (selected != null) {
            val selectedInfo = models.firstOrNull { it.file.name == selected.name }
            "Em uso nas próximas conversas:\n${selectedInfo?.displayName ?: selected.name}\nTamanho: ${selected.length() / (1024 * 1024)} MB\n\nModelos instalados: ${models.size}"
        } else {
            "Nenhum modelo instalado. Importe um arquivo .litertlm para começar."
        }
    }

    private fun chooseInstalledModel() {
        val models = LocalAiModelStore.listInstalled(this)
        if (models.isEmpty()) {
            Toast.makeText(this, "Nenhum modelo instalado.", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedName = LocalAiModelStore.selectedModelFile(this)?.name
        val selectedIndex = models.indexOfFirst { it.file.name == selectedName }.coerceAtLeast(0)
        val labels = models.map { model ->
            "${model.displayName} — ${model.sizeMb} MB" +
                if (model.file.name == selectedName) " (em uso)" else ""
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Escolher modelo")
            .setSingleChoiceItems(labels, selectedIndex) { dialog, which ->
                val chosen = models[which]
                if (LocalAiModelStore.select(this, chosen.file.name)) {
                    Toast.makeText(this, "Modelo selecionado: ${chosen.displayName}", Toast.LENGTH_SHORT).show()
                    refreshStatus()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmDeleteSelectedModel() {
        val selected = LocalAiModelStore.selectedModelFile(this)
        if (selected == null) {
            Toast.makeText(this, "Não há modelo selecionado.", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Remover modelo")
            .setMessage("Deseja apagar ${selected.name}? Essa ação libera espaço, mas será necessário importar o arquivo novamente para usá-lo.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Remover") { _, _ ->
                val deleted = LocalAiModelStore.delete(this, selected.name)
                refreshStatus()
                Toast.makeText(
                    this,
                    if (deleted) "Modelo removido." else "Não foi possível remover o modelo.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .show()
    }

    private fun chooseModelFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, REQUEST_MODEL)
    }

    @Deprecated("Compatibilidade com o seletor de arquivos do Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_MODEL && resultCode == RESULT_OK) {
            data?.data?.let { uri -> copyModel(uri, getDisplayName(uri)) }
        }
    }

    private fun getDisplayName(uri: Uri): String {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (column >= 0 && cursor.moveToFirst()) return cursor.getString(column)
        }
        return uri.lastPathSegment ?: "modelo.litertlm"
    }

    private fun copyModel(uri: Uri, originalName: String) {
        progressBar.visibility = View.VISIBLE
        statusView.text = "Importando modelo. Não feche esta tela..."

        worker.execute {
            var copied = 0L
            var errorMessage: String? = null
            try {
                val destination = LocalAiModelStore.createImportDestination(this, originalName)
                val temporary = File(cacheDir, "model-import-${System.currentTimeMillis()}.tmp")

                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(temporary).use { output ->
                        val buffer = ByteArray(1024 * 1024)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            copied += count
                        }
                        output.fd.sync()
                    }
                } ?: throw IllegalStateException("Não foi possível abrir o arquivo selecionado.")

                if (copied < 50L * 1024L * 1024L) {
                    temporary.delete()
                    throw IllegalStateException("O arquivo parece pequeno demais para um modelo. Confira se selecionou o arquivo .litertlm correto.")
                }

                if (!temporary.renameTo(destination)) {
                    temporary.copyTo(destination, overwrite = false)
                    temporary.delete()
                }
            } catch (error: Throwable) {
                errorMessage = error.message ?: "Falha ao importar o modelo."
            }

            runOnUiThread {
                progressBar.visibility = View.GONE
                refreshStatus()
                if (errorMessage == null) {
                    Toast.makeText(this, "Modelo importado (${copied / (1024 * 1024)} MB). Selecione-o para usar.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }
}
