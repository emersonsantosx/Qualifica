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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

// Avisos locais iguais aos do Cordova: 3 dias antes, no dia e 1 dia
// depois do vencimento, as 6h, se nao pagou, para os proximos 4 meses,
// canal "mensalidades", icone pequeno Q e cor azul da marca. Reagenda ao
// abrir, ao gravar e ao reiniciar o aparelho. Marcar pago cancela os
// avisos daquele mes porque o reagendamento refaz a lista inteira.

const val CANAL_AVISOS = "mensalidades"

data class Aviso(
    val id: Int,
    val titulo: String,
    val texto: String,
    val quando: LocalDateTime,
)

fun avisosPara(dados: Dados, agora: LocalDateTime = LocalDateTime.now()): List<Aviso> {
    val lista = mutableListOf<Aviso>()
    dados.alunos.forEachIndexed { i, a ->
        for (m in 0 until 4) {
            val mes = YearMonth.from(agora).plusMonths(m.toLong())
            val chave = chaveMes(mes)
            if (a.inicio.isNotEmpty() && chave < a.inicio) continue
            if (!a.pagos[chave].isNullOrEmpty()) continue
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
                if (quando.isAfter(agora)) {
                    lista.add(Aviso(1000 + i * 100 + m * 10 + k, titulo, texto, quando))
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

private fun intentAviso(ctx: Context, aviso: Aviso): PendingIntent {
    val intent = Intent(ctx, AvisoReceiver::class.java).apply {
        putExtra("id", aviso.id)
        putExtra("titulo", aviso.titulo)
        putExtra("texto", aviso.texto)
    }
    return PendingIntent.getBroadcast(
        ctx,
        aviso.id,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

fun agendarAvisos(ctx: Context, dados: Dados) {
    criarCanalAvisos(ctx)
    val am = ctx.getSystemService(AlarmManager::class.java) ?: return
    // Cancela os ids agendados da vez anterior, guardados em
    // preferencias: excluir aluno nao deixa aviso orfao para tras.
    val prefs = ctx.getSharedPreferences("avisos", Context.MODE_PRIVATE)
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
    val podeExato = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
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
}

class AvisoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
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
            .setContentTitle(intent.getStringExtra("titulo") ?: "Mensalidade")
            .setContentText(intent.getStringExtra("texto") ?: "")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(intent.getStringExtra("texto") ?: ""),
            )
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm?.notify(intent.getIntExtra("id", 1000), notif)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val dados = carregarDados(ctx) ?: return
        agendarAvisos(ctx, dados)
    }
}
