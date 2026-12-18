import io.github.jwharm.flatpakgradlegenerator.FlatpakGradleGeneratorTask

plugins {
    kotlin("multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("io.github.jwharm.flatpak-gradle-generator")
}

kotlin {
    jvmToolchain(21)

    android {
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 26
        compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }

    jvm()
    js {
        browser()
    }

    wasmJs {
        browser()
    }

    sourceSets {
        val commonMain = getByName("commonMain")
        val androidMain = getByName("androidMain")
        val jvmMain = getByName("jvmMain")
        val jsMain = getByName("jsMain")
        val wasmJsMain = getByName("wasmJsMain")

        // Code shared by Android and desktop (JVM APIs), not by web.
        val jvmCommonMain = create("jvmCommonMain") {
            dependsOn(commonMain)
        }
        // Code shared by desktop and web.
        val nonAndroidMain = create("nonAndroidMain") {
            dependsOn(commonMain)
        }
        val webMain = create("webMain") {
            dependsOn(nonAndroidMain)
        }

        androidMain.dependsOn(jvmCommonMain)
        jvmMain.dependsOn(jvmCommonMain)
        jvmMain.dependsOn(nonAndroidMain)
        jsMain.dependsOn(webMain)
        wasmJsMain.dependsOn(webMain)
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
            "kotlin.uuid.ExperimentalUuidApi",
        )
    }
}

val flatpakOnlyArch: Provider<String> = providers.gradleProperty("flatpakOnlyArch").orElse("host")

tasks.named<FlatpakGradleGeneratorTask>("flatpakGradleGenerator") {
    outputFile.set(
        rootProject.layout.projectDirectory.file(
            "flatpak/dependencies/${flatpakOnlyArch.get()}/${project.name}.json"
        )
    )
    downloadDirectory.set("offline-repository")
    onlyArches.set(flatpakOnlyArch)
    includeConfigurations.set(
        setOf(
            "jvmCompileClasspath",
            "jvmRuntimeClasspath",
            "kspJvm",
        )
    )

    doFirst {
        outputFile.get().asFile.parentFile.mkdirs()
    }
}
