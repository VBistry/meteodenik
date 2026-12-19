package cz.utb.meteodenik.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named

/** Dispatcher přichází zvenku, aby ho šlo v testu vyměnit. */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModul {
    @Provides
    @Named("io")
    fun poskytniIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
