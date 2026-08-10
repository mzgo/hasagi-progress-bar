import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

plugins {
    kotlin("jvm") version "2.3.20"
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = providers.gradleProperty("group").get()
version = providers.gradleProperty("version").get()

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        val localIdePath = providers.gradleProperty("localIdePath").orNull
        if (localIdePath.isNullOrBlank()) {
            intellijIdeaCommunity(providers.gradleProperty("platformVersion"))
        } else {
            local(localIdePath)
        }
    }

    testImplementation(kotlin("test"))
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

tasks.withType<KotlinJvmCompile>().configureEach {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
}

java {
    providers.gradleProperty("buildJavaVersion").orNull?.toIntOrNull()?.let { buildJavaVersion ->
        toolchain.languageVersion.set(JavaLanguageVersion.of(buildJavaVersion))
    }
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

intellijPlatform {
    buildSearchableOptions = false

    pluginConfiguration {
        name = "Hasagi Progress Bar"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = "242"
            untilBuild = "262.*"
        }
    }

    pluginVerification {
        ides {
            current()
            providers.gradleProperty("verifyLocalIdePath").orNull?.let { localIdePath ->
                local(localIdePath)
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
