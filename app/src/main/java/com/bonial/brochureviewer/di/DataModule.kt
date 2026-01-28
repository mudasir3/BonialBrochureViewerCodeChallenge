package com.bonial.brochureviewer.di

import com.bonial.brochureviewer.data.remote.BrochureRemoteDataSource
import com.bonial.brochureviewer.data.remote.BrochureRemoteDataSourceImpl
import com.bonial.brochureviewer.data.repository.BrochureRepositoryImpl
import com.bonial.brochureviewer.data.repository.LocationRepositoryImpl
import com.bonial.brochureviewer.domain.repository.BrochureRepository
import com.bonial.brochureviewer.domain.repository.LocationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dagger Hilt module for providing data layer dependencies.
 * Binds interfaces to their implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    /**
     * Binds BrochureRepository interface to its implementation.
     */
    @Binds
    @Singleton
    abstract fun bindBrochureRepository(
        brochureRepositoryImpl: BrochureRepositoryImpl
    ): BrochureRepository

    /**
     * Binds LocationRepository interface to its implementation.
     */
    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        locationRepositoryImpl: LocationRepositoryImpl
    ): LocationRepository

    /**
     * Binds BrochureRemoteDataSource interface to its implementation.
     */
    @Binds
    @Singleton
    abstract fun bindBrochureRemoteDataSource(
        brochureRemoteDataSourceImpl: BrochureRemoteDataSourceImpl
    ): BrochureRemoteDataSource
}
