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

fun chaveMes(mes: YearMonth): String =
    "%04d-%02d".format(mes.year, mes.monthValue)

fun chaveMes(data: LocalDate): String = chaveMes(YearMonth.from(data))

// Pagamento so conta com instante de verdade gravado: texto qualquer
// no campo pagos nao marca pago no selo, no resumo, no historico nem
// cancela aviso.
fun instanteValido(texto: String?): Boolean {
    if (texto.isNullOrBlank()) return false
    return runCatching { java.time.Instant.parse(texto) }.isSuccess ||
        runCatching { java.time.OffsetDateTime.parse(texto) }.isSuccess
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

fun parseValor(v: String): Double {
    val texto = v.trim().replace(" ", "")
        .removePrefix("R$").removePrefix("r$")
    // "1.500,00" usa ponto de milhar; "150.50" usa ponto decimal.
    // Sem virgula, ponto seguido de 3 digitos continua milhar, como antes.
    val normalizado = when {
        texto.contains(",") -> texto.replace(".", "").replace(",", ".")
        texto.count { it == '.' } == 1 &&
            texto.substringAfter('.').length in 1..2 -> texto
        else -> texto.replace(".", "")
    }
    return normalizado.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
}

fun valorDoAluno(dados: Dados, a: Aluno): Double =
    dados.valores[a.curso] ?: dados.valores[CURSO_BASICA] ?: 0.0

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
            "VENCE DIA ${minOf(a.dia, YearMonth.from(hoje).lengthOfMonth())}",
            dias,
        )
    }
}

fun dataVencimento(a: Aluno, mes: YearMonth): LocalDate =
    mes.atDay(minOf(a.dia, mes.lengthOfMonth()))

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
    return modelo
        .replace("{nome}", a.resp.trim().ifEmpty { a.nome.trim() })
        .replace(
            "{valor}",
            String.format(PT_BR, "%,.2f", valorDoAluno(dados, a)),
        )
        .replace("{vencimento}", venc)
        .replace("{dias}", kotlin.math.abs(dif).toString())
        .replace("em 1 dias", "em 1 dia")
        .replace("há 1 dias", "há 1 dia")
}

fun numeroWhats(whats: String): String {
    var dig = whats.filter { it.isDigit() }
    // 0055 e o mesmo codigo do pais discado com zeros na frente.
    if (dig.startsWith("0055")) dig = dig.drop(4)
    if (dig.length > 11 && dig.startsWith("55")) dig = dig.drop(2)
    // Teto de digitos: numero brasileiro tem no maximo 11 com DDD;
    // digito a mais na frente e sobra de digitacao, nao parte dele.
    if (dig.length > 11) dig = dig.takeLast(11)
    return "55$dig"
}

fun iniciais(nome: String): String =
    nome.split(" ").filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { parte ->
            String(Character.toChars(parte.codePointAt(0)))
        }
        .uppercase(PT_BR)

// ---- JSON: mesmo esquema do backup, ida e volta sem perder campo ----

fun dadosParaJson(d: Dados): String {
    val o = JSONObject()
    d.nomeUsuario?.let { o.put("nomeUsuario", it) }
    val valores = JSONObject()
    for ((k, v) in d.valores) valores.put(k, v)
    o.put("valores", valores)
    o.put(
        "msgs",
        JSONObject()
            .put("antes", d.msgAntes)
            .put("hoje", d.msgHoje)
            .put("depois", d.msgDepois),
    )
    val alunos = org.json.JSONArray()
    for (a in d.alunos) {
        val pagos = JSONObject()
        for ((k, v) in a.pagos) pagos.put(k, v)
        alunos.put(
            JSONObject()
                .put("nome", a.nome)
                .put("resp", a.resp)
                .put("whats", a.whats)
                .put("curso", a.curso)
                .put("dia", a.dia)
                .put("inicio", a.inicio)
                .put("pagos", pagos),
        )
    }
    o.put("alunos", alunos)
    return o.toString(2)
}

// Le o JSON atual e tambem os formatos antigos que o Cordova aceitava:
// valor unico antigo e msg unica antiga viram valores/msgs padrao, igual
// a migracao que o proprio index.html fazia ao abrir.
fun dadosDeJson(texto: String): Dados? {
    val o = try {
        JSONObject(texto)
    } catch (e: Exception) {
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
        return v.toDouble().takeIf { it.isFinite() && it >= 0 }
    }
    val d = Dados()
    if (o.has("nomeUsuario") && !o.isNull("nomeUsuario")) {
        val nome = o.opt("nomeUsuario") as? String ?: return null
        d.nomeUsuario = nome.trim().ifEmpty { null }
    }
    val valorAntigo = if (o.has("valor") && !o.isNull("valor")) {
        numeroDe(o, "valor") ?: return null
    } else {
        0.0
    }
    if (o.has("valores") && !o.isNull("valores")) {
        val v = o.optJSONObject("valores") ?: return null
        val lidos = mutableMapOf<String, Double>()
        val chaves = v.keys()
        while (chaves.hasNext()) {
            val k = chaves.next()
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
            .ifBlank { MSG_ANTES_PADRAO }
        d.msgHoje = (textoDe(m, "hoje") ?: return null)
            .ifBlank { MSG_HOJE_PADRAO }
        d.msgDepois = (textoDe(m, "depois") ?: return null)
            .ifBlank { MSG_DEPOIS_PADRAO }
    }
    for (i in 0 until arr.length()) {
        val aj = arr.optJSONObject(i) ?: return null
        val nome = textoDe(aj, "nome") ?: return null
        val resp = textoDe(aj, "resp") ?: return null
        val whats = textoDe(aj, "whats") ?: return null
        val cursoLido = textoDe(aj, "curso") ?: return null
        val inicioLido = textoDe(aj, "inicio") ?: return null
        if (nome.isBlank() || whats.filter { it.isDigit() }.length < 10) return null
        if (inicioLido.isNotEmpty() &&
            runCatching { YearMonth.parse(inicioLido) }.isFailure
        ) return null
        val dia = when (val bruto = aj.opt("dia")) {
            null, JSONObject.NULL -> 10
            is Number -> {
                val valor = bruto.toDouble()
                if (valor % 1.0 != 0.0 || valor !in 1.0..31.0) return null
                valor.toInt()
            }
            is String -> bruto.toIntOrNull()?.takeIf { it in 1..31 } ?: return null
            else -> return null
        }
        val pagos = mutableMapOf<String, String>()
        if (aj.has("pagos") && !aj.isNull("pagos")) {
            val pj = aj.optJSONObject("pagos") ?: return null
            val chaves = pj.keys()
            while (chaves.hasNext()) {
                val k = chaves.next()
                val quando = pj.opt(k) as? String ?: return null
                // So instante valido em mes legivel marca pago.
                if (instanteValido(quando) &&
                    runCatching { YearMonth.parse(k) }.isSuccess
                ) {
                    pagos[k] = quando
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
                inicio = inicioLido,
                pagos = pagos,
            ),
        )
    }
    return d
}

data class ResultadoMigracao(val dados: Dados, val descartados: Int)

// Leitura tolerante so para a migracao do Cordova: um cadastro antigo
// fora do padrao nao pode bloquear todos os outros. Importa o que der,
// apara e corrige campo torto (dia fora da faixa, inicio ilegivel,
// mensagem vazia, valor zero) e conta quantos alunos ficaram de fora
// para o aplicativo avisar. A importacao de backup continua estrita
// em dadosDeJson. Retorna null so quando nem a estrutura basica existe.
fun dadosDeJsonTolerante(texto: String): ResultadoMigracao? {
    val o = try {
        JSONObject(texto)
    } catch (e: Exception) {
        return null
    }
    val arr = o.optJSONArray("alunos") ?: return null
    val d = Dados()
    d.nomeUsuario = (o.opt("nomeUsuario") as? String)
        ?.trim()?.ifEmpty { null }
    val valorAntigo = (o.opt("valor") as? Number)?.toDouble()
        ?.takeIf { it.isFinite() && it > 0 }
    val valores = o.optJSONObject("valores")
    fun valorLido(curso: String): Double? =
        (valores?.opt(curso) as? Number)?.toDouble()
            ?.takeIf { it.isFinite() && it > 0 }
    d.valores[CURSO_BASICA] = valorLido(CURSO_BASICA)
        ?: valorLido(CURSO_AVANCADA) ?: valorAntigo ?: 150.0
    d.valores[CURSO_AVANCADA] = valorLido(CURSO_AVANCADA)
        ?: valorLido(CURSO_BASICA) ?: valorAntigo ?: 200.0
    val msgs = o.optJSONObject("msgs")
    fun msgLida(chave: String, padrao: String): String =
        (msgs?.opt(chave) as? String)?.ifBlank { padrao } ?: padrao
    d.msgAntes = msgLida("antes", MSG_ANTES_PADRAO)
    d.msgHoje = msgLida("hoje", MSG_HOJE_PADRAO)
    d.msgDepois = msgLida("depois", MSG_DEPOIS_PADRAO)
    var descartados = 0
    for (i in 0 until arr.length()) {
        val aj = arr.optJSONObject(i)
        val nome = (aj?.opt("nome") as? String)?.trim().orEmpty()
        val whats = (aj?.opt("whats") as? String)?.trim().orEmpty()
        if (aj == null || nome.isEmpty() ||
            whats.filter { it.isDigit() }.length < 10
        ) {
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
            while (chaves.hasNext()) {
                val k = chaves.next()
                val quando = pj.opt(k) as? String
                if (instanteValido(quando) &&
                    runCatching { YearMonth.parse(k) }.isSuccess
                ) {
                    pagos[k] = quando!!
                }
            }
        }
        d.alunos.add(
            Aluno(
                nome = nome,
                resp = (aj.opt("resp") as? String)?.trim().orEmpty(),
                whats = whats,
                curso = (aj.opt("curso") as? String)?.trim()
                    .orEmpty().ifEmpty { CURSO_BASICA },
                dia = (diaBruto ?: 10).coerceIn(1, 31),
                inicio = inicioLido.takeIf {
                    runCatching { YearMonth.parse(it) }.isSuccess
                }.orEmpty(),
                pagos = pagos,
            ),
        )
    }
    return ResultadoMigracao(d, descartados)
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
