package com.bonial.brochureviewer.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import timber.log.Timber
import javax.inject.Singleton

/**
 * Dagger Hilt module for providing network-related dependencies.
 * Configures Ktor HTTP client with all necessary plugins.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Provides a configured Ktor HttpClient instance.
     * This is a singleton that will be reused throughout the app.
     */
    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(Android) {
            // JSON content negotiation
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true // Ignore fields we don't need
                    isLenient = true // Be lenient with quotes
                    prettyPrint = true // For debugging
                    coerceInputValues = true // Handle null/missing values gracefully
                })
            }

            // Logging
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        Timber.tag("Ktor").d(message)
                    }
                }
                level = LogLevel.INFO
            }

            // Timeout configuration
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000 // 30 seconds
                connectTimeoutMillis = 15_000 // 15 seconds
                socketTimeoutMillis = 30_000 // 30 seconds
            }

            // Default request configuration
            defaultRequest {
                url {
                    protocol = io.ktor.http.URLProtocol.HTTPS
                }
            }

            // Response validation
            expectSuccess = true
        }
    }
}
