package com.tervixa.wavemuzix.data

import android.content.Context
import okhttp3.OkHttpClient
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit

/**
 * Centralized, proxy-aware OkHttpClient provider.
 * Honors `SettingsManager.usingProxy`, `proxyType` (HTTP / SOCKS), `proxyHost`, and `proxyPort`
 * across streaming, metadata, lyrics, and download pipelines.
 */
object NetworkClientProvider {
    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var cachedSignature: String = ""

    @Volatile
    private var cachedClient: OkHttpClient? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun invalidate() {
        synchronized(this) {
            cachedSignature = ""
            cachedClient = null
        }
    }

    fun getClient(context: Context? = appContext, connectTimeoutSec: Long = 12L, readTimeoutSec: Long = 15L): OkHttpClient {
        val ctx = context?.applicationContext ?: appContext
        val settings = ctx?.let { SettingsManager(it) }
        val useProxy = settings?.usingProxy == true
        val pType = settings?.proxyType ?: "HTTP"
        val pHost = settings?.proxyHost?.trim().orEmpty()
        val pPort = settings?.proxyPort ?: 8080

        val sig = "$useProxy|$pType|$pHost|$pPort|$connectTimeoutSec|$readTimeoutSec"
        val existing = cachedClient
        if (existing != null && cachedSignature == sig) {
            return existing
        }

        return synchronized(this) {
            if (cachedClient != null && cachedSignature == sig) {
                cachedClient?.let { return@synchronized it }
            }
            val builder = OkHttpClient.Builder()
                .connectTimeout(connectTimeoutSec, TimeUnit.SECONDS)
                .readTimeout(readTimeoutSec, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)

            if (useProxy && pHost.isNotBlank() && pPort in 1..65535) {
                val javaProxyType = if (pType.equals("SOCKS", ignoreCase = true)) {
                    Proxy.Type.SOCKS
                } else {
                    Proxy.Type.HTTP
                }
                builder.proxy(Proxy(javaProxyType, InetSocketAddress(pHost, pPort)))
            }

            val built = builder.build()
            cachedSignature = sig
            cachedClient = built
            built
        }
    }
}
