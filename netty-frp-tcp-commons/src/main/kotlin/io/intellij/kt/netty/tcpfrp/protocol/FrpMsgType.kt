package io.intellij.kt.netty.tcpfrp.protocol

/**
 * FrpMsgType
 *
 * @author dev@intellij.io
 */
enum class FrpMsgType(val type: Int, val desc: String) {

  /**
   * client ---> server: auth request
   */
  AUTH_REQUEST(0, "auth request"),

  /**
   * server ---> client: auth response
   */
  AUTH_RESPONSE(1, "auth response"),

  /**
   * client -> server: send listening configuration to server
   */
  LISTENING_REQUEST(2, "listening request"),

  /**
   * server -> client: send listening configuration response to client
   */
  LISTENING_RESPONSE(3, "listening response"),

  /**
   * server -> client:
   *
   * case1: 下游建立连接,e.g. user ---> frp-server:3306
   *
   * case2: 下游连接断开,e.g. user -×-> frp-server:3306
   *
   * case3: broken 下游连接断开
   */
  DOWNSTREAM_STATE(4, "downstream state"),

  /**
   * client -> server:
   *
   * case1: frp-client连接到上游成功：（e.g. frp-client ---> mysql:3306）
   *
   * case2: frp-client连接到上游失败：（e.g. frp-client -x-> mysql:3306）
   *
   * case3: broken 上游连接断开
   */
  UPSTREAM_STATE(5, "upstream state"),

  /**
   * 客户端&服务端: 数据包，本质上结构一样
   *
   * dataPacket = type + dispatchId + data
   */
  DATA_PACKET(6, "data packet"),

  /**
   * Ping
   */
  PING(7, "ping"),

  /**
   * Pong
   */
  PONG(8, "pong");

  companion object {
    fun getTypeFromInt(type: Int): FrpMsgType? {
      for (msgType in entries) {
        if (msgType.type == type) {
          return msgType
        }
      }
      return null
    }
  }
}
