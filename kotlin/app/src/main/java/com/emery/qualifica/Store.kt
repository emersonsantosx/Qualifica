package com.emery.qualifica

import android.content.Context
import android.webkit.WebView
import java.io.File

// Dados guardados em arquivo proprio, no mesmo JSON do backup. Na primeira
// abertura depois de instalar por cima do Cordova, tenta migrar o
// localStorage antigo do WebView sem apagar a origem: o WebView do
// Cordova guarda em app_webview/Default/Local Storage/leveldb, e a forma
// confiavel de ler e abrir um WebView invisivel na mesma origem
// (file://) e pedir localStorage.getItem('qualifica').

private const val ARQUIVO = "qualifica-dados.json"

fun arquivoDados(ctx: Context): File = File(ctx.filesDir, ARQUIVO)

fun carregarDados(ctx: Context): Dados? {
    val f = arquivoDados(ctx)
    if (!f.exists()) return null
    val dados = try {
        dadosDeJson(f.readText())
    } catch (e: Exception) {
        null
    }
    if (dados == null) {
        // Arquivo ilegivel nao some em silencio: guarda copia antes de
        // qualquer migracao ou gravacao nova passar por cima dele.
        runCatching {
            f.copyTo(
                File(ctx.filesDir, "qualifica-dados.corrompido.json"),
                overwrite = true,
            )
        }
    }
    return dados
}

private val handlerAvisos =
    android.os.Handler(android.os.Looper.getMainLooper())
private var reagendamentoPendente: Runnable? = null

fun gravarDados(ctx: Context, dados: Dados) {
    val f = arquivoDados(ctx)
    val tmp = File(ctx.filesDir, "$ARQUIVO.tmp")
    tmp.writeText(dadosParaJson(dados))
    if (!tmp.renameTo(f)) {
        tmp.copyTo(f, overwrite = true)
        tmp.delete()
    }
    // Reagendar cancela e recria todos os alarmes; agrupar gravacoes
    // seguidas em 600 ms, como o Cordova fazia, evita travar a tela.
    reagendamentoPendente?.let { handlerAvisos.removeCallbacks(it) }
    val tarefa = Runnable { agendarAvisos(ctx, dados) }
    reagendamentoPendente = tarefa
    handlerAvisos.postDelayed(tarefa, 600)
}

// Le o localStorage antigo. Chama aoMigrar com os dados ou null. Nao apaga
// nada da origem: se algo der errado, o backup importavel continua sendo
// a rede de seguranca, como combinado antes de instalar por cima.
fun migrarDoCordova(ctx: Context, aoMigrar: (Dados?, Boolean) -> Unit) {
    var respondeu = false
    fun responder(d: Dados?, confirmado: Boolean) {
        if (!respondeu) {
            respondeu = true
            aoMigrar(d, confirmado)
        }
    }
    try {
        val web = WebView(ctx)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                web.evaluateJavascript(
                    "localStorage.getItem('qualifica')",
                ) { resultado ->
                    val texto = try {
                        org.json.JSONTokener(resultado).nextValue() as? String
                    } catch (e: Exception) {
                        null
                    }
                    // texto null = localStorage vazio confirmado;
                    // texto ilegivel = nao confirmado, nao gravar vazio.
                    if (texto == null) responder(null, true)
                    else responder(dadosDeJson(texto), dadosDeJson(texto) != null)
                    web.destroy()
                }
            }
        }
        // Mesma origem do Cordova, sem depender do asset existir no
        // APK novo: a base define a origem do localStorage antigo.
        web.loadDataWithBaseURL(
            "file:///android_asset/www/",
            "<html><body></body></html>",
            "text/html",
            "utf-8",
            null,
        )
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (!respondeu) {
                responder(null, false)
                web.destroy()
            }
        }, 4000)
    } catch (e: Exception) {
        responder(null, false)
    }
}
