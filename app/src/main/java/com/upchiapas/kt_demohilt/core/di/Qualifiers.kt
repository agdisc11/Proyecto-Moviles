package com.upchiapas.kt_demohilt.core.di

import jakarta.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RickAndMortyRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class JsonPlaceHolderRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AndaraRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
