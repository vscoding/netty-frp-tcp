package io.intellij.kt.netty.tcpfrp.server

import io.intellij.kt.netty.tcpfrp.SysConfig
import io.intellij.kt.netty.tcpfrp.config.ServerConfig.Companion.loadConfig

/**
 * FrpServerMain
 *
 * @author dev@intellij.io
 */
object FrpServerMain {

  @JvmStatic
  fun main(args: Array<String>) {
    loadConfig(SysConfig.configPath("frps.json"))
      .then(FrpServer::start)
  }

}
