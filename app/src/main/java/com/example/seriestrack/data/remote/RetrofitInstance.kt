package com.example.seriestrack.data.remote

import com.example.seriestrack.BuildConfig
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    private const val BASE_URL = "https://www.episodate.com/api/"

    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(ShowDetailsResponse::class.java, ShowDetailsResponseDeserializer())
        .create()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // Logs des requêtes dans Logcat, en debug uniquement
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    val api: EpisodateApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(EpisodateApi::class.java)
    }
}
