package com.dmilicic.weather.di

import javax.inject.Qualifier

/** Lives as long as the process, for work that shouldn't be cancelled when a screen goes away. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
