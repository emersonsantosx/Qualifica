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

// Dia e curso entram na chave: dois cadastros com mesmo nome e mesmo
// WhatsApp (dois cursos, dias diferentes) nao podem dividir a chave,
// senao o receiver valida o aviso de um pelo pagamento e pelo
// vencimento do outro e o registro de ja avisado cala o segundo.
// "|" dentro de nome ou curso e escapado (nao vira "/": "Ana|Maria"
// e "Ana/Maria" sao cadastros diferentes), quebra de linha tambem,
// para a chave voltar igual das preferencias. Nome e curso comuns
// nao mudam, entao o registro de ja avisado continua valendo.
private fun escaparParteChave(texto: String): String =
    semSurrogateSolto(apararTexto(texto))
        .replace("%", "%25")
        .replace("|", "%7C")
        .replace("\n", "%0A")
        .replace("\r", "%0D")

private fun chaveAviso(a: Aluno, mes: YearMonth, momento: Int): String =
    escaparParteChave(a.nome) + "|" +
        // Numero nacional normalizado: "(91) 99999-9999",
        // "+55 91 99999-9999" e digito de outro alfabeto sao o
        // mesmo cadastro e dividem a chave, sem aviso duplicado
        // ao so mudar a formatacao do campo.
        (digitosWhats(a.whats) ?: digitosNormalizados(a.whats)) +
        "|" + a.dia + "|" + escaparParteChave(a.curso) + "|" +
        chaveMes(mes) + "|" + momento

// Aviso entregue atrasado ja disse o que os momentos seguintes
// diriam: o de 3 dias antes chegando no dia ou depois, e o do dia
// chegando depois, nao podem gerar um segundo aviso igual logo em
// seguida pelo lembrete perdido ou pelo alarme seguinte. As chaves
// extras entram no registro de ja avisado; aviso no horario certo
// nao gera extra e os tres momentos continuam separados.
fun chavesExtrasAvisoAtrasado(
    a: Aluno,
    mes: YearMonth,
    momento: Int,
    hoje: LocalDate,
): List<String> {
    val venc = dataVencimento(a, mes)
    val extras = mutableListOf<String>()
    if (momento == 0 && !hoje.isBefore(venc)) {
        extras.add(chaveAviso(a, mes, 1))
    }
    if (momento <= 1 && hoje.isAfter(venc)) {
        extras.add(chaveAviso(a, mes, 2))
    }
    return extras
}

// Lembrete perdido de muita gente de uma vez: o sistema guarda so
// dezenas de notificacoes por aplicativo e descarta o resto em
// silencio. Mostrar tudo de uma vez registraria como avisado quem
// nunca apareceu; o excedente fica para a proxima abertura, ainda
// dentro da janela do lembrete.
const val MAX_LEMBRETES_POR_VEZ = 40

fun limitarLembretesPerdidos(avisos: List<Aviso>): List<Aviso> =
    avisos.take(MAX_LEMBRETES_POR_VEZ)

// Titulo e texto pelo dia real em que o aviso aparece, nao pelo dia em
// que foi agendado: aviso entregue atrasado (aparelho desligado, virada
// de mes) diz "venceu ontem" ou "ha 2 dias", com a data, em vez de
// repetir "vence hoje" errado.
fun tituloTextoAviso(
    nome: String,
    vencimento: LocalDate,
    hoje: LocalDate,
): Pair<String, String> {
    val data = String.format(
        java.util.Locale.US, "%02d/%02d",
        vencimento.dayOfMonth, vencimento.monthValue,
    )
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
    // Cadastro duplicado identico (mesmo nome, WhatsApp, dia e curso)
    // gera a mesma chave e o mesmo texto: um aviso por momento basta,
    // sem gastar alarme nem mostrar duas vezes. O receiver valida
    // pelo cadastro duplicado que estiver sem pagar.
    return lista.distinctBy { it.chave }
}

// O Android aceita no maximo 500 alarmes por aplicativo
// (MAX_ALARMS_PER_UID) e lanca IllegalStateException alem disso.
// Com 4 meses x 3 momentos por aluno, 42 alunos ja estouravam: os
// primeiros da lista ficavam com todos os meses, os demais sem aviso
// nenhum, e a excecao derrubava abrir, gravar e o receiver. Agenda
// os mais proximos primeiro, com folga para a renovacao: cada disparo
// e a renovacao de 30 dias reagendam e o horizonte rola, entao o
// aviso distante entra na lista antes de chegar a vez dele.
const val MAX_ALARMES_AGENDADOS = 450

fun selecionarAvisosParaAgendar(
    avisos: List<Aviso>,
    limite: Int = MAX_ALARMES_AGENDADOS,
): List<Aviso> =
    avisos.sortedWith(compareBy<Aviso> { it.quando }.thenBy { it.id })
        .take(limite.coerceAtLeast(0))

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
    val chavesVistas = mutableSetOf<String>()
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
                // Cadastro duplicado identico lembra uma vez so,
                // igual ao aviso agendado.
                if (chave !in jaAvisados && chavesVistas.add(chave)) {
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
    // Falha do servico de notificacao nao derruba abertura, gravar
    // nem receiver: sem confirmar a permissao, nao mostra nem
    // registra como avisado.
    return try {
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
            ctx.checkSelfPermission(
                "android.permission.POST_NOTIFICATIONS",
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        true
    } catch (e: Exception) {
        false
    }
}

private fun prefsAvisos(ctx: Context) =
    ctx.getSharedPreferences("avisos", Context.MODE_PRIVATE)

fun jaAvisados(ctx: Context): Set<String> = runCatching {
    // Copia: o conjunto das preferencias nao pode ser alterado por
    // quem le, e tipo torto nas preferencias nao derruba o aviso.
    HashSet(prefsAvisos(ctx).getStringSet("avisados", emptySet())
        ?: emptySet())
}.getOrDefault(emptySet())

fun registrarAvisado(ctx: Context, chave: String) {
    if (chave.isEmpty()) return
    // Leitura, alteracao e gravacao juntas sob a trava: dois avisos ao
    // mesmo tempo nao apagam o registro um do outro.
    synchronized(travaDados) {
        val atuais = jaAvisados(ctx).toMutableSet()
        atuais.add(chave)
        // So guarda o mes atual e o anterior: chave antiga nao volta.
        // O mes e a penultima parte da chave, no formato atual e no
        // anterior a inclusao de dia e curso.
        val limite = chaveMes(YearMonth.now().minusMonths(1))
        atuais.removeAll { parte ->
            val partes = parte.split("|")
            val mes = partes.getOrNull(partes.size - 2).orEmpty()
            mes.isNotEmpty() && mes < limite
        }
        // Commit, nao apply: se o processo morrer logo depois de
        // mostrar, o registro nao pode se perder e repetir o aviso.
        prefsAvisos(ctx).edit().putStringSet("avisados", atuais).commit()
    }
}

// Pendencia de reagendamento gravada antes do agrupamento de 600 ms:
// se o processo morrer no meio, a proxima abertura ou o boot reagenda
// em vez de o aviso ficar com a lista velha.
fun marcarReagendamentoPendente(ctx: Context) {
    // Chamado depois de gravar o arquivo e dentro do tratamento de
    // falha do reagendamento: nao pode lancar e fazer parecer que
    // nao salvou, nem derrubar o receiver.
    runCatching {
        prefsAvisos(ctx).edit()
            .putBoolean("reagendarPendente", true).commit()
    }
}

fun reagendamentoPendente(ctx: Context): Boolean = runCatching {
    prefsAvisos(ctx).getBoolean("reagendarPendente", false)
}.getOrDefault(false)

private fun limparReagendamentoPendente(ctx: Context) {
    runCatching {
        prefsAvisos(ctx).edit()
            .putBoolean("reagendarPendente", false).apply()
    }
}

// Recusa de permissao guardada: nao pergunta de novo a cada abertura.
fun permissaoRecusada(ctx: Context, qual: String): Boolean =
    runCatching {
        ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
            .getBoolean("recusou-$qual", false)
    }.getOrDefault(false)

fun marcarPermissaoRecusada(ctx: Context, qual: String) {
    runCatching {
        ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
            .edit().putBoolean("recusou-$qual", true).commit()
    }
}

fun permissaoJaPedida(ctx: Context, qual: String): Boolean =
    runCatching {
        ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
            .getBoolean("pediu-$qual", false)
    }.getOrDefault(false)

fun marcarPermissaoPedida(ctx: Context, qual: String) {
    runCatching {
        ctx.getSharedPreferences("permissoes", Context.MODE_PRIVATE)
            .edit().putBoolean("pediu-$qual", true).commit()
    }
}

fun podeAlarmeExato(ctx: Context): Boolean {
    if (Build.VERSION.SDK_INT < 31) return true
    return runCatching {
        val am = ctx.getSystemService(AlarmManager::class.java)
            ?: return@runCatching false
        am.canScheduleExactAlarms()
    }.getOrDefault(false)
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

// Agenda so a renovacao silenciosa. Usada tambem quando os dados
// nao puderam ser lidos (arquivo corrompido, migracao ainda nao
// feita): sem ela, uma leitura que falhou no dia da renovacao
// encerrava a cadeia e o horizonte nunca mais rolava sem abrir o
// aplicativo. Com dados legiveis e nenhum aluno, o reagendamento
// completo cancela a renovacao pela lista de ids.
// Diz se a renovacao ficou agendada: quem reagenda nao limpa a
// pendencia se a cadeia do horizonte nao foi garantida.
private fun agendarRenovacao(ctx: Context): Boolean = runCatching {
    val am = ctx.getSystemService(AlarmManager::class.java)
        ?: return@runCatching false
    val millis = quandoRenovacao()
        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val pi = intentRenovacao(ctx)
    try {
        if (podeAlarmeExato(ctx)) {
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
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
    }
    true
}.getOrDefault(false)

// Renovacao curta persistente (processo morto nos 600 ms do
// reagendamento agrupado): mesmo receiver da renovacao de 30 dias,
// que le do disco e reagenda tudo.
fun agendarRenovacaoEm(ctx: Context, atrasoMs: Long) {
    runCatching {
        val am = ctx.getSystemService(AlarmManager::class.java)
            ?: return@runCatching
        val millis = System.currentTimeMillis() + atrasoMs
        val pi = intentRenovacao(ctx)
        try {
            if (podeAlarmeExato(ctx)) {
                am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, millis, pi,
                )
            } else {
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, millis, pi,
                )
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        }
    }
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
    } catch (e: Exception) {
        // Recusa do sistema nao derruba receiver nem reagendamento
        // e nao registra como avisado.
        false
    }
}

fun agendarAvisos(ctx: Context, dados: Dados) {
    // Cancelar e reagendar sob a mesma trava da gravacao: dois
    // reagendamentos ao mesmo tempo nao deixam lista pela metade.
    // Reagendar nunca derruba quem chamou: gravar ja gravou o arquivo
    // antes, e anunciar "nao salvou" ou fechar o aplicativo por um
    // alarme recusado seria pior que o aviso atrasado. A pendencia
    // gravada faz a proxima abertura ou o boot tentar de novo.
    synchronized(travaDados) {
     try {
        // Sem permissao de notificacao (ou canal bloqueado),
        // reagendar centenas de alarmes e trabalho que o sistema
        // descarta em silencio: mantem a renovacao viva e a
        // pendencia gravada, e quem concede a permissao e volta
        // ao aplicativo reagenda tudo de uma vez.
        if (!notificacoesPermitidas(ctx)) {
            if (dados.alunos.isNotEmpty()) agendarRenovacao(ctx)
            marcarReagendamentoPendente(ctx)
            return
        }
        criarCanalAvisos(ctx)
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        val novos = selecionarAvisosParaAgendar(avisosPara(dados))
        val ids = novos.map { it.id }.toMutableList()
        // Com aluno cadastrado sempre fica a renovacao silenciosa,
        // mesmo sem aviso nos proximos 4 meses: e ela que rola o
        // horizonte quando o primeiro aviso futuro esta alem dele.
        if (dados.alunos.isNotEmpty()) ids.add(ID_RENOVACAO)
        // Cancela so os ids que sairam da lista, guardados em
        // preferencias: excluir aluno nao deixa aviso orfao, e id que
        // continua e sobrescrito pelo agendamento novo com o mesmo
        // PendingIntent. Cancelar todos e reagendar todos a cada
        // Recebi era centenas de chamadas ao sistema na tela.
        // Tenta as acoes atuais e a intent sem acao das versoes
        // anteriores, para alarme antigo nao sobreviver a atualizacao.
        val prefs = prefsAvisos(ctx)
        // Tipo torto nas preferencias nao pode calar todos os
        // avisos para sempre: sem a lista antiga, agenda a nova
        // por cima e o receiver valida qualquer orfao que restar.
        val anteriores = runCatching {
            prefs.getStringSet("ids", emptySet()) ?: emptySet()
        }.getOrDefault(emptySet())
            .mapNotNull { it.toIntOrNull() }.toSet()
        for (id in anteriores - ids.toSet()) {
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
        // False quando o sistema recusa por teto de alarmes: insistir
        // nos seguintes so repetiria a recusa. A renovacao ja ficou
        // agendada e rola a lista na proxima rodada.
        fun agendarUm(quando: LocalDateTime, pi: PendingIntent): Boolean {
            val millis = quando.atZone(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
            return try {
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
                true
            } catch (e: SecurityException) {
                try {
                    am.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        millis,
                        pi,
                    )
                    true
                } catch (e2: Exception) {
                    false
                }
            } catch (e: IllegalStateException) {
                false
            }
        }
        // Falha em qualquer parte (lista de ids nao gravada,
        // renovacao recusada, teto de alarmes no meio) mantem a
        // pendencia: limpar assim mesmo fingia que todos os avisos
        // ficaram agendados e ninguem tentava de novo.
        var completo = prefs.edit()
            .putStringSet("ids", ids.map { it.toString() }.toSet())
            .commit()
        // Renovacao primeiro: mesmo se o teto barrar avisos, o
        // horizonte continua rolando sem abrir o aplicativo.
        if (dados.alunos.isNotEmpty() && !agendarRenovacao(ctx)) {
            completo = false
        }
        for (aviso in novos) {
            if (!agendarUm(aviso.quando, intentAviso(ctx, aviso))) {
                completo = false
                break
            }
        }
        if (completo) {
            limparReagendamentoPendente(ctx)
        } else {
            marcarReagendamentoPendente(ctx)
        }
        // Lembrete do aviso que passou com o aparelho desligado, uma
        // vez so, e so registra como avisado se a notificacao saiu.
        val perdidos = limitarLembretesPerdidos(
            avisosPerdidos(dados, jaAvisados = jaAvisados(ctx)),
        )
        for (perdido in perdidos) {
            if (mostrarAviso(ctx, perdido)) {
                registrarAvisado(ctx, perdido.chave)
            }
        }
     } catch (e: Exception) {
        // Pendencia continua gravada para a proxima tentativa.
        marcarReagendamentoPendente(ctx)
     }
    }
}


// Ler o arquivo, validar e reagendar centenas de alarmes nao roda
// na thread principal do receiver: com a trava ocupada por uma
// importacao, esperar nela travava a tela e arriscava ANR. O
// goAsync mantem o processo vivo ate terminar, igual ao retorno
// sincrono, so que fora da thread principal.
private fun BroadcastReceiver.executarForaDaPrincipal(
    bloco: () -> Unit,
) {
    val pendente = goAsync()
    try {
        Thread {
            try {
                bloco()
            } finally {
                pendente.finish()
            }
        }.start()
    } catch (e: Exception) {
        try {
            bloco()
        } finally {
            pendente.finish()
        }
    }
}

class AvisoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        executarForaDaPrincipal { tratar(ctx, intent) }
    }

    private fun tratar(ctx: Context, intent: Intent) {
        // Leitura, validacao, mostrar, registrar e reagendar sob a
        // trava unica: importar ou gravar em outra thread no meio
        // nao mostra aviso de aluno que saiu, nao duplica o lembrete
        // e nao reagenda por cima da lista nova com dados velhos.
        synchronized(travaDados) {
            // So as acoes proprias (e a intent sem acao agendada por
            // versoes anteriores): qualquer outra nao mostra nada.
            when (intent.action) {
                ACAO_RENOVAR -> {
                    val dados = carregarDados(ctx)
                    if (dados != null) {
                        agendarAvisos(ctx, dados)
                    } else {
                        // Sem dados legiveis a cadeia de renovacao
                        // nao encerra: tenta de novo em 30 dias.
                        agendarRenovacao(ctx)
                    }
                    return
                }
                ACAO_AVISO, null -> Unit
                else -> return
            }
            val chave = intent.getStringExtra("chave").orEmpty()
            val dados = carregarDados(ctx)
            // Valida o estado atual antes de mostrar: chave ja
            // avisada, aluno excluido ou editado, mes ja pago ou
            // ainda nao comecado nao gera notificacao. Sem dados
            // legiveis tambem nao mostra, porque nao da para
            // confirmar que o aviso continua valendo.
            if (dados != null && chave.isNotEmpty() &&
                chave !in jaAvisados(ctx)
            ) {
                val partes = chave.split("|")
                // Mes e momento sao as duas ultimas partes da chave,
                // no formato atual e no anterior a dia e curso.
                val mesTexto = intent.getStringExtra("mes")
                    ?: partes.getOrNull(partes.size - 2).orEmpty()
                val momento = intent.getIntExtra(
                    "momento",
                    partes.lastOrNull()?.toIntOrNull() ?: -1,
                )
                val mes = runCatching {
                    YearMonth.parse(mesTexto)
                }.getOrNull()
                // Cadastro duplicado identico divide a chave: vale
                // o duplicado que estiver sem pagar e ja comecado,
                // nao o primeiro da lista se ele ja pagou.
                val aluno = if (mes != null && momento in 0..2) {
                    dados.alunos.firstOrNull {
                        chaveAviso(it, mes, momento) == chave &&
                            !pagoNoMes(it, chaveMes(mes)) &&
                            (mesInicio(it)?.let { inicio ->
                                mes >= inicio
                            } ?: true)
                    }
                } else {
                    null
                }
                if (mes != null && aluno != null) {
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
                        // Aviso entregue atrasado ja disse o dos
                        // momentos seguintes: registra as chaves
                        // extras para o lembrete perdido e o alarme
                        // seguinte nao repetirem o mesmo aviso.
                        for (extra in chavesExtrasAvisoAtrasado(
                            aluno, mes, momento, LocalDate.now(),
                        )) {
                            registrarAvisado(ctx, extra)
                        }
                    }
                }
            }
            // Renova o horizonte de 4 meses a cada disparo, sem
            // depender de alguem abrir o aplicativo. Sem dados
            // legiveis, pelo menos a renovacao continua viva.
            if (dados != null) {
                agendarAvisos(ctx, dados)
            } else {
                agendarRenovacao(ctx)
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        executarForaDaPrincipal { tratar(ctx, intent) }
    }

    private fun tratar(ctx: Context, intent: Intent) {
        // Receiver exportado: so as acoes do manifesto reagendam.
        val acoes = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
        if (intent.action !in acoes) return
        // Ler e reagendar sob a trava: importar em outra thread no
        // meio nao deixa a lista velha por cima da nova.
        synchronized(travaDados) {
            val dados = carregarDados(ctx)
            if (dados != null) {
                agendarAvisos(ctx, dados)
            } else {
                agendarRenovacao(ctx)
            }
        }
    }
}

// Concedeu o alarme exato nas configuracoes: reagenda ja com horario
// exato, sem esperar a proxima abertura.
class AlarmeExatoReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        executarForaDaPrincipal { tratar(ctx, intent) }
    }

    private fun tratar(ctx: Context, intent: Intent) {
        // Receiver exportado: so a acao do manifesto reagenda.
        if (intent.action !=
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        ) {
            return
        }
        synchronized(travaDados) {
            val dados = carregarDados(ctx)
            if (dados != null) {
                agendarAvisos(ctx, dados)
            } else {
                agendarRenovacao(ctx)
            }
        }
    }
}
