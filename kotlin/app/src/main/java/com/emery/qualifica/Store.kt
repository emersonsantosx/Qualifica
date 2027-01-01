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
    return try {
        dadosDeJson(f.readText())
    } catch (e: Exception) {
        null
    }
}

fun gravarDados(ctx: Context, dados: Dados) {
    val f = arquivoDados(ctx)
    val tmp = File(ctx.filesDir, "$ARQUIVO.tmp")
    tmp.writeText(dadosParaJson(dados))
    tmp.renameTo(f)
    agendarAvisos(ctx, dados)
}

// Le o localStorage antigo. Chama aoMigrar com os dados ou null. Nao apaga
// nada da origem: se algo der errado, o backup importavel continua sendo
// a rede de seguranca, como combinado antes de instalar por cima.
fun migrarDoCordova(ctx: Context, aoMigrar: (Dados?) -> Unit) {
    var respondeu = false
    fun responder(d: Dados?) {
        if (!respondeu) {
            respondeu = true
            aoMigrar(d)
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
                    responder(texto?.let { dadosDeJson(it) })
                    web.destroy()
                }
            }
        }
        // Mesma origem do Cordova: file:///android_asset/www/index.html
        web.loadUrl("file:///android_asset/www/index.html")
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            responder(null)
        }, 4000)
    } catch (e: Exception) {
        responder(null)
    }
}
