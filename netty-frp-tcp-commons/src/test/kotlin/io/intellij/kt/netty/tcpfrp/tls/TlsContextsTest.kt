package io.intellij.kt.netty.tcpfrp.tls

import io.intellij.kt.netty.tcpfrp.SysConfig
import io.intellij.kt.netty.tcpfrp.config.ClientConfig
import io.intellij.kt.netty.tcpfrp.config.ServerConfig
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * TlsContextsTest
 *
 * @author dev@intellij.io
 */
class TlsContextsTest {

  @Test
  fun testHasCerts() {
    assertTrue(TlsContexts.hasServerCerts())
    assertTrue(TlsContexts.hasClientCerts())
  }

  @Test
  fun testBuildServerAndClient() {
    val serverContext = TlsContexts.buildServer()
    assertTrue(serverContext.isServer)
    assertFalse(serverContext.isClient)

    val clientContext = TlsContexts.buildClient()
    assertTrue(clientContext.isClient)
    assertFalse(clientContext.isServer)
  }

  @Test
  fun testBuildFailsFastWhenResourceMissing() {
    val serverEx = assertThrows(IllegalStateException::class.java) {
      TlsContexts.buildServer(caPath = "ssl/non-existent-ca.crt")
    }
    assertTrue(serverEx.cause is IllegalArgumentException)

    val clientEx = assertThrows(IllegalStateException::class.java) {
      TlsContexts.buildClient(caPath = "ssl/non-existent-ca.crt")
    }
    assertTrue(clientEx.cause is IllegalArgumentException)
  }

  @Test
  fun testConfigLoadsTlsByRole() {
    val serverConfig = ServerConfig.loadConfig("frps.json")
    assertTrue(serverConfig.valid)
    assertTrue(serverConfig.enableSSL)
    assertNotNull(serverConfig.sslContext)

    val clientConfig = ClientConfig.loadConfig("frpc.json")
    assertTrue(clientConfig.valid)
    assertTrue(clientConfig.enableSSL)
    assertNotNull(clientConfig.sslContext)
  }

  @Test
  fun testSysConfigPathProperty() {
    val previous = System.getProperty(SysConfig.CONFIG_PATH_PROPERTY)
    try {
      System.clearProperty(SysConfig.CONFIG_PATH_PROPERTY)
      assertEquals("frps.json", SysConfig.configPath("frps.json"))

      System.setProperty(SysConfig.CONFIG_PATH_PROPERTY, "custom.json")
      assertEquals("custom.json", SysConfig.configPath("frps.json"))
    } finally {
      if (previous == null) {
        System.clearProperty(SysConfig.CONFIG_PATH_PROPERTY)
      } else {
        System.setProperty(SysConfig.CONFIG_PATH_PROPERTY, previous)
      }
    }
  }
}
