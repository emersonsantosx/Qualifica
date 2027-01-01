import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// As logos originais ficam em base64 fora de res/ (kotlin/assets-src):
// o AAPT rejeita qualquer arquivo .b64 dentro de res/. O Gradle decodifica
// para uma pasta gerada antes de mesclar os recursos, sem etapa no workflow.
val logosGeradas = layout.buildDirectory.dir("generated/logos/res")
val decodificarLogos = tasks.register("decodificarLogos") {
    val origem = rootProject.layout.projectDirectory.dir("assets-src")
    inputs.dir(origem)
    outputs.dir(logosGeradas)
    doLast {
        val destino = logosGeradas.get().asFile.resolve("drawable-nodpi")
        destino.mkdirs()
        listOf("logo_abertura", "logo_completa", "logo_isotipo").forEach { nome ->
            val texto = origem.file("$nome.png.b64").asFile.readText()
                .filterNot { it.isWhitespace() }
            destino.resolve("$nome.png")
                .writeBytes(Base64.getDecoder().decode(texto))
        }
    }
}
// builtBy declara a dependencia para toda tarefa que consome a pasta
// gerada, inclusive mapDebugSourceSetPaths, sem dependsOn solto.
val logosRes = files(logosGeradas).builtBy(decodificarLogos)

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
    sourceSets {
        getByName("main") { res.srcDir(logosRes) }
    }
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
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
