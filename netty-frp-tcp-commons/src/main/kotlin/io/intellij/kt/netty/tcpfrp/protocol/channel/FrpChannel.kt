package io.intellij.kt.netty.tcpfrp.protocol.channel

import io.intellij.kt.netty.tcpfrp.getLogger
import io.intellij.kt.netty.tcpfrp.protocol.FrpBasicMsg
import io.netty.buffer.Unpooled
import io.netty.channel.Channel
import io.netty.channel.ChannelFuture
import io.netty.channel.ChannelFutureListener
import io.netty.util.AttributeKey

/**
 * FrpChannel
 *
 * @author dev@intellij.io
 */
data class FrpChannel(
  val ch: Channel,
) {

  companion object {
    private val log = getLogger(FrpChannel::class.java)

    val FRP_CHANNEL_KEY: AttributeKey<FrpChannel> = AttributeKey.valueOf<FrpChannel>("frpChannel")

  }

  fun write(dispatchPacket: DispatchPacket, vararg listeners: ChannelFutureListener): ChannelFuture {
    return this.writeObj(dispatchPacket, *listeners)
  }

  fun write(dispatchPacket: FrpBasicMsg, vararg listeners: ChannelFutureListener): ChannelFuture {
    return this.writeObj(dispatchPacket, *listeners)
  }

  fun flush(): FrpChannel {
    if (ch.isActive) {
      ch.flush()
    }
    return this
  }

  fun writeAndFlushEmpty(vararg listeners: ChannelFutureListener): ChannelFuture {
    return this.writeAndFlushObj(Unpooled.EMPTY_BUFFER, *listeners)
  }

  fun writeAndFlush(dispatchPacket: DispatchPacket, vararg listeners: ChannelFutureListener): ChannelFuture {
    return this.writeAndFlushObj(dispatchPacket, *listeners)
  }

  fun writeAndFlush(basicMsg: FrpBasicMsg, vararg listeners: ChannelFutureListener): ChannelFuture {
    return this.writeAndFlushObj(basicMsg, *listeners)
  }


  @Throws(Exception::class)
  private fun writeObj(msg: Any, vararg listeners: ChannelFutureListener): ChannelFuture {
    if (ch.isActive) {
      return ch.writeAndFlush(msg).addListeners(*listeners)
    }
    log.error("Channel is not active(or is null), cannot write message")
    throw RuntimeException("Channel is not active(or is null), cannot write message")
  }

  @Throws(Exception::class)
  private fun writeAndFlushObj(msg: Any, vararg listeners: ChannelFutureListener): ChannelFuture {
    if (ch.isActive) {
      return ch.writeAndFlush(msg).addListeners(*listeners)
    }
    log.error("Channel is not active(or is null), cannot write and flush message")
    throw RuntimeException("Channel is not active(or is null), cannot write and flush message")
  }


  fun activeRead() {
    if (ch.isActive) {
      ch.read()
    } else {
      log.error("Channel is not active(or is null), cannot read message")
    }
  }

  fun close() {
    if (ch.isActive) {
      ch.close()
    }
  }
}

/**
 * init FrpChannel
 */
fun Channel.initFrpChannel() {
  val frpChannelAttr = this.attr(FrpChannel.FRP_CHANNEL_KEY)
  if (frpChannelAttr.get() != null) {
    throw RuntimeException("FrpChannel is already initialized")
  }
  frpChannelAttr.set(FrpChannel(this))
}

fun Channel.getFrpChannel(): FrpChannel {
  return attr(FrpChannel.FRP_CHANNEL_KEY).get() ?: throw RuntimeException("FrpChannel is not initialized")
}

fun FrpChannel.initDispatchManager() {
  return ch.initDispatchManager()
}

fun FrpChannel.getDispatchManager(): DispatchManager {
  return ch.getDispatchManager()
}