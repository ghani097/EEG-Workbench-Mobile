package com.eegworkbench.mobile.di

import com.eegworkbench.mobile.data.lsl.LSLClient
import com.eegworkbench.mobile.data.processing.EEGValidator
import com.eegworkbench.mobile.data.processing.SignalProcessor
import com.eegworkbench.mobile.data.repository.EEGRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for dependency injection.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLSLClient(): LSLClient {
        return LSLClient()
    }

    @Provides
    @Singleton
    fun provideSignalProcessor(): SignalProcessor {
        return SignalProcessor()
    }

    @Provides
    @Singleton
    fun provideEEGValidator(signalProcessor: SignalProcessor): EEGValidator {
        return EEGValidator(signalProcessor)
    }

    @Provides
    @Singleton
    fun provideEEGRepository(
        lslClient: LSLClient,
        signalProcessor: SignalProcessor,
        eegValidator: EEGValidator
    ): EEGRepository {
        return EEGRepository(lslClient, signalProcessor, eegValidator)
    }
}
