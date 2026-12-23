package com.tervixa.wavemuzix.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val SPONSORBLOCK_BASE_URL = "https://sponsor.ajay.app/"

    val sponsorBlockInstance: SponsorBlockApiService by lazy {
        Retrofit.Builder()
            .baseUrl(SPONSORBLOCK_BASE_URL)
            .callFactory { request -> getOkHttpClient().newCall(request) }
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SponsorBlockApiService::class.java)
    }

    /**
     * Returns the centralized proxy- and Secure-DNS-aware OkHttpClient.
     */
    fun getOkHttpClient(): OkHttpClient {
        return NetworkClientProvider.getClient(connectTimeoutSec = 30L, readTimeoutSec = 30L)
            .newBuilder()
            .callTimeout(45, TimeUnit.SECONDS)
            .build()
    }
}
