import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.mavenPublish)
}

kotlin {
    jvm()

    js {
        browser()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    iosArm64()
    iosSimulatorArm64()

    android {
        namespace = "cn.enaium.swing.ui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.animation)
            api(libs.compose.ui)
            implementation(libs.kotlinx.coroutinesCore)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.compose.uiTest)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
        }
    }
}

group = "cn.enaium.swing"
version = providers.gradleProperty("VERSION_NAME").getOrElse("1.0.1")

mavenPublishing {
    coordinates(artifactId = rootProject.name)
    publishToMavenCentral()

    // An explicit signAllPublications property is handled by the plugin itself.
    val hasSigningKey = providers.gradleProperty("signingInMemoryKey").isPresent ||
        providers.gradleProperty("signing.secretKeyRingFile").isPresent
    if (hasSigningKey && !providers.gradleProperty("signAllPublications").isPresent) {
        signAllPublications()
    }

    pom {
        val repository = "github.com/Enaium/${rootProject.name}"
        name.set("Swing KMP")
        description.set("Kotlin Multiplatform / Compose Multiplatform recreation of Java Swing components.")
        url.set("https://$repository")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/license/mit/")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("enaium")
                name.set("Enaium")
                url.set("https://github.com/Enaium")
            }
        }
        scm {
            url.set("https://$repository")
            connection.set("scm:git:https://$repository.git")
            developerConnection.set("scm:git:ssh://git@$repository.git")
        }
    }
}
