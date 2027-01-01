package com.emery.qualifica

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

// Avisos locais iguais aos do Cordova: 3 dias antes, no dia e 1 dia
// depois do vencimento, as 6h, se nao pagou, para os proximos 4 meses,
// canal "mensalidades", icone pequeno Q e cor azul da marca. Reagenda ao
// abrir, ao gravar, ao disparar um aviso (renova o horizonte de 4 meses
// sem depender de abrir o aplicativo) e ao reiniciar o aparelho. Marcar
// pago cancela os avisos daquele mes porque o reagendamento refaz a
// lista inteira.
//
// Decisao registrada (virada de mes com atraso): o aviso de 1 dia depois
// nao e agendado quando cai no mes seguinte ao vencimento (vence dia 31,
// aviso dia 1). Na virada a tela ja mostra o mes novo, e um aviso de
// "vencida ontem" contradiria o selo. Mudar o modelo de atraso entre
// meses e decisao de produto do Emerson, nao correcao silenciosa.

const val CANAL_AVISOS = "mensalidades"

data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val quando: LocalDateTime,
    val chave: String = "",
)

private fun chaveAviso(a: Aluno, mes: YearMonth, momento: Int): String =
    a.nome + "|" + a.whats.filter { it.isDigit() } + "|" +
        chaveMes(mes) + "|" + momento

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
            val textos = listOf(
                Triple(
                    -3L,
                    "Mensalidade vence em 3 dias",
                    "${a.nome} vence dia ${venc.dayOfMonth}. Toque para abrir e enviar a cobranca.",
                ),
                Triple(
                    0L,
                    "Mensalidade vence hoje",
                    "${a.nome} vence hoje. Toque para abrir e enviar a cobranca.",
                ),
                Triple(
                    1L,
                    "Mensalidade vencida",
                    "${a.nome} venceu ontem e ainda nao consta como pago.",
                ),
            )
            textos.forEachIndexed { k, (desloc, titulo, texto) ->
                val quando = venc.plusDays(desloc).atTime(6, 0)
                // Aviso de 1 dia depois cruzando o mes: ver decisao no
                // comentario do arquivo, nao contradiz a tela do mes novo.
                if (desloc == 1L && YearMonth.from(quando) != mes) {
                    return@forEachIndexed
                }
                if (quando.isAfter(agora)) {
                    lista.add(
                        Aviso(
                            1000 + i * 100 + m * 10 + k,
                            titulo,
                            texto,
                            quando,
                            chaveAviso(a, mes, k),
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
// novo: a chave fica guardada quando a notificacao sai.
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
            val momentos = listOf(
                Triple(0L, 1, "Mensalidade vence hoje"),
                Triple(1L, 2, "Mensalidade vencida"),
            )
            // So o momento mais recente que passou: desligado no dia e
            // no dia seguinte lembra uma vez, nao duas.
            val passado = momentos.lastOrNull { (desloc, _, _) ->
                val quando = venc.plusDays(desloc).atTime(6, 0)
                !(desloc == 1L && YearMonth.from(quando) != mes) &&
                    !quando.isAfter(agora) &&
                    quando.toLocalDate() >= agora.toLocalDate().minusDays(1)
            }
            if (passado != null) {
                val (desloc, k, titulo) = passado
                val chave = chaveAviso(a, mes, k)
                if (chave !in jaAvisados) {
                    val quando = venc.plusDays(desloc).atTime(6, 0)
                    val texto = if (desloc == 0L) {
                        "${a.nome} vence hoje. Toque para abrir e enviar a cobranca."
                    } else {
                        "${a.nome} venceu ontem e ainda nao consta como pago."
                    }
                    lista.add(
                        Aviso(1000 + i * 100 + 90 + k, titulo, texto, quando, chave),
                    )
                }
            }
        }
    }
    return lista
}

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

private fun prefsAvisos(ctx: Context) =
    ctx.getSharedPreferences("avisos", Context.MODE_PRIVATE)

fun jaAvisados(ctx: Context): Set<String> =
    prefsAvisos(ctx).getStringSet("avisados", emptySet()) ?: emptySet()

fun registrarAvisado(ctx: Context, chave: String) {
    if (chave.isEmpty()) return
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
        putExtra("id", aviso.id)
        putExtra("titulo", aviso.titulo)
        putExtra("texto", aviso.texto)
        putExtra("chave", aviso.chave)
    }
    return PendingIntent.getBroadcast(
        ctx,
        aviso.id,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

fun mostrarAviso(ctx: Context, aviso: Aviso) {
    criarCanalAvisos(ctx)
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
    nm?.notify(aviso.id, notif)
}

fun agendarAvisos(ctx: Context, dados: Dados) {
    criarCanalAvisos(ctx)
    val am = ctx.getSystemService(AlarmManager::class.java) ?: return
    // Cancela os ids agendados da vez anterior, guardados em
    // preferencias: excluir aluno nao deixa aviso orfao para tras.
    val prefs = prefsAvisos(ctx)
    val anteriores = prefs.getStringSet("ids", emptySet()) ?: emptySet()
    for (id in anteriores.mapNotNull { it.toIntOrNull() }) {
        val pi = PendingIntent.getBroadcast(
            ctx,
            id,
            Intent(ctx, AvisoReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            am.cancel(pi)
            pi.cancel()
        }
    }
    val podeExato = podeAlarmeExato(ctx)
    val novos = avisosPara(dados)
    prefs.edit().putStringSet("ids", novos.map { it.id.toString() }.toSet()).apply()
    for (aviso in novos) {
        val millis = aviso.quando.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        try {
            if (podeExato) {
                am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    millis,
                    intentAviso(ctx, aviso),
                )
            } else {
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    millis,
                    intentAviso(ctx, aviso),
                )
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                millis,
                intentAviso(ctx, aviso),
            )
        }
    }
    limparReagendamentoPendente(ctx)
    // Lembrete do aviso que passou com o aparelho desligado, uma vez so.
    for (perdido in avisosPerdidos(dados, jaAvisados = jaAvisados(ctx))) {
        registrarAvisado(ctx, perdido.chave)
        mostrarAviso(ctx, perdido)
    }
}

class AvisoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        registrarAvisado(ctx, intent.getStringExtra("chave").orEmpty())
        mostrarAviso(
            ctx,
            Aviso(
                intent.getIntExtra("id", 1000),
                intent.getStringExtra("titulo") ?: "Mensalidade",
                intent.getStringExtra("texto") ?: "",
                LocalDateTime.now(),
                intent.getStringExtra("chave").orEmpty(),
            ),
        )
        // Renova o horizonte de 4 meses a cada disparo, sem depender de
        // alguem abrir o aplicativo.
        carregarDados(ctx)?.let { agendarAvisos(ctx, it) }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val dados = carregarDados(ctx) ?: return
        agendarAvisos(ctx, dados)
    }
}

// Concedeu o alarme exato nas configuracoes: reagenda ja com horario
// exato, sem esperar a proxima abertura.
class AlarmeExatoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val dados = carregarDados(ctx) ?: return
        agendarAvisos(ctx, dados)
    }
}
