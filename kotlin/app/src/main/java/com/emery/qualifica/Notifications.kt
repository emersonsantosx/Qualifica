package com.emery.qualifica

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

// Avisos locais iguais aos do Cordova: 3 dias antes, no dia e 1 dia
// depois do vencimento, as 6h, se nao pagou, para os proximos 4 meses,
// canal "mensalidades", icone pequeno Q e cor azul da marca. Reagenda ao
// abrir, ao gravar, ao disparar um aviso (renova o horizonte de 4 meses
// sem depender de abrir o aplicativo) e ao reiniciar o aparelho. Marcar
// pago cancela os avisos daquele mes porque o reagendamento refaz a
// lista inteira. Alem dos avisos, um alarme silencioso de renovacao a
// cada 30 dias garante que o horizonte role mesmo sem nenhum aviso no
// periodo (todos pagos, aluno que ainda nao comecou), sem depender de
// alguem abrir o aplicativo.
//
// Decisao registrada (virada de mes com atraso): o aviso agendado de 1
// dia depois nao e criado quando cai no mes seguinte ao vencimento
// (vence dia 31, aviso dia 1). Na virada a tela ja mostra o mes novo, e
// um aviso de "vencida ontem" contradiria o selo. O lembrete de aviso
// perdido cobre a virada ao abrir ou ligar, com texto datado pelo dia
// real (venceu ontem, ha 2 dias), nunca "vence hoje" atrasado. Mudar o
// modelo de atraso entre meses e decisao de produto do Emerson, nao
// correcao silenciosa.

const val CANAL_AVISOS = "mensalidades"

private const val ACAO_AVISO = "com.emery.qualifica.AVISO"
private const val ACAO_RENOVAR = "com.emery.qualifica.RENOVAR_AVISOS"
private const val ID_RENOVACAO = 999

data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val quando: LocalDateTime,
    val chave: String = "",
    val nome: String = "",
    val mes: String = "",
    val momento: Int = -1,
)

private fun chaveAviso(a: Aluno, mes: YearMonth, momento: Int): String =
    a.nome + "|" + a.whats.filter { it.isDigit() } + "|" +
        chaveMes(mes) + "|" + momento

// Titulo e texto pelo dia real em que o aviso aparece, nao pelo dia em
// que foi agendado: aviso entregue atrasado (aparelho desligado, virada
// de mes) diz "venceu ontem" ou "ha 2 dias", com a data, em vez de
// repetir "vence hoje" errado.
fun tituloTextoAviso(
    nome: String,
    vencimento: LocalDate,
    hoje: LocalDate,
): Pair<String, String> {
    val data = "%02d/%02d".format(vencimento.dayOfMonth, vencimento.monthValue)
    val dias = ChronoUnit.DAYS.between(hoje, vencimento)
    return when {
        dias > 1 -> "Mensalidade vence em $dias dias" to
            "$nome vence dia $data. Toque para abrir e enviar a cobranca."
        dias == 1L -> "Mensalidade vence amanha" to
            "$nome vence amanha, dia $data. " +
            "Toque para abrir e enviar a cobranca."
        dias == 0L -> "Mensalidade vence hoje" to
            "$nome vence hoje, dia $data. " +
            "Toque para abrir e enviar a cobranca."
        dias == -1L -> "Mensalidade vencida" to
            "$nome venceu ontem, dia $data, e ainda nao consta como pago."
        else -> "Mensalidade vencida" to
            "$nome venceu dia $data, ha ${-dias} dias, " +
            "e ainda nao consta como pago."
    }
}

fun avisosPara(dados: Dados, agora: LocalDateTime = LocalDateTime.now()): List<Aviso> {
    val lista = mutableListOf<Aviso>()
    dados.alunos.forEachIndexed { i, a ->
        for (m in 0 until 4) {
            val mes = YearMonth.from(agora).plusMonths(m.toLong())
            val chave = chaveMes(mes)
            val inicio = mesInicio(a)
            if (inicio != null && mes < inicio) continue
            if (pagoNoMes(a, chave)) continue
            val venc = dataVencimento(a, mes)
            listOf(-3L, 0L, 1L).forEachIndexed { k, desloc ->
                val quando = venc.plusDays(desloc).atTime(6, 0)
                // Aviso de 1 dia depois cruzando o mes: ver decisao no
                // comentario do arquivo, nao contradiz a tela do mes novo.
                if (desloc == 1L && YearMonth.from(quando) != mes) {
                    return@forEachIndexed
                }
                if (quando.isAfter(agora)) {
                    val (titulo, texto) =
                        tituloTextoAviso(a.nome, venc, quando.toLocalDate())
                    lista.add(
                        Aviso(
                            1000 + i * 100 + m * 10 + k,
                            titulo,
                            texto,
                            quando,
                            chaveAviso(a, mes, k),
                            a.nome,
                            chave,
                            k,
                        ),
                    )
                }
            }
        }
    }
    return lista
}

// Aviso perdido com o aparelho desligado ou o aplicativo fechado: se o
// aviso do dia ou de 1 dia depois ja passou (ontem ou hoje) e continua
// sem pagar, ele vira lembrete na hora em que o aplicativo abre, o
// aparelho liga ou um aviso dispara. Quem ja foi avisado nao recebe de
// novo: a chave fica guardada quando a notificacao sai de verdade. O
// texto e datado pelo dia do lembrete, inclusive na virada de mes
// (venceu dia 31, lembrete dia 1 diz "venceu ontem").
fun avisosPerdidos(
    dados: Dados,
    agora: LocalDateTime = LocalDateTime.now(),
    jaAvisados: Set<String> = emptySet(),
): List<Aviso> {
    val lista = mutableListOf<Aviso>()
    dados.alunos.forEachIndexed { i, a ->
        for (m in -1..0) {
            val mes = YearMonth.from(agora).plusMonths(m.toLong())
            val inicio = mesInicio(a)
            if (inicio != null && mes < inicio) continue
            if (pagoNoMes(a, chaveMes(mes))) continue
            val venc = dataVencimento(a, mes)
            // So o momento mais recente que passou: desligado no dia e
            // no dia seguinte lembra uma vez, nao duas.
            val passado = listOf(0L to 1, 1L to 2).lastOrNull { (desloc, _) ->
                val quando = venc.plusDays(desloc).atTime(6, 0)
                !(desloc == 1L && YearMonth.from(quando) != mes) &&
                    !quando.isAfter(agora) &&
                    quando.toLocalDate() >= agora.toLocalDate().minusDays(1)
            }
            if (passado != null) {
                val (desloc, k) = passado
                val chave = chaveAviso(a, mes, k)
                if (chave !in jaAvisados) {
                    val quando = venc.plusDays(desloc).atTime(6, 0)
                    val (titulo, texto) =
                        tituloTextoAviso(a.nome, venc, agora.toLocalDate())
                    lista.add(
                        Aviso(
                            1000 + i * 100 + 90 + k,
                            titulo,
                            texto,
                            quando,
                            chave,
                            a.nome,
                            chaveMes(mes),
                            k,
                        ),
                    )
                }
            }
        }
    }
    return lista
}

// Renovacao silenciosa do horizonte: daqui a 30 dias, as 6h, reagenda
// tudo de novo. Bem antes de os 4 meses agendados acabarem, mesmo que
// nenhum aviso dispare no periodo.
fun quandoRenovacao(agora: LocalDateTime = LocalDateTime.now()): LocalDateTime =
    agora.toLocalDate().plusDays(30).atTime(6, 0)

fun criarCanalAvisos(ctx: Context) {
    val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
    val canal = NotificationChannel(
        CANAL_AVISOS,
        "Mensalidades",
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = "Avisos de vencimento das mensalidades"
        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
    }
    nm.createNotificationChannel(canal)
}

// Notificacao so conta como mostrada se o aplicativo tem permissao e o
// canal nao esta bloqueado pelo usuario: sem isso o sistema descarta
// em silencio e o aviso nao pode ser registrado como avisado, senao o
// lembrete nunca mais aparece quando a permissao for concedida.
fun notificacoesPermitidas(ctx: Context): Boolean {
    criarCanalAvisos(ctx)
    val nm = ctx.getSystemService(NotificationManager::class.java)
        ?: return false
    if (!nm.areNotificationsEnabled()) return false
    val canal = nm.getNotificationChannel(CANAL_AVISOS)
    if (canal != null &&
        canal.importance == NotificationManager.IMPORTANCE_NONE
    ) {
        return false
    }
    if (Build.VERSION.SDK_INT >= 33 &&
        ctx.checkSelfPermission("android.permission.POST_NOTIFICATIONS") !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return false
    }
    return true
}

private fun prefsAvisos(ctx: Context) =
    ctx.getSharedPreferences("avisos", Context.MODE_PRIVATE)

fun jaAvisados(ctx: Context): Set<String> =
    prefsAvisos(ctx).getStringSet("avisados", emptySet()) ?: emptySet()

fun registrarAvisado(ctx: Context, chave: String) {
    if (chave.isEmpty()) return
    // Leitura, alteracao e gravacao juntas sob a trava: dois avisos ao
    // mesmo tempo nao apagam o registro um do outro.
    synchronized(travaDados) {
        val atuais = jaAvisados(ctx).toMutableSet()
        atuais.add(chave)
        // So guarda o mes atual e o anterior: chave antiga nao volta.
        val limite = chaveMes(YearMonth.now().minusMonths(1))
        atuais.removeAll { parte ->
            val mes = parte.split("|").getOrNull(2).orEmpty()
            mes.isNotEmpty() && mes < limite
        }
        prefsAvisos(ctx).edit().putStringSet("avisados", atuais).apply()
    }
}

// Pendencia de reagendamento gravada antes do agrupamento de 600 ms:
// se o processo morrer no meio, a proxima abertura ou o boot reagenda
// em vez de o aviso ficar com a lista velha.
fun marcarReagendamentoPendente(ctx: Context) {
    prefsAvisos(ctx).edit().putBoolean("reagendarPendente", true).commit()
}

fun reagendamentoPendente(ctx: Context): Boolean =
    prefsAvisos(ctx).getBoolean("reagendarPendente", false)

private fun limparReagendamentoPendente(ctx: Context) {
    prefsAvisos(ctx).edit().putBoolean("reagendarPendente", false).apply()
}

// Recusa de permissao guardada: nao pergunta de novo a cada abertura.
fun permissaoRecusada(ctx: Context, qual: String): Boolean =
    ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
        .getBoolean("recusou-$qual", false)

fun marcarPermissaoRecusada(ctx: Context, qual: String) {
    ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
        .edit().putBoolean("recusou-$qual", true).apply()
}

fun permissaoJaPedida(ctx: Context, qual: String): Boolean =
    ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
        .getBoolean("pediu-$qual", false)

fun marcarPermissaoPedida(ctx: Context, qual: String) {
    ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
        .edit().putBoolean("pediu-$qual", true).apply()
}

fun podeAlarmeExato(ctx: Context): Boolean {
    if (Build.VERSION.SDK_INT < 31) return true
    val am = ctx.getSystemService(AlarmManager::class.java) ?: return false
    return am.canScheduleExactAlarms()
}

private fun intentAviso(ctx: Context, aviso: Aviso): PendingIntent {
    val intent = Intent(ctx, AvisoReceiver::class.java).apply {
        action = ACAO_AVISO
        putExtra("id", aviso.id)
        putExtra("titulo", aviso.titulo)
        putExtra("texto", aviso.texto)
        putExtra("chave", aviso.chave)
        putExtra("nome", aviso.nome)
        putExtra("mes", aviso.mes)
        putExtra("momento", aviso.momento)
    }
    return PendingIntent.getBroadcast(
        ctx,
        aviso.id,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

private fun intentRenovacao(ctx: Context): PendingIntent {
    val intent = Intent(ctx, AvisoReceiver::class.java).apply {
        action = ACAO_RENOVAR
    }
    return PendingIntent.getBroadcast(
        ctx,
        ID_RENOVACAO,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

// Mostra e diz se mostrou de verdade: quem chama so registra como
// avisado quando retorna true.
fun mostrarAviso(ctx: Context, aviso: Aviso): Boolean {
    if (!notificacoesPermitidas(ctx)) return false
    val abrir = PendingIntent.getActivity(
        ctx,
        0,
        Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("abrirInicio", true)
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val notif = NotificationCompat.Builder(ctx, CANAL_AVISOS)
        .setSmallIcon(R.drawable.ic_stat_qualifica)
        .setColor(0xFF2563EB.toInt())
        .setContentTitle(aviso.titulo)
        .setContentText(aviso.texto)
        .setStyle(NotificationCompat.BigTextStyle().bigText(aviso.texto))
        .setContentIntent(abrir)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .build()
    val nm = ctx.getSystemService(NotificationManager::class.java)
        ?: return false
    return try {
        nm.notify(aviso.id, notif)
        true
    } catch (e: SecurityException) {
        false
    }
}

fun agendarAvisos(ctx: Context, dados: Dados) {
    // Cancelar e reagendar sob a mesma trava da gravacao: dois
    // reagendamentos ao mesmo tempo nao deixam lista pela metade.
    synchronized(travaDados) {
        criarCanalAvisos(ctx)
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        // Cancela os ids agendados da vez anterior, guardados em
        // preferencias: excluir aluno nao deixa aviso orfao para tras.
        // Tenta as acoes atuais e a intent sem acao das versoes
        // anteriores, para alarme antigo nao sobreviver a atualizacao.
        val prefs = prefsAvisos(ctx)
        val anteriores = prefs.getStringSet("ids", emptySet()) ?: emptySet()
        for (id in anteriores.mapNotNull { it.toIntOrNull() }) {
            for (acao in listOf<String?>(ACAO_AVISO, ACAO_RENOVAR, null)) {
                val intent = Intent(ctx, AvisoReceiver::class.java)
                if (acao != null) intent.action = acao
                val pi = PendingIntent.getBroadcast(
                    ctx,
                    id,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE,
                )
                if (pi != null) {
                    am.cancel(pi)
                    pi.cancel()
                }
            }
        }
        val podeExato = podeAlarmeExato(ctx)
        fun agendarUm(quando: LocalDateTime, pi: PendingIntent) {
            val millis = quando.atZone(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
            try {
                if (podeExato) {
                    am.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        millis,
                        pi,
                    )
                } else {
                    am.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        millis,
                        pi,
                    )
                }
            } catch (e: SecurityException) {
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    millis,
                    pi,
                )
            }
        }
        val novos = avisosPara(dados)
        val ids = novos.map { it.id }.toMutableList()
        // Com aluno cadastrado sempre fica a renovacao silenciosa,
        // mesmo sem aviso nos proximos 4 meses: e ela que rola o
        // horizonte quando o primeiro aviso futuro esta alem dele.
        if (dados.alunos.isNotEmpty()) ids.add(ID_RENOVACAO)
        prefs.edit()
            .putStringSet("ids", ids.map { it.toString() }.toSet()).apply()
        for (aviso in novos) agendarUm(aviso.quando, intentAviso(ctx, aviso))
        if (dados.alunos.isNotEmpty()) {
            agendarUm(quandoRenovacao(), intentRenovacao(ctx))
        }
        limparReagendamentoPendente(ctx)
        // Lembrete do aviso que passou com o aparelho desligado, uma
        // vez so, e so registra como avisado se a notificacao saiu.
        for (perdido in avisosPerdidos(dados, jaAvisados = jaAvisados(ctx))) {
            if (mostrarAviso(ctx, perdido)) {
                registrarAvisado(ctx, perdido.chave)
            }
        }
    }
}

class AvisoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        // So as acoes proprias (e a intent sem acao agendada por
        // versoes anteriores): qualquer outra nao mostra nada.
        when (intent.action) {
            ACAO_RENOVAR -> {
                carregarDados(ctx)?.let { agendarAvisos(ctx, it) }
                return
            }
            ACAO_AVISO, null -> Unit
            else -> return
        }
        val chave = intent.getStringExtra("chave").orEmpty()
        val dados = carregarDados(ctx)
        // Valida o estado atual antes de mostrar: chave ja avisada,
        // aluno excluido ou editado, mes ja pago ou ainda nao comecado
        // nao gera notificacao. Sem dados legiveis tambem nao mostra,
        // porque nao da para confirmar que o aviso continua valendo.
        if (dados != null && chave.isNotEmpty() &&
            chave !in jaAvisados(ctx)
        ) {
            val partes = chave.split("|")
            val mesTexto = intent.getStringExtra("mes")
                ?: partes.getOrNull(2).orEmpty()
            val momento = intent.getIntExtra(
                "momento",
                partes.getOrNull(3)?.toIntOrNull() ?: -1,
            )
            val mes = runCatching { YearMonth.parse(mesTexto) }.getOrNull()
            val aluno = if (mes != null && momento in 0..2) {
                dados.alunos.firstOrNull {
                    chaveAviso(it, mes, momento) == chave
                }
            } else {
                null
            }
            if (mes != null && aluno != null &&
                !pagoNoMes(aluno, chaveMes(mes)) &&
                (mesInicio(aluno)?.let { mes >= it } ?: true)
            ) {
                // Texto refeito pelo dia do disparo, nao o texto
                // gravado no agendamento.
                val (titulo, texto) = tituloTextoAviso(
                    aluno.nome,
                    dataVencimento(aluno, mes),
                    LocalDate.now(),
                )
                val aviso = Aviso(
                    intent.getIntExtra("id", 1000),
                    titulo,
                    texto,
                    LocalDateTime.now(),
                    chave,
                    aluno.nome,
                    mesTexto,
                    momento,
                )
                if (mostrarAviso(ctx, aviso)) {
                    registrarAvisado(ctx, chave)
                }
            }
        }
        // Renova o horizonte de 4 meses a cada disparo, sem depender de
        // alguem abrir o aplicativo.
        dados?.let { agendarAvisos(ctx, it) }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        // Receiver exportado: so as acoes do manifesto reagendam.
        val acoes = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
        if (intent.action !in acoes) return
        val dados = carregarDados(ctx) ?: return
        agendarAvisos(ctx, dados)
    }
}

// Concedeu o alarme exato nas configuracoes: reagenda ja com horario
// exato, sem esperar a proxima abertura.
class AlarmeExatoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        // Receiver exportado: so a acao do manifesto reagenda.
        if (intent.action !=
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        ) {
            return
        }
        val dados = carregarDados(ctx) ?: return
        agendarAvisos(ctx, dados)
    }
}
