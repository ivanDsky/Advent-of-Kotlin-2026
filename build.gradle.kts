plugins {
    kotlin("jvm") version "2.2.21"
    application
}

sourceSets {
    main {
        kotlin.srcDir("src")

        dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
            implementation("tools.aqua:z3-turnkey:4.14.1")
        }
    }
}

application {
    val day = (findProperty("day") as String?)?.padStart(2, '0') ?: "01"
    mainClass.set("day$day.Day${day}Kt")
}

tasks {
    named<JavaExec>("run") {
        workingDir = rootDir
        jvmArgs("-Xss512m")
    }
    wrapper {
        gradleVersion = "9.2.1"
    }
}
