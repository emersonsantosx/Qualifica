package com.emery.qualifica

import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// Mesmos dados e mesmo esquema JSON do app Cordova 1.3.4 e do backup
// qualifica-backup.json: nomeUsuario, valores por curso, msgs
// antes/hoje/depois e alunos com nome, resp, whats, curso, dia, inicio
// e pagos por mes ("2026-12" -> instante ISO do pagamento).

const val CURSO_BASICA = "Informática Básica"
const val CURSO_AVANCADA = "Informática Básica e Avançada"
val CURSOS = listOf(CURSO_BASICA, CURSO_AVANCADA)

const val MSG_ANTES_PADRAO =
    "Olá, {nome}! Passando para lembrar que a mensalidade dos Cursos Qualifica, no valor de R$ {valor}, vence em {dias} dias, no dia {vencimento}. Qualquer dúvida é só chamar. Obrigado!"
const val MSG_HOJE_PADRAO =
    "Olá, {nome}! Passando para lembrar que a mensalidade dos Cursos Qualifica, no valor de R$ {valor}, vence hoje, dia {vencimento}. Qualquer dúvida é só chamar. Obrigado!"
const val MSG_DEPOIS_PADRAO =
    "Olá, {nome}! A mensalidade dos Cursos Qualifica, no valor de R$ {valor}, venceu dia {vencimento}, há {dias} dias. Qualquer dúvida é só chamar. Obrigado!"

data class Aluno(
    var nome: String = "",
    var resp: String = "",
    var whats: String = "",
    var curso: String = CURSO_BASICA,
    var dia: Int = 10,
    var inicio: String = "",
    val pagos: MutableMap<String, String> = mutableMapOf(),
)

data class Dados(
    var nomeUsuario: String? = null,
    val valores: MutableMap<String, Double> = mutableMapOf(
        CURSO_BASICA to 150.0,
        CURSO_AVANCADA to 200.0,
    ),
    var msgAntes: String = MSG_ANTES_PADRAO,
    var msgHoje: String = MSG_HOJE_PADRAO,
    var msgDepois: String = MSG_DEPOIS_PADRAO,
    val alunos: MutableList<Aluno> = mutableListOf(),
)

// Tetos de leitura (backup e migracao): arquivo fora disso nao e uso
// real de uma escola e nao pode travar a abertura nem a importacao.
const val MAX_ALUNOS = 2000
const val MAX_NOME = 120
const val MAX_CURSO = 80
const val MAX_MSG = 1000
const val MAX_PAGOS_POR_ALUNO = 600
const val MAX_VALOR = 100000.0

fun chaveMes(mes: YearMonth): String =
    "%04d-%02d".format(mes.year, mes.monthValue)

fun chaveMes(data: LocalDate): String = chaveMes(YearMonth.from(data))

// Pagamento so conta com instante de verdade gravado: texto qualquer
// no campo pagos nao marca pago no selo, no resumo, no historico nem
// cancela aviso.
// Instante com fuso ("2027-01-05T12:00:00-03:00") e normalizado para
// UTC ("...T15:00:00Z") na leitura: o historico le com Instant.parse e
// nao pode tropecar num offset que a leitura aceitou. Sem fuso continua
// invalido, porque nao da para saber a que hora o pagamento aconteceu.
fun normalizarInstante(texto: String?): String? {
    val limpo = texto?.trim().orEmpty()
    if (limpo.isEmpty() || limpo.length > 64) return null
    runCatching { return java.time.Instant.parse(limpo).toString() }
    return runCatching {
        java.time.OffsetDateTime.parse(limpo).toInstant().toString()
    }.getOrNull()
}

fun instanteValido(texto: String?): Boolean =
    normalizarInstante(texto) != null

// Mes legivel e dentro de uma faixa real: "2027-01".
fun mesValido(texto: String): Boolean {
    if (texto.length != 7) return false
    val mes = runCatching { YearMonth.parse(texto) }.getOrNull()
        ?: return false
    return mes.year in 1900..2200
}

fun pagoNoMes(a: Aluno, chave: String): Boolean =
    instanteValido(a.pagos[chave])

fun mesInicio(a: Aluno): YearMonth? =
    a.inicio.takeIf { it.isNotEmpty() }
        ?.let { runCatching { YearMonth.parse(it) }.getOrNull() }

fun naoComecou(a: Aluno, hoje: LocalDate = LocalDate.now()): Boolean {
    val inicio = mesInicio(a) ?: return false
    return YearMonth.from(hoje) < inicio
}

// Digitos de outro alfabeto (colados de outro aplicativo) viram o
// digito comum equivalente; o resto do texto fica como esta.
fun digitosParaAscii(texto: String): String = buildString(texto.length) {
    for (c in texto) {
        if (c.isDigit()) {
            val n = Character.getNumericValue(c)
            if (n in 0..9) append(n) else append(c)
        } else {
            append(c)
        }
    }
}

// So os digitos do texto, ja normalizados para 0 a 9.
fun digitosNormalizados(texto: String): String =
    digitosParaAscii(texto).filter { it in '0'..'9' }

fun parseValor(v: String): Double {
    // Espaco comum, tab e espaco inquebravel de texto colado nao
    // podem zerar um valor legivel como "R$ 1.500,00". Digito de
    // outro alfabeto tambem le, igual ao WhatsApp.
    val texto = digitosParaAscii(v).filterNot {
        it.isWhitespace() || it == '\u00A0' || it == '\u202F'
    }.removePrefix("R$").removePrefix("r$")
    // "1.500,00" usa ponto de milhar; "150.50" usa ponto decimal.
    // Sem virgula, ponto seguido de 3 digitos continua milhar, como antes.
    val normalizado = when {
        texto.contains(",") -> texto.replace(".", "").replace(",", ".")
        texto.count { it == '.' } == 1 &&
            texto.substringAfter('.').length in 1..2 -> texto
        else -> texto.replace(".", "")
    }
    val valor = normalizado.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
    return valor.coerceIn(0.0, MAX_VALOR)
}

// Valor torto em memoria (NaN, infinito, negativo) nao pode virar
// "R$ NaN" na mensagem nem NaN no resumo: cai para o outro curso
// ou para zero, igual a leitura do arquivo.
fun valorDoAluno(dados: Dados, a: Aluno): Double =
    listOf(a.curso, CURSO_BASICA, CURSO_AVANCADA)
        .firstNotNullOfOrNull { curso ->
            dados.valores[curso]?.takeIf { it.isFinite() && it >= 0 }
        } ?: 0.0

fun fmtValor(v: Double): String =
    "R$ " + String.format(PT_BR, "%,.2f", v)

enum class TipoStatus { ATRASO, AVISO, FUTURO, OK }

data class Status(
    val tipo: TipoStatus,
    val texto: String,
    val dias: Long? = null,
    val naoComecou: Boolean = false,
)

private val PT_BR = Locale("pt", "BR")

fun nomeMes(mes: YearMonth): String =
    mes.format(DateTimeFormatter.ofPattern("MMMM", PT_BR))

fun status(a: Aluno, hoje: LocalDate = LocalDate.now()): Status {
    val inicio = mesInicio(a)
    if (inicio != null && YearMonth.from(hoje) < inicio) {
        val mes = inicio
        return Status(
            TipoStatus.FUTURO,
            "COMEÇA EM " + nomeMes(mes).uppercase(PT_BR),
            dias = 999,
            naoComecou = true,
        )
    }
    if (pagoNoMes(a, chaveMes(hoje))) return Status(TipoStatus.OK, "PAGO")
    val venc = dataVencimento(a, YearMonth.from(hoje))
    val dias = ChronoUnit.DAYS.between(hoje, venc)
    return when {
        dias < 0 -> Status(
            TipoStatus.ATRASO,
            "${-dias} DIA${if (dias == -1L) "" else "S"} DE ATRASO",
            dias,
        )
        dias == 0L -> Status(TipoStatus.AVISO, "VENCE HOJE", dias)
        dias <= 3 -> Status(
            TipoStatus.AVISO,
            "VENCE EM $dias DIA${if (dias == 1L) "" else "S"}",
            dias,
        )
        else -> Status(
            TipoStatus.FUTURO,
            "VENCE DIA ${dataVencimento(a, YearMonth.from(hoje)).dayOfMonth}",
            dias,
        )
    }
}

fun dataVencimento(a: Aluno, mes: YearMonth): LocalDate =
    mes.atDay(a.dia.coerceIn(1, mes.lengthOfMonth()))

// Mensagem de cobranca igual a do Cordova: escolhe antes/hoje/depois pela
// distancia ate o vencimento do mes de referencia (o mes de inicio, se o
// aluno ainda nao comecou), {nome} e o responsavel quando houver.
fun mensagemCobranca(dados: Dados, a: Aluno, hoje: LocalDate = LocalDate.now()): String {
    val inicio = mesInicio(a)
    val mesRef =
        if (inicio != null && YearMonth.from(hoje) < inicio) inicio
        else YearMonth.from(hoje)
    val venc = "%02d/%02d".format(dataVencimento(a, mesRef).dayOfMonth, mesRef.monthValue)
    val dif = ChronoUnit.DAYS.between(hoje, dataVencimento(a, mesRef))
    val modelo = when {
        dif > 0 -> dados.msgAntes
        dif == 0L -> dados.msgHoje
        else -> dados.msgDepois
    }
    // Singular so no modelo e so quando e 1 dia de verdade:
    // substituir "em 1 dias" depois da troca mutava texto vindo do
    // cadastro (responsavel chamado "em 1 dias") e texto literal do
    // modelo mesmo com outro numero de dias.
    val modeloSingular = if (kotlin.math.abs(dif) == 1L) {
        Regex("""\{dias\}(\s+)dias\b""")
            .replace(modelo) { "{dias}" + it.groupValues[1] + "dia" }
    } else {
        modelo
    }
    // Substituicao em uma passagem so: texto vindo do cadastro que
    // contenha "{valor}" ou "{dias}" nao e substituido de novo.
    val substituicoes = mapOf(
        "nome" to a.resp.trim().ifEmpty { a.nome.trim() },
        "valor" to String.format(PT_BR, "%,.2f", valorDoAluno(dados, a)),
        "vencimento" to venc,
        "dias" to kotlin.math.abs(dif).toString(),
    )
    return Regex("""\{(nome|valor|vencimento|dias)\}""")
        .replace(modeloSingular) {
            substituicoes.getValue(it.groupValues[1])
        }
}

// Digitos nacionais (DDD + numero) ou null se nao for numero brasileiro
// de 10 ou 11 digitos. Remove o codigo do pais 55 ou 0055 uma vez;
// digito excedente invalida em vez de truncar para um numero errado de
// outra pessoa. DDD 55 com 11 digitos continua sendo DDD, nao pais.
fun digitosWhats(whats: String): String? {
    // Digito de outro alfabeto (colado de outro aplicativo) vira o
    // digito comum equivalente: o wa.me so aceita 0 a 9.
    var dig = digitosNormalizados(whats)
    // 0055 e o mesmo codigo do pais discado com zeros na frente.
    if (dig.startsWith("0055")) dig = dig.drop(4)
    if (dig.length in 12..13 && dig.startsWith("55")) dig = dig.drop(2)
    return dig.takeIf { it.length in 10..11 }
}

fun whatsValido(whats: String): Boolean = digitosWhats(whats) != null

// Numero para o wa.me, com pais. Vazio quando o numero e invalido:
// quem chama confere whatsValido antes de abrir o WhatsApp.
// "+" explicito de outro pais nao e DDD brasileiro: "+1 415..."
// tem 11 digitos e viraria o numero de outra pessoa no Brasil,
// entao nao abre cobranca. O cadastro em si continua valido na
// leitura e no backup: aluno antigo com numero assim nao some
// do aplicativo, so nao envia para quem nao deve.
fun numeroWhats(whats: String): String {
    val dig = digitosNormalizados(whats)
    if (whats.trim().startsWith("+") &&
        !dig.startsWith("55") && !dig.startsWith("0055")
    ) {
        return ""
    }
    return digitosWhats(whats)?.let { "55$it" }.orEmpty()
}

fun iniciais(nome: String): String =
    // Tab, quebra de linha e espaco inquebravel colados separam
    // nome e sobrenome igual ao espaco comum.
    nome.split(Regex("[\\s\\u00A0]+")).filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { parte ->
            String(Character.toChars(parte.codePointAt(0)))
        }
        .uppercase(PT_BR)

// ---- JSON: mesmo esquema do backup, ida e volta sem perder campo ----

// Metade de emoji solta (backup editado na mao com "\ud800", texto
// colado quebrado) nao sobrevive a gravacao em UTF-8: o arquivo
// voltava com caractere trocado em silencio. Vira o caractere de
// substituicao ja na serializacao, e o que a tela le depois e o
// mesmo que foi gravado.
fun semSurrogateSolto(texto: String): String {
    if (texto.none { it.isSurrogate() }) return texto
    val saida = StringBuilder(texto.length)
    var i = 0
    while (i < texto.length) {
        val c = texto[i]
        when {
            c.isHighSurrogate() && i + 1 < texto.length &&
                texto[i + 1].isLowSurrogate() -> {
                saida.append(c).append(texto[i + 1])
                i += 2
            }
            c.isSurrogate() -> {
                saida.append('\uFFFD')
                i++
            }
            else -> {
                saida.append(c)
                i++
            }
        }
    }
    return saida.toString()
}

fun dadosParaJson(d: Dados): String {
    val o = JSONObject()
    d.nomeUsuario?.let { o.put("nomeUsuario", semSurrogateSolto(it)) }
    val valores = JSONObject()
    // JSONObject recusa NaN e infinito lancando excecao: valor assim
    // vira zero, que a leitura ja trata caindo para o outro curso ou
    // para o padrao, em vez de derrubar gravar e exportar.
    for ((k, v) in d.valores) {
        valores.put(semSurrogateSolto(k), if (v.isFinite()) v else 0.0)
    }
    o.put("valores", valores)
    o.put(
        "msgs",
        JSONObject()
            .put("antes", semSurrogateSolto(d.msgAntes))
            .put("hoje", semSurrogateSolto(d.msgHoje))
            .put("depois", semSurrogateSolto(d.msgDepois)),
    )
    val alunos = org.json.JSONArray()
    for (a in d.alunos) {
        val pagos = JSONObject()
        for ((k, v) in a.pagos) {
            pagos.put(semSurrogateSolto(k), semSurrogateSolto(v))
        }
        alunos.put(
            JSONObject()
                .put("nome", semSurrogateSolto(a.nome))
                .put("resp", semSurrogateSolto(a.resp))
                .put("whats", semSurrogateSolto(a.whats))
                .put("curso", semSurrogateSolto(a.curso))
                .put("dia", a.dia)
                .put("inicio", semSurrogateSolto(a.inicio))
                .put("pagos", pagos),
        )
    }
    o.put("alunos", alunos)
    return o.toString(2)
}

// Backup salvo por editor de texto pode vir com BOM no comeco: sem
// tirar, o JSONObject recusa um backup valido do proprio aplicativo.
private fun limparJson(texto: String): String =
    texto.trimStart('\uFEFF', ' ', '\t', '\r', '\n')

// O que vai para o arquivo proprio tem que voltar na leitura estrita:
// se algum caminho da tela montar dado fora do padrao (numero com
// digito a mais, nome ou mensagem acima do teto), gravar assim faria
// a proxima abertura tratar todos os alunos como arquivo corrompido.
// Quem grava confere antes e mantem o arquivo anterior intacto.
fun jsonGravavel(json: String): Boolean = dadosDeJson(json) != null

// Le o JSON atual e tambem os formatos antigos que o Cordova aceitava:
// valor unico antigo e msg unica antiga viram valores/msgs padrao, igual
// a migracao que o proprio index.html fazia ao abrir.
fun dadosDeJson(texto: String): Dados? {
    val o = try {
        val tokener = org.json.JSONTokener(limparJson(texto))
        val objeto = JSONObject(tokener)
        // Lixo depois do objeto nao e backup nosso: sem conferir o
        // fim, arquivo colado ou truncado importava pela metade.
        if (tokener.nextClean() != '\u0000') return null
        objeto
    } catch (e: Exception) {
        return null
    } catch (e: StackOverflowError) {
        // JSON aninhado demais e arquivo corrompido, nao motivo
        // para derrubar a importacao.
        return null
    }
    if (!o.has("alunos") || o.isNull("alunos")) return null
    val arr = try {
        o.getJSONArray("alunos")
    } catch (e: Exception) {
        return null
    }
    // Campo presente com tipo errado nao e backup nosso: importar assim
    // apagaria os alunos atuais trocando por dados vazios ou tortos.
    fun textoDe(obj: JSONObject, chave: String): String? {
        if (!obj.has(chave) || obj.isNull(chave)) return ""
        return obj.opt(chave) as? String
    }
    fun numeroDe(obj: JSONObject, chave: String): Double? {
        if (!obj.has(chave) || obj.isNull(chave)) return null
        val v = obj.opt(chave) as? Number ?: return null
        return v.toDouble().takeIf {
            it.isFinite() && it >= 0 && it <= MAX_VALOR
        }
    }
    val d = Dados()
    if (o.has("nomeUsuario") && !o.isNull("nomeUsuario")) {
        val nome = o.opt("nomeUsuario") as? String ?: return null
        if (nome.length > MAX_NOME) return null
        d.nomeUsuario = nome.trim().ifEmpty { null }
    }
    val valorAntigo = if (o.has("valor") && !o.isNull("valor")) {
        numeroDe(o, "valor") ?: return null
    } else {
        0.0
    }
    if (o.has("valores") && !o.isNull("valores")) {
        val v = o.optJSONObject("valores") ?: return null
        if (v.length() > 10) return null
        val lidos = mutableMapOf<String, Double>()
        val chaves = v.keys()
        while (chaves.hasNext()) {
            val k = chaves.next()
            if (k.length > MAX_CURSO) return null
            lidos[k] = numeroDe(v, k) ?: return null
        }
        // Valor zero nao e mensalidade: cai para o outro curso, para o
        // valor unico antigo ou para o padrao, como o HTML fazia com
        // "||" ao ler o backup.
        d.valores.clear()
        for ((k, valor) in lidos) if (valor > 0) d.valores[k] = valor
        d.valores[CURSO_BASICA] = lidos[CURSO_BASICA]?.takeIf { it > 0 }
            ?: lidos[CURSO_AVANCADA]?.takeIf { it > 0 }
            ?: valorAntigo.takeIf { it > 0 } ?: 150.0
        d.valores[CURSO_AVANCADA] = lidos[CURSO_AVANCADA]?.takeIf { it > 0 }
            ?: lidos[CURSO_BASICA]?.takeIf { it > 0 }
            ?: valorAntigo.takeIf { it > 0 } ?: 200.0
    } else if (valorAntigo > 0) {
        d.valores[CURSO_BASICA] = valorAntigo
        d.valores[CURSO_AVANCADA] = valorAntigo
    }
    if (o.has("msgs") && !o.isNull("msgs")) {
        val m = o.optJSONObject("msgs") ?: return null
        // Mensagem vazia vira a padrao: cobranca em branco nao ajuda.
        d.msgAntes = (textoDe(m, "antes") ?: return null)
            .takeIf { it.length <= MAX_MSG }?.ifBlank { MSG_ANTES_PADRAO }
            ?: return null
        d.msgHoje = (textoDe(m, "hoje") ?: return null)
            .takeIf { it.length <= MAX_MSG }?.ifBlank { MSG_HOJE_PADRAO }
            ?: return null
        d.msgDepois = (textoDe(m, "depois") ?: return null)
            .takeIf { it.length <= MAX_MSG }?.ifBlank { MSG_DEPOIS_PADRAO }
            ?: return null
    }
    if (arr.length() > MAX_ALUNOS) return null
    for (i in 0 until arr.length()) {
        val aj = arr.optJSONObject(i) ?: return null
        val nome = textoDe(aj, "nome") ?: return null
        val resp = textoDe(aj, "resp") ?: return null
        val whats = textoDe(aj, "whats") ?: return null
        val cursoLido = textoDe(aj, "curso") ?: return null
        val inicioLido = textoDe(aj, "inicio") ?: return null
        if (nome.isBlank() || nome.length > MAX_NOME ||
            resp.length > MAX_NOME || whats.length > 32 ||
            cursoLido.length > MAX_CURSO
        ) return null
        if (!whatsValido(whats)) return null
        val inicioLimpo = inicioLido.trim()
        if (inicioLimpo.isNotEmpty() && !mesValido(inicioLimpo)) return null
        val dia = when (val bruto = aj.opt("dia")) {
            null, JSONObject.NULL -> 10
            is Number -> {
                val valor = bruto.toDouble()
                // Dia 0 vira 10, como o formulario e o app antigo
                // (Number(...) || 10); fora de 0..31 continua invalido.
                if (valor % 1.0 != 0.0 || valor !in 0.0..31.0) return null
                if (valor == 0.0) 10 else valor.toInt()
            }
            is String -> when (val lido = bruto.trim().toIntOrNull()) {
                0 -> 10
                in 1..31 -> lido!!
                else -> return null
            }
            else -> return null
        }
        val pagos = mutableMapOf<String, String>()
        if (aj.has("pagos") && !aj.isNull("pagos")) {
            val pj = aj.optJSONObject("pagos") ?: return null
            if (pj.length() > MAX_PAGOS_POR_ALUNO) return null
            val chaves = pj.keys()
            while (chaves.hasNext()) {
                val k = chaves.next()
                // Pago que nao e texto (null, numero) cai fora igual
                // ao instante ilegivel: um campo torto nao pode
                // recusar o backup inteiro com todos os alunos.
                val quando = pj.opt(k) as? String ?: continue
                // So instante valido em mes legivel marca pago, ja
                // normalizado para UTC.
                val normalizado = normalizarInstante(quando)
                if (normalizado != null && mesValido(k)) {
                    pagos[k] = normalizado
                }
            }
        }
        d.alunos.add(
            Aluno(
                nome = nome.trim(),
                resp = resp.trim(),
                whats = whats.trim(),
                curso = cursoLido.trim().ifEmpty { CURSO_BASICA },
                dia = dia,
                inicio = inicioLimpo,
                pagos = pagos,
            ),
        )
    }
    return d
}

data class ResultadoMigracao(val dados: Dados, val descartados: Int)

// Apara sem partir um par substituto (emoji) no limite: metade de
// emoji gravada no arquivo viraria caractere quebrado na leitura.
private fun cortarSemQuebrarPar(texto: String, maximo: Int): String {
    if (texto.length <= maximo) return texto
    val cortado = texto.substring(0, maximo)
    return if (cortado.isNotEmpty() &&
        cortado.last().isHighSurrogate()
    ) {
        cortado.dropLast(1)
    } else {
        cortado
    }
}

// Leitura tolerante so para a migracao do Cordova: um cadastro antigo
// fora do padrao nao pode bloquear todos os outros. Importa o que der,
// apara e corrige campo torto (dia fora da faixa, inicio ilegivel,
// mensagem vazia, valor zero) e conta quantos alunos ficaram de fora
// para o aplicativo avisar. A importacao de backup continua estrita
// em dadosDeJson. Retorna null so quando nem a estrutura basica existe.
fun dadosDeJsonTolerante(texto: String): ResultadoMigracao? {
    val o = try {
        JSONObject(limparJson(texto))
    } catch (e: Exception) {
        return null
    } catch (e: StackOverflowError) {
        return null
    }
    val arr = o.optJSONArray("alunos") ?: return null
    val d = Dados()
    d.nomeUsuario = (o.opt("nomeUsuario") as? String)
        ?.trim()?.let { cortarSemQuebrarPar(it, MAX_NOME) }
        ?.ifEmpty { null }
    val valorAntigo = (o.opt("valor") as? Number)?.toDouble()
        ?.takeIf { it.isFinite() && it > 0 && it <= MAX_VALOR }
    val valores = o.optJSONObject("valores")
    fun valorLido(curso: String): Double? =
        (valores?.opt(curso) as? Number)?.toDouble()
            ?.takeIf { it.isFinite() && it > 0 && it <= MAX_VALOR }
    d.valores[CURSO_BASICA] = valorLido(CURSO_BASICA)
        ?: valorLido(CURSO_AVANCADA) ?: valorAntigo ?: 150.0
    d.valores[CURSO_AVANCADA] = valorLido(CURSO_AVANCADA)
        ?: valorLido(CURSO_BASICA) ?: valorAntigo ?: 200.0
    val msgs = o.optJSONObject("msgs")
    fun msgLida(chave: String, padrao: String): String =
        (msgs?.opt(chave) as? String)
            ?.let { cortarSemQuebrarPar(it, MAX_MSG) }
            ?.ifBlank { padrao } ?: padrao
    d.msgAntes = msgLida("antes", MSG_ANTES_PADRAO)
    d.msgHoje = msgLida("hoje", MSG_HOJE_PADRAO)
    d.msgDepois = msgLida("depois", MSG_DEPOIS_PADRAO)
    var descartados = 0
    // Alem do teto, o excedente conta como descartado em vez de travar.
    if (arr.length() > MAX_ALUNOS) descartados += arr.length() - MAX_ALUNOS
    for (i in 0 until minOf(arr.length(), MAX_ALUNOS)) {
        val aj = arr.optJSONObject(i)
        val nome = cortarSemQuebrarPar(
            (aj?.opt("nome") as? String)?.trim().orEmpty(),
            MAX_NOME,
        )
        val whatsBruto = (aj?.opt("whats") as? String)?.trim().orEmpty()
        // Numero valido mas com formatacao longa demais guarda so os
        // digitos nacionais, sem cortar numero de ninguem.
        val whats = if (whatsBruto.length <= 32) {
            whatsBruto
        } else {
            digitosWhats(whatsBruto).orEmpty()
        }
        if (aj == null || nome.isEmpty() || !whatsValido(whats)) {
            descartados++
            continue
        }
        val diaBruto = when (val bruto = aj.opt("dia")) {
            is Number -> bruto.toDouble().toInt()
            is String -> bruto.trim().toIntOrNull()
            else -> null
        }
        val inicioLido = (aj.opt("inicio") as? String)?.trim().orEmpty()
        val pagos = mutableMapOf<String, String>()
        val pj = aj.optJSONObject("pagos")
        if (pj != null) {
            val chaves = pj.keys()
            while (chaves.hasNext() && pagos.size < MAX_PAGOS_POR_ALUNO) {
                val k = chaves.next()
                val normalizado = normalizarInstante(pj.opt(k) as? String)
                if (normalizado != null && mesValido(k)) {
                    pagos[k] = normalizado
                }
            }
        }
        d.alunos.add(
            Aluno(
                nome = nome,
                resp = cortarSemQuebrarPar(
                    (aj.opt("resp") as? String)?.trim().orEmpty(),
                    MAX_NOME,
                ),
                whats = whats,
                curso = cortarSemQuebrarPar(
                    (aj.opt("curso") as? String)?.trim().orEmpty(),
                    MAX_CURSO,
                ).ifEmpty { CURSO_BASICA },
                // Dia 0 ou ausente vira 10, como o formulario e o
                // app antigo; o resto apara para 1..31.
                dia = if (diaBruto == null || diaBruto == 0) {
                    10
                } else {
                    diaBruto.coerceIn(1, 31)
                },
                inicio = inicioLido.takeIf { mesValido(it) }.orEmpty(),
                pagos = pagos,
            ),
        )
    }
    return ResultadoMigracao(d, descartados)
}

// Mescla alunos da origem reserva que nao existem na principal:
// o Cordova pode ter alunos nas duas origens (abriu na nova, cadastrou
// um, os antigos ficaram na velha). Config e alunos da principal
// vencem; pagos do mesmo aluno entram em uniao por mes.
fun mesclarAlunosAntigos(principal: Dados, reserva: Dados): Dados {
    fun chave(a: Aluno) = listOf(
        a.nome.trim().lowercase(PT_BR),
        digitosWhats(a.whats) ?: digitosNormalizados(a.whats),
        a.dia.toString(), a.curso.trim(), a.inicio,
    ).joinToString("|")
    val porChave = principal.alunos.associateBy { chave(it) }
    for (a in reserva.alunos) {
        val existente = porChave[chave(a)]
        if (existente == null) {
            if (principal.alunos.size < MAX_ALUNOS) {
                principal.alunos.add(
                    a.copy(pagos = a.pagos.toMutableMap()),
                )
            }
        } else {
            for ((mes, quando) in a.pagos) {
                if (mes !in existente.pagos &&
                    existente.pagos.size < MAX_PAGOS_POR_ALUNO
                ) {
                    existente.pagos[mes] = quando
                }
            }
        }
    }
    return principal
}

// Resumo do mes igual ao cartao do inicio: recebido, esperado, pendente,
// comparativo com o mes passado e contagens, sem contar quem nao comecou.
data class ResumoMes(
    val recebido: Double,
    val esperado: Double,
    val pendente: Double,
    val pagos: Int,
    val ativos: Int,
    val atrasados: Int,
    val vencemEm3Dias: Int,
    val comparativo: String,
)

fun resumoMes(dados: Dados, hoje: LocalDate = LocalDate.now()): ResumoMes {
    val itens = dados.alunos.map { it to status(it, hoje) }
    val ativos = itens.filter { !it.second.naoComecou }
    val recebido = itens.filter { it.second.tipo == TipoStatus.OK }
        .sumOf { valorDoAluno(dados, it.first) }
    val esperado = ativos.sumOf { valorDoAluno(dados, it.first) }
    val pendente = ativos.filter { it.second.tipo != TipoStatus.OK }
        .sumOf { valorDoAluno(dados, it.first) }
    val chaveAnt = chaveMes(YearMonth.from(hoje).minusMonths(1))
    val pagosAnt = dados.alunos.filter { pagoNoMes(it, chaveAnt) }
        .sumOf { valorDoAluno(dados, it) }
    val comparativo = if (pagosAnt > 0) {
        val pct = Math.round((recebido - pagosAnt) / pagosAnt * 100)
        (if (recebido >= pagosAnt) "+" else "") + pct + "%"
    } else {
        "sem dados"
    }
    return ResumoMes(
        recebido = recebido,
        esperado = esperado,
        pendente = pendente,
        pagos = itens.count { it.second.tipo == TipoStatus.OK },
        ativos = ativos.size,
        atrasados = itens.count { it.second.tipo == TipoStatus.ATRASO },
        vencemEm3Dias = itens.count {
            it.second.tipo == TipoStatus.AVISO
        },
        comparativo = comparativo,
    )
}
