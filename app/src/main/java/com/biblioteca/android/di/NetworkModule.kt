package com.biblioteca.android.di

import com.biblioteca.android.BuildConfig
import com.biblioteca.android.data.api.AuthApi
import com.biblioteca.android.data.api.GameApi
import com.biblioteca.android.data.api.OracleApi
import com.biblioteca.android.data.auth.AuthInterceptor
import com.biblioteca.android.data.auth.AuthStateHolder
import com.biblioteca.android.data.auth.TokenAuthenticator
import com.biblioteca.android.data.auth.TokenRefresher
import com.biblioteca.android.data.auth.TokenStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideTokenRefresher(json: Json): TokenRefresher =
        TokenRefresher(baseUrl = BuildConfig.API_BASE_URL, json = json)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenStorage: TokenStorage,
        refresher: TokenRefresher,
        authStateHolder: AuthStateHolder,
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStorage))
            .addInterceptor(logging)
            .authenticator(
                TokenAuthenticator(
                    tokenStorage = tokenStorage,
                    refresher = refresher,
                    onLogout = { authStateHolder.setUnauthenticated() },
                ),
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit {
        val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/') + "/"
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideGameApi(retrofit: Retrofit): GameApi = retrofit.create(GameApi::class.java)

    @Provides
    @Singleton
    fun provideOracleApi(retrofit: Retrofit): OracleApi = retrofit.create(OracleApi::class.java)
}
