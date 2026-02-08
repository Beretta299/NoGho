package com.karas.nogo.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.karas.nogo.data.database.NoGoDatabase
import com.karas.nogo.data.database.UserDao
import com.karas.nogo.data.database.MatchDao
import com.karas.nogo.data.database.MessageDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideNoGoDatabase(@ApplicationContext context: Context): NoGoDatabase {
        return Room.databaseBuilder(
            context,
            NoGoDatabase::class.java,
            NoGoDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideUserDao(database: NoGoDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideMatchDao(database: NoGoDatabase): MatchDao {
        return database.matchDao()
    }

    @Provides
    fun provideMessageDao(database: NoGoDatabase): MessageDao {
        return database.messageDao()
    }
}
