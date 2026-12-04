package com.imposter.party.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CategoryEntity::class,
        WordPairEntity::class,
        PlayerProfileEntity::class,
        GameHistoryEntity::class,
        ActiveGameEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class ImposterDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun scoreDao(): ScoreDao
    abstract fun activeGameDao(): ActiveGameDao

    companion object {
        fun create(context: Context): ImposterDatabase =
            Room.databaseBuilder(context, ImposterDatabase::class.java, "imposter.db").build()
    }
}
