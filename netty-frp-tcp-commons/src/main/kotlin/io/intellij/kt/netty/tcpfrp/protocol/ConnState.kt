package io.intellij.kt.netty.tcpfrp.protocol

/**
 * ConnState
 *
 * @author dev@intellij.io
 */
enum class ConnState(val stateName: String, val desc: String) {
  /**
   * downstream -> frp-server -> frp-client
   *
   * [io.intellij.kt.netty.tcpfrp.protocol.server.DownstreamState.Companion.accept]
   */
  ACCEPT("ACCEPT", "下游创建连接"),

  /**
   * downstream -> frp-server -> frp-client
   *
   * [io.intellij.kt.netty.tcpfrp.protocol.server.DownstreamState.Companion.ready]
   */
  READY("READY", "下游连接准备就绪"),

  /**
   * upstream -> frp-client -> frp-server
   *
   * [io.intellij.kt.netty.tcpfrp.protocol.client.UpstreamState.Companion.success]
   */
  SUCCESS("SUCCESS", "上游连接成功"),

  /**
   * upstream ->  frp-client -> frp-server
   *
   * [io.intellij.kt.netty.tcpfrp.protocol.client.UpstreamState.Companion.failure]
   */
  FAILURE("FAILURE", "上游连接失败"),

  /**
   * downstream <==> frp-server <==> frp-client <==> upstream
   *
   * [io.intellij.kt.netty.tcpfrp.protocol.server.DownstreamState.Companion.broken]
   *
   * [io.intellij.kt.netty.tcpfrp.protocol.client.UpstreamState.Companion.broken]
   */
  BROKEN("BROKEN", "连接断开"),

  UNKNOWN("UNKNOWN", "未知状态");

  companion object {
    fun getByName(stateName: String): ConnState {
      for (connState in entries) {
        if (connState.stateName == stateName) {
          return connState
        }
      }
      return UNKNOWN
    }
  }
}
