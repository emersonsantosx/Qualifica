package com.emery.qualifica

import android.Manifest
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Identidade do Emerson: azul, azul-marinho, verde-azulado, branco e
// cinza claro. Inter na interface; titulos no espirito Aptos com Inter de
// apoio, igual ao Android atual, porque Aptos nao pode ser embutida.
val Azul = Color(0xFF2563EB)
val Marinho = Color(0xFF172554)
val VerdeAzulado = Color(0xFF14B8A6)
val Fundo = Color(0xFFF8FAFC)
val CinzaTexto = Color(0xFF64748B)
val Borda = Color(0xFFE8EEF6)
val VerdeWhats = Color(0xFF25D366)

// Inter embutida no APK pelo build (pesos 400 a 800), licenca OFL nos
// assets. Funciona offline desde a primeira abertura, sem Google Fonts.
val FonteInter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
    Font(R.font.inter_extrabold, FontWeight.ExtraBold),
)

enum class Tela { INICIO, FORM, HISTORICO, CONFIG }

// Camada por cima consome o toque inteiro: nada atravessa para a tela
// de baixo, nem rolagem comecando no cabecalho, abertura ou Bem-vindo.
// Botoes filhos recebem o toque antes (passada principal de baixo para
// cima), entao continuam funcionando.
fun Modifier.consumirToque(): Modifier = this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent().changes.forEach { it.consume() }
        }
    }
}

// Pressao igual ao button:active do antigo: encolhe para 0,98 em
// 120 ms, sem ripple. Vai antes de clip/background na cadeia para
// encolher o botao inteiro, nao so o conteudo.
@Composable
fun Modifier.pressionavel(
    habilitado: Boolean = true,
    escalaPressionado: Float = 0.98f,
    aoClicar: () -> Unit,
): Modifier {
    val interacao = remember { MutableInteractionSource() }
    val pressionado by interacao.collectIsPressedAsState()
    val escala by animateFloatAsState(
        if (pressionado && habilitado) escalaPressionado else 1f,
        tween(120),
        label = "pressao",
    )
    return this
        .scale(escala)
        .clickable(
            interactionSource = interacao,
            indication = null,
            enabled = habilitado,
            role = Role.Button,
        ) { aoClicar() }
        .focusable(habilitado)
}

// Subida com fade do antigo (@keyframes subir): 16 dp, cubic-bezier
// (.2,.8,.3,1). Hero e estatisticas 500 ms em cascata, cartoes 450.
@Composable
fun Modifier.subirAoEntrar(atrasoMs: Int = 0, duracaoMs: Int = 500): Modifier {
    var entrou by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (atrasoMs > 0) delay(atrasoMs.toLong())
        entrou = true
    }
    val curva = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
    val alfa by animateFloatAsState(
        if (entrou) 1f else 0f, tween(duracaoMs, easing = curva), label = "subirAlfa",
    )
    val sobe by animateFloatAsState(
        if (entrou) 0f else 16f, tween(duracaoMs, easing = curva), label = "subirY",
    )
    return this.offset(y = sobe.dp).alpha(alfa)
}

// Atraso da cascata dos cartoes: so os primeiros visiveis animam,
// lista longa ou filtro nao deixa buraco esperando a vez.
fun atrasoCascata(indice: Int): Int = if (indice < 8) indice * 60 else -1

data class AvisoCartao(
    val titulo: String,
    val texto: String,
    val compartilhar: Boolean = false,
    val acao: String? = null,
    val aoConfirmar: (() -> Unit)? = null,
    val aoDescartar: (() -> Unit)? = null,
    val segundos: Int = 0,
)

class MainActivity : ComponentActivity() {
    private var pedidoInicio by mutableStateOf(false)
    private var retornoConfig by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App sempre claro: icones escuros nas duas barras mesmo com
        // o sistema em modo escuro, sem depender do tema do aparelho.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        criarCanalAvisos(this)
        pedidoInicio = intent?.getBooleanExtra("abrirInicio", false) == true
        setContent {
            MaterialTheme {
                AppQualifica(
                    pedidoInicio = pedidoInicio,
                    aoConsumirPedidoInicio = { pedidoInicio = false },
                    retornoConfig = retornoConfig,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        retornoConfig++
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("abrirInicio", false)) pedidoInicio = true
    }
}

// Rascunhos de edicao guardados fora das telas, como o DOM do antigo:
// sair do cadastro ou das configuracoes e voltar nao perde o que foi
// digitado, e nada grava sozinho. Salvar, excluir ou importar backup
// limpa o rascunho.
class RascunhoAluno(
    val editando: Int,
    nome: String,
    resp: String,
    whats: String,
    curso: String,
    dia: String,
    inicio: String,
) {
    var nome by mutableStateOf(nome)
    var resp by mutableStateOf(resp)
    var whats by mutableStateOf(whats)
    var curso by mutableStateOf(curso)
    var dia by mutableStateOf(dia)
    var inicio by mutableStateOf(inicio)
}

class RascunhoConfig(
    valorBasica: String,
    valorAvancada: String,
    msgAntes: String,
    msgHoje: String,
    msgDepois: String,
) {
    var valorBasica by mutableStateOf(valorBasica)
    var valorAvancada by mutableStateOf(valorAvancada)
    var msgAntes by mutableStateOf(msgAntes)
    var msgHoje by mutableStateOf(msgHoje)
    var msgDepois by mutableStateOf(msgDepois)
}

@Composable
fun AppQualifica(
    pedidoInicio: Boolean = false,
    aoConsumirPedidoInicio: () -> Unit = {},
    retornoConfig: Int = 0,
) {
    val ctx = LocalContext.current
    var dados by remember { mutableStateOf<Dados?>(null) }
    var tela by remember { mutableStateOf(Tela.INICIO) }
    var aviso by remember { mutableStateOf<AvisoCartao?>(null) }
    var menuAberto by remember { mutableStateOf(false) }
    var editandoNome by remember { mutableStateOf(false) }
    var primeiraVez by remember { mutableStateOf(false) }
    var bemVindo by remember { mutableStateOf<String?>(null) }
    var origemBemVindo by remember { mutableStateOf(Offset.Zero) }
    var tamanhoBotaoBemVindo by remember { mutableStateOf(IntSize.Zero) }
    var abertura by remember { mutableStateOf(true) }
    var editando by remember { mutableIntStateOf(-1) }
    var ultimoBackup by remember { mutableStateOf<String?>(null) }
    var ultimoBackupUri by remember { mutableStateOf<Uri?>(null) }
    var versao by remember { mutableIntStateOf(0) }
    var aberturaPronta by remember { mutableStateOf(false) }
    var jaAvaliouPrimeiraVez by remember { mutableStateOf(false) }
    var jaMostrouPermissao by remember { mutableStateOf(false) }
    var jaMostrouExato by remember { mutableStateOf(false) }
    var aguardandoExato by remember { mutableStateOf(false) }
    var aguardandoNotifConfig by remember { mutableStateOf(false) }
    var revisaoPermissao by remember { mutableIntStateOf(0) }
    var rascunhoAluno by remember { mutableStateOf<RascunhoAluno?>(null) }
    var rascunhoConfig by remember { mutableStateOf<RascunhoConfig?>(null) }
    val escopo = rememberCoroutineScope()
    var salvandoAluno by remember { mutableStateOf(false) }
    var exportando by remember { mutableStateOf(false) }
    var importando by remember { mutableStateOf(false) }
    var ultimoVoltar by remember { mutableStateOf(0L) }
    var tempoEsgotadoAbertura by remember { mutableStateOf(false) }
    var buscaInicio by remember { mutableStateOf("") }
    var filtroInicio by remember { mutableStateOf("todos") }
    val listaInicioState = rememberLazyListState()
    val formScrollState = rememberScrollState()
    val configScrollState = rememberScrollState()
    val historicoState = rememberLazyListState()
    var alturaTopoPx by remember { mutableIntStateOf(0) }
    val alturaTopo = with(LocalDensity.current) { alturaTopoPx.toDp() }
    // Camada que grava a tela para o cabecalho redesenhar o trecho
    // atras dele desfocado (RenderEffect, Android 12+). Abaixo disso
    // nao grava nada e o cabecalho usa so o veu de reserva.
    val camadaConteudo = rememberGraphicsLayer()
    val densidadeAtual = LocalDensity.current
    val efeitoDesfoque = remember(densidadeAtual) {
        if (Build.VERSION.SDK_INT >= 31) {
            val raio = with(densidadeAtual) { 20.dp.toPx() }
            BlurEffect(raio, raio, TileMode.Clamp)
        } else {
            null
        }
    }
    // Borda do cabecalho so pela rolagem da tela atual, limiar de
    // 8 dp como o scrollY > 8 do antigo. derivedStateOf: rolar nao
    // recompoe o app inteiro, so quando cruza o limiar.
    val limiarRolagemPx = with(LocalDensity.current) { 8.dp.roundToPx() }
    val rolou by remember(tela, limiarRolagemPx) {
        derivedStateOf {
            when (tela) {
                Tela.INICIO -> listaInicioState.firstVisibleItemIndex > 0 ||
                    listaInicioState.firstVisibleItemScrollOffset > limiarRolagemPx
                Tela.FORM -> formScrollState.value > limiarRolagemPx
                Tela.CONFIG -> configScrollState.value > limiarRolagemPx
                Tela.HISTORICO -> historicoState.firstVisibleItemIndex > 0 ||
                    historicoState.firstVisibleItemScrollOffset > limiarRolagemPx
            }
        }
    }
    val corBordaTopo by animateColorAsState(
        if (rolou) Marinho.copy(alpha = 0.08f) else Color.Transparent,
        tween(250),
        label = "bordaTopo",
    )
    val foco = LocalFocusManager.current
    val densidade = LocalDensity.current
    val tecladoAberto by remember(densidade) {
        derivedStateOf { WindowInsets.ime.getBottom(densidade) > 0 }
    }

    fun gravar(imediato: Boolean = false) {
        dados?.let { gravarDados(ctx, it, imediato) }
        versao++
    }

    // Rascunhos nascem no toque que abre a tela, nao como efeito
    // colateral escrevendo estado durante a composicao.
    fun prepararRascunhoAluno(indice: Int) {
        if (rascunhoAluno?.editando == indice) return
        val a = dados?.alunos?.getOrNull(indice)
        rascunhoAluno = RascunhoAluno(
            editando = indice,
            nome = a?.nome ?: "",
            resp = a?.resp ?: "",
            whats = a?.whats ?: "",
            curso = a?.curso ?: CURSO_BASICA,
            dia = (a?.dia ?: 10).toString(),
            inicio = a?.inicio?.ifEmpty { chaveMes(LocalDate.now()) }
                ?: chaveMes(LocalDate.now()),
        )
    }

    fun prepararRascunhoConfig() {
        if (rascunhoConfig != null) return
        val d = dados ?: return
        rascunhoConfig = RascunhoConfig(
            valorBasica = formatarValorCampo(d.valores[CURSO_BASICA] ?: 150.0),
            valorAvancada = formatarValorCampo(d.valores[CURSO_AVANCADA] ?: 200.0),
            msgAntes = d.msgAntes,
            msgHoje = d.msgHoje,
            msgDepois = d.msgDepois,
        )
    }

    fun descartarAviso() {
        aviso?.aoDescartar?.invoke()
        aviso = null
    }

    // Carga inicial: arquivo proprio, senao migracao do Cordova, senao novo.
    LaunchedEffect(Unit) {
        val salvo = carregarDados(ctx)
        if (salvo != null) {
            marcarMigracaoConcluida(ctx)
            dados = salvo
            agendarAvisos(ctx, salvo)
        } else if (migracaoConcluida(ctx)) {
            // Ja migrou um dia e o arquivo atual sumiu ou corrompeu:
            // comeca vazio sem ressuscitar os dados antigos do Cordova.
            // A copia corrompida, se houve, fica guardada no aparelho.
            dados = Dados()
            aviso = AvisoCartao(
                "Dados não encontrados",
                "Não foi possível ler os dados salvos neste celular. " +
                    "Se você tem um backup, importe pelo menu para recuperar os alunos.",
            )
        } else {
            migrarDoCordova(ctx) { migrado, confirmado, descartados ->
                // Se o tempo da abertura esgotou e a sessao ja comecou
                // vazia, a resposta tardia nao sobrescreve o uso atual;
                // a migracao nao foi encerrada e tenta na proxima vez.
                if (tempoEsgotadoAbertura) return@migrarDoCordova
                val d = migrado ?: Dados()
                dados = d
                // Se a leitura antiga falhou, nao grava vazio por cima
                // nem encerra a migracao: a proxima abertura tenta de novo.
                if (confirmado) {
                    runCatching { gravarDados(ctx, d) }
                        .onSuccess { marcarMigracaoConcluida(ctx) }
                    if (descartados > 0) {
                        val quantos = if (descartados == 1) {
                            "1 cadastro antigo incompleto"
                        } else {
                            "$descartados cadastros antigos incompletos"
                        }
                        aviso = AvisoCartao(
                            "Alguns cadastros ficaram de fora",
                            "Não foi possível trazer $quantos. " +
                                "Os demais alunos já estão no aplicativo. " +
                                "Confira a lista e cadastre de novo quem faltar.",
                        )
                    }
                }
            }
        }
    }
    // Abertura dura 1,4 s como no antigo, contados da abertura do app,
    // nao do fim de uma migracao lenta. Importar backup depois nao
    // reabre a primeira vez so porque o arquivo nao tem nomeUsuario.
    LaunchedEffect(Unit) {
        delay(1400)
        aberturaPronta = true
    }
    // Se a migracao travar e nunca responder, a abertura nao fica
    // presa para sempre: entra vazio sem gravar por cima de nada e
    // avisa o caminho do backup.
    LaunchedEffect(Unit) {
        delay(8000)
        if (dados == null) {
            tempoEsgotadoAbertura = true
            dados = Dados()
            aviso = AvisoCartao(
                "Dados não encontrados",
                "Não foi possível ler os dados salvos neste celular. " +
                    "Se você tem um backup, importe pelo menu para recuperar os alunos.",
            )
        }
    }
    LaunchedEffect(dados, aberturaPronta) {
        if (dados != null && aberturaPronta && !jaAvaliouPrimeiraVez) {
            jaAvaliouPrimeiraVez = true
            if (dados?.nomeUsuario.isNullOrEmpty()) primeiraVez = true
            abertura = false
        }
    }
    // Trocar de tela ou de aluno volta a rolagem ao topo, como o
    // window.scrollTo(0, 0) do mostrar() antigo. O inicio mantem a
    // rolagem, busca e filtro ao voltar de editar ou do historico.
    LaunchedEffect(tela, editando) {
        when (tela) {
            Tela.FORM -> formScrollState.scrollTo(0)
            Tela.CONFIG -> configScrollState.scrollTo(0)
            Tela.HISTORICO -> historicoState.scrollToItem(0)
            Tela.INICIO -> Unit
        }
    }
    LaunchedEffect(pedidoInicio) {
        if (pedidoInicio) {
            // Toque na notificacao: volta ao inicio fechando gaveta,
            // cartao de nome e aviso, sem marcar recusa de permissao.
            tela = Tela.INICIO
            menuAberto = false
            editandoNome = false
            aviso = null
            aoConsumirPedidoInicio()
        }
    }
    // Trava do salvar aluno libera depois da transicao de tela, para
    // o segundo toque no formulario saindo nao duplicar o cadastro.
    LaunchedEffect(tela, salvandoAluno) {
        if (tela == Tela.INICIO && salvandoAluno) {
            delay(500)
            salvandoAluno = false
        }
    }
    LaunchedEffect(aviso) {
        val a = aviso ?: return@LaunchedEffect
        if (a.segundos > 0) {
            delay(a.segundos * 1000L)
            if (aviso === a) aviso = null
        }
    }

    // Permissoes pedidas com explicacao no app, sem insistir a cada
    // abertura: recusar no cartao ou no pedido do sistema fica guardado.
    // Negacao definitiva de notificacao leva as configuracoes do
    // celular, porque o sistema nao mostra o pedido de novo.
    val pedirNotif = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { ok ->
        if (ok) {
            dados?.let { agendarAvisos(ctx, it) }
        } else {
            marcarPermissaoRecusada(ctx, "notificacao")
        }
        revisaoPermissao++
    }
    // Voltou das configuracoes: concedeu, reagenda; continuou negado,
    // guarda a recusa e nao pergunta de novo na proxima abertura.
    LaunchedEffect(retornoConfig) {
        if (aguardandoExato) {
            aguardandoExato = false
            if (podeAlarmeExato(ctx)) {
                dados?.let { agendarAvisos(ctx, it) }
            } else {
                marcarPermissaoRecusada(ctx, "alarmeExato")
            }
        }
        if (aguardandoNotifConfig) {
            aguardandoNotifConfig = false
            val concedida = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                    ctx,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            if (concedida) {
                dados?.let { agendarAvisos(ctx, it) }
            } else {
                marcarPermissaoRecusada(ctx, "notificacao")
            }
            revisaoPermissao++
        }
    }
    LaunchedEffect(
        dados,
        abertura,
        primeiraVez,
        bemVindo,
        aviso,
        revisaoPermissao,
        retornoConfig,
    ) {
        if (dados == null || abertura || primeiraVez || bemVindo != null ||
            aviso != null
        ) {
            return@LaunchedEffect
        }
        val notifConcedida = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        if (!notifConcedida && !jaMostrouPermissao &&
            !permissaoRecusada(ctx, "notificacao")
        ) {
            jaMostrouPermissao = true
            val atividade = ctx as? ComponentActivity
            val definitiva = permissaoJaPedida(ctx, "notificacao") &&
                atividade != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    atividade,
                    Manifest.permission.POST_NOTIFICATIONS,
                )
            aviso = AvisoCartao(
                "Avisos de vencimento",
                if (definitiva) {
                    "Para avisar 3 dias antes, no dia e 1 dia depois do " +
                        "vencimento, permita as notificações do Qualifica " +
                        "nas configurações do celular."
                } else {
                    "Para avisar 3 dias antes, no dia e 1 dia depois do " +
                        "vencimento, o aplicativo precisa da permissão " +
                        "de notificações."
                },
                acao = if (definitiva) "Abrir configurações" else "Permitir",
                aoConfirmar = {
                    if (definitiva) {
                        aguardandoNotifConfig = true
                        abrirConfigNotificacoes(ctx)
                    } else {
                        marcarPermissaoPedida(ctx, "notificacao")
                        pedirNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                aoDescartar = { marcarPermissaoRecusada(ctx, "notificacao") },
            )
            return@LaunchedEffect
        }
        // Alarme exato (Android 12+): sem ele o aviso das 6h pode atrasar.
        // Explica no app e abre a tela do sistema; conceder reagenda pelo
        // AlarmeExatoReceiver, recusar fica guardado.
        if (notifConcedida && Build.VERSION.SDK_INT >= 31 &&
            !podeAlarmeExato(ctx) && !jaMostrouExato &&
            !permissaoRecusada(ctx, "alarmeExato")
        ) {
            jaMostrouExato = true
            aviso = AvisoCartao(
                "Avisos na hora certa",
                "Para os avisos de vencimento chegarem às 6h em ponto, " +
                    "permita alarmes e lembretes do Qualifica na tela " +
                    "seguinte. Sem isso o aviso pode atrasar.",
                acao = "Permitir",
                aoConfirmar = {
                    aguardandoExato = true
                    abrirConfigAlarmeExato(ctx)
                },
                aoDescartar = { marcarPermissaoRecusada(ctx, "alarmeExato") },
            )
        }
    }

    val importar = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null || importando) return@rememberLauncherForActivityResult
        importando = true
        // Leitura, interpretacao e gravacao fora da thread principal.
        escopo.launch {
            try {
                val novo = withContext(Dispatchers.IO) {
                    val texto = try {
                        ctx.contentResolver.openInputStream(uri)
                            ?.use { lerBackupLimitado(it) }
                    } catch (e: Exception) {
                        null
                    }
                    texto?.let { dadosDeJson(it) }
                }
                if (novo == null) {
                    aviso = AvisoCartao(
                        "Arquivo não reconhecido",
                        "Esse arquivo não é um backup do Qualifica. Nada foi alterado.",
                    )
                    return@launch
                }
                try {
                    // Grava antes de trocar a tela: se a gravacao falhar,
                    // nada muda de verdade. A copia atual fica guardada.
                    withContext(Dispatchers.IO) {
                        guardarCopiaAntesImportar(ctx)
                        gravarDados(ctx, novo, imediato = true)
                        marcarMigracaoConcluida(ctx)
                    }
                } catch (e: Exception) {
                    aviso = AvisoCartao(
                        "Não foi possível importar",
                        "Não foi possível gravar o backup neste celular. Nada foi alterado.",
                    )
                    return@launch
                }
                dados = novo
                rascunhoAluno = null
                rascunhoConfig = null
                tela = Tela.INICIO
                editando = -1
                versao++
                aviso = if (novo.nomeUsuario.isNullOrEmpty()) {
                    // Backup sem nome: caminho direto para definir,
                    // sem precisar adivinhar o toque no topo.
                    AvisoCartao(
                        "Backup importado",
                        "Os alunos e configurações do arquivo já estão no aplicativo. " +
                            "Falta só dizer como você se chama.",
                        acao = "Definir nome",
                        aoConfirmar = { editandoNome = true },
                    )
                } else {
                    AvisoCartao(
                        "Backup importado",
                        "Os alunos e configurações do arquivo já estão no aplicativo.",
                    )
                }
            } finally {
                importando = false
            }
        }
    }

    // Android 8 e 9 (API 26 a 28) gravam nos Downloads publicos so com
    // a permissao de armazenamento pedida na hora de exportar.
    var exportacaoPendente by remember { mutableStateOf(false) }
    val pedirEscrita = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { ok ->
        if (ok) {
            exportacaoPendente = true
        } else {
            aviso = AvisoCartao(
                "Não foi possível exportar",
                "Sem a permissão de armazenamento o backup não pode ser " +
                    "salvo nos Downloads neste celular.",
            )
        }
    }

    fun exportarBackup() {
        if (exportando) return
        if (Build.VERSION.SDK_INT in 26..28 &&
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirEscrita.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        val d = dados ?: return
        exportando = true
        // Serializar e gravar nos Downloads fora da thread principal.
        escopo.launch {
            try {
                val (texto, uri) = withContext(Dispatchers.IO) {
                    val json = dadosParaJson(d)
                    json to salvarNosDownloads(ctx, json)
                }
                ultimoBackup = texto
                ultimoBackupUri = uri
                aviso = AvisoCartao(
                    "Backup exportado",
                    "O arquivo qualifica-backup.json foi salvo nos Downloads do celular.",
                    compartilhar = true,
                    segundos = 3,
                )
            } catch (e: Exception) {
                aviso = AvisoCartao(
                    "Não foi possível exportar",
                    "Tente de novo. Se continuar assim, avise o Emerson.",
                )
            } finally {
                exportando = false
            }
        }
    }

    LaunchedEffect(exportacaoPendente) {
        if (exportacaoPendente) {
            exportacaoPendente = false
            exportarBackup()
        }
    }

    fun compartilharBackup() {
        aviso = null
        val uri = ultimoBackupUri ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "Backup Qualifica")
            putExtra(Intent.EXTRA_TEXT, "Backup dos alunos dos Cursos Qualifica")
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(ctx.contentResolver, "Backup Qualifica", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            ctx.startActivity(Intent.createChooser(intent, "Compartilhar backup"))
        } catch (e: Exception) {
            aviso = AvisoCartao(
                "Não foi possível compartilhar",
                "O backup continua salvo nos Downloads do celular.",
            )
        }
    }

    // Voltar do sistema igual ao Cordova: fecha aviso, cartao de nome e
    // menu; volta das telas para o inicio; no inicio nao fecha o app.
    BackHandler {
        // Debounce de 300 ms igual ao voltarSistema do antigo.
        val agora = System.currentTimeMillis()
        if (agora - ultimoVoltar < 300) return@BackHandler
        ultimoVoltar = agora
        when {
            aviso != null -> descartarAviso()
            editandoNome -> editandoNome = false
            menuAberto -> menuAberto = false
            primeiraVez || bemVindo != null || abertura -> Unit
            tecladoAberto -> foco.clearFocus()
            tela != Tela.INICIO -> tela = Tela.INICIO
            else -> foco.clearFocus()
        }
    }

    Box(Modifier.fillMaxSize().background(Fundo)) {
        val d = dados
        if (d != null) {
            if (versao >= 0) { // recompoe sem resetar busca, filtro e rolagem
                Box(Modifier.fillMaxSize()) {
                    AnimatedContent(
                        modifier = Modifier.fillMaxSize().then(
                            if (Build.VERSION.SDK_INT >= 31) {
                                Modifier.drawWithContent {
                                    camadaConteudo.record(
                                        this,
                                        layoutDirection,
                                        IntSize(
                                            size.width.roundToInt(),
                                            size.height.roundToInt(),
                                        ),
                                    ) {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(camadaConteudo)
                                }
                            } else {
                                Modifier
                            },
                        ),
                        targetState = tela,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(tween(320)) { it / 24 })
                                .togetherWith(fadeOut(tween(160)))
                        },
                        label = "tela",
                    ) { t ->
                        when (t) {
                            Tela.INICIO -> TelaInicio(
                                dados = d,
                                versao = versao,
                                topoPadding = alturaTopo,
                                busca = buscaInicio,
                                aoBuscar = { buscaInicio = it },
                                filtro = filtroInicio,
                                aoFiltrar = { filtroInicio = it },
                                listaState = listaInicioState,
                                aoHistorico = { tela = Tela.HISTORICO },
                                aoCobrar = { a ->
                                    if (!abrirWhats(ctx, d, a)) {
                                        aviso = AvisoCartao(
                                            "WhatsApp não encontrado",
                                            "Não foi possível abrir o WhatsApp neste celular.",
                                        )
                                    }
                                },
                                aoRecebi = { a ->
                                    // Quem ainda nao comecou nao recebe:
                                    // o cartao nem mostra o botao.
                                    if (!naoComecou(a)) {
                                        a.pagos[chaveMes(LocalDate.now())] =
                                            Instant.now().toString()
                                        gravar(imediato = true)
                                    }
                                },
                                aoDesfazer = { a ->
                                    a.pagos.remove(chaveMes(LocalDate.now()))
                                    gravar(imediato = true)
                                },
                                aoEditar = { i ->
                                    prepararRascunhoAluno(i)
                                    editando = i
                                    tela = Tela.FORM
                                },
                            )
                            Tela.FORM -> TelaForm(
                                dados = d,
                                topoPadding = alturaTopo,
                                scrollState = formScrollState,
                                editando = editando,
                                rascunho = rascunhoAluno
                                    ?.takeIf { it.editando == editando },
                                aoVoltar = { tela = Tela.INICIO },
                                aoSalvar = { aluno ->
                                    if (!salvandoAluno) {
                                        salvandoAluno = true
                                        if (editando >= 0) {
                                            d.alunos[editando] = aluno
                                        } else {
                                            d.alunos.add(aluno)
                                        }
                                        rascunhoAluno = null
                                        gravar()
                                        tela = Tela.INICIO
                                    }
                                },
                                aoExcluir = {
                                    val nome = d.alunos[editando].nome
                                    aviso = AvisoCartao(
                                        "Excluir aluno?",
                                        "O cadastro de $nome e o histórico de " +
                                            "pagamentos serão apagados.",
                                        acao = "Excluir",
                                        aoConfirmar = {
                                            if (!salvandoAluno && editando >= 0) {
                                                salvandoAluno = true
                                                d.alunos.removeAt(editando)
                                                rascunhoAluno = null
                                                editando = -1
                                                gravar(imediato = true)
                                                tela = Tela.INICIO
                                            }
                                        },
                                    )
                                },
                                aoAviso = { aviso = it },
                            )
                            Tela.HISTORICO -> TelaHistorico(
                                dados = d,
                                versao = versao,
                                topoPadding = alturaTopo,
                                listaState = historicoState,
                                aoVoltar = { tela = Tela.INICIO },
                            )
                            Tela.CONFIG -> TelaConfig(
                                dados = d,
                                topoPadding = alturaTopo,
                                scrollState = configScrollState,
                                rascunho = rascunhoConfig,
                                aoVoltar = { tela = Tela.INICIO },
                                aoSalvar = {
                                    gravar()
                                    // Salvar limpa o rascunho: o novo nasce
                                    // igual ao gravado e edicoes seguintes
                                    // continuam preservadas ao sair.
                                    rascunhoConfig = null
                                    prepararRascunhoConfig()
                                },
                                aoAviso = { aviso = it },
                            )
                        }
                    }
                    // Cabecalho fixo sobre a rolagem, desfoque de verdade
                    // como o backdrop-filter do antigo: a camada gravada
                    // da tela e redesenhada aqui com BlurEffect de 20 dp
                    // (RenderEffect, Android 12+) sob veu cinza claro a
                    // 72%. Abaixo do Android 12, so o veu de reserva a
                    // 92%, sem gravar camada nenhuma.
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .consumirToque()
                            .onGloballyPositioned { alturaTopoPx = it.size.height },
                    ) {
                        if (efeitoDesfoque != null) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        clip = true
                                        renderEffect = efeitoDesfoque
                                    }
                                    .drawWithContent {
                                        drawLayer(camadaConteudo)
                                    },
                            )
                        }
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(
                                    Fundo.copy(
                                        alpha = if (efeitoDesfoque != null) {
                                            0.72f
                                        } else {
                                            0.92f
                                        },
                                    ),
                                ),
                        )
                        Column(Modifier.statusBarsPadding()) {
                            TopoApp(
                                nomeUsuario = d.nomeUsuario,
                                aoMenu = { menuAberto = true },
                                aoEditarNome = { editandoNome = true },
                            )
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(corBordaTopo),
                            )
                        }
                    }
                }
            }
            if (tela == Tela.INICIO) {
                BotaoNovo(Modifier.align(Alignment.BottomEnd)) {
                    prepararRascunhoAluno(-1)
                    editando = -1
                    tela = Tela.FORM
                }
            }
            Gaveta(
                aberta = menuAberto,
                aoFechar = { menuAberto = false },
                aoConfig = {
                    prepararRascunhoConfig()
                    menuAberto = false
                    tela = Tela.CONFIG
                },
                aoExportar = {
                    // Como no antigo, exportar e importar nao fecham a
                    // gaveta: o aviso aparece por cima dela.
                    exportarBackup()
                },
                aoImportar = {
                    try {
                        importar.launch(arrayOf("application/json", "*/*"))
                    } catch (e: Exception) {
                        aviso = AvisoCartao(
                            "Não foi possível importar",
                            "Nenhum seletor de arquivos foi encontrado neste celular.",
                        )
                    }
                },
            )
            AnimatedVisibility(
                visible = editandoNome,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(220)),
            ) {
                CartaoEditarNome(
                    nomeAtual = d.nomeUsuario ?: "",
                    visivel = editandoNome,
                    aoFechar = { editandoNome = false },
                    aoSalvar = { nome ->
                        d.nomeUsuario = nome
                        gravar()
                        editandoNome = false
                    },
                )
            }
            if (primeiraVez) {
                PrimeiraVez(
                    expandindo = bemVindo != null,
                    aoContinuar = { nome, origem, tamanho ->
                        if (bemVindo != null) return@PrimeiraVez
                        d.nomeUsuario = nome
                        gravar()
                        origemBemVindo = origem
                        tamanhoBotaoBemVindo = tamanho
                        bemVindo = nome
                    },
                    aoAviso = { aviso = it },
                )
            }
            if (bemVindo != null) {
                BemVindo(
                    nome = bemVindo ?: "",
                    origem = origemBemVindo,
                    tamanhoBotao = tamanhoBotaoBemVindo,
                    aoEsconderPrimeiraVez = { primeiraVez = false },
                    aoTerminar = { bemVindo = null },
                )
            }
        }
        // Ultimo aviso retido para a saida animar fade mais subida
        // inversa, como o fecharAviso de 230 ms do antigo.
        var ultimoAviso by remember { mutableStateOf<AvisoCartao?>(null) }
        LaunchedEffect(aviso) { if (aviso != null) ultimoAviso = aviso }
        AnimatedVisibility(
            visible = aviso != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220)),
        ) {
            ultimoAviso?.let { a ->
                CartaoAviso(
                    aviso = a,
                    visivel = aviso != null,
                    aoFechar = { aviso = null },
                    aoDescartar = { descartarAviso() },
                    aoCompartilhar = { compartilharBackup() },
                )
            }
        }
        AnimatedVisibility(
            visible = abertura,
            exit = fadeOut(tween(350)),
        ) {
            Abertura()
        }
    }
}


fun abrirConfigNotificacoes(ctx: android.content.Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName),
        )
    } catch (e: Exception) {
        runCatching {
            ctx.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + ctx.packageName),
                ),
            )
        }
    }
}

fun abrirConfigAlarmeExato(ctx: android.content.Context) {
    try {
        ctx.startActivity(
            Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:" + ctx.packageName),
            ),
        )
    } catch (e: Exception) {
        runCatching {
            ctx.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM),
            )
        }.onFailure {
            runCatching {
                ctx.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + ctx.packageName),
                    ),
                )
            }
        }
    }
}

fun abrirWhats(ctx: android.content.Context, dados: Dados, a: Aluno): Boolean {
    val texto = mensagemCobranca(dados, a)
    val uri = Uri.parse(
        "https://wa.me/" + numeroWhats(a.whats) +
            "?text=" + Uri.encode(texto),
    )
    // WhatsApp direto quando instalado; sem ele, o link wa.me abre no
    // navegador ou em outro aplicativo que responda, e so entao avisa.
    return try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW, uri).setPackage("com.whatsapp"),
        )
        true
    } catch (e: Exception) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
            true
        } catch (e2: Exception) {
            false
        }
    }
}

fun salvarNosDownloads(ctx: android.content.Context, texto: String): Uri {
    if (Build.VERSION.SDK_INT >= 29) {
        val valores = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, "qualifica-backup.json")
            put(MediaStore.Downloads.MIME_TYPE, "application/json")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val resolver = ctx.contentResolver
        // Sobrescreve o backup anterior de mesmo nome, como o Cordova
        // fazia. Apagar e inserir de novo podia gerar
        // "qualifica-backup (1).json" se a exclusao fosse recusada.
        var existente: Uri? = null
        // So a raiz dos Downloads: backup de mesmo nome dentro de uma
        // subpasta nao e o nosso e nao pode ser sobrescrito.
        resolver.query(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Downloads._ID),
            "${MediaStore.Downloads.DISPLAY_NAME} = ? AND " +
                "${MediaStore.Downloads.RELATIVE_PATH} IN (?, ?)",
            arrayOf(
                "qualifica-backup.json",
                Environment.DIRECTORY_DOWNLOADS + "/",
                Environment.DIRECTORY_DOWNLOADS,
            ),
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                existente = Uri.withAppendedPath(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    cursor.getLong(0).toString(),
                )
            }
        }
        val uri = existente
            ?: resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
            ?: throw IllegalStateException("sem uri")
        resolver.openOutputStream(uri, "wt")?.use { it.write(texto.toByteArray()) }
            ?: throw IllegalStateException("sem saida")
        return uri
    }
    val arquivo = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "qualifica-backup.json",
    )
    arquivo.writeText(texto)
    return FileProvider.getUriForFile(ctx, "com.emery.qualifica.arquivos", arquivo)
}

@Composable
fun TextoQualifica(
    texto: String,
    tamanho: Int,
    peso: FontWeight = FontWeight.Normal,
    cor: Color = Marinho,
    modifier: Modifier = Modifier,
    alinhamento: TextAlign? = null,
    espacamento: Float = 0f,
    maxLinhas: Int = Int.MAX_VALUE,
    semCorte: Boolean = false,
) {
    Text(
        text = texto,
        modifier = modifier,
        softWrap = !semCorte,
        style = TextStyle(
            fontFamily = FonteInter,
            fontSize = tamanho.sp,
            fontWeight = peso,
            color = cor,
            letterSpacing = espacamento.sp,
            textAlign = alinhamento ?: TextAlign.Unspecified,
        ),
        maxLines = maxLinhas,
        overflow = if (semCorte) TextOverflow.Visible else TextOverflow.Ellipsis,
    )
}

@Composable
fun BotaoQualifica(
    texto: String,
    fundo: Color,
    corTexto: Color = Color.White,
    modifier: Modifier = Modifier,
    aoClicar: () -> Unit,
) {
    var apertado by remember { mutableStateOf(false) }
    val escala by animateFloatAsState(
        if (apertado) 0.98f else 1f,
        tween(120),
        label = "botao",
    )
    Box(
        modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick {
                    aoClicar()
                    true
                }
            }
            .focusable()
            .scale(escala)
            .clip(RoundedCornerShape(13.dp))
            .background(fundo)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        apertado = true
                        tryAwaitRelease()
                        apertado = false
                    },
                    onTap = { aoClicar() },
                )
            }
            .padding(vertical = 13.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        TextoQualifica(texto, 14, FontWeight.Bold, corTexto)
    }
}

@Composable
fun Abertura() {
    // Fiel ao Cordova: isotipo surge em 550 ms com leve overshoot,
    // logo completa aparece aos 250 ms subindo 10 dp, frase aos 380 ms.
    var entrou by remember { mutableStateOf(false) }
    var logoVisivel by remember { mutableStateOf(false) }
    var fraseVisivel by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entrou = true
        delay(250)
        logoVisivel = true
        delay(130)
        fraseVisivel = true
    }
    val surge = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f)
    val aparece = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
    val progresso by animateFloatAsState(
        if (entrou) 1f else 0f,
        tween(550, easing = surge),
        label = "abertura",
    )
    val alfaLogo by animateFloatAsState(
        if (logoVisivel) 1f else 0f,
        tween(500, easing = aparece),
        label = "logo",
    )
    val alfaFrase by animateFloatAsState(
        if (fraseVisivel) 1f else 0f,
        tween(450, easing = aparece),
        label = "frase",
    )
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.White).consumirToque()
            .clearAndSetSemantics { }
            .statusBarsPadding().navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
    // min(78vw, 300px) do antigo: widthIn depois de fillMaxWidth nao
    // limitava nada em tela larga.
    val larguraLogo = minOf(maxWidth * 0.78f, 300.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painterResource(R.drawable.logo_abertura),
            contentDescription = null,
            modifier = Modifier
                .width(larguraLogo)
                .offset(y = (14f * (1f - progresso)).dp)
                .scale(0.72f + 0.28f * progresso)
                .alpha(progresso.coerceIn(0f, 1f)),
            contentScale = ContentScale.FillWidth,
        )
        Image(
            painterResource(R.drawable.logo_completa),
            contentDescription = "Cursos Qualifica",
            modifier = Modifier
                .width(larguraLogo)
                .offset(y = (-16f + 10f * (1f - alfaLogo)).dp)
                .alpha(alfaLogo),
            contentScale = ContentScale.FillWidth,
        )
        TextoQualifica(
            "CONECTAR · ENSINAR · EVOLUIR",
            13,
            FontWeight.Bold,
            VerdeAzulado,
            Modifier.padding(top = 10.dp)
                .offset(y = (10f * (1f - alfaFrase)).dp).alpha(alfaFrase),
            espacamento = 1.8f,
        )
    }
    }
}

@Composable
fun TopoApp(nomeUsuario: String?, aoMenu: () -> Unit, aoEditarNome: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.logo_isotipo),
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.width(6.dp))
            Column {
                TextoQualifica(
                    "CURSOS",
                    11,
                    FontWeight.Bold,
                    CinzaTexto,
                    Modifier.padding(start = 2.dp),
                    espacamento = 3f,
                )
                TextoQualifica("Qualifica", 23, FontWeight.ExtraBold)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = "Menu"
                    }
                    .size(48.dp)
                    .pressionavel { aoMenu() }
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, Borda, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(3) {
                        Box(
                            Modifier.width(20.dp).height(3.dp)
                                .clip(RoundedCornerShape(99.dp)).background(Marinho),
                        )
                    }
                }
            }
        }
        // Lugar do Ola sempre reservado: cabecalho com a mesma altura
        // com ou sem nome, como o padding fixo do antigo. Sem nome, o
        // toque no lugar abre o cartao para definir.
        Box(
            Modifier
                .padding(top = 2.dp)
                .heightIn(min = 48.dp)
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = if (nomeUsuario.isNullOrEmpty()) {
                        "Definir seu nome"
                    } else {
                        "Olá, $nomeUsuario. Toque para editar seu nome"
                    }
                }
                .pressionavel { aoEditarNome() },
            contentAlignment = Alignment.CenterStart,
        ) {
            if (!nomeUsuario.isNullOrEmpty()) {
                TextoQualifica(
                    "Olá, $nomeUsuario",
                    14,
                    FontWeight.SemiBold,
                    CinzaTexto,
                    Modifier.clearAndSetSemantics { },
                    maxLinhas = 1,
                )
            }
        }
    }
}

@Composable
fun BotaoNovo(modifier: Modifier, aoClicar: () -> Unit) {
    var apertado by remember { mutableStateOf(false) }
    val escala by animateFloatAsState(
        if (apertado) 0.9f else 1f,
        tween(150),
        label = "novo",
    )
    // #novo:active do antigo: scale(.9) rotate(90deg).
    val giro by animateFloatAsState(
        if (apertado) 90f else 0f,
        tween(150),
        label = "giroNovo",
    )
    Box(
        modifier
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "Novo aluno"
                onClick {
                    aoClicar()
                    true
                }
            }
            .focusable()
            .imePadding()
            .navigationBarsPadding()
            .padding(end = 20.dp, bottom = 24.dp)
            .size(62.dp)
            .shadow(
                12.dp, RoundedCornerShape(20.dp), clip = false,
                ambientColor = Azul.copy(alpha = 0.45f),
                spotColor = Azul.copy(alpha = 0.45f),
            )
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
                rotationZ = giro
            }
            .clip(RoundedCornerShape(20.dp))
            .background(Azul)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        apertado = true
                        tryAwaitRelease()
                        apertado = false
                    },
                    onTap = { aoClicar() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        TextoQualifica(
            "+", 30, FontWeight.Normal, Color.White,
            Modifier.clearAndSetSemantics { },
        )
    }
}

@Composable
fun Campo(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    teclado: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
    linhas: Int = 1,
    foco: FocusRequester? = null,
) {
    val focoLocal = LocalFocusManager.current
    // Rotulo associado ao campo: TalkBack le rotulo e valor juntos,
    // sem parada separada no texto do rotulo.
    TextoQualifica(
        rotulo, 13, FontWeight.Bold, Color(0xFF334155),
        Modifier.clearAndSetSemantics { },
    )
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = rotulo }
            .padding(top = 6.dp, bottom = 15.dp)
            .then(if (foco != null) Modifier.focusRequester(foco) else Modifier),
        placeholder = {
            if (placeholder.isNotEmpty()) {
                TextoQualifica(placeholder, 16, cor = Color(0xFF94A3B8))
            }
        },
        singleLine = linhas == 1,
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            capitalization = when {
                linhas > 1 -> KeyboardCapitalization.Sentences
                teclado == KeyboardType.Text -> KeyboardCapitalization.Words
                else -> KeyboardCapitalization.None
            },
            imeAction = if (linhas == 1) ImeAction.Done else ImeAction.Default,
        ),
        keyboardActions = KeyboardActions(
            onDone = { focoLocal.clearFocus() },
        ),
        minLines = linhas,
        maxLines = if (linhas > 1) linhas else 1,
        shape = RoundedCornerShape(15.dp),
        textStyle = TextStyle(
            fontFamily = FonteInter,
            fontSize = 16.sp,
            color = Marinho,
            textAlign = TextAlign.Start,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Azul,
            unfocusedBorderColor = Color(0xFFE2E8F0),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = Azul,
        ),
    )
}

val RegexSemAcento = Regex("\\p{Mn}+")

fun semAcento(texto: String): String =
    Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
        .replace(RegexSemAcento, "")

// Dia digitado: vazio ou 0 vira 10, como o Number(...) || 10 antigo.
fun diaSalvar(texto: String): Int {
    val dia = texto.toIntOrNull() ?: 10
    return if (dia == 0) 10 else dia.coerceIn(1, 31)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TelaInicio(
    dados: Dados,
    versao: Int = 0,
    topoPadding: Dp,
    busca: String,
    aoBuscar: (String) -> Unit,
    filtro: String,
    aoFiltrar: (String) -> Unit,
    listaState: androidx.compose.foundation.lazy.LazyListState,
    aoHistorico: () -> Unit,
    aoCobrar: (Aluno) -> Unit,
    aoRecebi: (Aluno) -> Unit,
    aoDesfazer: (Aluno) -> Unit,
    aoEditar: (Int) -> Unit,
) {
    val hoje = LocalDate.now()
    // Resumo, status, filtro, ordenacao e busca sem acento so
    // recalculam quando dados, busca ou filtro mudam, nao a cada
    // recomposicao ou rolagem.
    val resumo = remember(dados, versao, hoje) { resumoMes(dados, hoje) }
    val buscaLimpa = remember(busca) { semAcento(busca) }
    val lista = remember(dados, versao, hoje, filtro, buscaLimpa) {
        val ordem = mapOf(
            TipoStatus.ATRASO to 0,
            TipoStatus.AVISO to 1,
            TipoStatus.FUTURO to 2,
            TipoStatus.OK to 3,
        )
        dados.alunos.mapIndexed { i, a ->
            Triple(a, i, status(a, hoje)) to
                semAcento(a.nome + " " + a.resp + " " + a.curso)
        }.filter { (item, textoBusca) ->
            (filtro == "todos" || filtro == item.third.tipo.name.lowercase()) &&
                textoBusca.contains(buscaLimpa)
        }.map { it.first }.sortedBy { ordem[it.third.tipo] }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
        // widthIn antes de preencher: teto de 560 dp de verdade.
        Modifier.widthIn(max = 560.dp).fillMaxSize().imePadding()
            .padding(horizontal = 18.dp),
        state = listaState,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = topoPadding + 14.dp,
            bottom = 110.dp,
        ),
    ) {
        item {
            // Cartao do mes, toque abre o historico.
            Box(
                Modifier
                    .subirAoEntrar()
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription =
                            "Recebido em " +
                                nomeMes(YearMonth.from(hoje)) + ": " +
                                fmtValor(resumo.recebido) + ". " +
                                "${resumo.pagos} de ${resumo.ativos} " +
                                "mensalidades recebidas. Esperado " +
                                fmtValor(resumo.esperado) + ", pendente " +
                                fmtValor(resumo.pendente) +
                                ". Toque para ver quem já pagou"
                    }
                    .pressionavel { aoHistorico() }
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(Marinho, Azul)),
                    )
                    .padding(22.dp),
            ) {
                // Anel verde-azulado no canto, como no atual.
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 34.dp, y = 54.dp)
                        .size(150.dp)
                        .border(26.dp, VerdeAzulado.copy(alpha = 0.35f), CircleShape),
                )
                Column(Modifier.clearAndSetSemantics { }) {
                    TextoQualifica(
                        "RECEBIDO EM " + nomeMes(YearMonth.from(hoje)).uppercase(),
                        12,
                        FontWeight.SemiBold,
                        Color(0xFFBFDBFE),
                        espacamento = 0.7f,
                    )
                    TextoQualifica(
                        fmtValor(resumo.recebido),
                        36,
                        FontWeight.ExtraBold,
                        Color.White,
                        Modifier.padding(top = 6.dp, bottom = 2.dp),
                    )
                    TextoQualifica(
                        "${resumo.pagos} de ${resumo.ativos} mensalidades recebidas",
                        13,
                        cor = Color(0xFFDBEAFE),
                    )
                    val fracao = if (resumo.esperado > 0) {
                        (resumo.recebido / resumo.esperado).toFloat()
                    } else {
                        0f
                    }
                    // Barra nasce de 0 e enche em 700 ms, como a
                    // transition de width do antigo.
                    val barra = remember { Animatable(0f) }
                    LaunchedEffect(fracao) {
                        barra.animateTo(
                            fracao.coerceIn(0f, 1f),
                            tween(700, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
                        )
                    }
                    val largura = barra.value
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(largura)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(VerdeAzulado),
                        )
                    }
                    Row(
                        Modifier.padding(top = 15.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ColunaResumo(
                            "ESPERADO",
                            fmtValor(resumo.esperado),
                            Modifier.weight(1.15f),
                        )
                        ColunaResumo(
                            "PENDENTE",
                            fmtValor(resumo.pendente),
                            Modifier.weight(1.15f),
                        )
                        ColunaResumo(
                            "VS " + nomeMes(YearMonth.from(hoje).minusMonths(1)).uppercase(),
                            resumo.comparativo,
                            Modifier.weight(0.7f),
                        )
                    }
                    TextoQualifica(
                        "Toque para ver quem já pagou ›",
                        12,
                        cor = Color(0xFFBFDBFE),
                        modifier = Modifier.padding(top = 13.dp),
                    )
                }
            }
            Row(
                Modifier.padding(top = 14.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Stat(resumo.atrasados, "Atrasados", Color(0xFFDC2626), Modifier.weight(1f), 0)
                Stat(resumo.vencemEm3Dias, "Vencem em até 3 dias", Color(0xFFD97706), Modifier.weight(1f), 70)
                Stat(resumo.pagos, "Pagos no mês", Color(0xFF0D9488), Modifier.weight(1f), 140)
            }
        }
        // Busca fixa ao rolar: o campo nao sai da composicao e o foco
        // e o teclado sobrevivem a rolagem da lista.
        stickyHeader {
            Box(
                Modifier.fillMaxWidth().background(Fundo)
                    .padding(vertical = 6.dp),
            ) {
                OutlinedTextField(
                    value = busca,
                    onValueChange = aoBuscar,
                    modifier = Modifier.fillMaxWidth()
                        .semantics { contentDescription = "Buscar aluno" },
                    placeholder = { TextoQualifica("Buscar aluno", 16, cor = Color(0xFF94A3B8)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = TextStyle(fontFamily = FonteInter, fontSize = 16.sp, color = Marinho, textAlign = TextAlign.Start),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Azul,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        cursorColor = Azul,
                    ),
                )
            }
        }
        item {
            Row(
                Modifier
                    .padding(top = 8.dp, bottom = 10.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip("Todos", filtro == "todos") { aoFiltrar("todos") }
                Chip("Vencidos", filtro == "atraso") { aoFiltrar("atraso") }
                Chip("Para vencer", filtro == "aviso") { aoFiltrar("aviso") }
                Chip("Pagos", filtro == "ok") { aoFiltrar("ok") }
            }
            if (lista.isEmpty()) {
                TextoQualifica(
                    "Nenhum aluno aqui ainda.\nToque em Novo aluno para cadastrar.",
                    14,
                    cor = Color(0xFF94A3B8),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 10.dp),
                    alinhamento = TextAlign.Center,
                )
            }
        }
        itemsIndexed(lista, key = { _, item -> item.second }) { idx, (a, i, s) ->
            CartaoAluno(
                aluno = a,
                status = s,
                atrasoAnimacao = atrasoCascata(idx),
                aoCobrar = { aoCobrar(a) },
                aoRecebi = { aoRecebi(a) },
                aoDesfazer = { aoDesfazer(a) },
                aoEditar = { aoEditar(i) },
            )
        }
    }
    }
}

@Composable
fun ColunaResumo(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        TextoQualifica(
            rotulo, 11, FontWeight.SemiBold, Color(0xFFBFDBFE),
            maxLinhas = 1, semCorte = true,
        )
        // Sem reticencias: valor com milhar nao corta.
        TextoQualifica(
            valor, 15, FontWeight.ExtraBold, Color.White,
            maxLinhas = 1, semCorte = true,
        )
    }
}

@Composable
fun Stat(numero: Int, rotulo: String, cor: Color, modifier: Modifier, atrasoMs: Int = 0) {
    Column(
        modifier
            .subirAoEntrar(atrasoMs)
            .semantics(mergeDescendants = true) {
                contentDescription = "$rotulo: $numero"
            }
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Borda, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        TextoQualifica(
            numero.toString(), 22, FontWeight.ExtraBold, cor,
            Modifier.clearAndSetSemantics { },
        )
        TextoQualifica(
            rotulo, 11, FontWeight.SemiBold, CinzaTexto,
            Modifier.clearAndSetSemantics { },
        )
    }
}

@Composable
fun Chip(texto: String, ativo: Boolean, aoClicar: () -> Unit) {
    // transition: all .22s do antigo, alvo de toque de 48 dp com o
    // visual do chip centrado dentro.
    val fundo by animateColorAsState(
        if (ativo) Marinho else Color.White, tween(220), label = "chipFundo",
    )
    val corTexto by animateColorAsState(
        if (ativo) Color.White else Color(0xFF475569), tween(220), label = "chipTexto",
    )
    val corBorda by animateColorAsState(
        if (ativo) Marinho else Color(0xFFE2E8F0), tween(220), label = "chipBorda",
    )
    Box(
        Modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                selected = ativo
            }
            .pressionavel { aoClicar() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(fundo)
                .border(1.dp, corBorda, RoundedCornerShape(99.dp))
                .padding(horizontal = 15.dp, vertical = 9.dp),
        ) {
            TextoQualifica(texto, 13, FontWeight.Bold, corTexto)
        }
    }
}

@Composable
fun CartaoAluno(
    aluno: Aluno,
    status: Status,
    atrasoAnimacao: Int,
    aoCobrar: () -> Unit,
    aoRecebi: () -> Unit,
    aoDesfazer: () -> Unit,
    aoEditar: () -> Unit,
) {
    // Atraso negativo: fora dos primeiros visiveis, entra direto.
    var entrou by remember { mutableStateOf(atrasoAnimacao < 0) }
    LaunchedEffect(Unit) {
        if (atrasoAnimacao > 0) delay(atrasoAnimacao.toLong())
        entrou = true
    }
    val curva = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
    val alfa by animateFloatAsState(
        if (entrou) 1f else 0f, tween(450, easing = curva), label = "aluno",
    )
    val sobe by animateFloatAsState(
        if (entrou) 0f else 16f, tween(450, easing = curva), label = "sobe",
    )
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .offset(y = sobe.dp)
            .alpha(alfa)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Borda, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xFFEFF6FF)),
                contentAlignment = Alignment.Center,
            ) {
                TextoQualifica(
                    iniciais(aluno.nome), 15, FontWeight.ExtraBold, Azul,
                    Modifier.clearAndSetSemantics { },
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                TextoQualifica(aluno.nome, 16, FontWeight.Bold, maxLinhas = 1)
                TextoQualifica(
                    aluno.curso + " · vence dia " + aluno.dia +
                        if (aluno.resp.isNotEmpty()) " · resp. " + aluno.resp else "",
                    12,
                    cor = CinzaTexto,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            Selo(status)
        }
        Row(
            Modifier.padding(top = 14.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (status.naoComecou) {
                // Ainda nao comecou: sem cobranca e sem Recebi antes do
                // primeiro vencimento, igual a fora de esperado, pendente
                // e avisos. So editar.
                BotaoQualifica(
                    "Editar",
                    Color(0xFFF1F5F9),
                    Marinho,
                    Modifier.weight(1f).fillMaxHeight(),
                ) { aoEditar() }
            } else if (status.tipo != TipoStatus.OK) {
                BotaoWhats(Modifier.weight(1.6f).fillMaxHeight()) { aoCobrar() }
                BotaoQualifica("Recebi", Azul, modifier = Modifier.weight(1f).fillMaxHeight()) { aoRecebi() }
            } else {
                BotaoQualifica(
                    "Desfazer pagamento",
                    Color(0xFFF1F5F9),
                    Marinho,
                    Modifier.weight(1f).fillMaxHeight(),
                ) { aoDesfazer() }
            }
            if (!status.naoComecou) {
                BotaoQualifica(
                    "Editar", Color(0xFFF1F5F9), Marinho,
                    Modifier.fillMaxHeight(),
                ) { aoEditar() }
            }
        }
    }
}

@Composable
fun Selo(status: Status) {
    val (fundo, cor) = when (status.tipo) {
        TipoStatus.ATRASO -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        TipoStatus.AVISO -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        TipoStatus.OK -> Color(0xFFCCFBF1) to Color(0xFF0F766E)
        TipoStatus.FUTURO -> Color(0xFFE0E7FF) to Color(0xFF3730A3)
    }
    // pop do antigo: scale(.7) e fade em 350 ms com overshoot,
    // de novo quando o status muda, como o render recriava o selo.
    var entrou by remember(status.texto) { mutableStateOf(false) }
    LaunchedEffect(status.texto) { entrou = true }
    val curvaPop = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.4f)
    val escalaSelo by animateFloatAsState(
        if (entrou) 1f else 0.7f, tween(350, easing = curvaPop), label = "seloEscala",
    )
    val alfaSelo by animateFloatAsState(
        if (entrou) 1f else 0f, tween(350, easing = curvaPop), label = "seloAlfa",
    )
    Box(
        Modifier
            .scale(escalaSelo)
            .alpha(alfaSelo)
            .clip(RoundedCornerShape(99.dp))
            .background(fundo)
            .padding(horizontal = 9.dp, vertical = 6.dp),
    ) {
        TextoQualifica(
            status.texto, 10, FontWeight.ExtraBold, cor,
            maxLinhas = 1, semCorte = true,
        )
    }
}

@Composable
fun BotaoWhats(modifier: Modifier, aoClicar: () -> Unit) {
    Box(
        modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .pressionavel { aoClicar() }
            .clip(RoundedCornerShape(13.dp))
            .background(VerdeWhats)
            .padding(vertical = 13.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconeWhats()
            Spacer(Modifier.width(9.dp))
            TextoQualifica("Enviar no WhatsApp", 14, FontWeight.Bold, Color.White)
        }
    }
}

@Composable
fun IconeWhats() {
    // Mesmo desenho do app antigo, nao um circulo generico.
    val caminho = remember {
        PathParser().parsePathString(
            "M12 2a10 10 0 0 0-8.6 15.1L2 22l5-1.3A10 10 0 1 0 12 2z" +
                "m5.2 14.2c-.2.6-1.3 1.2-1.8 1.2-.5.1-1 .2-3.4-.7" +
                "-2.9-1.2-4.7-4.1-4.9-4.3-.1-.2-1.1-1.5-1.1-2.9s.7-2 1-2.3" +
                "c.2-.3.5-.3.7-.3h.5c.2 0 .4 0 .6.5l.9 2.1c.1.2.1.4 0 .6" +
                "l-.4.6-.4.5c-.1.1-.3.3-.1.6.2.3.8 1.3 1.7 2.1" +
                " 1.2 1.1 2.2 1.4 2.5 1.6.3.1.5.1.7-.1l1-1.2" +
                "c.2-.3.4-.2.7-.1l2.1 1c.3.2.5.3.6.4 0 .1 0 .7-.2 1.1z",
        ).toPath()
    }
    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
        scale(size.width / 24f, Offset.Zero) {
            drawPath(caminho, Color.White)
        }
    }
}

@Composable
fun TelaForm(
    dados: Dados,
    topoPadding: Dp,
    scrollState: androidx.compose.foundation.ScrollState,
    editando: Int,
    rascunho: RascunhoAluno?,
    aoVoltar: () -> Unit,
    aoSalvar: (Aluno) -> Unit,
    aoExcluir: () -> Unit,
    aoAviso: (AvisoCartao) -> Unit,
) {
    val existente = dados.alunos.getOrNull(editando)
    // Campos ligados ao rascunho guardado fora da tela: sair e voltar
    // mantem o digitado, sem gravar sozinho. Reserva local so se o
    // toque que abriu a tela nao preparou o rascunho.
    val rascunhoEfetivo = rascunho ?: remember(editando) {
        RascunhoAluno(
            editando = editando,
            nome = existente?.nome ?: "",
            resp = existente?.resp ?: "",
            whats = existente?.whats ?: "",
            curso = existente?.curso ?: CURSO_BASICA,
            dia = (existente?.dia ?: 10).toString(),
            inicio = existente?.inicio?.ifEmpty { chaveMes(LocalDate.now()) }
                ?: chaveMes(LocalDate.now()),
        )
    }
    var nome by rascunhoEfetivo::nome
    var resp by rascunhoEfetivo::resp
    var whats by rascunhoEfetivo::whats
    var curso by rascunhoEfetivo::curso
    var dia by rascunhoEfetivo::dia
    var inicio by rascunhoEfetivo::inicio
    var cursoAberto by remember { mutableStateOf(false) }
    var inicioAberto by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = topoPadding + 22.dp, bottom = 22.dp),
    ) {
        TextoQualifica(
            if (editando >= 0) "Editar aluno" else "Novo aluno",
            19,
            FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 18.dp),
        )
        Campo("Nome do aluno", nome, { nome = it })
        Campo("Responsável (se houver)", resp, { resp = it })
        Campo(
            "WhatsApp com DDD",
            whats,
            { whats = it },
            KeyboardType.Phone,
            "(91) 99999-9999",
        )
        TextoQualifica("Curso", 13, FontWeight.Bold, Color(0xFF334155))
        Box(Modifier.padding(top = 6.dp, bottom = 15.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = "Curso: $curso"
                    }
                    .pressionavel { cursoAberto = true }
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(15.dp))
                    .padding(15.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextoQualifica(curso, 16, modifier = Modifier.weight(1f))
                    TextoQualifica("▾", 16, cor = CinzaTexto)
                }
            }
            DropdownMenu(
                expanded = cursoAberto,
                onDismissRequest = { cursoAberto = false },
                containerColor = Color.White,
            ) {
                (if (curso in CURSOS) CURSOS else listOf(curso) + CURSOS).forEach { c ->
                    DropdownMenuItem(
                        text = {
                            TextoQualifica(
                                c,
                                16,
                                if (c == curso) FontWeight.ExtraBold else FontWeight.Normal,
                                if (c == curso) Azul else Marinho,
                            )
                        },
                        onClick = {
                            curso = c
                            cursoAberto = false
                        },
                    )
                }
            }
        }
        Campo(
            "Dia do vencimento",
            dia,
            { dia = it.filter { ch -> ch.isDigit() }.take(2) },
            KeyboardType.Number,
        )
        TextoQualifica("Primeiro vencimento", 13, FontWeight.Bold, Color(0xFF334155))
        val mesesInicio = remember(inicio) {
            val base = YearMonth.now().minusMonths(12)
            val lista = (0..24).map { base.plusMonths(it.toLong()) }
            val selecionado = runCatching { YearMonth.parse(inicio) }.getOrNull()
            if (selecionado != null && selecionado !in lista) {
                (lista + selecionado).sorted()
            } else {
                lista
            }
        }
        // Menu abre ja rolado ate o mes selecionado, com um de contexto.
        val densidadeMes = LocalDensity.current
        val estadoMeses = remember(inicio, mesesInicio) {
            val indice = mesesInicio.indexOfFirst { chaveMes(it) == inicio }
            val alturaItemPx = with(densidadeMes) { 48.dp.roundToPx() }
            ScrollState(initial = (indice - 1).coerceAtLeast(0) * alturaItemPx)
        }
        val mesInicio = runCatching { YearMonth.parse(inicio) }.getOrNull()
        Box(Modifier.padding(top = 6.dp, bottom = 4.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = "Primeiro vencimento: " +
                            (mesInicio?.let {
                                nomeMes(it) + " de " + it.year
                            } ?: inicio)
                    }
                    .pressionavel { inicioAberto = true }
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(15.dp))
                    .padding(15.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextoQualifica(
                        mesInicio?.let {
                            nomeMes(it).replaceFirstChar { ch -> ch.uppercase() } +
                                " de " + it.year
                        } ?: inicio,
                        16,
                        modifier = Modifier.weight(1f),
                    )
                    TextoQualifica("▾", 16, cor = CinzaTexto)
                }
            }
            DropdownMenu(
                expanded = inicioAberto,
                onDismissRequest = { inicioAberto = false },
                scrollState = estadoMeses,
                containerColor = Color.White,
            ) {
                for (mes in mesesInicio) {
                    DropdownMenuItem(
                        text = {
                            TextoQualifica(
                                nomeMes(mes).replaceFirstChar { it.uppercase() } +
                                    " de " + mes.year,
                                16,
                                if (chaveMes(mes) == inicio) {
                                    FontWeight.ExtraBold
                                } else {
                                    FontWeight.Normal
                                },
                                if (chaveMes(mes) == inicio) Azul else Marinho,
                            )
                        },
                        onClick = {
                            inicio = chaveMes(mes)
                            inicioAberto = false
                        },
                    )
                }
            }
        }
        TextoQualifica(
            "Mês em que a primeira mensalidade vence. Se o aluno entrou perto " +
                "do dia escolhido, deixe para o mês seguinte.",
            12,
            cor = Color(0xFF94A3B8),
            modifier = Modifier.padding(top = 8.dp),
        )
        Row(
            Modifier.padding(top = 16.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BotaoQualifica("Voltar", Color(0xFFF1F5F9), Marinho, Modifier.weight(1f).fillMaxHeight()) {
                aoVoltar()
            }
            BotaoQualifica("Salvar aluno", Azul, modifier = Modifier.weight(2f).fillMaxHeight()) {
                val aluno = Aluno(
                    nome = nome.trim(),
                    resp = resp.trim(),
                    whats = whats.trim(),
                    curso = curso,
                    dia = diaSalvar(dia),
                    inicio = inicio.ifEmpty { chaveMes(LocalDate.now()) },
                    pagos = existente?.pagos ?: mutableMapOf(),
                )
                if (aluno.nome.isEmpty() ||
                    aluno.whats.filter { it.isDigit() }.length < 10
                ) {
                    aoAviso(
                        AvisoCartao(
                            "Falta um dado",
                            "Preencha o nome e o WhatsApp com DDD para salvar o aluno.",
                        ),
                    )
                } else {
                    aoSalvar(aluno)
                }
            }
        }
        if (editando >= 0) {
            BotaoQualifica(
                "Excluir aluno",
                Color(0xFFF1F5F9),
                Color(0xFFB91C1C),
                Modifier.fillMaxWidth().padding(top = 10.dp),
            ) { aoExcluir() }
        }
        Spacer(Modifier.height(24.dp))
    }
    }
}

@Composable
fun TelaHistorico(
    dados: Dados,
    versao: Int = 0,
    topoPadding: Dp,
    listaState: androidx.compose.foundation.lazy.LazyListState,
    aoVoltar: () -> Unit,
) {
    var desloc by remember { mutableIntStateOf(0) }
    val mes = YearMonth.now().plusMonths(desloc.toLong())
    val chave = chaveMes(mes)
    val pagos = remember(dados, versao, chave) {
        dados.alunos.filter { pagoNoMes(it, chave) }
            .sortedByDescending { it.pagos[chave] }
            .map { a ->
                val pagoEm = runCatching {
                    Instant.parse(a.pagos[chave])
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                }.getOrDefault("")
                Triple(a, valorDoAluno(dados, a), pagoEm)
            }
    }
    val total = remember(pagos) { pagos.sumOf { it.second } }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LaunchedEffect(desloc) { listaState.scrollToItem(0) }
    Column(
        Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = topoPadding),
    ) {
        TextoQualifica(
            "Pagamentos de " + nomeMes(mes),
            19,
            FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 22.dp, bottom = 18.dp),
        )
        Row(
            Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BotaoSeta("‹", true, "Mês anterior") { desloc -= 1 }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TextoQualifica(
                    nomeMes(mes).replaceFirstChar { it.uppercase() } + " de " + mes.year,
                    18,
                    FontWeight.ExtraBold,
                )
                TextoQualifica(
                    "${pagos.size} pagamento${if (pagos.size == 1) "" else "s"} · " +
                        fmtValor(total),
                    13,
                    cor = CinzaTexto,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            BotaoSeta("›", desloc < 0, "Próximo mês") {
                desloc = minOf(0, desloc + 1)
            }
        }
        LazyColumn(
            Modifier.weight(1f),
            state = listaState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp),
        ) {
            if (pagos.isEmpty()) {
                item {
                    TextoQualifica(
                        "Nenhum pagamento registrado neste mês.",
                        14,
                        cor = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        alinhamento = TextAlign.Center,
                    )
                }
            }
            itemsIndexed(pagos, key = { indice, item -> indice to item.first.nome }) { _, (a, valor, pagoEm) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, Borda, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                            .background(Color(0xFFEFF6FF)),
                        contentAlignment = Alignment.Center,
                    ) {
                        TextoQualifica(
                            iniciais(a.nome), 15, FontWeight.ExtraBold, Azul,
                            Modifier.clearAndSetSemantics { },
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        TextoQualifica(a.nome, 16, FontWeight.Bold, maxLinhas = 1)
                        TextoQualifica(
                            a.curso + " · pago em " + pagoEm,
                            12,
                            cor = CinzaTexto,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                    TextoQualifica(
                        fmtValor(valor),
                        16,
                        FontWeight.ExtraBold,
                        Color(0xFF0D9488),
                    )
                }
            }
        }
        BotaoQualifica(
            "Voltar",
            Color(0xFFF1F5F9),
            Marinho,
            Modifier.fillMaxWidth().padding(bottom = 24.dp),
        ) { aoVoltar() }
    }
    }
}

@Composable
fun BotaoSeta(
    texto: String,
    ativa: Boolean,
    descricao: String,
    aoClicar: () -> Unit,
) {
    Box(
        Modifier
            .size(52.dp)
            .alpha(if (ativa) 1f else 0.35f)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = descricao
            }
            .pressionavel(habilitado = ativa) { aoClicar() }
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center,
    ) {
        TextoQualifica(
            texto, 24, FontWeight.Bold,
            Modifier.clearAndSetSemantics { },
        )
    }
}

@Composable
fun TelaConfig(
    dados: Dados,
    topoPadding: Dp,
    scrollState: androidx.compose.foundation.ScrollState,
    rascunho: RascunhoConfig?,
    aoVoltar: () -> Unit,
    aoSalvar: () -> Unit,
    aoAviso: (AvisoCartao) -> Unit,
) {
    val rascunhoEfetivo = rascunho ?: remember {
        RascunhoConfig(
            valorBasica = formatarValorCampo(dados.valores[CURSO_BASICA] ?: 150.0),
            valorAvancada = formatarValorCampo(dados.valores[CURSO_AVANCADA] ?: 200.0),
            msgAntes = dados.msgAntes,
            msgHoje = dados.msgHoje,
            msgDepois = dados.msgDepois,
        )
    }
    var valorBasica by rascunhoEfetivo::valorBasica
    var valorAvancada by rascunhoEfetivo::valorAvancada
    var msgAntes by rascunhoEfetivo::msgAntes
    var msgHoje by rascunhoEfetivo::msgHoje
    var msgDepois by rascunhoEfetivo::msgDepois
    var ultimoSalvarConfig by remember { mutableStateOf(0L) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(scrollState)
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = topoPadding + 22.dp, bottom = 22.dp),
    ) {
        TextoQualifica(
            "Mensalidade e mensagem",
            19,
            FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 18.dp),
        )
        Campo(
            "Informática Básica (R$)",
            valorBasica,
            { valorBasica = it },
            KeyboardType.Decimal,
        )
        Campo(
            "Informática Básica e Avançada (R$)",
            valorAvancada,
            { valorAvancada = it },
            KeyboardType.Decimal,
        )
        Campo("Mensagem antes do vencimento", msgAntes, { msgAntes = it }, linhas = 4)
        Campo("Mensagem no dia do vencimento", msgHoje, { msgHoje = it }, linhas = 4)
        Campo("Mensagem depois do vencimento", msgDepois, { msgDepois = it }, linhas = 4)
        TextoQualifica(
            "Use {nome}, {valor}, {vencimento} e {dias}. O aplicativo escolhe " +
                "a mensagem certa sozinho, conforme o dia. A mensagem abre pronta " +
                "no WhatsApp do aluno ou responsável, é só conferir e enviar.",
            13,
            cor = CinzaTexto,
        )
        Row(
            Modifier.padding(top = 16.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BotaoQualifica("Voltar", Color(0xFFF1F5F9), Marinho, Modifier.weight(1f).fillMaxHeight()) {
                aoVoltar()
            }
            BotaoQualifica("Salvar", Azul, modifier = Modifier.weight(2f).fillMaxHeight()) {
                val agoraSalvar = System.currentTimeMillis()
                if (agoraSalvar - ultimoSalvarConfig < 600) {
                    return@BotaoQualifica
                }
                ultimoSalvarConfig = agoraSalvar
                dados.valores[CURSO_BASICA] =
                    parseValor(valorBasica).takeIf { it > 0 }
                        ?: dados.valores[CURSO_BASICA] ?: 150.0
                dados.valores[CURSO_AVANCADA] =
                    parseValor(valorAvancada).takeIf { it > 0 }
                        ?: dados.valores[CURSO_AVANCADA] ?: 200.0
                // Mensagem vazia nao salva: volta a padrao e o campo
                // mostra o que realmente ficou salvo.
                dados.msgAntes = msgAntes.ifBlank { MSG_ANTES_PADRAO }
                dados.msgHoje = msgHoje.ifBlank { MSG_HOJE_PADRAO }
                dados.msgDepois = msgDepois.ifBlank { MSG_DEPOIS_PADRAO }
                msgAntes = dados.msgAntes
                msgHoje = dados.msgHoje
                msgDepois = dados.msgDepois
                // Campo invalido mantem o valor anterior, igual ao
                // antigo: mostra o valor que realmente ficou salvo.
                valorBasica = formatarValorCampo(dados.valores[CURSO_BASICA] ?: 150.0)
                valorAvancada = formatarValorCampo(dados.valores[CURSO_AVANCADA] ?: 200.0)
                aoSalvar()
                aoAviso(
                    AvisoCartao(
                        "Tudo salvo",
                        "Os valores e as mensagens foram atualizados.",
                    ),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
    }
}

fun formatarValorCampo(v: Double): String =
    if (v == v.roundToInt().toDouble()) v.roundToInt().toString()
    else String.format(Locale.US, "%.2f", v).replace(".", ",")

@Composable
fun Gaveta(
    aberta: Boolean,
    aoFechar: () -> Unit,
    aoConfig: () -> Unit,
    aoExportar: () -> Unit,
    aoImportar: () -> Unit,
) {
    val focoPrimeiroItem = remember { FocusRequester() }
    LaunchedEffect(aberta) {
        if (aberta) {
            delay(350)
            runCatching { focoPrimeiroItem.requestFocus() }
        }
    }
    AnimatedVisibility(
        visible = aberta,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(250)),
    ) {
        // Veu consome o toque ate o fim da saida; so fecha se aberta.
        Box(
            Modifier
                .fillMaxSize()
                .background(Marinho.copy(alpha = 0.45f))
                .pointerInput(aberta) {
                    detectTapGestures(onTap = { if (aberta) aoFechar() })
                }
                .consumirToque(),
        )
    }
    AnimatedVisibility(
        visible = aberta,
        enter = slideInHorizontally(tween(300, easing = CubicBezierEasing(0.32f, 0.72f, 0.24f, 1f))) { it },
        exit = slideOutHorizontally(tween(300, easing = CubicBezierEasing(0.32f, 0.72f, 0.24f, 1f))) { it },
        modifier = Modifier.fillMaxSize(),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            // min(86vw, 320px) do antigo.
            val larguraGaveta = minOf(maxWidth * 0.86f, 320.dp)
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(larguraGaveta)
                    .shadow(
                        24.dp, RectangleShape, clip = false,
                        ambientColor = Marinho.copy(alpha = 0.18f),
                        spotColor = Marinho.copy(alpha = 0.18f),
                    )
                    .background(Color.White)
                    .consumirToque()
                    .semantics { paneTitle = "Menu" }
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            ) {
                Row(
                    Modifier.padding(bottom = 26.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painterResource(R.drawable.logo_isotipo),
                        contentDescription = null,
                        modifier = Modifier.size(38.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        TextoQualifica(
                            "CURSOS",
                            11,
                            FontWeight.Bold,
                            CinzaTexto,
                            espacamento = 3f,
                        )
                        TextoQualifica("Qualifica", 20, FontWeight.ExtraBold)
                    }
                }
                ItemMenu("R$", "Mensalidade e mensagem", "Valores por curso e texto de cobrança", aberta, aoConfig, focoPrimeiroItem)
                ItemMenu("↓", "Exportar backup", "Salvar os alunos em um arquivo", aberta, aoExportar)
                ItemMenu("↑", "Importar backup", "Recuperar alunos de um arquivo", aberta, aoImportar)
                TextoQualifica(
                    "Os dados ficam salvos neste celular. Faça backup de vez em " +
                        "quando para não perder os cadastros.",
                    12,
                    cor = Color(0xFF94A3B8),
                    modifier = Modifier.padding(top = 22.dp),
                )
            }
        }
    }
}

@Composable
fun ItemMenu(
    icone: String,
    titulo: String,
    detalhe: String,
    ativa: Boolean,
    aoClicar: () -> Unit,
    foco: FocusRequester? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .semantics(mergeDescendants = true) { role = Role.Button }
            .then(if (foco != null) Modifier.focusRequester(foco) else Modifier)
            .pressionavel(habilitado = ativa) { aoClicar() }
            .clip(RoundedCornerShape(16.dp))
            .background(Fundo)
            .border(1.dp, Color(0xFFEEF2F7), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
                .background(Color(0xFFEFF6FF)),
            contentAlignment = Alignment.Center,
        ) {
            TextoQualifica(
                icone, 19, FontWeight.ExtraBold, Azul,
                Modifier.clearAndSetSemantics { },
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            TextoQualifica(titulo, 16, FontWeight.SemiBold)
            TextoQualifica(
                detalhe,
                12,
                FontWeight.Medium,
                CinzaTexto,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
fun CartaoAviso(
    aviso: AvisoCartao,
    visivel: Boolean = true,
    aoFechar: () -> Unit,
    aoDescartar: () -> Unit,
    aoCompartilhar: () -> Unit,
) {
    val focoPrimario = remember { FocusRequester() }
    LaunchedEffect(visivel) {
        if (visivel) {
            delay(350)
            runCatching { focoPrimario.requestFocus() }
        }
    }
    // Fade do veu em 220 ms e cartao subindo 24 dp em 250 ms,
    // entrada e saida, como no antigo.
    val subida by animateFloatAsState(
        if (visivel) 0f else 24f,
        tween(250, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "avisoSubida",
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A).copy(alpha = 0.45f))
            .pointerInput(visivel) {
                detectTapGestures(onTap = { if (visivel) aoDescartar() })
            }
            .consumirToque(),
    )
    Box(Modifier.fillMaxSize().navigationBarsPadding().imePadding(), contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(16.dp)
                .offset(y = subida.dp)
                .shadow(
                    18.dp, RoundedCornerShape(20.dp), clip = false,
                    ambientColor = Color(0xFF0F172A).copy(alpha = 0.28f),
                    spotColor = Color(0xFF0F172A).copy(alpha = 0.28f),
                )
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .semantics {
                    paneTitle = aviso.titulo
                    liveRegion = LiveRegionMode.Polite
                }
                .consumirToque()
                .padding(22.dp),
        ) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEFF6FF)),
                contentAlignment = Alignment.Center,
            ) {
                TextoQualifica(
                    "Q", 22, FontWeight.ExtraBold, Azul,
                    Modifier.clearAndSetSemantics { },
                )
            }
            Spacer(Modifier.height(12.dp))
            TextoQualifica(aviso.titulo, 17, FontWeight.ExtraBold)
            TextoQualifica(
                aviso.texto,
                14,
                cor = Color(0xFF475569),
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            )
            Row(
                Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (aviso.compartilhar) {
                    BotaoQualifica(
                        "Compartilhar",
                        VerdeWhats,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .focusRequester(focoPrimario),
                    ) { if (visivel) aoCompartilhar() }
                    BotaoQualifica(
                        "Fechar",
                        Color(0xFFF1F5F9),
                        Marinho,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    ) { if (visivel) aoFechar() }
                } else if (aviso.acao != null) {
                    BotaoQualifica(
                        aviso.acao,
                        Azul,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .focusRequester(focoPrimario),
                    ) {
                        if (visivel) {
                            aoFechar()
                            aviso.aoConfirmar?.invoke()
                        }
                    }
                    BotaoQualifica(
                        "Cancelar",
                        Color(0xFFF1F5F9),
                        Marinho,
                        modifier = Modifier.weight(1f),
                    ) { if (visivel) aoDescartar() }
                } else {
                    BotaoQualifica(
                        "Entendi",
                        Azul,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .focusRequester(focoPrimario),
                    ) { if (visivel) aoFechar() }
                }
            }
        }
    }
}

@Composable
fun CartaoEditarNome(
    nomeAtual: String,
    visivel: Boolean = true,
    aoFechar: () -> Unit,
    aoSalvar: (String) -> Unit,
) {
    var nome by remember { mutableStateOf(nomeAtual) }
    val foco = remember { FocusRequester() }
    val focoLocalNome = LocalFocusManager.current
    LaunchedEffect(visivel) {
        if (visivel) {
            delay(250)
            runCatching { foco.requestFocus() }
        }
    }
    val subida by animateFloatAsState(
        if (visivel) 0f else 24f,
        tween(250, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "nomeSubida",
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Marinho.copy(alpha = 0.45f))
            .pointerInput(visivel) {
                detectTapGestures(onTap = { if (visivel) aoFechar() })
            }
            .consumirToque(),
    )
    Box(Modifier.fillMaxSize().navigationBarsPadding().imePadding(), contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp)
                .offset(y = subida.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .semantics {
                    paneTitle = "Seu nome"
                    liveRegion = LiveRegionMode.Polite
                }
                .consumirToque()
                .padding(24.dp),
        ) {
            TextoQualifica("Seu nome", 20, FontWeight.ExtraBold)
            TextoQualifica(
                "É assim que o aplicativo vai te receber.",
                14,
                cor = CinzaTexto,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
            )
            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                modifier = Modifier.fillMaxWidth().focusRequester(foco)
                    .semantics { contentDescription = "Seu nome" },
                placeholder = { TextoQualifica("Seu nome", 16, cor = Color(0xFF94A3B8)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (nome.trim().isNotEmpty()) aoSalvar(nome.trim())
                    },
                ),
                shape = RoundedCornerShape(15.dp),
                textStyle = TextStyle(fontFamily = FonteInter, fontSize = 16.sp, color = Marinho, textAlign = TextAlign.Start),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Azul,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = Azul,
                ),
            )
            Row(
                Modifier.padding(top = 16.dp).height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BotaoQualifica(
                    "Cancelar", Color(0xFFF1F5F9), Marinho,
                    Modifier.weight(1f).fillMaxHeight(),
                ) {
                    focoLocalNome.clearFocus()
                    aoFechar()
                }
                BotaoQualifica("Salvar", Azul, modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (nome.trim().isNotEmpty()) {
                        focoLocalNome.clearFocus()
                        aoSalvar(nome.trim())
                    }
                }
            }
        }
    }
}

@Composable
fun PrimeiraVez(
    expandindo: Boolean,
    aoContinuar: (String, Offset, IntSize) -> Unit,
    aoAviso: (AvisoCartao) -> Unit,
) {
    var nome by remember { mutableStateOf("") }
    var origemBotao by remember { mutableStateOf(Offset.Zero) }
    var tamanhoBotao by remember { mutableStateOf(IntSize.Zero) }
    val focoPrimeiraVez = LocalFocusManager.current
    // Isotipo surge como na abertura: 550 ms com leve overshoot.
    var isotipoEntrou by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isotipoEntrou = true }
    val surgeIsotipo by animateFloatAsState(
        if (isotipoEntrou) 1f else 0f,
        tween(550, easing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f)),
        label = "isotipoPrimeiraVez",
    )
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .semantics { paneTitle = "Como você se chama?" }
            .consumirToque()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painterResource(R.drawable.logo_isotipo),
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = 22.dp)
                .size(76.dp)
                .offset(y = (14f * (1f - surgeIsotipo)).dp)
                .scale(0.72f + 0.28f * surgeIsotipo)
                .alpha(surgeIsotipo.coerceIn(0f, 1f)),
            contentScale = ContentScale.Fit,
        )
        TextoQualifica("Como você se chama?", 26, FontWeight.ExtraBold)
        TextoQualifica(
            "É só para o aplicativo te receber pelo nome. Fica salvo neste celular.",
            15,
            cor = CinzaTexto,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            alinhamento = TextAlign.Center,
        )
        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth()
                .semantics { contentDescription = "Seu nome" },
            placeholder = { TextoQualifica("Seu nome", 18, cor = Color(0xFF94A3B8)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    val n = nome.trim()
                    if (n.isEmpty()) {
                        aoAviso(
                            AvisoCartao(
                                "Como você se chama?",
                                "Digite seu nome para continuar.",
                            ),
                        )
                    } else {
                        focoPrimeiraVez.clearFocus()
                        aoContinuar(n, origemBotao, tamanhoBotao)
                    }
                },
            ),
            shape = RoundedCornerShape(15.dp),
            textStyle = TextStyle(
                fontFamily = FonteInter,
                fontSize = 18.sp,
                color = Marinho,
                textAlign = TextAlign.Start,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Azul,
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Azul,
            ),
        )
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier
                .alpha(if (expandindo) 0f else 1f)
                .onGloballyPositioned {
                    origemBotao = it.positionInRoot()
                    tamanhoBotao = it.size
                }
                .pressionavel(habilitado = !expandindo) {
                    val n = nome.trim()
                    if (n.isEmpty()) {
                        aoAviso(
                            AvisoCartao(
                                "Como você se chama?",
                                "Digite seu nome para continuar.",
                            ),
                        )
                    } else {
                        focoPrimeiraVez.clearFocus()
                        aoContinuar(n, origemBotao, tamanhoBotao)
                    }
                }
                .clip(RoundedCornerShape(12.dp))
                .background(Azul)
                .padding(horizontal = 30.dp, vertical = 13.dp),
        ) {
            TextoQualifica("Continuar", 15, FontWeight.Bold, Color.White)
        }
    }
}

// Geometria da expansao do Bem-vindo, igual ao Cordova: o retangulo
// nasce no botao Continuar (raio 12) e abre ate a tela inteira (raio 0)
// em 620 ms com cubic-bezier(.2,0,0,1).
fun retanguloExpansao(
    progresso: Float,
    origem: Offset,
    tamanhoBotao: IntSize,
    larguraTela: Float,
    alturaTela: Float,
): Pair<Rect, Float> {
    val p = progresso.coerceIn(0f, 1f)
    fun interpolar(de: Float, para: Float) = de + (para - de) * p
    val retangulo = Rect(
        left = interpolar(origem.x, 0f),
        top = interpolar(origem.y, 0f),
        right = interpolar(origem.x + tamanhoBotao.width, larguraTela),
        bottom = interpolar(origem.y + tamanhoBotao.height, alturaTela),
    )
    return retangulo to interpolar(12f, 0f)
}

@Composable
fun BemVindo(
    nome: String,
    origem: Offset,
    tamanhoBotao: IntSize,
    aoEsconderPrimeiraVez: () -> Unit,
    aoTerminar: () -> Unit,
) {
    // Tempos do antigo: expansao 620 ms a partir do botao, titulo e nome
    // entram aos 580 ms (nome com atraso de 420 ms), quadrados sobem,
    // saida em fade de 400 ms comecando 2,1 s depois do texto.
    val expansao = remember { Animatable(0f) }
    var textoVisivel by remember { mutableStateOf(false) }
    var nomeVisivel by remember { mutableStateOf(false) }
    var saindo by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        expansao.animateTo(1f, tween(620, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)))
    }
    LaunchedEffect(Unit) {
        delay(580)
        textoVisivel = true
        delay(420)
        nomeVisivel = true
        delay(1680)
        aoEsconderPrimeiraVez()
        saindo = true
        delay(420)
        aoTerminar()
    }
    val alfaTitulo by animateFloatAsState(
        if (textoVisivel) 1f else 0f,
        tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "titulo",
    )
    val alfaNome by animateFloatAsState(
        if (nomeVisivel) 1f else 0f,
        tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "nome",
    )
    val alfaSaida by animateFloatAsState(
        if (saindo) 0f else 1f,
        tween(400),
        label = "saidaBemVindo",
    )
    val densidade = LocalDensity.current
    BoxWithConstraints(
        Modifier.fillMaxSize().consumirToque().alpha(alfaSaida)
            .semantics(mergeDescendants = true) {
                paneTitle = "Bem-vindo"
                liveRegion = LiveRegionMode.Polite
                contentDescription = "Bem-vindo, $nome"
            },
    ) {
        val larguraPx = with(densidade) { maxWidth.toPx() }
        val alturaPx = with(densidade) { maxHeight.toPx() }
        val (retangulo, raioPx) = retanguloExpansao(
            expansao.value,
            origem,
            tamanhoBotao,
            larguraPx,
            alturaPx,
        )
        Box(
            Modifier
                .offset(
                    x = with(densidade) { retangulo.left.toDp() },
                    y = with(densidade) { retangulo.top.toDp() },
                )
                .size(
                    width = with(densidade) { retangulo.width.toDp() },
                    height = with(densidade) { retangulo.height.toDp() },
                )
                .clip(RoundedCornerShape(with(densidade) { raioPx.toDp() }))
                .background(
                    Brush.linearGradient(
                        0f to Marinho,
                        0.7f to Azul,
                        start = Offset.Zero,
                        end = Offset(retangulo.width * 0.36f, retangulo.height),
                    ),
                ),
        ) {
            // Anel verde-azulado no canto, como no atual.
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 70.dp, y = 70.dp)
                    .size(230.dp)
                    .border(34.dp, VerdeAzulado.copy(alpha = 0.20f), CircleShape),
            )
            if (textoVisivel) QuadradosSubindo()
        }
        if (textoVisivel) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                TextoQualifica(
                    "BEM-VINDO",
                    15,
                    FontWeight.Bold,
                    Color(0xFFBFDBFE),
                    Modifier
                        .offset(y = (16f * (1f - alfaTitulo)).dp)
                        .alpha(alfaTitulo),
                    espacamento = 3.3f,
                )
                TextoQualifica(
                    nome,
                    36,
                    FontWeight.ExtraBold,
                    Color.White,
                    Modifier
                        .padding(top = 10.dp)
                        .offset(y = (16f * (1f - alfaNome)).dp)
                        .alpha(alfaNome),
                )
            }
        }
    }
}

@Composable
fun QuadradosSubindo() {
    // Igual ao antigo: 14 quadrados em posicao, tamanho, cor, atraso,
    // duracao e giro aleatorios, subindo 75% da altura da tela.
    data class Quadrado(
        val esquerdaPct: Float,
        val tamanho: Float,
        val verde: Boolean,
        val atrasoMs: Long,
        val duracaoMs: Int,
        val giro: Float,
    )
    val quadrados = remember {
        List(14) {
            Quadrado(
                esquerdaPct = 4f + Random.nextFloat() * 92f,
                tamanho = 6f + Random.nextFloat() * 13f,
                verde = Random.nextFloat() < 0.55f,
                atrasoMs = 380L + (Random.nextFloat() * 650f).toLong(),
                duracaoMs = 1900 + (Random.nextFloat() * 900f).toInt(),
                giro = Random.nextFloat() * 160f - 80f,
            )
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        quadrados.forEach { q ->
            val progresso = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(q.atrasoMs)
                progresso.animateTo(
                    1f,
                    tween(q.duracaoMs, easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)),
                )
            }
            val p = progresso.value
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .offset(
                        x = maxWidth * (q.esquerdaPct / 100f),
                        y = -maxHeight * 0.75f * p,
                    )
                    .size(q.tamanho.dp)
                    .alpha(
                        when {
                            p < 0.18f -> p / 0.18f * 0.95f
                            else -> (1f - p) / 0.82f * 0.95f
                        },
                    )
                    .background(
                        if (q.verde) {
                            VerdeAzulado
                        } else {
                            Color(0xFFBFDBFE).copy(alpha = 0.85f)
                        },
                    )
                    .graphicsLayer { rotationZ = p * q.giro },
            )
        }
    }
}
