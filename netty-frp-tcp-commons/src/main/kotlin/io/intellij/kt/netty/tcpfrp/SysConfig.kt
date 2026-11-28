package io.intellij.kt.netty.tcpfrp

/**
 * SysConfig
 *
 * @author dev@intellij.io
 */
object SysConfig {
  const val CONFIG_PATH_PROPERTY: String = "configPath"

  fun configPath(defaultPath: String): String =
    System.getProperty(CONFIG_PATH_PROPERTY, defaultPath)
}
