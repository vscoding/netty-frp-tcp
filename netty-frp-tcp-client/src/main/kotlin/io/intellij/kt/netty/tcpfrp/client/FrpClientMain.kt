package io.intellij.kt.netty.tcpfrp.client

import io.intellij.kt.netty.tcpfrp.SysConfig
import io.intellij.kt.netty.tcpfrp.config.ClientConfig.Companion.loadConfig

/**
 * FrpClientMain
 *
 * @author dev@intellij.io
 */
object FrpClientMain {

  @JvmStatic
  fun main(args: Array<String>) {
    loadConfig(SysConfig.configPath("frpc.json"))
      .then(FrpClient::start)
  }

}
