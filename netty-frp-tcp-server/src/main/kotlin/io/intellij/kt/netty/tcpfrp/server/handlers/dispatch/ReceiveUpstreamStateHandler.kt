package io.intellij.kt.netty.tcpfrp.server.handlers.dispatch

import io.intellij.kt.netty.tcpfrp.getLogger
import io.intellij.kt.netty.tcpfrp.commons.Listeners
import io.intellij.kt.netty.tcpfrp.protocol.ConnState
import io.intellij.kt.netty.tcpfrp.protocol.channel.FrpChannel
import io.intellij.kt.netty.tcpfrp.protocol.channel.getDispatchManager
import io.intellij.kt.netty.tcpfrp.protocol.channel.getFrpChannel
import io.intellij.kt.netty.tcpfrp.protocol.client.UpstreamState
import io.intellij.kt.netty.tcpfrp.protocol.server.DownstreamState
import io.intellij.kt.netty.tcpfrp.server.listening.MultiPortsNettyServer
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.SimpleChannelInboundHandler

/**
 * ReceiveUpstreamStateHandler 接收到上游状态的处理器
 *
 * @author dev@intellij.io
 */
class ReceiveUpstreamStateHandler : SimpleChannelInboundHandler<UpstreamState>() {

  companion object {
    private val log = getLogger(ReceiveUpstreamStateHandler::class.java)
  }

  @Throws(Exception::class)
  override fun channelRead0(ctx: ChannelHandlerContext, connState: UpstreamState) {
    val frpChannel: FrpChannel = ctx.channel().getFrpChannel()
    when (val serviceState: ConnState = ConnState.getByName(connState.stateName)) {

      ConnState.UNKNOWN -> throw IllegalStateException("unknown service state")

      ConnState.SUCCESS ->                 // frp-client ---> upstream 连接成功
        // 可以获取到 dispatchId
        frpChannel.write(
          DownstreamState.ready(connState.dispatchId),
          Listeners.read(frpChannel.getDispatchManager().getChannelById(connState.dispatchId)!!),
          Listeners.read(frpChannel),
        )

      ConnState.FAILURE ->                 // frp-client ---> upstream 连接断开
        frpChannel.writeAndFlushEmpty()
          .addListeners(
            Listeners.releaseDispatchChannel(
              frpChannel.getDispatchManager(),
              connState.dispatchId,
              ConnState.FAILURE.desc,
            ),
            Listeners.read(frpChannel),
          )

      ConnState.BROKEN ->                 // service ---> frp-client 连接断开
        frpChannel.writeAndFlushEmpty()
          .addListeners(
            Listeners.releaseDispatchChannel(
              frpChannel.getDispatchManager(),
              connState.dispatchId,
              ConnState.BROKEN.desc,
            ),
            Listeners.read(frpChannel),
          )

      else -> log.error("ServiceConnStateHandler channelRead0 unknown state {}", serviceState)
    }
  }

  @Throws(Exception::class)
  override fun channelReadComplete(ctx: ChannelHandlerContext) {
    ctx.channel().getFrpChannel().flush()
  }

  @Throws(Exception::class)
  override fun channelInactive(ctx: ChannelHandlerContext) {
    log.warn("stop multi port server")
    MultiPortsNettyServer.stopIn(ctx.channel())
  }

}
