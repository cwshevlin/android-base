package studio.jellyontoast.androidbase.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import studio.jellyontoast.androidbase.feature.posts.data.PostDao
import studio.jellyontoast.androidbase.feature.posts.data.PostEntity

/**
 * The app's Room database. Register new entities in [Database.entities] and bump the
 * version (plus provide a migration) when the schema changes.
 */
@Database(entities = [PostEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
}
