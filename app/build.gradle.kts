plugins {
    id("org.jetbrains.kotlin.jvm")
    application  // Agregar esta línea
}

group = "com.booksmart"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
}

kotlin {
    jvmToolchain(22)
}

application {
    mainClass.set("MainKt")
}