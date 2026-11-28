package io.intellij.kt.netty.tcpfrp.config

import com.alibaba.fastjson2.JSONPath
import io.intellij.kt.netty.tcpfrp.getLogger
import io.intellij.kt.netty.tcpfrp.tls.TlsContexts
import io.netty.handler.ssl.SslContext
import org.apache.commons.io.IOUtils
import java.io.InputStream
import java.util.Objects

/**
 * ServerConfig
 *
 * @author dev@intellij.io
 */
data class ServerConfig(
  val valid: Boolean,
  val host: String = "",
  val port: Int = 0,
  val authToken: String = "",
  val sslContext: SslContext? = null,
) {

  val enableSSL: Boolean
    get() = sslContext != null

  companion object {
    private val log = getLogger(ServerConfig::class.java)

    private val INVALID_CONFIG: ServerConfig = ServerConfig(false)

    fun init(inputStream: InputStream?): ServerConfig {
      try {
        if (inputStream == null) {
          return INVALID_CONFIG
        }

        val json = IOUtils.readLines(inputStream, "UTF-8").joinToString(separator = "")

        val host = JSONPath.eval(json, "$.server.host") as String?
        val port = JSONPath.eval(json, "$.server.port") as Int?
        val authToken = JSONPath.eval(json, "$.server.auth.token") as String?

        if (host == null || port == null || authToken == null) {
          return INVALID_CONFIG
        }

        val sslContext = if (TlsContexts.hasServerCerts()) TlsContexts.buildServer() else null

        return ServerConfig(
          valid = true,
          host = host,
          port = port,
          authToken = authToken,
          sslContext = sslContext,
        )

      } catch (e: Exception) {
        log.error(e.message)
        return INVALID_CONFIG
      } finally {
        if (Objects.nonNull(inputStream)) {
          try {
            inputStream!!.close()
          } catch (e: Exception) {
            log.error(e.message)
          }
        }
      }
    }

    fun loadConfig(path: String): ServerConfig {
      val serverConfig = init(ServerConfig::class.java.classLoader.getResourceAsStream(path))
      if (serverConfig.valid) {
        log.info("server config|{}|enableSSL={}", serverConfig, serverConfig.enableSSL)
      }
      return serverConfig
    }

  }

  fun then(consumer: (ServerConfig) -> Unit) {
    if (this.valid) {
      consumer(this)
    } else {
      log.error("server config is invalid")
    }
  }
}
