package io.intellij.kt.netty.tcpfrp.protocol.client

import io.intellij.kt.netty.tcpfrp.protocol.ConnState
import io.intellij.kt.netty.tcpfrp.protocol.FrpBasicMsg

/**
 * UpstreamState
 *
 * @author dev@intellij.io
 */
data class UpstreamState(
  val stateName: String,
  val dispatchId: String,
) {

  companion object {
    fun success(dispatchId: String): FrpBasicMsg {
      return FrpBasicMsg.buildServiceState(
        UpstreamState(ConnState.SUCCESS.stateName, dispatchId),
      )
    }

    fun failure(dispatchId: String): FrpBasicMsg {
      return FrpBasicMsg.buildServiceState(
        UpstreamState(ConnState.FAILURE.stateName, dispatchId),
      )
    }

    fun broken(dispatchId: String): FrpBasicMsg {
      return FrpBasicMsg.buildServiceState(
        UpstreamState(ConnState.BROKEN.stateName, dispatchId),
      )
    }
  }

}
