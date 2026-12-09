package com.whatsappdotestemunho

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(android.graphics.Color.WHITE)
        }
        root.addView(TextView(this).apply {
            text = "IA local"
            textSize = 25f
            setTextColor(android.graphics.Color.rgb(0, 105, 88))
            setPadding(0, 0, 0, 18)
        })
        root.addView(TextView(this).apply {
            text = "O modelo funciona no próprio aparelho, sem cobrança por mensagem e sem precisar de internet depois da instalação. O arquivo tem aproximadamente 410 MB."
            textSize = 16f
            setTextColor(android.graphics.Color.DKGRAY)
            setPadding(0, 0, 0, 20)
        })
        statusView = TextView(this).apply {
            textSize = 15f
            setTextColor(android.graphics.Color.rgb(70, 80, 75))
            setPadding(0, 0, 0, 18)
        }
        root.addView(statusView)
        progressBar = ProgressBar(this).apply { isIndeterminate = true; visibility = android.view.View.GONE }
        root.addView(progressBar)
        root.addView(Button(this).apply {
            text = "1. Baixar modelo convertido"
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LocalAiManager.MODEL_URL)))
            }
        })
        root.addView(Button(this).apply {
            text = "2. Selecionar arquivo baixado"
            setOnClickListener { chooseModelFile() }
        })
        root.addView(TextView(this).apply {
            text = "Antes de baixar, confira se há pelo menos 1 GB livre. Depois do download, escolha o arquivo LFM2.5-VL-450M_int4_fixB.litertlm na pasta Downloads."
            textSize = 13f
            setTextColor(android.graphics.Color.GRAY)
            setPadding(0, 18, 0, 0)
        })
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() { super.onResume(); refreshStatus() }

    private fun refreshStatus() {
        statusView.text = if (LocalAiManager.isModelInstalled(this)) "Modelo instalado e pronto para teste." else "Modelo ainda não instalado."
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
        if (requestCode == REQUEST_MODEL && resultCode == RESULT_OK) data?.data?.let { copyModel(it) }
    }

    private fun copyModel(uri: Uri) {
        progressBar.visibility = android.view.View.VISIBLE
        statusView.text = "Copiando modelo para o armazenamento interno..."
        worker.execute {
            var success = false
            var copied = 0L
            try {
                val temporary = File(filesDir, "model-import.tmp")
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
                } ?: throw IllegalStateException("Não foi possível abrir o arquivo.")
                if (copied < 300L * 1024L * 1024L) {
                    temporary.delete()
                    throw IllegalStateException("O arquivo é menor que o esperado. Selecione o modelo .litertlm de aproximadamente 410 MB.")
                }
                val destination = LocalAiManager.modelFile(this)
                if (destination.exists()) destination.delete()
                if (!temporary.renameTo(destination)) {
                    temporary.copyTo(destination, overwrite = true)
                    temporary.delete()
                }
                success = true
            } catch (error: Throwable) {
                runOnUiThread {
                    Toast.makeText(this, error.message ?: "Falha ao importar o modelo.", Toast.LENGTH_LONG).show()
                }
            }
            runOnUiThread {
                progressBar.visibility = android.view.View.GONE
                statusView.text = if (success) "Modelo instalado (${copied / (1024 * 1024)} MB). Pronto para testar." else "Não foi possível instalar o modelo."
            }
        }
    }

    override fun onDestroy() { worker.shutdown(); super.onDestroy() }
}
