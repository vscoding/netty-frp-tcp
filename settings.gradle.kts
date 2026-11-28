pluginManagement {
  val buildOrigin = System.getenv("BUILD_ORIGIN") ?: "LOCAL"
  repositories {
    if (buildOrigin == "GITHUB_ACTIONS") {
      gradlePluginPortal()
    }
    maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
  }
}

plugins {
  id("com.gradle.develocity") version ("4.6.1")
}

rootProject.name = "netty-frp-tcp"

include("netty-frp-tcp-commons")
include("netty-frp-tcp-client")
include("netty-frp-tcp-server")
