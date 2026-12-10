package com.tervixa.wavemuzix.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val SPONSORBLOCK_BASE_URL = "https://sponsor.ajay.app/"

    private val defaultOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val builder = request.newBuilder()
                if (request.header("User-Agent") == null) {
                    builder.header("User-Agent", "WaveMuzixAndroid/2.5 (Mobile; Android)")
                }
                if (request.header("Accept") == null) {
                    builder.header("Accept", "application/json")
                }
                chain.proceed(builder.build())
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val sponsorBlockInstance: SponsorBlockApiService by lazy {
        Retrofit.Builder()
            .baseUrl(SPONSORBLOCK_BASE_URL)
            .client(getOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SponsorBlockApiService::class.java)
    }

    val emailInstance: EmailApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.sendgrid.com/")
            .client(getOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EmailApiService::class.java)
    }

    /**
     * Returns the proxy-aware OkHttpClient when NetworkClientProvider is initialized,
     * falling back safely to defaultOkHttpClient.
     */
    fun getOkHttpClient(): OkHttpClient {
        return try {
            NetworkClientProvider.getClient(connectTimeoutSec = 30L, readTimeoutSec = 30L)
        } catch (_: Exception) {
            defaultOkHttpClient
        }
    }
}
