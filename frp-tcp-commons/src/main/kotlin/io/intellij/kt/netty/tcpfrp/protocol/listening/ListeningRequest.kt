package io.intellij.kt.netty.tcpfrp.protocol.client

import io.intellij.kt.netty.tcpfrp.protocol.FrpBasicMsg

/**
 * ListeningConfig
 *
 * @author dev@intellij.io
 */
data class ListeningConfig(
  val name: String,
  val localIp: String,
  val localPort: Int,
  val remotePort: Int,
)

/**
 * ListeningRequest
 *
 * @author dev@intellij.io
 */
data class ListeningRequest(
  val listeningPorts: List<Int>,
) {

  companion object {
    fun build(listeningPorts: List<Int>): FrpBasicMsg {
      return FrpBasicMsg.buildListeningRequest(ListeningRequest(listeningPorts))
    }
  }

}
