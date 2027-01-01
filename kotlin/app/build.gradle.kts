import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// As logos originais ficam em base64 fora de res/ (kotlin/assets-src):
// o AAPT rejeita qualquer arquivo .b64 dentro de res/. O Gradle decodifica
// para uma pasta gerada registrada como fonte de recursos da variante,
// sem etapa no workflow. Registrar via files().builtBy em res.srcDir nao
// bastava: a colecao era avaliada vazia antes da pasta existir e as logos
// nao entravam no R.
abstract class DecodificarLogos : DefaultTask() {
    @get:InputDirectory
    abstract val origem: DirectoryProperty

    @get:OutputDirectory
    abstract val destino: DirectoryProperty

    @TaskAction
    fun executar() {
        val pasta = destino.get().asFile.resolve("drawable-nodpi")
        pasta.mkdirs()
        listOf("logo_abertura", "logo_completa", "logo_isotipo").forEach { nome ->
            val texto = origem.file("$nome.png.b64").get().asFile.readText()
                .filterNot { it.isWhitespace() }
            pasta.resolve("$nome.png")
                .writeBytes(Base64.getDecoder().decode(texto))
        }
    }
}


// Inter embutida no APK para funcionar offline desde a primeira
// abertura. O binario da fonte nao passa pelo push de texto, entao o
// build baixa o pacote oficial do rsms/inter, confere o SHA-256 e
// extrai so os pesos usados (400, 500, 600, 700 e 800) mais a licenca
// OFL, que vai nos assets. Nada de Google Fonts em tempo de execucao.
abstract class BaixarInter : DefaultTask() {
    @get:Input
    abstract val url: org.gradle.api.provider.Property<String>

    @get:Input
    abstract val sha256: org.gradle.api.provider.Property<String>

    @get:OutputDirectory
    abstract val destinoRes: DirectoryProperty

    @get:OutputDirectory
    abstract val destinoAssets: DirectoryProperty

    @TaskAction
    fun executar() {
        val pesos = mapOf(
            "extras/ttf/Inter-Regular.ttf" to "inter_regular.ttf",
            "extras/ttf/Inter-Medium.ttf" to "inter_medium.ttf",
            "extras/ttf/Inter-SemiBold.ttf" to "inter_semibold.ttf",
            "extras/ttf/Inter-Bold.ttf" to "inter_bold.ttf",
            "extras/ttf/Inter-ExtraBold.ttf" to "inter_extrabold.ttf",
        )
        val pastaFontes = destinoRes.get().asFile.resolve("font")
        pastaFontes.mkdirs()
        val pastaAssets = destinoAssets.get().asFile
        pastaAssets.mkdirs()
        // Baixa para arquivo temporario e confere o SHA-256 do
        // arquivo completo antes de extrair qualquer coisa. Conferir
        // sobre o stream de entrada nao bastava: o ZipInputStream nao
        // consome o pacote inteiro, entao o hash saia parcial.
        val arquivo = temporaryDir.resolve("inter.zip")
        try {
            val conexao = URI(url.get()).toURL()
                .openConnection() as HttpURLConnection
            conexao.connectTimeout = 30_000
            conexao.readTimeout = 60_000
            conexao.inputStream.use { entrada ->
                arquivo.outputStream().use { saida -> entrada.copyTo(saida) }
            }
            val digest = MessageDigest.getInstance("SHA-256")
            arquivo.inputStream().use { entrada ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val lidos = entrada.read(buffer)
                    if (lidos < 0) break
                    digest.update(buffer, 0, lidos)
                }
            }
            val obtido = digest.digest()
                .joinToString("") { "%02x".format(it) }
            check(obtido == sha256.get()) {
                "SHA-256 do pacote da Inter nao confere: $obtido"
            }
            val encontrados = mutableSetOf<String>()
            ZipFile(arquivo).use { zip ->
                val itens = zip.entries()
                while (itens.hasMoreElements()) {
                    val item = itens.nextElement()
                    val destino = when {
                        item.name in pesos ->
                            pastaFontes.resolve(pesos.getValue(item.name))
                        item.name == "LICENSE.txt" ->
                            pastaAssets.resolve("inter-licenca.txt")
                        else -> null
                    }
                    if (destino != null) {
                        zip.getInputStream(item).use { entrada ->
                            destino.outputStream().use { saida ->
                                entrada.copyTo(saida)
                            }
                        }
                        encontrados += item.name
                    }
                }
            }
            check(encontrados.containsAll(pesos.keys + "LICENSE.txt")) {
                "Pacote da Inter sem todos os pesos: $encontrados"
            }
        } finally {
            arquivo.delete()
        }
    }
}

val baixarInter = tasks.register<BaixarInter>("baixarInter") {
    url.set("https://github.com/rsms/inter/releases/download/v4.1/Inter-4.1.zip")
    sha256.set("9883fdd4a49d4fb66bd8177ba6625ef9a64aa45899767dde3d36aa425756b11e")
    destinoRes.set(layout.buildDirectory.dir("generated/inter/res"))
    destinoAssets.set(layout.buildDirectory.dir("generated/inter/assets"))
}

val decodificarLogos = tasks.register<DecodificarLogos>("decodificarLogos") {
    origem.set(rootProject.layout.projectDirectory.dir("assets-src"))
    destino.set(layout.buildDirectory.dir("generated/logos/res"))
}

androidComponents {
    onVariants { variante ->
        variante.sources.res?.addGeneratedSourceDirectory(
            decodificarLogos,
            DecodificarLogos::destino,
        )
        variante.sources.res?.addGeneratedSourceDirectory(
            baixarInter,
            BaixarInter::destinoRes,
        )
        variante.sources.assets?.addGeneratedSourceDirectory(
            baixarInter,
            BaixarInter::destinoAssets,
        )
    }
}

android {
    namespace = "com.emery.qualifica"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.emery.qualifica"
        minSdk = 26
        targetSdk = 36
        versionCode = 20000
        versionName = "2.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
