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
fun migracaoConcluida(ctx: Context): Boolean = runCatching {
    ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
        .getBoolean("concluida", false)
}.getOrDefault(false)

fun marcarMigracaoConcluida(ctx: Context) {
    runCatching {
        ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
            .edit().putBoolean("concluida", true).commit()
    }
}

// Recuperacao da origem errada: aparelhos que rodaram a versao que so
// lia file:// podem ter gravado vazio e marcado a migracao concluida
// com os alunos ainda no localStorage de https://localhost/. Quem ja
// concluiu a migracao mas nunca passou pela leitura das duas origens
// deve tentar a recuperacao uma vez, mesmo ja tendo arquivo proprio.
// A decisao de mesclar o recuperado com o atual e do MainActivity;
// aqui so fica o marcador versionado.
fun deveTentarRecuperacaoHttps(ctx: Context): Boolean =
    migracaoConcluida(ctx) && !recuperacaoHttpsFeita(ctx)

fun marcarRecuperacaoHttpsFeita(ctx: Context) {
    runCatching {
        ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
            .edit().putBoolean("recuperacaoHttps", true).commit()
    }
}

fun recuperacaoHttpsFeita(ctx: Context): Boolean = runCatching {
    ctx.getSharedPreferences("migracao", Context.MODE_PRIVATE)
        .getBoolean("recuperacaoHttps", false)
}.getOrDefault(false)

// Escreve em temporario no mesmo diretorio, sincroniza e renomeia por
// cima: o destino nunca fica truncado no meio de uma falha. Se o
// rename direto falhar, o destino antigo vai para uma reserva antes
// da segunda tentativa e volta se ela tambem falhar: apagar o destino
// antes de confirmar o novo deixaria o aparelho sem arquivo nenhum.
// No fim sincroniza o diretorio, para o rename sobreviver a uma
// queda de energia logo depois da gravacao.
private fun escreverAtomico(destino: File, escrever: (FileOutputStream) -> Unit) {
    val tmp = File(destino.parentFile, destino.name + ".tmp")
    FileOutputStream(tmp).use { saida ->
        escrever(saida)
        saida.flush()
        runCatching { saida.fd.sync() }
    }
    fun sincronizarDiretorio() {
        runCatching {
            val fd = android.system.Os.open(
                destino.parentFile?.path ?: ".",
                android.system.OsConstants.O_RDONLY,
                0,
            )
            try {
                android.system.Os.fsync(fd)
            } finally {
                android.system.Os.close(fd)
            }
        }
    }
    if (tmp.renameTo(destino)) {
        sincronizarDiretorio()
        return
    }
    val reserva = File(destino.parentFile, destino.name + ".bak")
    reserva.delete()
    val guardouReserva = destino.exists() && destino.renameTo(reserva)
    if (tmp.renameTo(destino)) {
        if (guardouReserva) reserva.delete()
        sincronizarDiretorio()
        return
    }
    if (guardouReserva && !destino.exists()) {
        reserva.renameTo(destino)
    }
    tmp.delete()
    throw IOException("nao foi possivel gravar " + destino.name)
}

private fun copiarAtomico(origem: File, destino: File) {
    escreverAtomico(destino) { saida ->
        origem.inputStream().use { entrada -> entrada.copyTo(saida) }
    }
}

// Se o processo morreu no meio da reserva da escrita atomica
// (destino antigo ja renomeado para .bak, novo ainda nao entrou),
// o arquivo principal some mas os alunos continuam na reserva:
// volta com ela em vez de abrir vazio e gravar por cima depois.
// Com o principal presente, a reserva e so resto antigo e fica.
fun recuperarReservaSeFaltar(destino: File): Boolean {
    if (destino.exists()) return false
    val reserva = File(destino.parentFile, destino.name + ".bak")
    if (!reserva.isFile) return false
    return reserva.renameTo(destino)
}

// Teto de leitura do arquivo proprio, bem acima do uso real (backup
// importado tem 5 MiB e a migracao 10 milhoes de caracteres): arquivo
// gigante plantado ou restaurado nao pode estourar a memoria nem
// travar toda abertura.
const val LIMITE_DADOS_BYTES = 16 * 1024 * 1024

// Quantos cadastros a leitura tolerante do arquivo proprio deixou
// de fora na ultima carga: a tela avisa em vez de sumir em silencio.
@Volatile var ultimosDescartadosCarga: Int = 0
    private set

// Copia corrompida so grava quando o conteudo mudou: regravava
// o arquivo inteiro a cada carga (abertura, receiver, boot) com
// o mesmo conteudo, gastando escrita e segurando a trava.
fun arquivosIguais(a: File, b: File): Boolean {
    if (!a.isFile || !b.isFile || a.length() != b.length()) {
        return false
    }
    return runCatching {
        a.inputStream().use { entradaA ->
            b.inputStream().use { entradaB ->
                val bufferA = ByteArray(64 * 1024)
                val bufferB = ByteArray(64 * 1024)
                while (true) {
                    val lidosA = entradaA.read(bufferA)
                    val lidosB = entradaB.read(bufferB)
                    if (lidosA != lidosB) return@runCatching false
                    if (lidosA < 0) return@runCatching true
                    for (i in 0 until lidosA) {
                        if (bufferA[i] != bufferB[i]) {
                            return@runCatching false
                        }
                    }
                }
                @Suppress("UNREACHABLE_CODE") true
            }
        }
    }.getOrDefault(false)
}

fun carregarDados(ctx: Context): Dados? = synchronized(travaDados) {
    val f = arquivoDados(ctx)
    runCatching { recuperarReservaSeFaltar(f) }
    if (!f.exists()) return@synchronized null
    var copiaCorrompidaTentada = false
    fun guardarCopiaCorrompida() {
        // Arquivo ilegivel nao some em silencio: guarda copia antes
        // de qualquer migracao ou gravacao nova passar por cima
        // dele. Acima do teto nao copia: encher o aparelho com a
        // copia de um arquivo que nao e cadastro de escola seria
        // pior que o arquivo original. Uma vez por carga e so se
        // o conteudo mudou desde a copia guardada.
        if (copiaCorrompidaTentada) return
        copiaCorrompidaTentada = true
        if (f.length() > LIMITE_DADOS_BYTES) return
        val copia = File(
            ctx.filesDir, "qualifica-dados.corrompido.json",
        )
        if (arquivosIguais(f, copia)) return
        runCatching { copiarAtomico(f, copia) }
    }
    // Leitura limitada, mas tolerante a byte quebrado: um caractere
    // corrompido num nome nao pode custar todos os alunos, a
    // leitura tolerante abaixo recupera o que der.
    val texto = try {
        f.inputStream().use {
            String(lerBytesLimitado(it, LIMITE_DADOS_BYTES), Charsets.UTF_8)
        }
    } catch (e: Exception) {
        null
    }
    var dados = texto?.let { dadosDeJson(it) }
    if (dados == null && texto != null) {
        // Arquivo proprio fora do padrao estrito (gravado por versao
        // anterior sem a validacao de hoje, por exemplo numero com
        // digito a mais ou mensagem longa demais) nao pode apagar
        // todos os alunos: guarda a copia original e recupera o que
        // der pela leitura tolerante. A importacao de backup continua
        // estrita; isto e so a recuperacao do arquivo do aparelho.
        guardarCopiaCorrompida()
        val tolerante = dadosDeJsonTolerante(texto)
        ultimosDescartadosCarga = tolerante?.descartados ?: 0
        dados = tolerante?.dados
    }
    if (dados == null) {
        guardarCopiaCorrompida()
    }
    dados
}

// Preguicoso: criar o Handler na inicializacao do arquivo derruba
// qualquer funcao daqui em teste unitario, onde o Android e so um
// esqueleto (ExceptionInInitializerError). Ele so nasce ao gravar,
// no aparelho, e continua sendo o mesmo Handler da thread principal.
private val handlerAvisos by lazy {
    android.os.Handler(android.os.Looper.getMainLooper())
}
private var reagendamentoPendente: Runnable? = null

// Geracao do reagendamento agrupado, so mexida sob a trava: a
// tarefa atrasada roda fora da thread principal e, se outra
// gravacao entrou no meio, a copia velha nao reagenda por cima
// da lista nova.
private var geracaoReagendamento = 0L

// O que grava tem que caber no teto de leitura da proxima
// abertura: os tetos por campo somados (2000 alunos, 600 pagos
// cada) passam dos 16 MiB, e gravar assim faria todos os alunos
// sumirem na abertura seguinte. Recusar mantem o arquivo anterior.
fun bytesCabemNoArquivo(
    bytes: ByteArray,
    limite: Int = LIMITE_DADOS_BYTES,
): Boolean = bytes.size <= limite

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
        // Nunca grava o que a leitura estrita recusaria na proxima
        // abertura: lanca antes de tocar no arquivo, que continua
        // com os alunos anteriores, e a tela avisa que nao salvou.
        if (!jsonGravavel(json)) {
            throw IOException("dados fora do padrao de leitura")
        }
        val bytes = json.toByteArray(Charsets.UTF_8)
        if (!bytesCabemNoArquivo(bytes)) {
            throw IOException("dados acima do teto de leitura")
        }
        // Pendencia antes da escrita: processo morto no meio nao
        // deixa reagendamento sem registro.
        marcarReagendamentoPendente(ctx)
        escreverAtomico(arquivoDados(ctx)) { saida ->
            saida.write(bytes)
        }
        geracaoReagendamento++
        val geracao = geracaoReagendamento
        reagendamentoPendente?.let { handlerAvisos.removeCallbacks(it) }
        reagendamentoPendente = null
        if (imediato) {
            // Reagendar ate 450 alarmes nao roda na thread de quem
            // gravou (tela no Recebi, importacao): thread propria
            // ja, com a mesma geracao da copia serializada e a
            // renovacao curta de reserva se o processo morrer
            // antes de ela rodar. A pendencia ja esta gravada.
            agendarRenovacaoEm(ctx, 700)
            Thread {
                synchronized(travaDados) {
                    if (geracao == geracaoReagendamento) {
                        agendarAvisos(
                            ctx,
                            dadosDeJson(json) ?: dados,
                        )
                    }
                }
            }.start()
        } else {
            val tarefa = Runnable {
                // Reagendar centenas de alarmes nao roda na thread
                // da tela: a copia serializada ja esta pronta e a
                // geracao impede a copia velha de passar por cima
                // de uma gravacao mais nova que entrou no meio.
                Thread {
                    synchronized(travaDados) {
                        if (geracao == geracaoReagendamento) {
                            agendarAvisos(
                                ctx,
                                dadosDeJson(json) ?: dados,
                            )
                        }
                    }
                }.start()
            }
            reagendamentoPendente = tarefa
            handlerAvisos.postDelayed(tarefa, 600)
            // Alarme persistente curto: fechar o app pelo recentes
            // nos 600 ms mata o runnable, e sem renovacao anterior
            // nenhum aviso existiria. O receiver de renovacao le do
            // disco e reagenda tudo, sobrevivendo ao processo.
            agendarRenovacaoEm(ctx, 700)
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
const val LIMITE_BACKUP_BYTES = LIMITE_DADOS_BYTES

private fun lerBytesLimitado(entrada: InputStream, limite: Int): ByteArray {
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
    return saida.toByteArray()
}

fun lerBackupLimitado(entrada: InputStream, limite: Int = LIMITE_BACKUP_BYTES): String {
    val bytes = lerBytesLimitado(entrada, limite)
    // Editor que salva em UTF-16 (com BOM) nao pode virar arquivo
    // nao reconhecido: decodifica pelo BOM antes do UTF-8 estrito.
    if (bytes.size >= 2 &&
        ((bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) ||
            (bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()))
    ) {
        return String(bytes, Charsets.UTF_16).removePrefix("\uFEFF")
    }
    // Backup nosso e UTF-8. Arquivo salvo em outra codificacao
    // (editor antigo em ANSI, por exemplo) decodificado com
    // substituicao importaria nomes e curso com caractere quebrado
    // em silencio, trocando o curso e o valor dos alunos: recusa
    // como arquivo nao reconhecido, sem alterar nada.
    return try {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
            .onUnmappableCharacter(
                java.nio.charset.CodingErrorAction.REPORT,
            )
            .decode(java.nio.ByteBuffer.wrap(bytes)).toString()
    } catch (e: java.nio.charset.CharacterCodingException) {
        throw IllegalStateException("backup nao e texto UTF-8", e)
    }
}

// Le o localStorage antigo nas duas origens possiveis do Cordova,
// https://localhost/ primeiro e file:///android_asset/www/ depois.
// Chama aoMigrar com os dados, se a leitura foi confirmada e quantos
// cadastros antigos ficaram de fora na leitura tolerante. Nao apaga
// nada da origem: se algo der errado, o backup importavel continua
// sendo a rede de seguranca, como combinado antes de instalar por cima.
//
// Regras de confirmacao:
// - Alunos legiveis na origem mais nova (https) vencem na hora.
// - Origem legivel mas sem alunos NAO encerra a busca: o Cordova
//   criava o cadastro vazio ao abrir na origem nova, e os alunos
//   podiam continuar na origem antiga. So confirma o vazio quando a
//   outra origem tambem respondeu vazia ou sem alunos.
// - Erro ou estrutura ilegivel numa origem tenta a outra. Alunos
//   achados na reserva depois de uma falha voltam sem confirmacao:
//   podem ser usados, mas a migracao fica pendente para tentar a
//   origem que falhou na proxima abertura, em vez de encerrar e
//   perder alunos mais novos que estejam nela.
// - "null" ou "undefined" gravado, com ou sem espacos, e o mesmo
//   vazio que o app antigo tratava criando o cadastro novo; nao
//   segura a migracao pendente para sempre.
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
    var falhas = 0
    var candidatoVazio: ResultadoMigracao? = null
    var principalComAlunos: ResultadoMigracao? = null
    fun responder(d: Dados?, confirmado: Boolean, descartados: Int = 0) {
        if (!respondeu) {
            respondeu = true
            aoMigrar(d, confirmado, descartados)
        }
    }
    // Tenta a origem de indice i; ao falhar, vir vazia ou vir sem
    // alunos, passa para a proxima. So responde no fim da lista ou
    // ao achar alunos na origem mais nova.
    fun tentarOrigem(i: Int) {
        if (respondeu) return
        if (i >= origens.size) {
            val principal = principalComAlunos
            val candidato = candidatoVazio
            if (principal != null) {
                responder(
                    principal.dados,
                    falhas == 0,
                    principal.descartados,
                )
            } else if (candidato != null) {
                responder(
                    candidato.dados,
                    falhas == 0,
                    candidato.descartados,
                )
            } else {
                responder(null, vaziosConfirmados == origens.size)
            }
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
            // A origem antiga file:// precisa de acesso a arquivo
            // ligado de forma explicita: o padrao varia com a versao
            // do Android e do WebView. A pagina e nossa, invisivel e
            // sem navegacao; so o script de leitura roda nela.
            view.settings.allowFileAccess = true
            view.settings.allowContentAccess = false
            view.webViewClient = object : android.webkit.WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (tentativaEncerrada) return
                    view?.evaluateJavascript(
                        "(function(){try{" +
                            "var v=localStorage.getItem('qualifica');" +
                            "if(v===null)return '__VAZIO__';" +
                            "var t=v.trim();" +
                            "if(t===''||t==='null'||t==='undefined')" +
                            "return '__VAZIO__';" +
                            // Dado antigo gigante nao e cadastro de
                            // escola e nao pode estourar a memoria da
                            // abertura: vira falha e fica pendente.
                            "if(v.length>10485760)return '__ERRO__';" +
                            "return '__DADOS__'+v;" +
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
                                when {
                                    lido == null -> {
                                        // Estrutura ilegivel nao confirma
                                        // nada: tenta a outra origem.
                                        encerrarTentativa {
                                            falhas++
                                            tentarOrigem(i + 1)
                                        }
                                    }
                                    lido.dados.alunos.isEmpty() -> {
                                        // Legivel sem alunos pode ser o
                                        // cadastro vazio que o Cordova
                                        // criou na origem nova: guarda
                                        // como candidato e procura os
                                        // alunos na outra origem.
                                        encerrarTentativa {
                                            if (candidatoVazio == null) {
                                                candidatoVazio = lido
                                            }
                                            tentarOrigem(i + 1)
                                        }
                                    }
                                    else -> encerrarTentativa {
                                        val principal = principalComAlunos
                                        when {
                                            principal != null -> responder(
                                                mesclarAlunosAntigos(
                                                    principal.dados,
                                                    lido.dados,
                                                ),
                                                falhas == 0,
                                                principal.descartados +
                                                    lido.descartados,
                                            )
                                            i + 1 < origens.size -> {
                                                // Alunos na origem nova nao
                                                // encerram a busca: a
                                                // antiga pode ter alunos
                                                // que nunca vieram para
                                                // ca, e eles sumiriam em
                                                // silencio ao confirmar.
                                                principalComAlunos = lido
                                                tentarOrigem(i + 1)
                                            }
                                            else -> responder(
                                                lido.dados,
                                                falhas == 0,
                                                lido.descartados,
                                            )
                                        }
                                    }
                                }
                            }
                            else -> encerrarTentativa {
                                falhas++
                                tentarOrigem(i + 1)
                            }
                        }
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: android.webkit.WebResourceRequest?,
                    error: android.webkit.WebResourceError?,
                ) {
                    if (request?.isForMainFrame == true) {
                        encerrarTentativa {
                            falhas++
                            tentarOrigem(i + 1)
                        }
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
                    encerrarTentativa {
                        falhas++
                        tentarOrigem(i + 1)
                    }
                }, 3000)
        } catch (e: Exception) {
            encerrarTentativa {
                falhas++
                tentarOrigem(i + 1)
            }
        }
    }
    tentarOrigem(0)
}
