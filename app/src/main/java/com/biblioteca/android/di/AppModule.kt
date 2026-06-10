package com.biblioteca.android.di

import android.content.Context
import com.biblioteca.android.data.auth.AuthStateHolder
import com.biblioteca.android.data.auth.EncryptedTokenStorage
import com.biblioteca.android.data.auth.TokenStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTokenStorage(@ApplicationContext context: Context): TokenStorage =
        EncryptedTokenStorage(context)

    @Provides
    @Singleton
    fun provideAuthStateHolder(): AuthStateHolder = AuthStateHolder()
}
