package com.tervixa.wavemuzix.network

import com.tervixa.wavemuzix.data.NetworkClientProvider
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Response
import java.io.IOException

class MyDownloader private constructor() : Downloader() {

    override fun execute(request: org.schabi.newpipe.extractor.downloader.Request): Response {
        val httpMethod = request.httpMethod()
        val url = request.url()
        if (!url.startsWith("https://", ignoreCase = true)) {
            throw IOException("Blocked non-HTTPS request: $url")
        }
        val headers = request.headers()
        val dataToSend = request.dataToSend()

        var body: RequestBody? = null
        if (dataToSend != null && dataToSend.isNotEmpty()) {
            body = dataToSend.toRequestBody()
        } else if (httpMethod == "POST" || httpMethod == "PUT") {
            body = "".toRequestBody()
        }

        val okHttpRequestBuilder = Request.Builder()
            .url(url)
            .method(httpMethod, body)

        headers?.forEach { (key, values) ->
            values.forEach { value ->
                okHttpRequestBuilder.addHeader(key, value)
            }
        }

        val okHttpRequest = okHttpRequestBuilder.build()
        return NetworkClientProvider.getClient(connectTimeoutSec = 30L, readTimeoutSec = 30L)
            .newCall(okHttpRequest)
            .execute()
            .use { okHttpResponse ->
                val responseBody = okHttpResponse.body?.string()
                val responseCode = okHttpResponse.code
                val responseMessage = okHttpResponse.message
                val responseHeaders = okHttpResponse.headers.toMultimap()
                Response(responseCode, responseMessage, responseHeaders, responseBody, url)
            }
    }

    companion object {
        @Volatile
        private var instance: MyDownloader? = null

        @Synchronized
        fun getInstance(): MyDownloader {
            return instance ?: MyDownloader().also { instance = it }
        }
    }
}
