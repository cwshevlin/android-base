package studio.jellyontoast.androidbase.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import studio.jellyontoast.androidbase.core.database.AppDatabase
import studio.jellyontoast.androidbase.feature.posts.data.PostDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "androidbase.db").build()

    @Provides
    fun providePostDao(database: AppDatabase): PostDao = database.postDao()
}
