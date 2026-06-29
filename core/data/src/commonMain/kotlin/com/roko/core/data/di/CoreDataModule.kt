package com.roko.core.data.di

import com.roko.core.data.auth.DataStoreSessionStorage
import com.roko.core.data.auth.KtorAuthService
import com.roko.core.data.logging.KermitLogger
import com.roko.core.data.networking.HttpClientFactory
import com.roko.core.domain.auth.AuthService
import com.roko.core.domain.auth.SessionStorage
import com.roko.core.domain.logging.CiaoLogger
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformCoreDataModule: Module

val coreDataModule = module {

    includes(platformCoreDataModule)

    single<CiaoLogger> { KermitLogger }

    single {
        HttpClientFactory(get(), get()).create(get())
    }

    singleOf(::KtorAuthService) bind AuthService::class
    singleOf(::DataStoreSessionStorage) bind SessionStorage::class

}
 
 
 