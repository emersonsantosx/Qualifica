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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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

// Bloqueio de verdade por cima das telas: consome na passada
// inicial, antes dos botoes filhos e irmaos abaixo. O
// consumirToque comum roda na passada principal, depois dos
// filhos, e nao impedia o clique: a transicao de tela isolava so
// semantica e foco, e o toque duplo em Voltar caia no botao +.
fun Modifier.bloquearToque(): Modifier = this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent(PointerEventPass.Initial).changes
                .forEach { it.consume() }
        }
    }
}

// Teclado e barra de navegacao sem duplicar: o inset do teclado ja
// inclui a area da barra, somar os dois levantava cartao e botao +
// uma barra inteira acima do teclado. Uniao pega o maior dos dois.
@Composable
fun Modifier.paddingTecladoENavegacao(): Modifier =
    windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))

// Pressao igual ao button:active do antigo: encolhe para 0,98 em
// 120 ms, sem ripple. Vai antes de clip/background na cadeia para
// encolher o botao inteiro, nao so o conteudo. O clickable ja e
// acionavel por teclado (Enter, Espaco e centro do D-pad) e ja e
// focavel; focusable() extra criaria uma segunda parada de foco.
// O foco de teclado ganha anel azul desenhado por cima do fundo,
// porque o fundo do chamador vem depois na cadeia e cobriria uma
// borda comum.
@Composable
fun Modifier.pressionavel(
    habilitado: Boolean = true,
    escalaPressionado: Float = 0.98f,
    raioAnelDp: Int = 13,
    corAnel: Color = Azul,
    aoClicar: () -> Unit,
): Modifier {
    val interacao = remember { MutableInteractionSource() }
    val pressionado by interacao.collectIsPressedAsState()
    val focado by interacao.collectIsFocusedAsState()
    val escala = animateFloatAsState(
        if (pressionado && habilitado) escalaPressionado else 1f,
        tween(120),
        label = "pressao",
    )
    return this
        .graphicsLayer {
            scaleX = escala.value
            scaleY = escala.value
        }
        .clickable(
            interactionSource = interacao,
            indication = null,
            enabled = habilitado,
            role = Role.Button,
        ) { aoClicar() }
        .drawWithContent {
            drawContent()
            if (focado && habilitado) {
                val larguraAnel = 2.dp.toPx()
                drawRoundRect(
                    color = corAnel,
                    topLeft = Offset(larguraAnel / 2, larguraAnel / 2),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - larguraAnel,
                        size.height - larguraAnel,
                    ),
                    cornerRadius = CornerRadius(
                        raioAnelDp.dp.toPx(),
                        raioAnelDp.dp.toPx(),
                    ),
                    style = Stroke(width = larguraAnel),
                )
            }
        }
}

// Camada modal aberta isola o fundo: TalkBack nao le nem alcanca o
// que esta atras (clearAndSetSemantics) e o foco de teclado nao
// entra no fundo (focusProperties com canFocus desligado vale
// para o grupo inteiro). Sem modal, nenhum dos dois entra na cadeia.
// Servico de acessibilidade ativo (TalkBack, acesso por interruptor):
// so entao o foco programatico entra no modal e o aviso nao some
// sozinho. Para o toque comum, focar o primeiro item desenhava o
// anel azul de foco na gaveta e no cartao sem o usuario pedir.
fun acessibilidadeAtiva(ctx: android.content.Context): Boolean =
    (ctx.getSystemService(
        android.content.Context.ACCESSIBILITY_SERVICE,
    ) as? android.view.accessibility.AccessibilityManager)?.isEnabled == true

fun Modifier.isolarFundoModal(ativo: Boolean): Modifier =
    if (ativo) {
        this.clearAndSetSemantics { }
            .focusProperties { canFocus = false }
    } else {
        this
    }

// Quem ja entrou nesta sessao nao repete a animacao ao rolar de
// volta ou ao voltar de outra tela: o item sai da composicao na
// rolagem e o remember sozinho esqueceria. Chave por elemento
// (hero, estatistica, aluno, selo); processo novo anima de novo.
private val jaEntrouNaSessao = mutableSetOf<String>()

// Subida com fade do antigo (@keyframes subir): 16 dp, cubic-bezier
// (.2,.8,.3,1). Hero e estatisticas 500 ms em cascata, cartoes 450.
@Composable
fun Modifier.subirAoEntrar(
    atrasoMs: Int = 0,
    duracaoMs: Int = 500,
    chave: String? = null,
): Modifier {
    // Chaveado pela chave: trocar de mes no historico reusa a
    // composicao da linha e, sem chave, a animacao do mes novo nao
    // acontecia nem era registrada. Animatable novo nasce no
    // inicio; animateFloatAsState herdaria o valor final e so
    // daria um mergulho curto em vez da subida.
    val jaViu = chave != null && chave in jaEntrouNaSessao
    val alfa = remember(chave) { Animatable(if (jaViu) 1f else 0f) }
    val sobe = remember(chave) { Animatable(if (jaViu) 0f else 16f) }
    LaunchedEffect(chave) {
        if (!jaViu) {
            if (atrasoMs > 0) delay(atrasoMs.toLong())
            // Registra ao iniciar: rolar para longe no meio e voltar
            // nao repete a subida.
            if (chave != null) jaEntrouNaSessao.add(chave)
            val curva = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
            launch { alfa.animateTo(1f, tween(duracaoMs, easing = curva)) }
            sobe.animateTo(0f, tween(duracaoMs, easing = curva))
        }
    }
    // Estado lido na fase de desenho: a cascata nao recompoe o
    // cartao a cada quadro, so redesenha a camada.
    return this.graphicsLayer {
        alpha = alfa.value
        translationY = sobe.value.dp.toPx()
    }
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
            // Esquema claro na identidade: menus e campos do Material
            // herdam o azul do Qualifica, nao o roxo padrao.
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Azul,
                    onPrimary = Color.White,
                    secondary = VerdeAzulado,
                    onSecondary = Color.White,
                    background = Fundo,
                    onBackground = Marinho,
                    surface = Color.White,
                    onSurface = Marinho,
                    error = Color(0xFFB91C1C),
                ),
            ) {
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

// Migracao pendente guardada em chave propria do mesmo arquivo
// "migracao" que o Store usa para "concluida"/"recuperacaoHttps":
// quem le so aquelas chaves nao e afetado, e "pendente" nao colide
// com nenhuma existente.
private fun prefsMigracao(ctx: android.content.Context) =
    ctx.getSharedPreferences("migracao", android.content.Context.MODE_PRIVATE)

// Leitura antiga falhou ou estourou o tempo: fica pendente entre
// aberturas. Usar o app (definir nome, gravar arquivo vazio) nao
// encerra a pendencia; so leitura antiga confirmada, adocao dos
// alunos antigos ou importacao de backup encerram.
fun migracaoPendente(ctx: android.content.Context): Boolean =
    prefsMigracao(ctx).getBoolean("pendente", false)

fun marcarMigracaoPendente(ctx: android.content.Context, pendente: Boolean) {
    prefsMigracao(ctx).edit().putBoolean("pendente", pendente).commit()
}

// Recuperacao uma vez de quem ja gravou vazio usa a API do Store:
// deveTentarRecuperacaoHttps()/marcarRecuperacaoHttpsFeita(), e a
// leitura e o migrarDoCordova, que ja tenta https://localhost/ e
// file:// e so confirma vazio com as duas origens vazias.

// Instante gravado pode vir com fuso (OffsetDateTime) ou em UTC
// (Instant): ordenacao e exibicao passam pelo instante de verdade,
// nao pela comparacao do texto.
fun parseInstante(texto: String?): Instant? {
    if (texto.isNullOrBlank()) return null
    return runCatching { Instant.parse(texto) }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(texto).toInstant() }.getOrNull()
}

@OptIn(ExperimentalComposeUiApi::class)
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
    var avisoId by remember { mutableIntStateOf(0) }
    var avisoEmSaida by remember { mutableStateOf(false) }
    var nomeAberturaId by remember { mutableIntStateOf(0) }
    // Transicao de tela bloqueia toque/foco/TalkBack das duas telas
    // por 350 ms: toque duplo em Voltar nao cai em Recebi da tela
    // que entra, nem Salvar da que sai alcanca o teclado.
    var transicaoTela by remember { mutableStateOf(false) }
    var primeiraTela by remember { mutableStateOf(true) }
    LaunchedEffect(tela) {
        if (primeiraTela) {
            primeiraTela = false
        } else {
            transicaoTela = true
            delay(350)
            transicaoTela = false
        }
    }
    // Identidade de cada abertura de tela: reabrir durante a saida
    // da transicao nao reaproveita a composicao anterior (o
    // formulario congelado de um aluno nao pode virar o de outro).
    var formAberturaId by remember { mutableIntStateOf(0) }
    var historicoAberturaId by remember { mutableIntStateOf(0) }
    var configAberturaId by remember { mutableIntStateOf(0) }
    var menuEmSaida by remember { mutableStateOf(false) }
    var menuJaAbriu by remember { mutableStateOf(false) }
    var nomeEmSaida by remember { mutableStateOf(false) }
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
    // Ultimo estado confirmado no disco: mutacao que nao grava
    // (disco cheio, teto) volta para ele, memoria e disco nao
    // divergem mostrando PAGO que some ao fechar.
    var ultimoGravadoJson by remember { mutableStateOf<String?>(null) }
    // Fila unica de gravacao fora da thread da tela: gravar,
    // importar e exportar esperam a fila em vez de uma escrita
    // atrasada passar por cima do backup recem-importado.
    val filaGravacao = remember { Mutex() }
    var gravacoesPendentes by remember { mutableIntStateOf(0) }
    var geracaoGravacao by remember { mutableIntStateOf(0) }
    // Estado da permissao no ultimo retorno: voltar ao aplicativo
    // sem nada mudar nao reagenda centenas de alarmes de novo.
    var permissaoNotifAnterior by remember {
        mutableStateOf<Boolean?>(null)
    }
    var exatoAnterior by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(dados) {
        ultimoGravadoJson = dados?.let { dadosParaJson(it) }
    }
    // Virada de meia-noite com o app aberto: status e resumo nao
    // ficam no mes de ontem ate interagir.
    LaunchedEffect(Unit) {
        while (true) {
            val agora = java.time.LocalDateTime.now()
            val proxima = agora.toLocalDate().plusDays(1).atStartOfDay()
            delay(
                java.time.Duration.between(agora, proxima).toMillis() +
                    1000,
            )
            versao++
        }
    }
    var tempoEsgotadoAbertura by remember { mutableStateOf(false) }
    var buscaInicio by remember { mutableStateOf("") }
    var filtroInicio by remember { mutableStateOf("todos") }
    val listaInicioState = rememberLazyListState()
    val formScrollState = rememberScrollState()
    val configScrollState = rememberScrollState()
    val historicoState = rememberLazyListState()
    val chipsInicioState = rememberScrollState()
    var ultimaAcaoAluno by remember { mutableStateOf(0L) }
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
            // saturate(180%) blur(20px) do antigo: so o desfoque
            // deixava as cores atras do cabecalho apagadas.
            val desfoque = android.graphics.RenderEffect.createBlurEffect(
                raio,
                raio,
                android.graphics.Shader.TileMode.CLAMP,
            )
            val matriz = android.graphics.ColorMatrix().apply {
                setSaturation(1.8f)
            }
            val saturacao =
                android.graphics.RenderEffect.createColorFilterEffect(
                    android.graphics.ColorMatrixColorFilter(matriz),
                )
            android.graphics.RenderEffect
                .createChainEffect(saturacao, desfoque)
                .asComposeRenderEffect()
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
    // Estado, nao valor delegado: lido so no desenho da borda,
    // o fade de 250 ms nao recompoe o aplicativo inteiro.
    val corBordaTopo = animateColorAsState(
        if (rolou) Marinho.copy(alpha = 0.08f) else Color.Transparent,
        tween(250),
        label = "bordaTopo",
    )
    // Sobre o degrade marinho do Bem-vindo, icones escuros das
    // barras somem: enquanto ele esta na tela, as barras viram
    // claras (icones brancos) e voltam ao sair, sem corte seco no
    // resto da interface clara.
    val visaoAtual = LocalView.current
    // So vira quando a expansao ja cobre as barras: no comeco o
    // fundo ainda e o branco da primeira vez e icone branco
    // sumiria do mesmo jeito.
    var barrasClaras by remember { mutableStateOf(false) }
    LaunchedEffect(bemVindo) {
        if (bemVindo != null) {
            delay(450)
            barrasClaras = true
        } else {
            barrasClaras = false
        }
    }
    SideEffect {
        val janela = (ctx as? ComponentActivity)?.window
        if (janela != null) {
            val controle = WindowCompat.getInsetsController(
                janela,
                visaoAtual,
            )
            controle.isAppearanceLightStatusBars = !barrasClaras
            controle.isAppearanceLightNavigationBars = !barrasClaras
        }
    }
    val foco = LocalFocusManager.current
    val densidade = LocalDensity.current
    val insetsTeclado = WindowInsets.ime
    val tecladoAberto by remember(densidade, insetsTeclado) {
        derivedStateOf { insetsTeclado.getBottom(densidade) > 0 }
    }

    // Aviso novo substitui o anterior SEM chamar o aoDescartar dele:
    // substituicao nao e recusa do usuario (cartao de permissao
    // trocado pelo aviso de importacao nao pode gravar recusa que
    // ninguem deu). Recusa so no Cancelar/voltar explicitos.
    fun mostrarAviso(novo: AvisoCartao) {
        avisoId++
        aviso = novo
    }

    fun abrirEditarNome() {
        nomeAberturaId++
        editandoNome = true
    }

    // Gravar nunca derruba o app e nao roda na thread da tela:
    // retrato serializado na hora, escrita em IO na fila unica,
    // sucesso so anunciado no retorno. Falha vira cartao e
    // restaura o ultimo estado do disco, se nenhuma gravacao
    // mais nova entrou depois. Gravar com migracao pendente nao
    // a encerra: o arquivo criado na sessao nao prova que a
    // leitura antiga foi feita.
    suspend fun aguardarGravacoes() {
        while (gravacoesPendentes > 0) delay(50)
    }

    fun gravar(
        imediato: Boolean = false,
        aoSucesso: (() -> Unit)? = null,
    ): Boolean {
        val d = dados ?: return false
        val retrato = dadosParaJson(d)
        val geracao = ++geracaoGravacao
        gravacoesPendentes++
        versao++
        escopo.launch {
            try {
                filaGravacao.withLock {
                    val sucesso = withContext(Dispatchers.IO) {
                        try {
                            val copia = dadosDeJson(retrato)
                                ?: throw IllegalStateException(
                                    "dados fora do padrao",
                                )
                            gravarDados(ctx, copia, imediato)
                            true
                        } catch (e: Exception) {
                            false
                        }
                    }
                    if (sucesso) {
                        ultimoGravadoJson = retrato
                        aoSucesso?.invoke()
                    } else if (geracao == geracaoGravacao) {
                        // Restaura o ultimo estado do disco: a
                        // mutacao que falhou nao fica na tela nem
                        // entra numa gravacao posterior bem-sucedida
                        // sem o usuario saber.
                        val reserva = ultimoGravadoJson
                            ?: withContext(Dispatchers.IO) {
                                carregarDados(ctx)
                                    ?.let { dadosParaJson(it) }
                            }
                        reserva?.let { dadosDeJson(it) }
                            ?.let { dados = it }
                        versao++
                        mostrarAviso(
                            AvisoCartao(
                                "Não foi possível salvar",
                                "Não foi possível gravar neste " +
                                    "celular. Confira o espaço " +
                                    "livre e tente de novo.",
                            ),
                        )
                    }
                }
            } finally {
                gravacoesPendentes--
            }
        }
        return true
    }

    // Trava curta contra toque duplo e contra o segundo toque cair
    // em outro cartao depois que a lista reordena (Recebi, Desfazer
    // e WhatsApp compartilham a mesma janela).
    fun travaAcaoAluno(): Boolean {
        val agora = System.currentTimeMillis()
        if (agora - ultimaAcaoAluno < 700) return false
        ultimaAcaoAluno = agora
        return true
    }

    // Editar durante a importacao seria sobrescrito quando ela
    // termina: bloqueia com aviso em vez de perder a edicao.
    fun podeEditar(): Boolean {
        if (!importando) return true
        mostrarAviso(
            AvisoCartao(
                "Importação em andamento",
                "Aguarde o backup terminar de importar para editar.",
            ),
        )
        return false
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

    // Adota os alunos antigos so se os atuais continuam sem
    // alunos na hora da resposta; nome atual fica se o antigo
    // nao tem nome. Grava antes de trocar a tela e de anunciar:
    // "alunos recuperados" sem gravar sumia ao fechar. O retorno
    // diz se adotou e se a busca pode encerrar; antigo que ja e
    // o aluno adotado nao avisa nem encerra a busca.
    fun adotarAntigos(
        antigos: Dados,
        descartados: Int,
        confirmado: Boolean,
        aoTerminar: (adotou: Boolean, encerrarBusca: Boolean) -> Unit,
    ) {
        val atuais = dados
        if (atuais != null && atuais.alunos.isNotEmpty()) {
            if (antigosJaAdotados(atuais, antigos)) {
                aoTerminar(false, false)
                return
            }
            mostrarAviso(
                AvisoCartao(
                    "Alunos antigos encontrados",
                    "Havia alunos salvos da versão antiga, mas este " +
                        "aplicativo já tem alunos cadastrados, então " +
                        "nada foi sobrescrito. Se precisar deles, " +
                        "importe um backup pelo menu.",
                ),
            )
            aoTerminar(false, true)
            return
        }
        if (antigos.nomeUsuario.isNullOrEmpty()) {
            antigos.nomeUsuario = atuais?.nomeUsuario
        }
        escopo.launch {
            aguardarGravacoes()
            gravacoesPendentes++
            val gravou = try {
                filaGravacao.withLock {
                    withContext(Dispatchers.IO) {
                        try {
                            gravarDados(
                                ctx, antigos, imediato = true,
                            )
                            true
                        } catch (e: Exception) {
                            false
                        }
                    }
                }
            } finally {
                gravacoesPendentes--
            }
            if (!gravou) {
                marcarMigracaoPendente(ctx, true)
                mostrarAviso(
                    AvisoCartao(
                        "Recuperação pendente",
                        "Os alunos da versão antiga foram " +
                            "encontrados, mas não foi possível " +
                            "gravá-los neste celular. Confira o " +
                            "espaço livre; o aplicativo tenta de " +
                            "novo na próxima abertura.",
                    ),
                )
                aoTerminar(false, false)
                return@launch
            }
            dados = antigos
            ultimoGravadoJson = dadosParaJson(antigos)
            marcarMigracaoConcluida(ctx)
            marcarMigracaoPendente(ctx, !confirmado)
            marcarRecuperacaoHttpsFeita(ctx)
            versao++
            mostrarAviso(
                AvisoCartao(
                    "Alunos recuperados",
                    if (descartados > 0) {
                        "Os alunos da versão antiga voltaram para o " +
                            "aplicativo. $descartados cadastro(s) " +
                            "antigo(s) incompleto(s) ficaram de " +
                            "fora; confira a lista."
                    } else {
                        "Os alunos da versão antiga voltaram " +
                            "para o aplicativo."
                    },
                ),
            )
            aoTerminar(true, true)
        }
    }

    // Tentativa de recuperacao sem segurar a abertura: roda por
    // tras com o app ja aberto nos dados atuais. O migrarDoCordova
    // le https://localhost/ e file:// e so confirma vazio com as
    // duas origens vazias. Confirmado encerra pendencia e a
    // recuperacao unica; falha mantem as duas para a proxima
    // abertura e avisa uma vez.
    fun tentarRecuperarAntigos(avisarFalha: Boolean) {
        // Importar backup enquanto a leitura antiga roda encerra a
        // pendencia e a recuperacao: a resposta tardia nao pode
        // adotar alunos antigos por cima do backup importado nem
        // reabrir a pendencia que a importacao ja resolveu.
        val pendenteNoInicio = migracaoPendente(ctx)
        val recuperacaoFeitaNoInicio = recuperacaoHttpsFeita(ctx)
        migrarDoCordova(ctx) { migrado, confirmado, descartados ->
            // Importacao/exportacao em andamento: a resposta tardia
            // nao adota antigos por cima do backup recem-importado.
            if (importando || exportando) return@migrarDoCordova
            if ((pendenteNoInicio && !migracaoPendente(ctx)) ||
                (!recuperacaoFeitaNoInicio && recuperacaoHttpsFeita(ctx))
            ) {
                return@migrarDoCordova
            }
            when {
                migrado != null && migrado.alunos.isNotEmpty() -> {
                    adotarAntigos(
                        migrado, descartados, confirmado,
                    ) { adotou, encerrarBusca ->
                        if (!encerrarBusca) {
                            // Antigos ja adotados ou gravacao que
                            // falhou: nao avisa de novo nem encerra
                            // a busca, a origem principal pode
                            // ainda ter aluno que nao veio.
                            return@adotarAntigos
                        }
                        marcarRecuperacaoHttpsFeita(ctx)
                        if (!adotou) {
                            // Ja havia alunos atuais e o aviso
                            // explicou que nada foi sobrescrito:
                            // decisao tomada, nao repete a busca
                            // nem o aviso a cada abertura.
                            marcarMigracaoPendente(ctx, false)
                            marcarMigracaoConcluida(ctx)
                        } else if (!confirmado) {
                            // Alunos vieram da origem reserva
                            // porque a principal falhou: usa os
                            // achados, mas a pendencia fica para
                            // tentar a principal na proxima
                            // abertura.
                            marcarMigracaoPendente(ctx, true)
                        }
                    }
                }
                confirmado -> {
                    marcarMigracaoPendente(ctx, false)
                    marcarMigracaoConcluida(ctx)
                    marcarRecuperacaoHttpsFeita(ctx)
                }
                else -> {
                    marcarMigracaoPendente(ctx, true)
                    if (avisarFalha) {
                        mostrarAviso(
                            AvisoCartao(
                                "Recuperação pendente",
                                "Ainda não foi possível ler os alunos " +
                                    "da versão antiga. O aplicativo " +
                                    "tenta de novo na próxima abertura; " +
                                    "se você tem um backup, importe " +
                                    "pelo menu.",
                            ),
                        )
                    }
                }
            }
        }
    }

    // Carga inicial: arquivo proprio, senao migracao do Cordova, senao novo.
    // Arquivo existente so encerra a migracao se nao ha pendencia nem
    // recuperacao por fazer: arquivo vazio criado numa sessao em que
    // a leitura antiga falhou nao vira perda definitiva. Com alunos
    // atuais, nada antigo sobrescreve e a pendencia se encerra.
    LaunchedEffect(Unit) {
        // Carregar e reagendar fora da thread da tela: arquivo
        // grande e centenas de alarmes nao seguram a abertura.
        val salvo = withContext(Dispatchers.IO) {
            carregarDados(ctx).also { carregado ->
                if (carregado != null) {
                    agendarAvisos(ctx, carregado)
                }
            }
        }
        if (salvo != null) {
            dados = salvo
            if (ultimosDescartadosCarga > 0) {
                mostrarAviso(AvisoCartao(
                    "Alguns cadastros não foram lidos",
                    "$ultimosDescartadosCarga cadastro(s) salvo(s) " +
                        "neste celular não puderam ser lidos e ficaram " +
                        "fora da lista. Confira os alunos ou importe " +
                        "um backup pelo menu.",
                ))
            }
            if (migracaoPendente(ctx) ||
                deveTentarRecuperacaoHttps(ctx) ||
                !migracaoConcluida(ctx)
            ) {
                // Pendencia ou recuperacao por fazer tenta por tras,
                // mesmo ja havendo aluno cadastrado nesta versao:
                // cadastrar um aluno novo depois de uma leitura antiga
                // que falhou nao pode encerrar a busca pelos antigos
                // em silencio. Achando alunos antigos com atuais na
                // tela, nada e sobrescrito e o aviso explica.
                tentarRecuperarAntigos(
                    avisarFalha = salvo.alunos.isEmpty(),
                )
            }
        } else if (migracaoConcluida(ctx) && !migracaoPendente(ctx)) {
            // Ja migrou um dia e o arquivo atual sumiu ou corrompeu:
            // comeca vazio sem ressuscitar os dados antigos do Cordova.
            // A copia corrompida, se houve, fica guardada no aparelho.
            dados = Dados()
            mostrarAviso(AvisoCartao(
                "Dados não encontrados",
                "Não foi possível ler os dados salvos neste celular. " +
                    "Se você tem um backup, importe pelo menu para recuperar os alunos.",
            ))
            if (deveTentarRecuperacaoHttps(ctx)) {
                tentarRecuperarAntigos(avisarFalha = false)
            }
        } else {
            migrarDoCordova(ctx) { migrado, confirmado, descartados ->
                // Se o tempo da abertura esgotou e a sessao ja comecou
                // vazia, a resposta tardia nao sobrescreve o uso atual;
                // a migracao nao foi encerrada e tenta na proxima vez.
                if (tempoEsgotadoAbertura) return@migrarDoCordova
                val d = migrado ?: Dados()
                dados = d
                escopo.launch {
                    aguardarGravacoes()
                    if (tempoEsgotadoAbertura) return@launch
                    if (!confirmado) {
                        // Leitura antiga falhou: nao grava vazio por
                        // cima nem encerra a migracao, fica pendente
                        // e avisa. Os alunos achados mesmo assim
                        // ganham aviso agendado nesta sessao.
                        marcarMigracaoPendente(ctx, true)
                        withContext(Dispatchers.IO) {
                            agendarAvisos(ctx, d)
                        }
                        mostrarAviso(
                            AvisoCartao(
                                "Recuperação pendente",
                                "Ainda não foi possível ler os alunos " +
                                    "da versão antiga. O aplicativo " +
                                    "tenta de novo na próxima abertura; " +
                                    "se você tem um backup, importe " +
                                    "pelo menu.",
                            ),
                        )
                        return@launch
                    }
                    // Confirmado ja cobre as duas origens: vazio so
                    // confirma com https://localhost/ e file://
                    // vazias, entao pode encerrar migracao e a
                    // recuperacao unica de uma vez. Grava e agenda
                    // os avisos em IO, antes de anunciar descarte.
                    gravacoesPendentes++
                    val gravou = try {
                        filaGravacao.withLock {
                            withContext(Dispatchers.IO) {
                                try {
                                    gravarDados(
                                        ctx, d, imediato = true,
                                    )
                                    true
                                } catch (e: Exception) {
                                    false
                                }
                            }
                        }
                    } finally {
                        gravacoesPendentes--
                    }
                    if (gravou) {
                        ultimoGravadoJson = dadosParaJson(d)
                        marcarMigracaoPendente(ctx, false)
                        marcarMigracaoConcluida(ctx)
                        marcarRecuperacaoHttpsFeita(ctx)
                    } else {
                        marcarMigracaoPendente(ctx, true)
                        withContext(Dispatchers.IO) {
                            agendarAvisos(ctx, d)
                        }
                    }
                    if (descartados > 0) {
                        val quantos = if (descartados == 1) {
                            "1 cadastro antigo incompleto"
                        } else {
                            "$descartados cadastros antigos incompletos"
                        }
                        mostrarAviso(AvisoCartao(
                            "Alguns cadastros ficaram de fora",
                            "Não foi possível trazer $quantos. " +
                                "Os demais alunos já estão no aplicativo. " +
                                "Confira a lista e cadastre de novo quem faltar.",
                        ))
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
            // Tempo esgotado nao encerra a migracao: pendente para a
            // proxima abertura, mesmo usando o app nesta sessao.
            marcarMigracaoPendente(ctx, true)
            dados = Dados()
            mostrarAviso(AvisoCartao(
                "Dados não encontrados",
                "Não foi possível ler os dados salvos neste celular. " +
                    "Se você tem um backup, importe pelo menu para recuperar os alunos.",
            ))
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
            // Com servico de acessibilidade ativo (TalkBack, acesso
            // por interruptor), aviso nao some sozinho antes de ser
            // lido ou alcancado: fica ate fechar na mao.
            if (acessibilidadeAtiva(ctx)) {
                return@LaunchedEffect
            }
            delay(a.segundos * 1000L)
            if (aviso === a) aviso = null
        }
    }
    // Saida do aviso em andamento: voltar nesse intervalo e
    // consumido aqui, nao fecha a gaveta atras do cartao.
    LaunchedEffect(aviso) {
        if (aviso == null && avisoId > 0) {
            avisoEmSaida = true
            delay(300)
            avisoEmSaida = false
        }
    }
    // Gaveta e cartao de nome saindo tambem isolam o fundo ate o
    // fim da animacao, igual ao aviso: TalkBack e teclado nao
    // alcancam a tela de baixo com a camada ainda visivel.
    LaunchedEffect(menuAberto) {
        if (menuAberto) {
            menuJaAbriu = true
            menuEmSaida = false
        } else if (menuJaAbriu) {
            menuEmSaida = true
            delay(300)
            menuEmSaida = false
        }
    }
    LaunchedEffect(editandoNome) {
        if (!editandoNome && nomeAberturaId > 0) {
            nomeEmSaida = true
            delay(250)
            nomeEmSaida = false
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
            dados?.let { atuais ->
                escopo.launch {
                    withContext(Dispatchers.IO) {
                        agendarAvisos(ctx, atuais)
                    }
                }
            }
        } else {
            marcarPermissaoRecusada(ctx, "notificacao")
        }
        revisaoPermissao++
    }
    // Voltou das configuracoes ou de outro aplicativo: so
    // reagenda se a permissao mudou ou ficou pendencia gravada.
    // Reagendar centenas de alarmes a cada retorno, na thread da
    // tela e sem conferir a permissao, travava a volta ao app.
    LaunchedEffect(retornoConfig) {
        val permitida = notificacoesPermitidas(ctx)
        val exato = podeAlarmeExato(ctx)
        val mudou = permissaoNotifAnterior != null &&
            (permitida != permissaoNotifAnterior ||
                exato != exatoAnterior)
        permissaoNotifAnterior = permitida
        exatoAnterior = exato
        fun reagendarEmIo() {
            dados?.let { atuais ->
                escopo.launch {
                    withContext(Dispatchers.IO) {
                        agendarAvisos(ctx, atuais)
                    }
                }
            }
        }
        // Conceder notificacao fora do fluxo do cartao
        // (configuracoes do sistema com o app vivo) reagenda e
        // mostra o lembrete perdido, sem duplicar (jaAvisados
        // protege). Sem mudanca e sem pendencia, nada reagenda.
        if (retornoConfig > 0 && permitida &&
            (mudou || reagendamentoPendente(ctx))
        ) {
            reagendarEmIo()
        }
        if (aguardandoExato) {
            aguardandoExato = false
            if (exato) {
                if (permitida) reagendarEmIo()
            } else {
                marcarPermissaoRecusada(ctx, "alarmeExato")
            }
        }
        if (aguardandoNotifConfig) {
            aguardandoNotifConfig = false
            // Permissao concedida com canal bloqueado continua
            // sem aviso nenhum: so conta como concedida se a
            // notificacao realmente pode aparecer.
            if (permitida) {
                reagendarEmIo()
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
        val permissaoNotif = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        // Canal bloqueado ou notificacoes do aplicativo desligadas
        // nas configuracoes tambem calam os avisos, mesmo com a
        // permissao concedida: o cartao precisa aparecer e levar as
        // configuracoes, nao so olhar a permissao.
        val notifConcedida = permissaoNotif && notificacoesPermitidas(ctx)
        if (!notifConcedida && !jaMostrouPermissao &&
            !permissaoRecusada(ctx, "notificacao")
        ) {
            jaMostrouPermissao = true
            val atividade = ctx as? ComponentActivity
            val definitiva = permissaoNotif ||
                (permissaoJaPedida(ctx, "notificacao") &&
                    atividade != null &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(
                        atividade,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ))
            mostrarAviso(AvisoCartao(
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
            ))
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
            mostrarAviso(AvisoCartao(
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
            ))
        }
    }

    val importar = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        if (importando || exportando) {
            mostrarAviso(
                AvisoCartao(
                    "Aguarde",
                    "Ja ha uma importacao ou exportacao em andamento.",
                ),
            )
            return@rememberLauncherForActivityResult
        }
        importando = true
        // Leitura, interpretacao e gravacao fora da thread
        // principal, depois das gravacoes ja enfileiradas: uma
        // escrita atrasada nao passa por cima do backup importado.
        escopo.launch {
            try {
                aguardarGravacoes()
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
                    mostrarAviso(AvisoCartao(
                        "Arquivo não reconhecido",
                        "Esse arquivo não é um backup do Qualifica. Nada foi alterado.",
                    ))
                    return@launch
                }
                try {
                    // Grava antes de trocar a tela: se a gravacao falhar,
                    // nada muda de verdade. A copia atual fica guardada.
                    withContext(Dispatchers.IO) {
                        guardarCopiaAntesImportar(ctx)
                        gravarDados(ctx, novo, imediato = true)
                        marcarMigracaoConcluida(ctx)
                        marcarMigracaoPendente(ctx, false)
                        marcarRecuperacaoHttpsFeita(ctx)
                    }
                } catch (e: Exception) {
                    mostrarAviso(AvisoCartao(
                        "Não foi possível importar",
                        "Não foi possível gravar o backup neste celular. Nada foi alterado.",
                    ))
                    return@launch
                }
                dados = novo
                rascunhoAluno = null
                rascunhoConfig = null
                tela = Tela.INICIO
                editando = -1
                // Busca, filtro e rolagem de antes da importacao
                // escondiam os alunos que acabaram de entrar e
                // parecia que o backup veio vazio.
                buscaInicio = ""
                filtroInicio = "todos"
                listaInicioState.scrollToItem(0)
                chipsInicioState.scrollTo(0)
                versao++
                mostrarAviso(if (novo.nomeUsuario.isNullOrEmpty()) {
                    // Backup sem nome: caminho direto para definir,
                    // sem precisar adivinhar o toque no topo.
                    AvisoCartao(
                        "Backup importado",
                        "Os alunos e configurações do arquivo já estão no aplicativo. " +
                            "Falta só dizer como você se chama.",
                        acao = "Definir nome",
                        aoConfirmar = { abrirEditarNome() },
                    )
                } else {
                    AvisoCartao(
                        "Backup importado",
                        "Os alunos e configurações do arquivo já estão no aplicativo.",
                    )
                })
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
            // Negacao definitiva: o sistema nao mostra o pedido de
            // novo, entao o cartao leva as configuracoes em vez de
            // deixar a exportacao impossivel para sempre.
            val atividade = ctx as? ComponentActivity
            val definitiva = atividade != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    atividade,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                )
            mostrarAviso(AvisoCartao(
                "Não foi possível exportar",
                "Sem a permissão de armazenamento o backup não pode ser " +
                    "salvo nos Downloads neste celular." +
                    if (definitiva) {
                        " Permita o armazenamento do Qualifica nas " +
                            "configurações do celular e tente de novo."
                    } else {
                        ""
                    },
                acao = if (definitiva) "Abrir configurações" else null,
                aoConfirmar = if (definitiva) {
                    {
                        runCatching {
                            ctx.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:" + ctx.packageName),
                                ),
                            )
                        }
                    }
                } else {
                    null
                },
            ))
        }
    }

    fun exportarBackup(forcar: Boolean = false) {
        // Exportar com migracao pendente e tela vazia sobrescreveria
        // o backup bom dos Downloads com um vazio, justamente a rede
        // de seguranca da migracao: confirma antes.
        if (!forcar && migracaoPendente(ctx) &&
            dados?.alunos.isNullOrEmpty()
        ) {
            mostrarAviso(AvisoCartao(
                "Recuperação ainda pendente",
                "Os alunos da versão antiga ainda não foram lidos. " +
                    "Exportar agora pode substituir o backup dos " +
                    "Downloads por um arquivo vazio.",
                acao = "Exportar mesmo assim",
                aoConfirmar = { exportarBackup(forcar = true) },
            ))
            return
        }
        if (exportando || importando) {
            mostrarAviso(
                AvisoCartao(
                    "Aguarde",
                    "Já há uma importação ou exportação em andamento.",
                ),
            )
            return
        }
        if (Build.VERSION.SDK_INT in 26..28 &&
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pedirEscrita.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        val d = dados
        if (d == null) {
            mostrarAviso(
                AvisoCartao(
                    "Não foi possível exportar",
                    "Os dados ainda não terminaram de carregar.",
                ),
            )
            return
        }
        exportando = true
        escopo.launch {
            // A trava de operacao libera no finally em qualquer
            // recusa (teto, falha): exportacao recusada nao pode
            // travar importar e exportar ate fechar o aplicativo.
            try {
                aguardarGravacoes()
                // Retrato depois da fila: exporta o que gravou,
                // nao o estado de antes da ultima gravacao.
                val texto = dadosParaJson(d)
                // Nao exporta o que a propria importacao recusaria.
                if (!jsonGravavel(texto) ||
                    texto.toByteArray(Charsets.UTF_8).size >
                    LIMITE_BACKUP_BYTES
                ) {
                    mostrarAviso(AvisoCartao(
                        "Não foi possível exportar",
                        "Os dados atuais passam do tamanho de um " +
                            "backup importável. O arquivo " +
                            "anterior não foi alterado.",
                    ))
                    return@launch
                }
                val (uri, nomeReal) = withContext(Dispatchers.IO) {
                    salvarNosDownloads(ctx, texto)
                }
                ultimoBackup = texto
                ultimoBackupUri = uri
                mostrarAviso(AvisoCartao(
                    "Backup exportado",
                    "O arquivo $nomeReal foi salvo nos " +
                        "Downloads do celular.",
                    compartilhar = true,
                ))
            } catch (e: Exception) {
                mostrarAviso(AvisoCartao(
                    "Não foi possível exportar",
                    "Tente de novo. Se continuar assim, avise o Emerson.",
                ))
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
            mostrarAviso(AvisoCartao(
                "Não foi possível compartilhar",
                "O backup continua salvo nos Downloads do celular.",
            ))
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
            avisoEmSaida || menuEmSaida || nomeEmSaida -> Unit
            editandoNome -> editandoNome = false
            menuAberto -> menuAberto = false
            // Teclado antes da primeira vez: voltar fecha o teclado
            // do campo de nome, nao fica preso atras dele.
            tecladoAberto -> foco.clearFocus()
            primeiraVez || bemVindo != null || abertura -> Unit
            tela != Tela.INICIO -> tela = Tela.INICIO
            else -> foco.clearFocus()
        }
    }

    val fundoIsolado = transicaoTela || aviso != null || avisoEmSaida || editandoNome ||
        nomeEmSaida || menuAberto || menuEmSaida || primeiraVez ||
        bemVindo != null || abertura
    Box(Modifier.fillMaxSize().background(Fundo)) {
        val d = dados
        if (d != null) {
            if (versao >= 0) { // recompoe sem resetar busca, filtro e rolagem
                Box(
                    Modifier.fillMaxSize().isolarFundoModal(fundoIsolado),
                ) {
                    AnimatedContent(
                        modifier = Modifier.fillMaxSize().then(
                            if (Build.VERSION.SDK_INT >= 31) {
                                Modifier.drawWithContent {
                                    // A tela desenha de verdade e, alem
                                    // disso, so a faixa atras do
                                    // cabecalho e gravada para o
                                    // desfoque, mais a margem do raio
                                    // para a borda de baixo amostrar o
                                    // conteudo real. Sem o drawContent
                                    // inicial, so a faixa gravada ia
                                    // para a tela e o resto sumia.
                                    drawContent()
                                    val margemPx = with(densidadeAtual) {
                                        20.dp.roundToPx()
                                    }
                                    camadaConteudo.record(
                                        this,
                                        layoutDirection,
                                        IntSize(
                                            size.width.roundToInt()
                                                .coerceAtLeast(1),
                                            (alturaTopoPx + margemPx)
                                                .coerceAtLeast(1),
                                        ),
                                    ) {
                                        this@drawWithContent.drawContent()
                                    }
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
                                chipsState = chipsInicioState,
                                aoHistorico = {
                                    historicoAberturaId++
                                    tela = Tela.HISTORICO
                                },
                                aoCobrar = { a ->
                                    if (travaAcaoAluno() && !abrirWhats(ctx, d, a)) {
                                        mostrarAviso(AvisoCartao(
                                            "WhatsApp não encontrado",
                                            "Não foi possível abrir o WhatsApp neste celular.",
                                        ))
                                    }
                                },
                                aoRecebi = { a ->
                                    // Quem ainda nao comecou nao recebe:
                                    // o cartao nem mostra o botao.
                                    if (travaAcaoAluno() && podeEditar() &&
                                        !naoComecou(a)
                                    ) {
                                        val chaveAtual =
                                            chaveMes(LocalDate.now())
                                        a.pagos[chaveAtual] =
                                            Instant.now().toString()
                                        // Teto de pagos sem beco: poda
                                        // os meses mais antigos, sem
                                        // apagar o recem-marcado.
                                        podarPagos(a, chaveAtual)
                                        gravar(imediato = true)
                                    }
                                },
                                aoDesfazer = { a ->
                                    if (travaAcaoAluno() && podeEditar()) {
                                        a.pagos.remove(chaveMes(LocalDate.now()))
                                        gravar(imediato = true)
                                    }
                                },
                                aoEditar = { i ->
                                    if (podeEditar()) {
                                        prepararRascunhoAluno(i)
                                        editando = i
                                        formAberturaId++
                                        tela = Tela.FORM
                                    }
                                },
                            )
                            Tela.FORM -> key(formAberturaId) {
                            TelaForm(
                                dados = d,
                                topoPadding = alturaTopo,
                                scrollState = formScrollState,
                                editando = editando,
                                rascunho = rascunhoAluno
                                    ?.takeIf { it.editando == editando },
                                aoVoltar = { tela = Tela.INICIO },
                                aoSalvar = { aluno ->
                                    if (!salvandoAluno && podeEditar()) {
                                        salvandoAluno = true
                                        if (editando in d.alunos.indices) {
                                            d.alunos[editando] = aluno
                                        } else if (editando < 0) {
                                            d.alunos.add(aluno)
                                        }
                                        rascunhoAluno = null
                                        gravar()
                                        tela = Tela.INICIO
                                    }
                                },
                                aoExcluir = {
                                    val nome = d.alunos.getOrNull(editando)?.nome
                                    if (!salvandoAluno && podeEditar() &&
                                        nome != null
                                    ) {
                                        mostrarAviso(AvisoCartao(
                                        "Excluir aluno?",
                                        "O cadastro de $nome e o histórico de " +
                                            "pagamentos serão apagados.",
                                        acao = "Excluir",
                                        aoConfirmar = {
                                            if (!salvandoAluno && podeEditar() &&
                                                editando in d.alunos.indices
                                            ) {
                                                salvandoAluno = true
                                                d.alunos.removeAt(editando)
                                                rascunhoAluno = null
                                                editando = -1
                                                gravar(imediato = true)
                                                tela = Tela.INICIO
                                            }
                                        },
                                        ))
                                    }
                                },
                                aoAviso = { mostrarAviso(it) },
                            )
                            }
                            Tela.HISTORICO -> key(historicoAberturaId) {
                            TelaHistorico(
                                dados = d,
                                versao = versao,
                                topoPadding = alturaTopo,
                                listaState = historicoState,
                                aoVoltar = { tela = Tela.INICIO },
                            )
                            }
                            Tela.CONFIG -> key(configAberturaId) {
                            TelaConfig(
                                dados = d,
                                topoPadding = alturaTopo,
                                scrollState = configScrollState,
                                rascunho = rascunhoConfig,
                                aoVoltar = { tela = Tela.INICIO },
                                aoPodeSalvar = { podeEditar() },
                                aoSalvar = { aoSucesso ->
                                    if (!podeEditar()) {
                                        false
                                    } else {
                                        gravar(aoSucesso = {
                                            // Salvar limpa o rascunho
                                            // so depois de gravar: o
                                            // novo nasce igual ao
                                            // gravado e edicoes
                                            // seguintes continuam
                                            // preservadas.
                                            rascunhoConfig = null
                                            prepararRascunhoConfig()
                                            aoSucesso()
                                        })
                                    }
                                },
                                aoAviso = { mostrarAviso(it) },
                            )
                            }
                        }
                    }
                    // Cabecalho fixo sobre a rolagem, desfoque de verdade
                    // como o backdrop-filter do antigo: a faixa gravada
                    // da tela e redesenhada aqui com desfoque de 20 dp e
                    // saturacao de 180% (RenderEffect, Android 12+) sob
                    // veu cinza claro a 72%. Abaixo do Android 12, so o
                    // veu de reserva a 92%, sem gravar camada nenhuma.
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            // Composto depois do conteudo para ficar
                            // por cima no desenho, mas lido primeiro
                            // pelo TalkBack, como esta na tela.
                            .semantics {
                                isTraversalGroup = true
                                traversalIndex = -1f
                            }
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
                                // Abrir camada por cima tira o foco da
                                // busca: teclado nao fica sobre a gaveta
                                // nem atras do cartao de nome.
                                aoMenu = {
                                    foco.clearFocus()
                                    menuAberto = true
                                },
                                aoEditarNome = {
                                    foco.clearFocus()
                                    abrirEditarNome()
                                },
                            )
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .drawBehind {
                                        drawRect(corBordaTopo.value)
                                    },
                            )
                        }
                    }
                }
            }
            if (tela == Tela.INICIO) {
                BotaoNovo(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.End)
                        // Depois da lista na leitura, como esta no
                        // pe da tela, e nao logo depois do cabecalho.
                        .semantics {
                            isTraversalGroup = true
                            traversalIndex = 1f
                        }
                        .isolarFundoModal(fundoIsolado),
                ) {
                    // salvandoAluno cobre a chegada ao inicio: o
                    // segundo toque de um toque duplo em Salvar aluno
                    // ou Excluir nao cai no + e reabre o cadastro.
                    // transicaoTela cobre o toque duplo em Voltar.
                    if (transicaoTela) {
                        // Toque da transicao nao abre cadastro.
                    } else if (!salvandoAluno && podeEditar() &&
                        d.alunos.size >= MAX_ALUNOS
                    ) {
                        mostrarAviso(AvisoCartao(
                            "Limite de alunos",
                            "O aplicativo guarda até $MAX_ALUNOS " +
                                "alunos. Exclua um cadastro antigo " +
                                "para cadastrar outro.",
                        ))
                    } else if (!salvandoAluno && podeEditar()) {
                        prepararRascunhoAluno(-1)
                        editando = -1
                        formAberturaId++
                        tela = Tela.FORM
                    }
                }
            }
            // Transicao de tela bloqueia o toque de verdade por
            // 350 ms, por cima das duas telas e do botao +: o
            // segundo toque de um toque duplo em Voltar morre aqui
            // em vez de cair no + da tela que entra. Gaveta, aviso
            // e cartao de nome ficam acima e continuam tocaveis.
            if (transicaoTela) {
                Box(
                    Modifier.fillMaxSize().bloquearToque()
                        .clearAndSetSemantics { },
                )
            }
            Box(
                Modifier.fillMaxSize().isolarFundoModal(
                    aviso != null || avisoEmSaida || editandoNome ||
                        nomeEmSaida,
                ),
            ) {
            Gaveta(
                aberta = menuAberto,
                exportando = exportando,
                importando = importando,
                aoFechar = { menuAberto = false },
                aoConfig = {
                    if (podeEditar()) {
                        prepararRascunhoConfig()
                        menuAberto = false
                        configAberturaId++
                        tela = Tela.CONFIG
                    }
                },
                aoExportar = {
                    // Como no antigo, exportar e importar nao fecham a
                    // gaveta: o aviso aparece por cima dela.
                    exportarBackup()
                },
                aoImportar = {
                    if (exportando || importando) {
                        mostrarAviso(
                            AvisoCartao(
                                "Aguarde",
                                "Já há uma importação ou exportação " +
                                    "em andamento.",
                            ),
                        )
                    } else try {
                        importar.launch(arrayOf("application/json", "*/*"))
                    } catch (e: Exception) {
                        mostrarAviso(AvisoCartao(
                            "Não foi possível importar",
                            "Nenhum seletor de arquivos foi encontrado neste celular.",
                        ))
                    }
                },
            )
            }
            // Importando ou exportando com a gaveta fechada nao
            // pode ficar sem sinal nenhum na tela: pilula discreta
            // acima do botao +, sem bloquear o toque embaixo.
            AnimatedVisibility(
                visible = (importando || exportando) && !menuAberto,
                enter = fadeIn(tween(220)) +
                    slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(180)),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Row(
                    Modifier
                        .paddingTecladoENavegacao()
                        .padding(bottom = 100.dp)
                        .semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                        }
                        .shadow(
                            12.dp, RoundedCornerShape(99.dp), clip = false,
                            ambientColor = Marinho.copy(alpha = 0.25f),
                            spotColor = Marinho.copy(alpha = 0.25f),
                        )
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White)
                        .border(1.dp, Borda, RoundedCornerShape(99.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Azul,
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    TextoQualifica(
                        if (importando) {
                            "Importando backup…"
                        } else {
                            "Exportando backup…"
                        },
                        14,
                        FontWeight.SemiBold,
                    )
                }
            }
            Box(
                Modifier.fillMaxSize().isolarFundoModal(
                    aviso != null || avisoEmSaida,
                ),
            ) {
            AnimatedVisibility(
                visible = editandoNome,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(220)),
            ) {
                CartaoEditarNome(
                    nomeAtual = d.nomeUsuario ?: "",
                    visivel = editandoNome,
                    chaveAbertura = nomeAberturaId,
                    aoFechar = { editandoNome = false },
                    aoSalvar = { nome ->
                        if (podeEditar()) {
                            d.nomeUsuario = nome
                            gravar()
                            editandoNome = false
                        }
                    },
                )
            }
            }
            if (primeiraVez) {
                Box(
                    Modifier.fillMaxSize().isolarFundoModal(
                        aviso != null || avisoEmSaida || bemVindo != null,
                    ),
                ) {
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
                    aoAviso = { mostrarAviso(it) },
                )
                }
            }
            if (bemVindo != null) {
                Box(
                    Modifier.fillMaxSize().isolarFundoModal(
                        aviso != null || avisoEmSaida,
                    ),
                ) {
                BemVindo(
                    nome = bemVindo ?: "",
                    origem = origemBemVindo,
                    tamanhoBotao = tamanhoBotaoBemVindo,
                    aoEsconderPrimeiraVez = { primeiraVez = false },
                    aoTerminar = { bemVindo = null },
                )
                }
            }
        }
        // Abertura por cima das telas e das camadas, mas abaixo do
        // aviso: aviso de migracao ou de dados nao encontrados
        // aparece sobre a abertura, como o z-index 60 contra 50 do
        // antigo, em vez de animar escondido atras dela.
        AnimatedVisibility(
            visible = abertura,
            exit = fadeOut(tween(350)),
        ) {
            Abertura()
        }
        // Ultimo aviso retido so para a saida animar: aviso novo
        // aparece na hora (aviso ?: ultimoAviso), sem um quadro do
        // anterior. A identidade acompanha para foco e entrada.
        var ultimoAviso by remember { mutableStateOf<AvisoCartao?>(null) }
        var ultimoAvisoId by remember { mutableIntStateOf(0) }
        LaunchedEffect(aviso, avisoId) {
            if (aviso != null) {
                ultimoAviso = aviso
                ultimoAvisoId = avisoId
            }
        }
        AnimatedVisibility(
            visible = aviso != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220)),
        ) {
            (aviso ?: ultimoAviso)?.let { a ->
                CartaoAviso(
                    aviso = a,
                    visivel = aviso != null,
                    chave = if (aviso != null) avisoId else ultimoAvisoId,
                    aoFechar = { aviso = null },
                    aoDescartar = { descartarAviso() },
                    aoCompartilhar = { compartilharBackup() },
                )
            }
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
    val numero = numeroWhats(a.whats)
    // Numero fora do padrao nao abre wa.me vazio fingindo sucesso:
    // quem chama mostra o aviso e o cadastro pode ser corrigido.
    if (numero.isEmpty()) return false
    val texto = mensagemCobranca(dados, a)
    val uri = Uri.parse(
        "https://wa.me/" + numero + "?text=" + Uri.encode(texto),
    )
    // WhatsApp direto quando instalado, Business como reserva; sem
    // nenhum dos dois, o link wa.me abre no navegador ou em outro
    // aplicativo que responda, e so entao avisa.
    for (pacote in listOf<String?>("com.whatsapp", "com.whatsapp.w4b", null)) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, uri)
            if (pacote != null) intent.setPackage(pacote)
            ctx.startActivity(intent)
            return true
        } catch (e: Exception) {
            // Tenta o proximo caminho.
        }
    }
    return false
}

// Salva o backup nos Downloads e devolve o endereco e o nome
// real do arquivo: o sistema pode renomear para
// "qualifica-backup (1).json" e anunciar o nome errado manda o
// usuario procurar um arquivo que nao e o novo. O backup
// anterior so sai depois que o novo esta confirmado com o nome
// final; se a troca falhar, o anterior volta e o novo fica com
// o nome que realmente ganhou.
fun salvarNosDownloads(
    ctx: android.content.Context,
    texto: String,
): Pair<Uri, String> {
    if (Build.VERSION.SDK_INT >= 29) {
        val resolver = ctx.contentResolver
        fun consultar(nome: String): List<Uri> {
            val achados = mutableListOf<Uri>()
            // So a raiz dos Downloads: backup de mesmo nome dentro
            // de uma subpasta nao e o nosso.
            resolver.query(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Downloads._ID),
                "${MediaStore.Downloads.DISPLAY_NAME} = ? AND " +
                    "${MediaStore.Downloads.RELATIVE_PATH} IN (?, ?)",
                arrayOf(
                    nome,
                    Environment.DIRECTORY_DOWNLOADS + "/",
                    Environment.DIRECTORY_DOWNLOADS,
                ),
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    achados.add(
                        Uri.withAppendedPath(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                            cursor.getLong(0).toString(),
                        ),
                    )
                }
            }
            return achados
        }
        fun nomeReal(uri: Uri): String? = runCatching {
            resolver.query(
                uri,
                arrayOf(MediaStore.Downloads.DISPLAY_NAME),
                null, null, null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0)
                else null
            }
        }.getOrNull()
        fun renomear(uri: Uri, nome: String, pendente: Int?): Boolean =
            try {
                resolver.update(
                    uri,
                    ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, nome)
                        if (pendente != null) {
                            put(MediaStore.Downloads.IS_PENDING, pendente)
                        }
                    },
                    null, null,
                ) > 0
            } catch (e: Exception) {
                false
            }
        val existentes = consultar("qualifica-backup.json")
        // Temporario pendente de exportacao interrompida fica
        // invisivel ocupando o nome: limpa os nossos na raiz.
        for (velho in consultar(".qualifica-backup.tmp.json")) {
            runCatching { resolver.delete(velho, null, null) }
        }
        val tmp = resolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            ContentValues().apply {
                put(
                    MediaStore.Downloads.DISPLAY_NAME,
                    ".qualifica-backup.tmp.json",
                )
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(
                    MediaStore.Downloads.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS,
                )
                put(MediaStore.Downloads.IS_PENDING, 1)
            },
        ) ?: throw IllegalStateException("sem uri")
        try {
            val saida = resolver.openOutputStream(tmp, "wt")
                ?: throw IllegalStateException("sem saida")
            saida.use { fluxo ->
                fluxo.write(texto.toByteArray(Charsets.UTF_8))
                fluxo.flush()
                runCatching {
                    (fluxo as? java.io.FileOutputStream)?.fd?.sync()
                }
            }
        } catch (e: Exception) {
            runCatching { resolver.delete(tmp, null, null) }
            throw e
        }
        // Novo inteiro no temporario. O anterior sai do nome
        // final para uma reserva, sem apagar: se a troca falhar,
        // ele volta e nenhum backup se perde.
        val anterior = existentes.firstOrNull()
        val anteriorReservado = anterior != null && renomear(
            anterior, ".qualifica-backup.anterior.json", null,
        )
        val trocou = renomear(tmp, "qualifica-backup.json", 0)
        if (!trocou) {
            // Publica o novo com o nome que ele tem e devolve o
            // anterior ao nome final: os dois ficam nos Downloads
            // e o aviso diz o nome real do novo.
            renomear(tmp, ".qualifica-backup.tmp.json", 0)
            if (anterior != null && anteriorReservado) {
                renomear(anterior, "qualifica-backup.json", null)
            }
            return tmp to (nomeReal(tmp)
                ?: ".qualifica-backup.tmp.json")
        }
        val nomeFinal = nomeReal(tmp) ?: "qualifica-backup.json"
        if (nomeFinal == "qualifica-backup.json") {
            // Novo confirmado no nome final: agora sim o
            // anterior e duplicados antigos podem sair.
            for (velho in existentes) {
                runCatching { resolver.delete(velho, null, null) }
            }
        } else if (anterior != null && anteriorReservado) {
            // Sistema deu outro nome ao novo (duplicado): o
            // anterior continua sendo o backup do nome final.
            renomear(anterior, "qualifica-backup.json", null)
        }
        return tmp to nomeFinal
    }
    val pasta = Environment.getExternalStoragePublicDirectory(
        Environment.DIRECTORY_DOWNLOADS,
    )
    pasta.mkdirs()
    val arquivo = File(pasta, "qualifica-backup.json")
    val temporario = File(pasta, ".qualifica-backup.tmp.json")
    val reserva = File(pasta, ".qualifica-backup.anterior.json")
    try {
        temporario.outputStream().use { saida ->
            saida.write(texto.toByteArray(Charsets.UTF_8))
            saida.flush()
            runCatching { saida.fd.sync() }
        }
    } catch (e: Exception) {
        runCatching { temporario.delete() }
        throw e
    }
    // Anterior para a reserva antes da troca, sem apagar: troca
    // confirmada apaga a reserva; troca que falha devolve o
    // anterior e o novo fica com o nome temporario real.
    val reservou = arquivo.exists() && arquivo.renameTo(reserva)
    if (temporario.renameTo(arquivo)) {
        if (reservou) runCatching { reserva.delete() }
        return FileProvider.getUriForFile(
            ctx, "com.emery.qualifica.arquivos", arquivo,
        ) to arquivo.name
    }
    if (reservou && !arquivo.exists()) {
        reserva.renameTo(arquivo)
    }
    return FileProvider.getUriForFile(
        ctx, "com.emery.qualifica.arquivos", temporario,
    ) to temporario.name
}

@Composable
fun TextoQualifica(
    texto: String,
    tamanho: Number,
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
            fontSize = tamanho.toFloat().sp,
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
    habilitado: Boolean = true,
    // Descricao completa para o TalkBack quando o texto visivel
    // nao diz de quem e a acao (Recebi, Editar em cada cartao).
    descricao: String? = null,
    aoClicar: () -> Unit,
) {
    // Clickable de verdade: toque, Enter, Espaco e centro do D-pad
    // acionam; pressao encolhe sem ripple e o foco de teclado ganha
    // anel azul. DetectTapGestures nao respondia ao teclado.
    val interacao = remember { MutableInteractionSource() }
    val apertado by interacao.collectIsPressedAsState()
    val focado by interacao.collectIsFocusedAsState()
    val escala = animateFloatAsState(
        if (apertado && habilitado) 0.98f else 1f,
        tween(120),
        label = "botao",
    )
    Box(
        modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (descricao != null) contentDescription = descricao
                if (!habilitado) disabled()
            }
            .graphicsLayer {
                scaleX = escala.value
                scaleY = escala.value
            }
            .clickable(
                interactionSource = interacao,
                indication = null,
                enabled = habilitado,
                role = Role.Button,
            ) { aoClicar() }
            .clip(RoundedCornerShape(13.dp))
            .background(fundo)
            .drawWithContent {
                drawContent()
                if (focado && habilitado) {
                    val larguraAnel = 2.dp.toPx()
                    drawRoundRect(
                        color = if (fundo == Azul) Color.White else Azul,
                        topLeft = Offset(larguraAnel / 2, larguraAnel / 2),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - larguraAnel,
                            size.height - larguraAnel,
                        ),
                        cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                        style = Stroke(width = larguraAnel),
                    )
                }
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
    val progresso = animateFloatAsState(
        if (entrou) 1f else 0f,
        tween(550, easing = surge),
        label = "abertura",
    )
    val alfaLogo = animateFloatAsState(
        if (logoVisivel) 1f else 0f,
        tween(500, easing = aparece),
        label = "logo",
    )
    val alfaFrase = animateFloatAsState(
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
                .graphicsLayer {
                    translationY = (14f * (1f - progresso.value)).dp.toPx()
                    scaleX = 0.72f + 0.28f * progresso.value
                    scaleY = 0.72f + 0.28f * progresso.value
                    alpha = progresso.value.coerceIn(0f, 1f)
                },
            contentScale = ContentScale.FillWidth,
        )
        Image(
            painterResource(R.drawable.logo_completa),
            contentDescription = "Cursos Qualifica",
            modifier = Modifier
                .width(larguraLogo)
                .graphicsLayer {
                    translationY =
                        (-16f + 10f * (1f - alfaLogo.value)).dp.toPx()
                    alpha = alfaLogo.value
                },
            contentScale = ContentScale.FillWidth,
        )
        TextoQualifica(
            "CONECTAR · ENSINAR · EVOLUIR",
            13,
            FontWeight.Bold,
            VerdeAzulado,
            Modifier.padding(top = 10.dp, start = 18.dp, end = 18.dp)
                .graphicsLayer {
                    translationY = (10f * (1f - alfaFrase.value)).dp.toPx()
                    alpha = alfaFrase.value
                },
            // Fonte grande quebra em duas linhas centradas, sem
            // encostar nas bordas.
            alinhamento = TextAlign.Center,
            espacamento = 1.8f,
        )
    }
    }
}

@Composable
fun TopoApp(nomeUsuario: String?, aoMenu: () -> Unit, aoEditarNome: () -> Unit) {
    // Mesma coluna do conteudo (560 dp com 18 dp de margem): em tela
    // larga o cabecalho nao estica alem dos cartoes.
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 6.dp),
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
                TextoQualifica("Qualifica", 23, FontWeight.ExtraBold, espacamento = -0.46f)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = "Menu"
                    }
                    .size(48.dp)
                    .pressionavel(raioAnelDp = 14) { aoMenu() }
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, Borda, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(3) {
                        Box(
                            Modifier.width(20.dp).height(2.5.dp)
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
                .pressionavel(raioAnelDp = 14) { aoEditarNome() },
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
}

@Composable
fun BotaoNovo(modifier: Modifier, aoClicar: () -> Unit) {
    val interacao = remember { MutableInteractionSource() }
    val apertado by interacao.collectIsPressedAsState()
    val focado by interacao.collectIsFocusedAsState()
    val escala = animateFloatAsState(
        if (apertado) 0.9f else 1f,
        tween(150),
        label = "novo",
    )
    // #novo:active do antigo: scale(.9) rotate(90deg).
    val giro = animateFloatAsState(
        if (apertado) 90f else 0f,
        tween(150),
        label = "giroNovo",
    )
    Box(
        modifier
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "Novo aluno"
            }
            .paddingTecladoENavegacao()
            .padding(end = 20.dp, bottom = 24.dp)
            .size(62.dp)
            .shadow(
                12.dp, RoundedCornerShape(20.dp), clip = false,
                ambientColor = Azul.copy(alpha = 0.45f),
                spotColor = Azul.copy(alpha = 0.45f),
            )
            .graphicsLayer {
                scaleX = escala.value
                scaleY = escala.value
                rotationZ = giro.value
            }
            .clickable(
                interactionSource = interacao,
                indication = null,
                role = Role.Button,
            ) { aoClicar() }
            .clip(RoundedCornerShape(20.dp))
            .background(Azul)
            .drawWithContent {
                drawContent()
                if (focado) {
                    val larguraAnel = 2.dp.toPx()
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(larguraAnel / 2, larguraAnel / 2),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - larguraAnel,
                            size.height - larguraAnel,
                        ),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                        style = Stroke(width = larguraAnel),
                    )
                }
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
    // Teto igual ao da leitura dos dados: digitar alem dele gravaria
    // um arquivo que a proxima abertura recusaria.
    maxCaracteres: Int = Int.MAX_VALUE,
    proximoCampo: Boolean = false,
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
        onValueChange = { aoMudar(cortarTextoSeguro(it, maxCaracteres)) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = rotulo }
            .padding(top = 6.dp, bottom = 15.dp)
            .then(if (foco != null) Modifier.focusRequester(foco) else Modifier),
        placeholder = {
            if (placeholder.isNotEmpty()) {
                TextoQualifica(placeholder, 16, cor = CinzaTexto)
            }
        },
        singleLine = linhas == 1,
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            capitalization = when {
                linhas > 1 -> KeyboardCapitalization.Sentences
                teclado == KeyboardType.Text ->
                    KeyboardCapitalization.Sentences
                else -> KeyboardCapitalization.None
            },
            // Nome de aluno nao e palavra de dicionario: autocorrecao
            // trocava cadastro em silencio.
            autoCorrectEnabled = linhas > 1,
            imeAction = when {
                linhas > 1 -> ImeAction.Default
                proximoCampo -> ImeAction.Next
                else -> ImeAction.Done
            },
        ),
        keyboardActions = KeyboardActions(
            onDone = { focoLocal.clearFocus() },
            onNext = {
                focoLocal.moveFocus(
                    androidx.compose.ui.focus.FocusDirection.Down,
                )
            },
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
    Normalizer.normalize(texto.lowercase(PT_BR), Normalizer.Form.NFD)
        .replace(RegexSemAcento, "")

// Busca sem acento e sem espacos repetidos: "maria  silva" com
// espaco duplo (ou espaco no comeco e no fim) acha "Maria Silva"
// em vez de mostrar vazio para um nome que existe.
fun normalizarBusca(texto: String): String =
    semAcento(texto).trim().replace(Regex("\\s+"), " ")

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
    chipsState: ScrollState,
    aoHistorico: () -> Unit,
    aoCobrar: (Aluno) -> Unit,
    aoRecebi: (Aluno) -> Unit,
    aoDesfazer: (Aluno) -> Unit,
    aoEditar: (Int) -> Unit,
) {
    val hoje = LocalDate.now()
    val focoBusca = LocalFocusManager.current
    // Resumo, status, filtro, ordenacao e busca sem acento so
    // recalculam quando dados, busca ou filtro mudam, nao a cada
    // recomposicao ou rolagem.
    val resumo = remember(dados, versao, hoje) { resumoMes(dados, hoje) }
    // Espaco no comeco ou no fim (teclado sugere) nao pode zerar a
    // busca de um nome que existe.
    val buscaLimpa = remember(busca) { normalizarBusca(busca) }
    val textosBusca = remember(dados, versao) {
        dados.alunos.map { normalizarBusca(it.nome + " " + it.resp + " " + it.curso) }
    }
    val lista = remember(dados, versao, hoje, filtro, buscaLimpa, textosBusca) {
        val ordem = mapOf(
            TipoStatus.ATRASO to 0,
            TipoStatus.AVISO to 1,
            TipoStatus.FUTURO to 2,
            TipoStatus.OK to 3,
        )
        dados.alunos.mapIndexed { i, a ->
            Triple(a, i, status(a, hoje)) to textosBusca[i]
        }.filter { (item, textoBusca) ->
            (filtro == "todos" || filtro == item.third.tipo.name.lowercase(Locale.ROOT)) &&
                textoBusca.contains(buscaLimpa)
        }.map { it.first }.sortedBy { ordem[it.third.tipo] }
    }

    // Busca fixa desce o tanto que falta para ficar logo abaixo do
    // cabecalho: a lista rola por baixo do cabecalho (blur de
    // verdade, como o sticky antigo) e o stickyHeader sozinho
    // grudaria no topo da tela, escondido atras dele. Antes o
    // padding de topo na lista recortava o conteudo abaixo do
    // cabecalho e o blur gravava so fundo solido.
    val densidadeInicio = LocalDensity.current
    val topoPx = with(densidadeInicio) { topoPadding.toPx() }
    val traducaoBusca = remember(listaState, topoPx) {
        derivedStateOf {
            val deslocItem = listaState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == 1 }?.offset
            if (deslocItem == null) {
                0f
            } else {
                (topoPx - deslocItem).coerceIn(0f, topoPx)
            }
        }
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
                    .subirAoEntrar(chave = "hero")
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        // Recebi/Desfazer muda o resumo: TalkBack
                        // anuncia o novo total sem tirar o foco do
                        // cartao do aluno.
                        liveRegion = LiveRegionMode.Polite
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
                    .pressionavel(raioAnelDp = 24, corAnel = Color.White) {
                        aoHistorico()
                    }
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
                        "RECEBIDO EM " + nomeMes(YearMonth.from(hoje)).uppercase(PT_BR),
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
                        espacamento = -1.08f,
                        maxLinhas = 1,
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
                    val barra = remember {
                        Animatable(
                            if ("barraHero" in jaEntrouNaSessao) {
                                fracao.coerceIn(0f, 1f)
                            } else {
                                0f
                            },
                        )
                    }
                    LaunchedEffect(fracao) {
                        barra.animateTo(
                            fracao.coerceIn(0f, 1f),
                            tween(700, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
                        )
                        jaEntrouNaSessao.add("barraHero")
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        // Valor lido no desenho: encher a barra nao
                        // recompoe o cartao do mes a cada quadro.
                        Box(
                            Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    val larguraPx = size.width *
                                        barra.value.coerceIn(0f, 1f)
                                    if (larguraPx > 0f) {
                                        drawRoundRect(
                                            color = VerdeAzulado,
                                            size = androidx.compose.ui.geometry.Size(
                                                larguraPx,
                                                size.height,
                                            ),
                                            cornerRadius = CornerRadius(
                                                size.height / 2f,
                                                size.height / 2f,
                                            ),
                                        )
                                    }
                                },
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
                            "VS " + nomeMes(YearMonth.from(hoje).minusMonths(1)).uppercase(PT_BR),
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
                Modifier.padding(top = 14.dp, bottom = 14.dp)
                    .height(IntrinsicSize.Min),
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
                Modifier.fillMaxWidth()
                    .graphicsLayer { translationY = traducaoBusca.value }
                    .background(Fundo)
                    .padding(vertical = 6.dp),
            ) {
                OutlinedTextField(
                    value = busca,
                    onValueChange = { aoBuscar(cortarTextoSeguro(it, MAX_NOME)) },
                    modifier = Modifier.fillMaxWidth()
                        .semantics { contentDescription = "Buscar aluno" },
                    placeholder = { TextoQualifica("Buscar aluno", 16, cor = CinzaTexto) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        // Nome nao e palavra de dicionario:
                        // autocorrecao trocava a busca em silencio.
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                    // Done fecha o teclado, igual aos outros campos:
                    // sem acao, a tecla nao fazia nada.
                    keyboardActions = KeyboardActions(
                        onDone = { focoBusca.clearFocus() },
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
                    .horizontalScroll(chipsState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip("Todos", filtro == "todos") { aoFiltrar("todos") }
                Chip("Vencidos", filtro == "atraso") { aoFiltrar("atraso") }
                Chip("Para vencer", filtro == "aviso") { aoFiltrar("aviso") }
                Chip("Pagos", filtro == "ok") { aoFiltrar("ok") }
            }
            if (lista.isEmpty()) {
                TextoQualifica(
                    when {
                        busca.isNotBlank() ->
                            "Nenhum aluno encontrado para \"" +
                                busca.trim().replace(Regex("\\s+"), " ") +
                                "\"."
                        filtro != "todos" ->
                            "Nenhum aluno neste filtro."
                        dados.alunos.isEmpty() ->
                            "Nenhum aluno aqui ainda.\n" +
                                "Toque em Novo aluno para cadastrar."
                        else -> "Nenhum aluno aqui ainda."
                    },
                    14,
                    cor = CinzaTexto,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 10.dp),
                    alinhamento = TextAlign.Center,
                )
            }
        }
        itemsIndexed(lista, key = { _, item -> item.second }) { idx, (a, i, s) ->
            Box(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)) {
            CartaoAluno(
                aluno = a,
                status = s,
                atrasoAnimacao = atrasoCascata(idx),
                chaveSessao = "aluno-" + System.identityHashCode(a),
                aoCobrar = { aoCobrar(a) },
                aoRecebi = { aoRecebi(a) },
                aoDesfazer = { aoDesfazer(a) },
                aoEditar = { aoEditar(i) },
            )
            }
        }
    }
    }
}

@Composable
fun ColunaResumo(rotulo: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        TextoQualifica(
            rotulo, 11, FontWeight.SemiBold, Color(0xFFBFDBFE),
            maxLinhas = 1,
        )
        // Em fonte grande, reticencias dentro da propria coluna em
        // vez de invadir a vizinha (overflow visivel fazia isso).
        TextoQualifica(
            valor, 15, FontWeight.ExtraBold, Color.White,
            maxLinhas = 1,
        )
    }
}

@Composable
fun Stat(numero: Int, rotulo: String, cor: Color, modifier: Modifier, atrasoMs: Int = 0) {
    Column(
        modifier
            .subirAoEntrar(atrasoMs, chave = "stat-" + rotulo)
            .fillMaxHeight()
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
            espacamento = -0.44f,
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
    // visual do chip centrado dentro. Cores lidas no desenho: a
    // transicao nao recompoe o chip a cada quadro.
    val fundo = animateColorAsState(
        if (ativo) Marinho else Color.White, tween(220), label = "chipFundo",
    )
    val corTexto = animateColorAsState(
        if (ativo) Color.White else Color(0xFF475569), tween(220), label = "chipTexto",
    )
    val corBorda = animateColorAsState(
        if (ativo) Marinho else Color(0xFFE2E8F0), tween(220), label = "chipBorda",
    )
    Box(
        Modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                selected = ativo
            }
            .pressionavel(raioAnelDp = 24) { aoClicar() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(99.dp))
                .drawBehind {
                    drawRect(fundo.value)
                    val larguraBorda = 1.dp.toPx()
                    drawRoundRect(
                        color = corBorda.value,
                        topLeft = Offset(larguraBorda / 2, larguraBorda / 2),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - larguraBorda,
                            size.height - larguraBorda,
                        ),
                        cornerRadius = CornerRadius(
                            size.height / 2f,
                            size.height / 2f,
                        ),
                        style = Stroke(width = larguraBorda),
                    )
                }
                .padding(horizontal = 15.dp, vertical = 9.dp),
        ) {
            // Texto le a cor animada na composicao: so ele, nao o
            // chip inteiro com fundo e borda.
            TextoQualifica(texto, 13, FontWeight.Bold, corTexto.value)
        }
    }
}

@Composable
fun CartaoAluno(
    aluno: Aluno,
    status: Status,
    atrasoAnimacao: Int,
    chaveSessao: String,
    aoCobrar: () -> Unit,
    aoRecebi: () -> Unit,
    aoDesfazer: () -> Unit,
    aoEditar: () -> Unit,
) {
    // Atraso negativo: fora dos primeiros visiveis, entra direto.
    // Quem ja entrou nesta sessao nao repete a cascata ao rolar.
    // Chaveado pelo aluno: editar troca o objeto (chave nova) e a
    // chave precisa ser registrada, senao rolar para longe e
    // voltar repetia a cascata do aluno editado.
    var entrou by remember(chaveSessao) {
        mutableStateOf(atrasoAnimacao < 0 || chaveSessao in jaEntrouNaSessao)
    }
    // Botoes liberam so quando a subida termina: entrou vira
    // verdadeiro no comeco da animacao, com o cartao ainda
    // invisivel, e o toque caia em Recebi sem ver o cartao.
    var liberado by remember(chaveSessao) { mutableStateOf(entrou) }
    val alfa = remember(chaveSessao) {
        Animatable(if (entrou) 1f else 0f)
    }
    val sobe = remember(chaveSessao) {
        Animatable(if (entrou) 0f else 16f)
    }
    LaunchedEffect(chaveSessao) {
        // Registra ao iniciar, igual a subirAoEntrar: rolar para
        // longe no meio da cascata e voltar nao repete a subida.
        jaEntrouNaSessao.add(chaveSessao)
        if (!entrou) {
            if (atrasoAnimacao > 0) delay(atrasoAnimacao.toLong())
            entrou = true
            val curva = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)
            launch { alfa.animateTo(1f, tween(450, easing = curva)) }
            sobe.animateTo(0f, tween(450, easing = curva))
        }
        liberado = true
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            // Desenho, nao recomposicao, a cada quadro da cascata.
            .graphicsLayer {
                alpha = alfa.value
                translationY = sobe.value.dp.toPx()
            }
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
                TextoQualifica(aluno.nome, 16, FontWeight.Bold, espacamento = -0.16f, maxLinhas = 1)
                TextoQualifica(
                    aluno.curso + " · vence dia " +
                        diaVencimentoReferencia(aluno) +
                        if (aluno.resp.isNotEmpty()) " · resp. " + aluno.resp else "",
                    12.5,
                    cor = CinzaTexto,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            Selo(status, chaveSessao)
        }
        Row(
            Modifier.padding(top = 14.dp).height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (status.naoComecou) {
                // Ainda nao comecou: sem cobranca e sem Recebi antes do
                // primeiro vencimento, igual a fora de esperado, pendente
                // e avisos. So editar.
                // Cartao ainda invisivel na cascata nao aceita toque,
                // teclado nem TalkBack: botoes nascem desabilitados
                // e liberam quando o cartao entra.
                BotaoQualifica(
                    "Editar",
                    Color(0xFFF1F5F9),
                    Marinho,
                    Modifier.weight(1f).fillMaxHeight(),
                    habilitado = liberado,
                    descricao = "Editar " + aluno.nome,
                ) { aoEditar() }
            } else if (status.tipo != TipoStatus.OK) {
                BotaoWhats(
                    Modifier.weight(1.6f).fillMaxHeight(),
                    habilitado = liberado,
                    descricao = "Enviar no WhatsApp para " + aluno.nome,
                ) { aoCobrar() }
                BotaoQualifica(
                    "Recebi", Azul,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    habilitado = liberado,
                    descricao = "Marcar mensalidade de " + aluno.nome +
                        " como recebida",
                ) { aoRecebi() }
            } else {
                BotaoQualifica(
                    "Desfazer pagamento",
                    Color(0xFFF1F5F9),
                    Marinho,
                    Modifier.weight(1f).fillMaxHeight(),
                    habilitado = liberado,
                    descricao = "Desfazer pagamento de " + aluno.nome,
                ) { aoDesfazer() }
            }
            if (!status.naoComecou) {
                BotaoQualifica(
                    "Editar", Color(0xFFF1F5F9), Marinho,
                    Modifier.fillMaxHeight(),
                    habilitado = liberado,
                    descricao = "Editar " + aluno.nome,
                ) { aoEditar() }
            }
        }
    }
}

@Composable
fun Selo(status: Status, chaveSessao: String = "") {
    val (fundo, cor) = when (status.tipo) {
        TipoStatus.ATRASO -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        TipoStatus.AVISO -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        TipoStatus.OK -> Color(0xFFCCFBF1) to Color(0xFF0F766E)
        TipoStatus.FUTURO -> Color(0xFFE0E7FF) to Color(0xFF3730A3)
    }
    // pop do antigo: scale(.7) e fade em 350 ms com overshoot,
    // de novo quando o status muda, como o render recriava o selo.
    val chaveSelo = chaveSessao + "-selo-" + status.texto
    // Animatable chaveado: status novo (Recebi) estoura de novo e
    // aluno editado registra a chave nova, sem repetir ao rolar.
    val jaViuSelo = chaveSelo in jaEntrouNaSessao
    val escalaSelo = remember(chaveSelo) {
        Animatable(if (jaViuSelo) 1f else 0.7f)
    }
    val alfaSelo = remember(chaveSelo) {
        Animatable(if (jaViuSelo) 1f else 0f)
    }
    LaunchedEffect(chaveSelo) {
        if (!jaViuSelo) {
            val curvaPop = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.4f)
            launch { escalaSelo.animateTo(1f, tween(350, easing = curvaPop)) }
            alfaSelo.animateTo(1f, tween(350, easing = curvaPop))
        }
        jaEntrouNaSessao.add(chaveSelo)
    }
    Box(
        Modifier
            .graphicsLayer {
                scaleX = escalaSelo.value
                scaleY = escalaSelo.value
                alpha = alfaSelo.value
            }
            .clip(RoundedCornerShape(99.dp))
            .background(fundo)
            .padding(horizontal = 9.dp, vertical = 6.dp),
    ) {
        TextoQualifica(
            status.texto, 10.5, FontWeight.ExtraBold, cor,
            espacamento = 0.21f,
            maxLinhas = 2,
        )
    }
}

@Composable
fun BotaoWhats(
    modifier: Modifier,
    habilitado: Boolean = true,
    descricao: String? = null,
    aoClicar: () -> Unit,
) {
    Box(
        modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (descricao != null) contentDescription = descricao
                if (!habilitado) disabled()
            }
            .pressionavel(habilitado = habilitado) { aoClicar() }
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
    // Retrato congelado da abertura: salvar ou excluir limpa o
    // rascunho e zera o editando no App durante a transicao de
    // saida, e sem congelar o titulo trocava para "Novo aluno" e os
    // campos apagavam na frente do usuario.
    val editandoCongelado = remember { editando }
    val existente = remember { dados.alunos.getOrNull(editandoCongelado) }
    // Campos ligados ao rascunho guardado fora da tela: sair e voltar
    // mantem o digitado, sem gravar sozinho. Reserva local so se o
    // toque que abriu a tela nao preparou o rascunho.
    val rascunhoCongelado = remember { rascunho }
    val rascunhoEfetivo = rascunhoCongelado ?: remember {
        RascunhoAluno(
            editando = editandoCongelado,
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
    val focoForm = LocalFocusManager.current

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
        Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            // Teclado encolhe a area de rolagem (imePadding antes do
            // scroll): campo focado sobe para cima do teclado em vez
            // de ficar atras dele com a rolagem so ganhando respiro.
            .paddingTecladoENavegacao()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp)
            .padding(top = topoPadding + 22.dp, bottom = 22.dp),
    ) {
        TextoQualifica(
            if (editandoCongelado >= 0) "Editar aluno" else "Novo aluno",
            19,
            FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 18.dp)
                .semantics { heading() },
            espacamento = -0.38f,
        )
        Campo(
            "Nome do aluno", nome, { nome = it },
            maxCaracteres = MAX_NOME,
            proximoCampo = true,
        )
        Campo(
            "Responsável (se houver)", resp, { resp = it },
            maxCaracteres = MAX_NOME,
            proximoCampo = true,
        )
        Campo(
            "WhatsApp com DDD",
            whats,
            { whats = it },
            KeyboardType.Phone,
            "(91) 99999-9999",
            maxCaracteres = 32,
            proximoCampo = true,
        )
        // Rotulo ja vai na descricao do botao: sem parada duplicada
        // no TalkBack, igual aos rotulos dos campos.
        TextoQualifica(
            "Curso", 13, FontWeight.Bold, Color(0xFF334155),
            Modifier.clearAndSetSemantics { },
        )
        Box(Modifier.padding(top = 6.dp, bottom = 15.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = "Curso: $curso"
                        stateDescription =
                            if (cursoAberto) "Expandido" else "Recolhido"
                    }
                    .pressionavel(raioAnelDp = 15) {
                        // Menu nao abre atras do teclado.
                        focoForm.clearFocus()
                        cursoAberto = true
                    }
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
                        modifier = Modifier.semantics { selected = c == curso },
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
        TextoQualifica(
            "Primeiro vencimento", 13, FontWeight.Bold, Color(0xFF334155),
            Modifier.clearAndSetSemantics { },
        )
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
        // A chave inclui cada abertura: rolar o menu, fechar e reabrir
        // volta ao selecionado em vez de ficar onde parou.
        var aberturaMenuMes by remember { mutableIntStateOf(0) }
        val densidadeMes = LocalDensity.current
        val estadoMeses = remember(aberturaMenuMes, inicio, mesesInicio) {
            val indice = mesesInicio.indexOfFirst { chaveMes(it) == inicio }
            // Fonte grande deixa o item mais alto que os 48 dp
            // minimos: sem isto o menu abria antes do mes escolhido.
            val alturaItemDp = maxOf(
                48f,
                24f * densidadeMes.fontScale + 16f,
            )
            val alturaItemPx = with(densidadeMes) {
                alturaItemDp.dp.roundToPx()
            }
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
                        stateDescription =
                            if (inicioAberto) "Expandido" else "Recolhido"
                    }
                    .pressionavel(raioAnelDp = 15) {
                        focoForm.clearFocus()
                        aberturaMenuMes++
                        inicioAberto = true
                    }
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(15.dp))
                    .padding(15.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextoQualifica(
                        mesInicio?.let {
                            nomeMes(it).replaceFirstChar { ch -> ch.uppercase(PT_BR) } +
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
                        modifier = Modifier.semantics {
                            selected = chaveMes(mes) == inicio
                        },
                        text = {
                            TextoQualifica(
                                nomeMes(mes).replaceFirstChar { it.uppercase(PT_BR) } +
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
            12.5,
            cor = CinzaTexto,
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
                    nome = apararTexto(nome),
                    resp = apararTexto(resp),
                    whats = apararTexto(whats),
                    curso = curso,
                    dia = diaSalvar(dia),
                    inicio = inicio.ifEmpty { chaveMes(LocalDate.now()) },
                    pagos = existente?.pagos ?: mutableMapOf(),
                )
                // Mesma regra exata da leitura e da importacao: 10 ou
                // 11 digitos nacionais, com ou sem o 55. Aceitar um
                // digito a mais aqui gravava um aluno que a proxima
                // abertura e o backup importado recusariam, e o
                // WhatsApp abriria sem numero.
                if (aluno.nome.isEmpty() || !whatsValido(aluno.whats) ||
                    numeroWhats(aluno.whats).isEmpty()
                ) {
                    aoAviso(
                        AvisoCartao(
                            "Falta um dado",
                            when {
                                aluno.nome.isEmpty() ->
                                    "Preencha o nome do aluno para salvar."
                                numeroWhats(aluno.whats).isEmpty() &&
                                    whatsValido(aluno.whats) ->
                                    "Este WhatsApp parece ser de outro " +
                                        "país. Confira o número com DDD."
                                else ->
                                    "Confira o WhatsApp com DDD para " +
                                        "salvar o aluno."
                            },
                        ),
                    )
                } else {
                    aoSalvar(aluno)
                }
            }
        }
        if (editandoCongelado >= 0) {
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
    // Retrato da abertura, como o formulario: importar backup com o
    // historico aberto nao troca a lista no meio da saida.
    val dadosCongelados = remember { dados }
    val pagos = remember(dadosCongelados, chave) {
        dadosCongelados.alunos.filter { pagoContaNoMes(it, mes) }
            // Instante de verdade, nao texto: "10:00-03:00" e
            // "12:00Z" ordenam pelo momento, e a data exibida sai
            // no fuso do aparelho para os dois formatos.
            .sortedByDescending { parseInstante(it.pagos[chave]) ?: Instant.MIN }
            .map { a ->
                val pagoEm = parseInstante(a.pagos[chave])
                    ?.atZone(java.time.ZoneId.systemDefault())
                    ?.toLocalDate()
                    ?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US))
                    ?: ""
                Triple(a, valorDoAluno(dadosCongelados, a), pagoEm)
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
            .padding(horizontal = 18.dp),
    ) {
        // Titulo e seletor de mes dentro da lista: em altura
        // pequena (paisagem, fonte grande) rolam junto em vez de
        // espremer a lista ate cortar; Voltar fica fixo embaixo.
        LazyColumn(
            Modifier.weight(1f),
            state = listaState,
            // Conteudo rola por baixo do cabecalho, blur de verdade
            // igual ao formulario: padding fora da lista recortava
            // tudo abaixo dele e o desfoque gravava fundo solido.
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = topoPadding,
                bottom = 16.dp,
            ),
        ) {
            item {
                TextoQualifica(
                    "Pagamentos de " + nomeMes(mes),
                    19,
                    FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 22.dp, bottom = 18.dp)
                        .semantics { heading() },
                    espacamento = -0.38f,
                )
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BotaoSeta("‹", true, "Mês anterior") { desloc -= 1 }
                    Column(
                        Modifier.weight(1f)
                            // Trocar de mes anuncia mes, contagem e
                            // total no TalkBack, sem tirar o foco
                            // da seta que foi tocada.
                            .semantics(mergeDescendants = true) {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription =
                                    nomeMes(mes)
                                        .replaceFirstChar { it.uppercase(PT_BR) } +
                                        " de " + mes.year + ": " +
                                        "${pagos.size} pagamento" +
                                        "${if (pagos.size == 1) "" else "s"}, " +
                                        fmtValor(total)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        TextoQualifica(
                            nomeMes(mes).replaceFirstChar { it.uppercase(PT_BR) } +
                                " de " + mes.year,
                            18,
                            FontWeight.ExtraBold,
                            espacamento = -0.36f,
                            maxLinhas = 1,
                        )
                        TextoQualifica(
                            "${pagos.size} pagamento" +
                                "${if (pagos.size == 1) "" else "s"} · " +
                                fmtValor(total),
                            13,
                            cor = CinzaTexto,
                            modifier = Modifier.padding(top = 2.dp),
                            maxLinhas = 1,
                        )
                    }
                    BotaoSeta("›", desloc < 0, "Próximo mês") {
                        desloc = minOf(0, desloc + 1)
                    }
                }
            }
            if (pagos.isEmpty()) {
                item {
                    TextoQualifica(
                        "Nenhum pagamento registrado neste mês.",
                        14,
                        cor = CinzaTexto,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        alinhamento = TextAlign.Center,
                    )
                }
            }
            itemsIndexed(pagos, key = { indice, item -> indice to item.first.nome }) { indice, (a, valor, pagoEm) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        // Subida de 450 ms do .aluno antigo, uma vez
                        // por mes e aluno nesta sessao: rolar nao
                        // repete e trocar de mes nao deixa buraco.
                        .subirAoEntrar(
                            duracaoMs = 450,
                            chave = "hist-" + chave + "-" + indice +
                                "-" + a.nome,
                        )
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
                        TextoQualifica(a.nome, 16, FontWeight.Bold, espacamento = -0.16f, maxLinhas = 1)
                        TextoQualifica(
                            a.curso + " · pago em " + pagoEm,
                            12.5,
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
                if (!ativa) disabled()
            }
            .pressionavel(habilitado = ativa, raioAnelDp = 14) { aoClicar() }
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF1F5F9)),
        contentAlignment = Alignment.Center,
    ) {
        TextoQualifica(
            texto, 24, FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics { },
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
    aoPodeSalvar: () -> Boolean = { true },
    aoSalvar: (aoSucesso: () -> Unit) -> Boolean,
    aoAviso: (AvisoCartao) -> Unit,
) {
    // Retrato da abertura para a reserva: importar backup com as
    // configuracoes abertas zera o rascunho e troca os dados, e sem
    // congelar os campos trocavam para os valores importados no
    // meio da saida da tela.
    val dadosCongelados = remember { dados }
    // Rascunho congelado na abertura, igual ao formulario: ler o
    // parametro a cada recomposicao fazia os campos reverterem
    // para os valores salvos quando importar zerava o rascunho
    // durante a saida da tela.
    val rascunhoCongelado = remember { rascunho }
    val rascunhoEfetivo = rascunhoCongelado ?: remember {
        RascunhoConfig(
            valorBasica = formatarValorCampo(
                dadosCongelados.valores[CURSO_BASICA] ?: 150.0,
            ),
            valorAvancada = formatarValorCampo(
                dadosCongelados.valores[CURSO_AVANCADA] ?: 200.0,
            ),
            msgAntes = dadosCongelados.msgAntes,
            msgHoje = dadosCongelados.msgHoje,
            msgDepois = dadosCongelados.msgDepois,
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
            // Igual ao formulario: teclado encolhe a rolagem e o
            // campo focado (mensagens no fim) nao fica atras dele.
            .paddingTecladoENavegacao()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp)
            .padding(top = topoPadding + 22.dp, bottom = 22.dp),
    ) {
        TextoQualifica(
            "Mensalidade e mensagem",
            19,
            FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 18.dp)
                .semantics { heading() },
            espacamento = -0.38f,
        )
        Campo(
            "Informática Básica (R$)",
            valorBasica,
            { valorBasica = it },
            KeyboardType.Decimal,
            maxCaracteres = 20,
            proximoCampo = true,
        )
        Campo(
            "Informática Básica e Avançada (R$)",
            valorAvancada,
            { valorAvancada = it },
            KeyboardType.Decimal,
            maxCaracteres = 20,
            proximoCampo = true,
        )
        Campo(
            "Mensagem antes do vencimento", msgAntes,
            { msgAntes = it }, linhas = 4, maxCaracteres = MAX_MSG,
        )
        Campo(
            "Mensagem no dia do vencimento", msgHoje,
            { msgHoje = it }, linhas = 4, maxCaracteres = MAX_MSG,
        )
        Campo(
            "Mensagem depois do vencimento", msgDepois,
            { msgDepois = it }, linhas = 4, maxCaracteres = MAX_MSG,
        )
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
                // Checar antes de mutar: salvar durante a
                // importacao alterava os dados em memoria mesmo
                // com o aoSalvar recusando depois, e a mutacao
                // entrava na proxima gravacao sem aviso.
                if (!aoPodeSalvar()) {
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
                // So anuncia sucesso depois de gravar de verdade
                // em IO; a falha ja vira cartao no gravar() do App.
                aoSalvar {
                    aoAviso(
                        AvisoCartao(
                            "Tudo salvo",
                            "Os valores e as mensagens foram atualizados.",
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
    }
}

@Composable
fun Gaveta(
    aberta: Boolean,
    exportando: Boolean = false,
    importando: Boolean = false,
    aoFechar: () -> Unit,
    aoConfig: () -> Unit,
    aoExportar: () -> Unit,
    aoImportar: () -> Unit,
) {
    val focoPrimeiroItem = remember { FocusRequester() }
    // Rolagem fora da AnimatedVisibility: fechar e reabrir mantem a
    // posicao, como o DOM da gaveta antiga.
    val rolagemGaveta = rememberScrollState()
    val ctxGaveta = LocalContext.current
    LaunchedEffect(aberta) {
        // So com acessibilidade ativa: no toque comum o foco
        // desenhava o anel azul no primeiro item sem necessidade.
        // Teclado chega aos itens com Tab, fundo isolado.
        if (aberta && acessibilidadeAtiva(ctxGaveta)) {
            delay(350)
            runCatching { focoPrimeiroItem.requestFocus() }
        }
    }
    AnimatedVisibility(
        visible = aberta,
        enter = fadeIn(tween(250)),
        // Saida de 300 ms igual ao deslize do painel: com 250 o veu
        // sumia antes e o toque atravessava nos ultimos 50 ms.
        exit = fadeOut(tween(300)),
    ) {
        // Veu consome o toque ate o fim da saida; so fecha se aberta.
        // consumirToque fora do detector: dentro, ele comia a subida
        // do toque antes do detector e tocar fora nao fechava.
        Box(
            Modifier
                .fillMaxSize()
                .background(Marinho.copy(alpha = 0.45f))
                .consumirToque()
                .pointerInput(aberta) {
                    detectTapGestures(onTap = { if (aberta) aoFechar() })
                },
        )
    }
    // Deslize pela largura da propria gaveta, como o
    // translateX(105%) do antigo: com a AnimatedVisibility em tela
    // cheia, o deslocamento era a largura da tela e o painel
    // entrava atrasado e mais rapido que o desenho aprovado.
    // Gaveta sempre da direita, como no antigo: em idioma RTL o
    // CenterEnd virava esquerda e o deslize de +largura entrava
    // pelo meio da tela. LTR forcado so no painel.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        // min(86vw, 320px) do antigo.
        val larguraGaveta = minOf(maxWidth * 0.86f, 320.dp)
        AnimatedVisibility(
            visible = aberta,
            enter = slideInHorizontally(tween(300, easing = CubicBezierEasing(0.32f, 0.72f, 0.24f, 1f))) { it },
            exit = slideOutHorizontally(tween(300, easing = CubicBezierEasing(0.32f, 0.72f, 0.24f, 1f))) { it },
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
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
                    // Insets fora da rolagem: dentro, o respiro
                    // do topo rolava junto e o conteudo passava
                    // por baixo da barra de status ao rolar.
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rolagemGaveta)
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
                        TextoQualifica("Qualifica", 20, FontWeight.ExtraBold, espacamento = -0.4f)
                    }
                }
                // Importando ou exportando, os itens desabilitam com
                // estado visivel em vez de falhar em silencio.
                val ocupado = exportando || importando
                ItemMenu(
                    "R$", "Mensalidade e mensagem",
                    if (importando) {
                        "Aguarde a importação terminar"
                    } else {
                        "Valores por curso e texto de cobrança"
                    },
                    aberta && !importando, aoConfig, focoPrimeiroItem,
                    esmaecido = importando,
                )
                ItemMenu(
                    "↓", "Exportar backup",
                    when {
                        exportando -> "Exportando backup…"
                        importando -> "Aguarde a importação terminar"
                        else -> "Salvar os alunos em um arquivo"
                    },
                    aberta && !ocupado, aoExportar, esmaecido = ocupado,
                )
                ItemMenu(
                    "↑", "Importar backup",
                    when {
                        importando -> "Importando backup…"
                        exportando -> "Aguarde a exportação terminar"
                        else -> "Recuperar alunos de um arquivo"
                    },
                    aberta && !ocupado, aoImportar, esmaecido = ocupado,
                )
                TextoQualifica(
                    "Os dados ficam salvos neste celular. Faça backup de vez em " +
                        "quando para não perder os cadastros.",
                    12.5,
                    cor = CinzaTexto,
                    modifier = Modifier.padding(top = 22.dp),
                )
            }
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
    // Esmaecer so por ocupacao: fechar a gaveta desativa os itens
    // para o toque, mas eles nao podem apagar de repente no meio
    // do deslize de saida.
    esmaecido: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .alpha(if (esmaecido) 0.45f else 1f)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!ativa) disabled()
            }
            .then(if (foco != null) Modifier.focusRequester(foco) else Modifier)
            .pressionavel(habilitado = ativa, raioAnelDp = 16) { aoClicar() }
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
                12.5,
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
    chave: Int = 0,
    aoFechar: () -> Unit,
    aoDescartar: () -> Unit,
    aoCompartilhar: () -> Unit,
) {
    // Foco e entrada chaveados pela identidade do aviso: aviso novo
    // por cima do anterior foca e sobe de novo, sem herdar o estado.
    val focoPrimario = remember(chave) { FocusRequester() }
    val focoCancelar = remember(chave) { FocusRequester() }
    // Carencia de 450 ms: aviso assincrono nao rouba o toque que
    // era para a tela, nem o segundo toque fecha antes de ler.
    var carencia by remember(chave) { mutableStateOf(true) }
    LaunchedEffect(chave, visivel) {
        if (visivel) {
            carencia = true
            delay(450)
            carencia = false
        }
    }
    val destrutivo = aviso.acao == "Excluir"
    var entrou by remember(chave) { mutableStateOf(false) }
    val ctxAviso = LocalContext.current
    LaunchedEffect(chave, visivel) {
        if (visivel) {
            entrou = true
            if (acessibilidadeAtiva(ctxAviso)) {
                delay(350)
                runCatching { focoPrimario.requestFocus() }
            }
        }
    }
    // Cartao sobe 24 dp na entrada e desce 24 dp na saida, 250 ms,
    // como o fecharAviso do antigo. Nasce deslocado (entrou falso)
    // para a entrada animar de verdade.
    val subida = animateFloatAsState(
        if (visivel && entrou) 0f else 24f,
        tween(250, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "avisoSubida",
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A).copy(alpha = 0.45f))
            // Fora do detector, senao come a subida e o toque fora
            // nao fecha o aviso (ver veu da gaveta).
            .consumirToque()
            .pointerInput(visivel) {
                detectTapGestures(onTap = { if (visivel && !carencia) aoDescartar() })
            },
    )
    BoxWithConstraints(
        Modifier.fillMaxSize().paddingTecladoENavegacao(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Altura maxima com rolagem do texto: aviso longo ou fonte
        // grande nao empurra os botoes para fora da tela.
        val alturaMaxima = maxHeight * 0.85f
        Column(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .heightIn(max = alturaMaxima)
                .padding(16.dp)
                .graphicsLayer { translationY = subida.value.dp.toPx() }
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
            Column(
                Modifier.weight(1f, fill = false)
                    // Chaveado pelo aviso: aviso novo por cima do
                    // anterior nao herda a rolagem dele e nao nasce
                    // com o titulo escondido.
                    .verticalScroll(remember(chave) { ScrollState(0) }),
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
            }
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
                    ) { if (visivel && !carencia) aoCompartilhar() }
                    BotaoQualifica(
                        "Fechar",
                        Color(0xFFF1F5F9),
                        Marinho,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    ) { if (visivel && !carencia) aoFechar() }
                } else if (aviso.acao != null) {
                    BotaoQualifica(
                        aviso.acao,
                        Azul,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .then(
                                if (destrutivo) Modifier
                                else Modifier.focusRequester(focoPrimario),
                            ),
                    ) {
                        if (visivel && !carencia) {
                            aoFechar()
                            aviso.aoConfirmar?.invoke()
                        }
                    }
                    BotaoQualifica(
                        "Cancelar",
                        Color(0xFFF1F5F9),
                        Marinho,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .then(
                                if (destrutivo) {
                                    Modifier.focusRequester(focoPrimario)
                                } else {
                                    Modifier
                                },
                            ),
                    ) { if (visivel && !carencia) aoDescartar() }
                } else {
                    BotaoQualifica(
                        "Entendi",
                        Azul,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .focusRequester(focoPrimario),
                    ) { if (visivel && !carencia) aoFechar() }
                }
            }
        }
    }
}

@Composable
fun CartaoEditarNome(
    nomeAtual: String,
    visivel: Boolean = true,
    chaveAbertura: Int = 0,
    aoFechar: () -> Unit,
    aoSalvar: (String) -> Unit,
) {
    // Estado chaveado por abertura: reabrir durante a saida nao
    // herda texto nem foco da abertura anterior.
    // Cursor no fim do nome atual, como o focus() do antigo:
    // digitar sem tocar no campo continua o nome, nao prepende.
    var nome by remember(chaveAbertura) {
        mutableStateOf(
            TextFieldValue(nomeAtual, TextRange(nomeAtual.length)),
        )
    }
    val foco = remember(chaveAbertura) { FocusRequester() }
    // Salvar com nome vazio nao pode ser toque morto: erro inline
    // com anuncio, some ao digitar.
    var erroNome by remember(chaveAbertura) { mutableStateOf(false) }
    val focoLocalNome = LocalFocusManager.current
    var entrou by remember(chaveAbertura) { mutableStateOf(false) }
    LaunchedEffect(chaveAbertura, visivel) {
        if (visivel) {
            entrou = true
            delay(250)
            runCatching { foco.requestFocus() }
        }
    }
    // Sobe 24 dp na entrada e desce na saida, igual ao aviso.
    val subida = animateFloatAsState(
        if (visivel && entrou) 0f else 24f,
        tween(250, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "nomeSubida",
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Marinho.copy(alpha = 0.45f))
            .consumirToque()
            .pointerInput(visivel) {
                detectTapGestures(onTap = { if (visivel) aoFechar() })
            },
    )
    BoxWithConstraints(
        Modifier.fillMaxSize().paddingTecladoENavegacao(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val alturaMaxima = maxHeight * 0.85f
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .heightIn(max = alturaMaxima)
                .padding(horizontal = 18.dp, vertical = 22.dp)
                .graphicsLayer { translationY = subida.value.dp.toPx() }
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .semantics {
                    paneTitle = "Seu nome"
                    liveRegion = LiveRegionMode.Polite
                }
                .consumirToque()
                .padding(24.dp),
        ) {
            Column(
                Modifier.weight(1f, fill = false)
                    .verticalScroll(
                        remember(chaveAbertura) { ScrollState(0) },
                    ),
            ) {
                TextoQualifica("Seu nome", 20, FontWeight.ExtraBold, espacamento = -0.4f)
                TextoQualifica(
                    "É assim que o aplicativo vai te receber.",
                    14,
                    cor = CinzaTexto,
                    modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
                )
                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        if (visivel) {
                            erroNome = false
                            // Teto igual ao dos outros campos, com a
                            // selecao presa ao texto que ficou.
                            nome = if (it.text.length <= MAX_NOME) {
                                it
                            } else {
                                it.copy(
                                    text = cortarTextoSeguro(it.text, MAX_NOME),
                                    selection = TextRange(
                                        minOf(it.selection.start, MAX_NOME),
                                        minOf(it.selection.end, MAX_NOME),
                                    ),
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(foco)
                        .semantics { contentDescription = "Seu nome" },
                    placeholder = {
                        TextoQualifica("Seu nome", 16, cor = CinzaTexto)
                    },
                    singleLine = true,
                    isError = erroNome,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (visivel && nome.text.trim().isEmpty()) {
                                erroNome = true
                            } else if (visivel) {
                                aoSalvar(apararTexto(nome.text))
                            }
                        },
                    ),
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
                        errorBorderColor = Color(0xFFB91C1C),
                        errorCursorColor = Color(0xFFB91C1C),
                    ),
                )
                AnimatedVisibility(
                    visible = erroNome,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(180)),
                ) {
                    TextoQualifica(
                        "Digite seu nome para salvar.",
                        13,
                        FontWeight.SemiBold,
                        Color(0xFFB91C1C),
                        Modifier.padding(top = 8.dp).semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                    )
                }
            }
            Row(
                Modifier.padding(top = 16.dp).height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BotaoQualifica(
                    "Cancelar", Color(0xFFF1F5F9), Marinho,
                    Modifier.weight(1f).fillMaxHeight(),
                ) {
                    if (visivel) {
                        focoLocalNome.clearFocus()
                        aoFechar()
                    }
                }
                BotaoQualifica(
                    "Salvar", Azul,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    if (visivel && nome.text.trim().isEmpty()) {
                        erroNome = true
                        runCatching { foco.requestFocus() }
                    } else if (visivel) {
                        focoLocalNome.clearFocus()
                        aoSalvar(apararTexto(nome.text))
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
    val surgeIsotipo = animateFloatAsState(
        if (isotipoEntrou) 1f else 0f,
        tween(550, easing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.2f)),
        label = "isotipoPrimeiraVez",
    )
    // Altura pequena nao corta: coluna interna com altura minima da
    // tela centra quando cabe e rola quando nao cabe (arranjo
    // centrado direto na rolagem cortava o topo).
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .semantics { paneTitle = "Como você se chama?" }
            .consumirToque()
            .statusBarsPadding()
            .paddingTecladoENavegacao(),
    ) {
    val alturaTela = maxHeight
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = alturaTela)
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
                .graphicsLayer {
                    translationY =
                        (14f * (1f - surgeIsotipo.value)).dp.toPx()
                    scaleX = 0.72f + 0.28f * surgeIsotipo.value
                    scaleY = 0.72f + 0.28f * surgeIsotipo.value
                    alpha = surgeIsotipo.value.coerceIn(0f, 1f)
                },
            contentScale = ContentScale.Fit,
        )
        TextoQualifica(
            "Como você se chama?", 26, FontWeight.ExtraBold,
            alinhamento = TextAlign.Center,
            espacamento = -0.52f,
        )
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
            onValueChange = { nome = cortarTextoSeguro(it, MAX_NOME) },
            modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth()
                .semantics { contentDescription = "Seu nome" },
            placeholder = { TextoQualifica("Seu nome", 18, cor = CinzaTexto) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    val n = apararTexto(nome)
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
                .heightIn(min = 48.dp)
                .alpha(if (expandindo) 0f else 1f)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    if (expandindo) disabled()
                }
                .onGloballyPositioned {
                    origemBotao = it.positionInRoot()
                    tamanhoBotao = it.size
                }
                .pressionavel(habilitado = !expandindo, raioAnelDp = 12) {
                    val n = apararTexto(nome)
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
            contentAlignment = Alignment.Center,
        ) {
            TextoQualifica("Continuar", 15, FontWeight.Bold, Color.White)
        }
    }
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
    val alfaTitulo = animateFloatAsState(
        if (textoVisivel) 1f else 0f,
        tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "titulo",
    )
    val alfaNome = animateFloatAsState(
        if (nomeVisivel) 1f else 0f,
        tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f)),
        label = "nome",
    )
    val alfaSaida = animateFloatAsState(
        if (saindo) 0f else 1f,
        tween(400),
        label = "saidaBemVindo",
    )
    val densidade = LocalDensity.current
    BoxWithConstraints(
        Modifier.fillMaxSize().consumirToque()
            .graphicsLayer { alpha = alfaSaida.value }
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
                // Respiro lateral do antigo (28 px): nome comprido ou
                // fonte grande quebra centrado, nao estoura a tela.
                Modifier.fillMaxSize().padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                TextoQualifica(
                    "BEM-VINDO",
                    15,
                    FontWeight.Bold,
                    Color(0xFFBFDBFE),
                    Modifier.graphicsLayer {
                        translationY =
                            (16f * (1f - alfaTitulo.value)).dp.toPx()
                        alpha = alfaTitulo.value
                    },
                    alinhamento = TextAlign.Center,
                    espacamento = 3.3f,
                )
                TextoQualifica(
                    nome,
                    36,
                    FontWeight.ExtraBold,
                    Color.White,
                    Modifier
                        .padding(top = 10.dp)
                        .graphicsLayer {
                            translationY =
                                (16f * (1f - alfaNome.value)).dp.toPx()
                            alpha = alfaNome.value
                        },
                    alinhamento = TextAlign.Center,
                    espacamento = -0.72f,
                    maxLinhas = 2,
                )
            }
        }
    }
}

data class QuadradoBemVindo(
    val esquerdaPct: Float,
    val tamanho: Float,
    val verde: Boolean,
    val atrasoMs: Long,
    val duracaoMs: Int,
    val giro: Float,
)

@Composable
fun QuadradosSubindo() {
    // Igual ao antigo: 14 quadrados em posicao, tamanho, cor, atraso,
    // duracao e giro aleatorios, subindo 75% da altura da tela.
    val quadrados = remember {
        List(14) {
            QuadradoBemVindo(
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
        val densidadeQuadrados = LocalDensity.current
        val larguraPx = with(densidadeQuadrados) { maxWidth.toPx() }
        val alturaPx = with(densidadeQuadrados) { maxHeight.toPx() }
        quadrados.forEach { q ->
            val progresso = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(q.atrasoMs)
                progresso.animateTo(
                    1f,
                    tween(q.duracaoMs, easing = CubicBezierEasing(0.2f, 0.7f, 0.3f, 1f)),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(q.tamanho.dp)
                    .graphicsLayer {
                        val p = progresso.value
                        translationX = larguraPx * (q.esquerdaPct / 100f)
                        translationY = -alturaPx * 0.75f * p
                        alpha = when {
                            p < 0.18f -> p / 0.18f * 0.95f
                            else -> (1f - p) / 0.82f * 0.95f
                        }
                        rotationZ = p * q.giro
                    }
                    .background(
                        if (q.verde) {
                            VerdeAzulado
                        } else {
                            Color(0xFFBFDBFE).copy(alpha = 0.85f)
                        },
                    ),
            )
        }
    }
}
