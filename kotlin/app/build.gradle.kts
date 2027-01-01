import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.Internal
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

    // Pacote ja baixado e conferido, reaproveitado entre builds.
    // No CI essa pasta vem do cache chaveado pelo SHA-256 do pacote,
    // entao o download so acontece quando a fonte muda.
    @get:Internal
    abstract val cacheDir: DirectoryProperty

    @get:OutputDirectory
    abstract val destinoRes: DirectoryProperty

    @get:OutputDirectory
    abstract val destinoAssets: DirectoryProperty

    private fun sha256De(arquivo: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        arquivo.inputStream().use { entrada ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val lidos = entrada.read(buffer)
                if (lidos < 0) break
                digest.update(buffer, 0, lidos)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    // Baixa com teto de bytes e ate 3 tentativas para falha de rede,
    // HTTP 429/5xx ou SHA que nao confere. HTTP 4xx (fora 429) e
    // pacote acima do teto falham na hora, sem repetir.
    private fun baixar(destino: File) {
        val tetoBytes = 256L * 1024 * 1024
        var ultimoErro: IOException? = null
        for (tentativa in 1..3) {
            try {
                val conexao = URI(url.get()).toURL()
                    .openConnection() as HttpURLConnection
                conexao.connectTimeout = 30_000
                conexao.readTimeout = 60_000
                val codigo = conexao.responseCode
                if (codigo != 200) {
                    if (codigo in 400..499 && codigo != 429) {
                        throw IllegalStateException(
                            "Download da Inter respondeu HTTP $codigo",
                        )
                    }
                    throw IOException(
                        "Download da Inter respondeu HTTP $codigo",
                    )
                }
                val anunciado = conexao.contentLengthLong
                check(anunciado < 0 || anunciado <= tetoBytes) {
                    "Pacote da Inter anunciado com $anunciado bytes, " +
                        "acima do teto de $tetoBytes"
                }
                conexao.inputStream.use { entrada ->
                    destino.outputStream().use { saida ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val lidos = entrada.read(buffer)
                            if (lidos < 0) break
                            total += lidos
                            check(total <= tetoBytes) {
                                "Pacote da Inter passou do teto de " +
                                    "$tetoBytes bytes"
                            }
                            saida.write(buffer, 0, lidos)
                        }
                    }
                }
                val obtido = sha256De(destino)
                if (obtido != sha256.get()) {
                    throw IOException(
                        "SHA-256 do pacote da Inter nao confere: $obtido",
                    )
                }
                return
            } catch (e: IOException) {
                ultimoErro = e
                destino.delete()
                if (tentativa < 3) Thread.sleep(2_000L * tentativa)
            }
        }
        throw ultimoErro
            ?: IllegalStateException("Download da Inter falhou")
    }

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
        // Reaproveita o pacote do cache se o SHA-256 conferir; senao
        // baixa para arquivo temporario e confere o SHA-256 do
        // arquivo completo antes de extrair qualquer coisa. Conferir
        // sobre o stream de entrada nao bastava: o ZipInputStream nao
        // consome o pacote inteiro, entao o hash saia parcial.
        val pastaCache = cacheDir.get().asFile
        pastaCache.mkdirs()
        val emCache = pastaCache.resolve(
            url.get().substringAfterLast('/'),
        )
        val arquivo = temporaryDir.resolve("inter.zip")
        try {
            if (emCache.isFile && sha256De(emCache) == sha256.get()) {
                emCache.copyTo(arquivo, overwrite = true)
            } else {
                emCache.delete()
                baixar(arquivo)
                // Guardar no cache e otimizacao: se falhar, o build
                // segue com o pacote ja conferido em maos. Cache
                // interrompido e detectado pelo SHA na proxima vez.
                try {
                    arquivo.copyTo(emCache, overwrite = true)
                } catch (e: Exception) {
                    println(
                        "Aviso: nao foi possivel guardar a Inter " +
                            "no cache: ${e.message}",
                    )
                }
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
    cacheDir.set(layout.buildDirectory.dir("inter-cache"))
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
    // Explicita porque o codigo usa kotlinx.coroutines direto; a
    // versao e a mesma que lifecycle 2.8.7 e o Compose BOM ja
    // traziam, entao nada muda no grafo resolvido.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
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
