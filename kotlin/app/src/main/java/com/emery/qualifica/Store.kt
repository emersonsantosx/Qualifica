package com.emery.qualifica

import android.content.Context
import android.webkit.WebView
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

// Dados guardados em arquivo proprio, no mesmo JSON do backup. Na primeira
// abertura depois de instalar por cima do Cordova, tenta migrar o
// localStorage antigo do WebView sem apagar a origem.
//
// Origem do Cordova: no Android 15 ele serve o aplicativo em
// https://localhost/ (scheme https, hostname localhost), e e la que o
// localStorage antigo mora. Versoes antigas do Cordova usavam file://.
// Por isso a migracao tenta https://localhost/ primeiro e
// file:///android_asset/www/ como reserva, abrindo um WebView invisivel
// em cada origem e pedindo localStorage.getItem('qualifica').

private const val ARQUIVO = "qualifica-dados.json"

// Trava unica de leitura, gravacao, copia e reagendamento: gravar de
// duas threads (tela e importacao em IO) nao intercala escrita nem
// reagendamento. Notifications usa a mesma trava em agendarAvisos.
internal val travaDados = Any()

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

// Recuperacao da origem errada: aparelhos que rodaram a versao que so
// lia file:// podem ter gravado vazio e marcado a migracao concluida
// com os alunos ainda no localStorage de https://localhost/. Quem ja
// concluiu a migracao mas nunca passou pela leitura das duas origens
// deve tentar a recuperacao uma vez, mesmo ja tendo arquivo proprio.
// A decisao de mesclar o recuperado com o atual e do MainActivity;
// aqui so fica o marcador versionado.
fun deveTentarRecuperacaoHttps(ctx: Context): Boolean =
    migracaoConcluida(ctx) &&
        !ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
            .getBoolean("recuperacaoHttps", false)

fun marcarRecuperacaoHttpsFeita(ctx: Context) {
    ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
        .edit().putBoolean("recuperacaoHttps", true).commit()
}

// Escreve em temporario no mesmo diretorio, sincroniza e renomeia por
// cima: o destino nunca fica truncado no meio de uma falha. Se o
// rename falhar, apaga o destino e tenta de novo; persistindo a falha,
// lanca em vez de copiar por cima truncando o arquivo bom.
private fun escreverAtomico(destino: File, escrever: (FileOutputStream) -> Unit) {
    val tmp = File(destino.parentFile, destino.name + ".tmp")
    FileOutputStream(tmp).use { saida ->
        escrever(saida)
        saida.flush()
        runCatching { saida.fd.sync() }
    }
    if (tmp.renameTo(destino)) return
    destino.delete()
    if (tmp.renameTo(destino)) return
    tmp.delete()
    throw IOException("nao foi possivel gravar " + destino.name)
}

private fun copiarAtomico(origem: File, destino: File) {
    escreverAtomico(destino) { saida ->
        origem.inputStream().use { entrada -> entrada.copyTo(saida) }
    }
}

fun carregarDados(ctx: Context): Dados? = synchronized(travaDados) {
    val f = arquivoDados(ctx)
    if (!f.exists()) return@synchronized null
    val dados = try {
        dadosDeJson(f.readText())
    } catch (e: Exception) {
        null
    }
    if (dados == null) {
        // Arquivo ilegivel nao some em silencio: guarda copia antes de
        // qualquer migracao ou gravacao nova passar por cima dele.
        runCatching {
            copiarAtomico(
                f,
                File(ctx.filesDir, "qualifica-dados.corrompido.json"),
            )
        }
    }
    dados
}

private val handlerAvisos =
    android.os.Handler(android.os.Looper.getMainLooper())
private var reagendamentoPendente: Runnable? = null

// Grava e reagenda os avisos. O reagendamento comum e agrupado em
// 600 ms, como o Cordova fazia, mas a pendencia fica gravada antes: se
// o processo morrer no meio, a proxima abertura ou o boot reagenda.
// Excluir e marcar pago/desfazer reagendam na hora (imediato), porque
// aviso de aluno excluido ou ja pago nao pode disparar. Tudo sob a
// trava unica, e o reagendamento atrasado usa a copia serializada do
// que foi gravado, nao o objeto que a tela pode mutar depois.
fun gravarDados(ctx: Context, dados: Dados, imediato: Boolean = false) {
    synchronized(travaDados) {
        val json = dadosParaJson(dados)
        escreverAtomico(arquivoDados(ctx)) { saida ->
            saida.write(json.toByteArray(Charsets.UTF_8))
        }
        marcarReagendamentoPendente(ctx)
        reagendamentoPendente?.let { handlerAvisos.removeCallbacks(it) }
        reagendamentoPendente = null
        if (imediato) {
            agendarAvisos(ctx, dados)
        } else {
            val tarefa = Runnable {
                synchronized(travaDados) {
                    agendarAvisos(ctx, dadosDeJson(json) ?: dados)
                }
            }
            reagendamentoPendente = tarefa
            handlerAvisos.postDelayed(tarefa, 600)
        }
    }
}

// Copia de seguranca dos dados atuais antes de importar um backup por
// cima: se o arquivo importado nao era o esperado, o anterior continua
// guardado no aparelho. Copia atomica, sob a mesma trava da gravacao.
fun guardarCopiaAntesImportar(ctx: Context) {
    synchronized(travaDados) {
        val f = arquivoDados(ctx)
        if (f.exists()) {
            copiarAtomico(
                f,
                File(ctx.filesDir, "qualifica-dados.antes-importar.json"),
            )
        }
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

// Le o localStorage antigo nas duas origens possiveis do Cordova,
// https://localhost/ primeiro e file:///android_asset/www/ depois.
// Chama aoMigrar com os dados, se a leitura foi confirmada e quantos
// cadastros antigos ficaram de fora na leitura tolerante. Nao apaga
// nada da origem: se algo der errado, o backup importavel continua
// sendo a rede de seguranca, como combinado antes de instalar por cima.
//
// Regras de confirmacao: dado legivel em qualquer origem vence na
// hora; vazio so e confirmado se as duas origens responderem vazias;
// erro ou estrutura ilegivel numa origem tenta a outra, e se a outra
// estiver vazia o resultado NAO e confirmado (a origem que falhou pode
// ter os alunos), entao nao grava vazio nem encerra a migracao.
//
// Erro de JavaScript nao e localStorage vazio: o script responde com
// sentinela (__VAZIO__, __DADOS__ ou __ERRO__) dentro de try/catch.
fun migrarDoCordova(ctx: Context, aoMigrar: (Dados?, Boolean, Int) -> Unit) {
    val origens = listOf(
        "https://localhost/",
        "file:///android_asset/www/",
    )
    var respondeu = false
    var vaziosConfirmados = 0
    fun responder(d: Dados?, confirmado: Boolean, descartados: Int = 0) {
        if (!respondeu) {
            respondeu = true
            aoMigrar(d, confirmado, descartados)
        }
    }
    // Tenta a origem de indice i; ao falhar ou vir vazia, passa para a
    // proxima. So responde no fim da lista ou ao achar dado legivel.
    fun tentarOrigem(i: Int) {
        if (respondeu) return
        if (i >= origens.size) {
            responder(null, vaziosConfirmados == origens.size)
            return
        }
        var tentativaEncerrada = false
        var web: WebView? = null
        fun encerrarTentativa(aoEncerrar: () -> Unit) {
            if (tentativaEncerrada) return
            tentativaEncerrada = true
            runCatching { web?.destroy() }
            aoEncerrar()
        }
        try {
            val view = WebView(ctx)
            web = view
            view.settings.javaScriptEnabled = true
            view.settings.domStorageEnabled = true
            view.webViewClient = object : android.webkit.WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (tentativaEncerrada) return
                    view?.evaluateJavascript(
                        "(function(){try{" +
                            "var v=localStorage.getItem('qualifica');" +
                            "return (v===null||v==='')?'__VAZIO__':'__DADOS__'+v;" +
                            "}catch(e){return '__ERRO__';}})()",
                    ) { resultado ->
                        val texto = try {
                            org.json.JSONTokener(resultado).nextValue() as? String
                        } catch (e: Exception) {
                            null
                        }
                        when {
                            texto == "__VAZIO__" -> encerrarTentativa {
                                vaziosConfirmados++
                                tentarOrigem(i + 1)
                            }
                            texto != null && texto.startsWith("__DADOS__") -> {
                                val lido = dadosDeJsonTolerante(
                                    texto.removePrefix("__DADOS__"),
                                )
                                if (lido == null) {
                                    // Estrutura ilegivel nao confirma
                                    // nada: tenta a outra origem.
                                    encerrarTentativa { tentarOrigem(i + 1) }
                                } else {
                                    encerrarTentativa {
                                        responder(
                                            lido.dados,
                                            true,
                                            lido.descartados,
                                        )
                                    }
                                }
                            }
                            else -> encerrarTentativa { tentarOrigem(i + 1) }
                        }
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?,
                ) {
                    if (request?.isForMainFrame == true) {
                        encerrarTentativa { tentarOrigem(i + 1) }
                    }
                }
            }
            // A base define a origem do localStorage antigo, sem
            // depender do asset existir no APK novo.
            view.loadDataWithBaseURL(
                origens[i],
                "<html><body></body></html>",
                "text/html",
                "utf-8",
                null,
            )
            android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed({
                    encerrarTentativa { tentarOrigem(i + 1) }
                }, 3000)
        } catch (e: Exception) {
            encerrarTentativa { tentarOrigem(i + 1) }
        }
    }
    tentarOrigem(0)
}
