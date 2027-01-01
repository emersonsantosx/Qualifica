package com.emery.qualifica

import android.content.Context
import android.webkit.WebView
import java.io.File
import java.io.InputStream

// Dados guardados em arquivo proprio, no mesmo JSON do backup. Na primeira
// abertura depois de instalar por cima do Cordova, tenta migrar o
// localStorage antigo do WebView sem apagar a origem: o WebView do
// Cordova guarda em app_webview/Default/Local Storage/leveldb, e a forma
// confiavel de ler e abrir um WebView invisivel na mesma origem
// (file://) e pedir localStorage.getItem('qualifica').

private const val ARQUIVO = "qualifica-dados.json"

fun arquivoDados(ctx: Context): File = File(ctx.filesDir, ARQUIVO)

// Marcador de migracao concluida: depois que migrou (ou que ja havia
// arquivo proprio), dado antigo nao ressuscita se o arquivo atual sumir
// ou corromper. So migra na primeira vez de verdade.
fun migracaoConcluida(ctx: Context): Boolean =
    ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
        .getBoolean("concluida", false)

fun marcarMigracaoConcluida(ctx: Context) {
    ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
        .edit().putBoolean("concluida", true).commit()
}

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

// Grava e reagenda os avisos. O reagendamento comum e agrupado em
// 600 ms, como o Cordova fazia, mas a pendencia fica gravada antes: se
// o processo morrer no meio, a proxima abertura ou o boot reagenda.
// Excluir e marcar pago/desfazer reagendam na hora (imediato), porque
// aviso de aluno excluido ou ja pago nao pode disparar.
fun gravarDados(ctx: Context, dados: Dados, imediato: Boolean = false) {
    val f = arquivoDados(ctx)
    val tmp = File(ctx.filesDir, "$ARQUIVO.tmp")
    tmp.outputStream().use { saida ->
        saida.write(dadosParaJson(dados).toByteArray(Charsets.UTF_8))
        saida.flush()
        runCatching { saida.fd.sync() }
    }
    if (!tmp.renameTo(f)) {
        tmp.copyTo(f, overwrite = true)
        tmp.delete()
    }
    marcarReagendamentoPendente(ctx)
    reagendamentoPendente?.let { handlerAvisos.removeCallbacks(it) }
    reagendamentoPendente = null
    if (imediato) {
        agendarAvisos(ctx, dados)
    } else {
        val tarefa = Runnable { agendarAvisos(ctx, dados) }
        reagendamentoPendente = tarefa
        handlerAvisos.postDelayed(tarefa, 600)
    }
}

// Copia de seguranca dos dados atuais antes de importar um backup por
// cima: se o arquivo importado nao era o esperado, o anterior continua
// guardado no aparelho.
fun guardarCopiaAntesImportar(ctx: Context) {
    val f = arquivoDados(ctx)
    if (f.exists()) {
        f.copyTo(
            File(ctx.filesDir, "qualifica-dados.antes-importar.json"),
            overwrite = true,
        )
    }
}

// Backup tem teto de tamanho: arquivo gigante nao e backup do Qualifica
// e nao pode travar nem estourar a memoria na importacao.
const val LIMITE_BACKUP_BYTES = 5 * 1024 * 1024

fun lerBackupLimitado(entrada: InputStream, limite: Int = LIMITE_BACKUP_BYTES): String {
    val saida = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(64 * 1024)
    while (true) {
        val lidos = entrada.read(buffer)
        if (lidos < 0) break
        if (saida.size() + lidos > limite) {
            throw IllegalStateException("backup grande demais")
        }
        saida.write(buffer, 0, lidos)
    }
    return saida.toString(Charsets.UTF_8.name())
}

// Le o localStorage antigo. Chama aoMigrar com os dados, se a leitura foi
// confirmada e quantos cadastros antigos ficaram de fora na leitura
// tolerante. Nao apaga nada da origem: se algo der errado, o backup
// importavel continua sendo a rede de seguranca, como combinado antes
// de instalar por cima.
//
// Erro de JavaScript nao e localStorage vazio: o script responde com
// sentinela (__VAZIO__, __DADOS__ ou __ERRO__) dentro de try/catch, e
// erro nao grava vazio nem encerra a migracao.
fun migrarDoCordova(ctx: Context, aoMigrar: (Dados?, Boolean, Int) -> Unit) {
    var respondeu = false
    fun responder(d: Dados?, confirmado: Boolean, descartados: Int = 0) {
        if (!respondeu) {
            respondeu = true
            aoMigrar(d, confirmado, descartados)
        }
    }
    try {
        val web = WebView(ctx)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                web.evaluateJavascript(
                    "(function(){try{" +
                        "var v=localStorage.getItem('qualifica');" +
                        "return v===null?'__VAZIO__':'__DADOS__'+v;" +
                        "}catch(e){return '__ERRO__';}})()",
                ) { resultado ->
                    val texto = try {
                        org.json.JSONTokener(resultado).nextValue() as? String
                    } catch (e: Exception) {
                        null
                    }
                    when {
                        texto == "__VAZIO__" -> responder(null, true)
                        texto != null && texto.startsWith("__DADOS__") -> {
                            val lido = dadosDeJsonTolerante(
                                texto.removePrefix("__DADOS__"),
                            )
                            // Estrutura ilegivel nao confirma nada:
                            // nao grava vazio nem encerra a migracao.
                            if (lido == null) responder(null, false)
                            else responder(lido.dados, true, lido.descartados)
                        }
                        else -> responder(null, false)
                    }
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
