package io.intellij.kt.netty.tcpfrp.protocol.channel

import io.intellij.kt.netty.tcpfrp.getLogger
import io.intellij.kt.netty.tcpfrp.utils.ChannelUtils
import io.netty.channel.Channel
import io.netty.channel.ChannelFutureListener
import io.netty.util.AttributeKey
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

/**
 * DispatchManager
 *
 * @author dev@intellij.io
 */
data class DispatchManager(
  private val idToChannelMap: MutableMap<String, Channel> = ConcurrentHashMap(),
  val active: AtomicBoolean = AtomicBoolean(true),
) {

  companion object {
    private val log = getLogger(DispatchManager::class.java)
    private const val INACTIVE_MSG = "DispatchManager is inactive"
    val DISPATCH_MANAGER_KEY: AttributeKey<DispatchManager> = AttributeKey.valueOf("dispatch_manager")
  }

  fun putChannel(dispatchId: String, channel: Channel) {
    if (!active.get()) {
      throw java.lang.RuntimeException(INACTIVE_MSG)
    }
    idToChannelMap[dispatchId] = channel
  }

  fun getChannelById(dispatchId: String?): Channel? {
    return if (!active.get()) {
      throw java.lang.RuntimeException(INACTIVE_MSG)
    } else {
      idToChannelMap[dispatchId]
    }
  }

  fun release(dispatchId: String) {
    if (!active.get()) {
      throw java.lang.RuntimeException(INACTIVE_MSG)
    }
    log.warn("[Release] release channel|dispatchId={}", dispatchId)
    ChannelUtils.close(idToChannelMap.remove(dispatchId))
  }

  fun release(dispatchId: String, reason: String) {
    if (!active.get()) {
      throw java.lang.RuntimeException(INACTIVE_MSG)
    }
    log.warn("[Release] release channel|dispatchId={}|reason={}", dispatchId, reason)
    ChannelUtils.close(idToChannelMap.remove(dispatchId))
  }

  fun releaseAll() {
    active.set(false)
    log.warn("[Release] release all dispatch channels")
    idToChannelMap.values.forEach(ChannelUtils::close)
    idToChannelMap.clear()
  }

  fun dispatch(data: DispatchPacket, vararg listeners: ChannelFutureListener) {
    val channel = getChannelById(data.dispatchId)
    if (channel != null && channel.isActive) {
      channel.writeAndFlush(data.content().retain()).addListeners(*listeners)
    } else {
      log.error("DispatchManager dispatch failed|dispatchId={}|channel={}", data.dispatchId, channel)
    }
  }

}

fun Channel.initDispatchManager() {
  val dispatchManagerAttr = attr(DispatchManager.DISPATCH_MANAGER_KEY)
  if (dispatchManagerAttr.get() != null) {
    throw RuntimeException("DispatchManager is already initialized")
  }
  dispatchManagerAttr.set(DispatchManager())
}

fun Channel.getDispatchManager(): DispatchManager {
  return attr(DispatchManager.DISPATCH_MANAGER_KEY).get()
    ?: throw RuntimeException("DispatchManager is not initialized")
}
