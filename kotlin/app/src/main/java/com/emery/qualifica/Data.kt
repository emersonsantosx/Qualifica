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

fun parseValor(v: String): Double =
    v.replace(".", "").replace(",", ".").toDoubleOrNull() ?: 0.0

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
    if (a.inicio.isNotEmpty() && chaveMes(hoje) < a.inicio) {
        val mes = YearMonth.parse(a.inicio)
        return Status(
            TipoStatus.FUTURO,
            "COMEÇA EM " + nomeMes(mes).uppercase(PT_BR),
            dias = 999,
            naoComecou = true,
        )
    }
    if (a.pagos.containsKey(chaveMes(hoje))) return Status(TipoStatus.OK, "PAGO")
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
        else -> Status(TipoStatus.FUTURO, "VENCE DIA ${a.dia}", dias)
    }
}

fun dataVencimento(a: Aluno, mes: YearMonth): LocalDate =
    mes.atDay(minOf(a.dia, mes.lengthOfMonth()))

// Mensagem de cobranca igual a do Cordova: escolhe antes/hoje/depois pela
// distancia ate o vencimento do mes de referencia (o mes de inicio, se o
// aluno ainda nao comecou), {nome} e o responsavel quando houver.
fun mensagemCobranca(dados: Dados, a: Aluno, hoje: LocalDate = LocalDate.now()): String {
    val mesRef =
        if (a.inicio.isNotEmpty() && chaveMes(hoje) < a.inicio) YearMonth.parse(a.inicio)
        else YearMonth.from(hoje)
    val venc = "%02d/%02d".format(dataVencimento(a, mesRef).dayOfMonth, mesRef.monthValue)
    val dif = ChronoUnit.DAYS.between(hoje, dataVencimento(a, mesRef))
    val modelo = when {
        dif > 0 -> dados.msgAntes
        dif == 0L -> dados.msgHoje
        else -> dados.msgDepois
    }
    return modelo
        .replace("{nome}", a.resp.ifEmpty { a.nome })
        .replace(
            "{valor}",
            String.format(Locale.US, "%.2f", valorDoAluno(dados, a)).replace(".", ","),
        )
        .replace("{vencimento}", venc)
        .replace("{dias}", kotlin.math.abs(dif).toString())
        .replace("em 1 dias", "em 1 dia")
        .replace("há 1 dias", "há 1 dia")
}

fun numeroWhats(whats: String): String {
    var dig = whats.filter { it.isDigit() }
    if (dig.length > 11 && dig.startsWith("55")) dig = dig.drop(2)
    return "55$dig"
}

fun iniciais(nome: String): String =
    nome.split(" ").filter { it.isNotEmpty() }
        .take(2).joinToString("") { it.first().toString() }.uppercase(PT_BR)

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
    val d = Dados()
    if (o.has("nomeUsuario") && !o.isNull("nomeUsuario")) {
        d.nomeUsuario = o.optString("nomeUsuario").ifEmpty { null }
    }
    val valorAntigo = if (o.has("valor")) o.optDouble("valor", 0.0) else 0.0
    if (o.has("valores") && !o.isNull("valores")) {
        val v = o.optJSONObject("valores") ?: return null
        d.valores.clear()
        val chaves = v.keys()
        while (chaves.hasNext()) {
            val k = chaves.next()
            d.valores[k] = v.optDouble(k, 0.0)
        }
        if (!d.valores.containsKey(CURSO_BASICA)) {
            d.valores[CURSO_BASICA] = if (valorAntigo > 0) valorAntigo else 150.0
        }
        if (!d.valores.containsKey(CURSO_AVANCADA)) {
            d.valores[CURSO_AVANCADA] = if (valorAntigo > 0) valorAntigo else 200.0
        }
    } else if (valorAntigo > 0) {
        d.valores[CURSO_BASICA] = valorAntigo
        d.valores[CURSO_AVANCADA] = valorAntigo
    }
    if (o.has("msgs") && !o.isNull("msgs")) {
        val m = o.optJSONObject("msgs") ?: return null
        d.msgAntes = m.optString("antes", MSG_ANTES_PADRAO)
        d.msgHoje = m.optString("hoje", MSG_HOJE_PADRAO)
        d.msgDepois = m.optString("depois", MSG_DEPOIS_PADRAO)
    }
    for (i in 0 until arr.length()) {
        val aj = arr.optJSONObject(i) ?: return null
        val pagos = mutableMapOf<String, String>()
        val pj = aj.optJSONObject("pagos")
        if (pj != null) {
            val chaves = pj.keys()
            while (chaves.hasNext()) {
                val k = chaves.next()
                pagos[k] = pj.optString(k)
            }
        }
        val inicioLido = aj.optString("inicio")
        if (inicioLido.isNotEmpty() &&
            runCatching { YearMonth.parse(inicioLido) }.isFailure
        ) return null
        if (aj.has("pagos") && !aj.isNull("pagos") && pj == null) return null
        d.alunos.add(
            Aluno(
                nome = aj.optString("nome"),
                resp = aj.optString("resp"),
                whats = aj.optString("whats"),
                curso = aj.optString("curso", CURSO_BASICA),
                dia = aj.optInt("dia", 10).coerceIn(1, 31),
                inicio = inicioLido,
                pagos = pagos,
            ),
        )
    }
    return d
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
    val pagosAnt = dados.alunos.filter { it.pagos.containsKey(chaveAnt) }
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
