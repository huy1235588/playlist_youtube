package com.playlistyoutube.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.playlistyoutube.app.data.local.dao.PlaylistDao
import com.playlistyoutube.app.data.local.entities.ChannelEntity
import com.playlistyoutube.app.data.local.entities.PlaylistEntity
import com.playlistyoutube.app.data.local.entities.PlaylistItemEntity
import com.playlistyoutube.app.data.local.entities.VideoEntity

@Database(
    entities = [
        PlaylistEntity::class,
        ChannelEntity::class,
        VideoEntity::class,
        PlaylistItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun playlistDao(): PlaylistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE videos ADD COLUMN is_unavailable INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE videos SET is_unavailable = 1 WHERE title IS NULL OR duration IS NULL")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "playlist_youtube_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
