import java.util.Base64
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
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
    implementation("androidx.compose.ui:ui-text-google-fonts")
    implementation("dev.chrisbanes.haze:haze:1.7.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
