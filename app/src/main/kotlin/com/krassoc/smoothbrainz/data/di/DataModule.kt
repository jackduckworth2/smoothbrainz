package com.krassoc.smoothbrainz.data.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

import com.krassoc.smoothbrainz.model.repo.IUserDataRepository
import com.krassoc.smoothbrainz.data.repository.UserDataRepositoryImpl
import com.krassoc.smoothbrainz.data.repository.ListenbrainzRepoImpl
import com.krassoc.smoothbrainz.data.repository.LocalFileStorageImpl
import com.krassoc.smoothbrainz.data.services.local.ListenbrainzPreferenceServiceImpl
import com.krassoc.smoothbrainz.data.services.local.SharedPreferencesServiceImpl
import com.krassoc.smoothbrainz.data.services.remote.ListenBrainzAPI.ListenBrainzAPIImpl
import com.krassoc.smoothbrainz.model.repo.IListenbrainzRepo
import com.krassoc.smoothbrainz.model.services.IListenBrainzAPI
import com.krassoc.smoothbrainz.model.services.IListenbrainzPreferenceService
import com.krassoc.smoothbrainz.model.services.ILocalFileStorage
import com.krassoc.smoothbrainz.model.services.IUserPreferencesService

val dataKoinModule = module {
    singleOf(::UserDataRepositoryImpl) bind IUserDataRepository::class
    singleOf(::ListenbrainzPreferenceServiceImpl) bind IListenbrainzPreferenceService::class
    singleOf(::SharedPreferencesServiceImpl) bind IUserPreferencesService::class
    singleOf(::ListenbrainzRepoImpl) bind IListenbrainzRepo::class
    singleOf(::ListenBrainzAPIImpl) bind IListenBrainzAPI::class
    singleOf(::LocalFileStorageImpl) bind ILocalFileStorage::class
}