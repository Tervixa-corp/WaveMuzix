package com.tervixa.wavemuzix.data

import android.content.Context
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Centralized, proxy- and Secure-DNS-aware OkHttpClient provider.
 * Honors `SettingsManager.usingProxy`, `proxyType` (HTTP / SOCKS), `proxyHost`, `proxyPort`,
 * and `secureDnsMode` (Cloudflare / Google / Quad9 / AdGuard / Custom DoH) across streaming,
 * metadata, lyrics, and download pipelines without requiring an app restart.
 */
object NetworkClientProvider {
    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var cachedSignature: String = ""

    @Volatile
    private var cachedClient: OkHttpClient? = null

    private val dohBootstrapClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    private class JsonDohDns(private val endpointUrl: String) : Dns {
        private val cache = ConcurrentHashMap<String, Pair<Long, List<InetAddress>>>()

        override fun lookup(hostname: String): List<InetAddress> {
            val now = System.currentTimeMillis()
            cache[hostname]?.let { (expiry, addrs) ->
                if (now < expiry && addrs.isNotEmpty()) return addrs
            }
            return try {
                val sep = if (endpointUrl.contains("?")) "&" else "?"
                val url = "${endpointUrl}${sep}name=${URLEncoder.encode(hostname, "UTF-8")}&type=A"
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/dns-json")
                    .build()
                val resolved = mutableListOf<InetAddress>()
                var ttlSec = 120L
                dohBootstrapClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        val answers = JSONObject(body).optJSONArray("Answer")
                        if (answers != null) {
                            for (i in 0 until answers.length()) {
                                val ans = answers.optJSONObject(i) ?: continue
                                val type = ans.optInt("type", -1)
                                if (type == 1 || type == 28) {
                                    val ip = ans.optString("data").trim()
                                    if (ip.isNotEmpty()) {
                                        runCatching { InetAddress.getByName(ip) }.getOrNull()?.let { resolved.add(it) }
                                    }
                                    val t = ans.optLong("TTL", 120L)
                                    if (t in 30L..600L) ttlSec = t
                                }
                            }
                        }
                    }
                }
                if (resolved.isNotEmpty()) {
                    if (cache.size >= 250) cache.clear()
                    cache[hostname] = (now + ttlSec * 1000L) to resolved
                    resolved
                } else {
                    Dns.SYSTEM.lookup(hostname)
                }
            } catch (_: Throwable) {
                Dns.SYSTEM.lookup(hostname)
            }
        }
    }

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun invalidate() {
        synchronized(this) {
            cachedSignature = ""
            cachedClient = null
        }
    }

    private fun resolveDohEndpoint(mode: String, customUrl: String): String? = when (mode) {
        "Cloudflare" -> "https://cloudflare-dns.com/dns-query"
        "Google" -> "https://dns.google/resolve"
        "Quad9" -> "https://dns.quad9.net:5053/dns-query"
        "AdGuard" -> "https://dns.adguard-dns.com/resolve"
        "Custom" -> customUrl.trim().takeIf { u ->
            val parsed = u.toHttpUrlOrNull()
            parsed != null && parsed.isHttps && parsed.host.isNotBlank()
        }
        else -> null
    }

    fun getClient(context: Context? = appContext, connectTimeoutSec: Long = 12L, readTimeoutSec: Long = 15L): OkHttpClient {
        val ctx = context?.applicationContext ?: appContext
        val settings = ctx?.let { SettingsManager(it) }
        val useProxy = settings?.usingProxy == true
        val pType = settings?.proxyType ?: "HTTP"
        val pHost = settings?.proxyHost?.trim().orEmpty()
        val pPort = settings?.proxyPort ?: 8080
        val dnsMode = settings?.secureDnsMode ?: "Off"
        val customDns = settings?.customDnsUrl ?: ""

        val baseSig = "$useProxy|$pType|$pHost|$pPort|$dnsMode|$customDns"
        val base = cachedClient?.takeIf { cachedSignature == baseSig } ?: synchronized(this) {
            cachedClient?.takeIf { cachedSignature == baseSig } ?: run {
                val builder = OkHttpClient.Builder()
                    .connectTimeout(12, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .followRedirects(true)
                    .followSslRedirects(true)

                if (useProxy && pHost.isNotBlank() && pPort in 1..65535) {
                    val javaProxyType = if (pType.equals("SOCKS", ignoreCase = true)) {
                        Proxy.Type.SOCKS
                    } else {
                        Proxy.Type.HTTP
                    }
                    // Use createUnresolved to avoid synchronous DNS lookup / NetworkOnMainThreadException on startup
                    runCatching {
                        builder.proxy(Proxy(javaProxyType, InetSocketAddress.createUnresolved(pHost, pPort)))
                    }
                }

                resolveDohEndpoint(dnsMode, customDns)?.let { dohUrl ->
                    builder.dns(JsonDohDns(dohUrl))
                }

                val built = builder.build()
                cachedSignature = baseSig
                cachedClient = built
                built
            }
        }

        return if (connectTimeoutSec == 12L && readTimeoutSec == 15L) {
            base
        } else {
            // Shares the base ConnectionPool and Dispatcher without thrashing thread pools
            base.newBuilder()
                .connectTimeout(connectTimeoutSec, TimeUnit.SECONDS)
                .readTimeout(readTimeoutSec, TimeUnit.SECONDS)
                .build()
        }
    }
}
