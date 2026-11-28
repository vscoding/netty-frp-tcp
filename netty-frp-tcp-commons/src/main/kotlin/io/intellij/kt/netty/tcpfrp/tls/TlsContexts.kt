package io.intellij.kt.netty.tcpfrp.tls

import io.intellij.kt.netty.tcpfrp.getLogger
import io.netty.handler.ssl.ClientAuth
import io.netty.handler.ssl.OpenSsl
import io.netty.handler.ssl.SslContext
import io.netty.handler.ssl.SslContextBuilder
import io.netty.handler.ssl.SslProvider
import java.io.InputStream

/**
 * TlsContexts
 *
 * @author dev@intellij.io
 */
object TlsContexts {
  private val log = getLogger(TlsContexts::class.java)

  const val SERVER_CERT: String = "ssl/server/server.crt"
  const val SERVER_KEY: String = "ssl/server/server.key"
  const val CLIENT_CERT: String = "ssl/client/client.crt"
  const val CLIENT_KEY: String = "ssl/client/client.key"
  const val CA_CERT: String = "ssl/ca.crt"

  private val TLS_PROTOCOLS = arrayOf("TLSv1.3", "TLSv1.2")

  private val sslProvider: SslProvider by lazy {
    val provider = if (OpenSsl.isAvailable()) SslProvider.OPENSSL else SslProvider.JDK
    log.info("Using Netty SslProvider: {}", provider)
    provider
  }

  /**
   * Builds a mutual-TLS server [SslContext] from classpath resources.
   *
   * @throws IllegalStateException if building the server [SslContext] fails.
   */
  fun buildServer(
    certPath: String = SERVER_CERT,
    keyPath: String = SERVER_KEY,
    caPath: String = CA_CERT,
  ): SslContext = try {
    withResources(certPath, keyPath, caPath) { cert, key, ca ->
      SslContextBuilder.forServer(cert, key)
        .trustManager(ca)
        .sslProvider(sslProvider)
        .protocols(*TLS_PROTOCOLS)
        .clientAuth(ClientAuth.REQUIRE)
        .build()
    }
  } catch (e: Exception) {
    log.error("Failed to build server SslContext", e)
    throw IllegalStateException("Failed to build server SslContext", e)
  }

  /**
   * Builds a mutual-TLS client [SslContext] from classpath resources.
   *
   * @throws IllegalStateException if building the client [SslContext] fails.
   */
  fun buildClient(
    certPath: String = CLIENT_CERT,
    keyPath: String = CLIENT_KEY,
    caPath: String = CA_CERT,
  ): SslContext = try {
    withResources(certPath, keyPath, caPath) { cert, key, ca ->
      SslContextBuilder.forClient()
        .keyManager(cert, key)
        .trustManager(ca)
        .sslProvider(sslProvider)
        .protocols(*TLS_PROTOCOLS)
        .build()
    }
  } catch (e: Exception) {
    log.error("Failed to build client SslContext", e)
    throw IllegalStateException("Failed to build client SslContext", e)
  }

  fun hasServerCerts(): Boolean = hasResources(CA_CERT, SERVER_CERT, SERVER_KEY)

  fun hasClientCerts(): Boolean = hasResources(CA_CERT, CLIENT_CERT, CLIENT_KEY)

  private fun hasResources(vararg paths: String): Boolean {
    val classLoader = TlsContexts::class.java.classLoader
    return paths.all { classLoader.getResource(it) != null }
  }

  private inline fun <T> withResources(
    certPath: String,
    keyPath: String,
    caPath: String,
    block: (cert: InputStream, key: InputStream, ca: InputStream) -> T,
  ): T = openResource(certPath).use { cert ->
    openResource(keyPath).use { key ->
      openResource(caPath).use { ca ->
        block(cert, key, ca)
      }
    }
  }

  private fun openResource(path: String): InputStream =
    requireNotNull(TlsContexts::class.java.classLoader.getResourceAsStream(path)) {
      "TLS resource not found on classpath: $path"
    }
}
