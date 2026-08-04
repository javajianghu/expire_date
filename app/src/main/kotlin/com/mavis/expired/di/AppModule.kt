package com.mavis.expired.di

import android.content.Context
import androidx.room.Room
import com.mavis.expired.data.db.ExpiredDatabase
import com.mavis.expired.data.db.ExpireDao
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
    fun provideDatabase(@ApplicationContext context: Context): ExpiredDatabase =
        Room.databaseBuilder(
            context,
            ExpiredDatabase::class.java,
            ExpiredDatabase.DB_NAME
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideExpireDao(db: ExpiredDatabase): ExpireDao = db.expireDao()
}
