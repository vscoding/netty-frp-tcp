plugins {
  id("java-library")
  alias(libs.plugins.kotlin.jvm)
}

group = "io.intellij.kt.netty.frp"

version = "1.0"

val projectJdkVersion = libs.versions.java.get().toInt()

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(projectJdkVersion)
  }
}

kotlin {
  jvmToolchain(projectJdkVersion)
}


dependencies {

  api(libs.commons.lang3)
  api(libs.netty.all)
  api(libs.slf4j.api)
  api(libs.logback.classic)
  api(libs.logback.core)

  api(libs.commons.io)
  api(libs.fastjson2)
  api(libs.kotlin.reflect)

  testImplementation(libs.junit.jupiter.api)
  testRuntimeOnly(libs.junit.jupiter.engine)
  testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test> {
  useJUnitPlatform() {
    includeEngines("junit-jupiter")
  }
}
