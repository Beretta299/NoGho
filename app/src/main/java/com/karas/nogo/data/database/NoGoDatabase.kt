package com.karas.nogo.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.karas.nogo.data.model.User
import com.karas.nogo.data.model.Match
import com.karas.nogo.data.model.Message

@Database(
    entities = [User::class, Match::class, Message::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NoGoDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun matchDao(): MatchDao
    abstract fun messageDao(): MessageDao

    companion object {
        const val DATABASE_NAME = "nogo_database"
    }
}
