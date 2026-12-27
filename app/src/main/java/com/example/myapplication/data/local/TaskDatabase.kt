
package com.example.myapplication.data.local

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TaskEntity::class,
        CycleEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun cycleDao(): CycleDao

    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN details TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS cycles (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL
                    )
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO cycles (id, title)
                    VALUES (1, 'Standard')
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE tasks_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        position INTEGER NOT NULL,
                        isCurrent INTEGER NOT NULL,
                        details TEXT NOT NULL DEFAULT '',
                        cycleId INTEGER NOT NULL,
                        FOREIGN KEY(cycleId) REFERENCES cycles(id)
                        ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())

                db.execSQL("""
                    INSERT INTO tasks_new
                    (id, title, position, isCurrent, details, cycleId)
                    SELECT id, title, position, isCurrent, details, 1
                    FROM tasks
                """.trimIndent())

                db.execSQL("DROP TABLE tasks")

                db.execSQL(
                    "ALTER TABLE tasks_new RENAME TO tasks"
                )

                db.execSQL(
                    "CREATE INDEX index_tasks_cycleId ON tasks(cycleId)"
                )
            }
        }

        @Volatile
        private var instance: TaskDatabase? = null

        fun getDatabase(context: Context): TaskDatabase {

            return instance ?: synchronized(this) {

                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "task_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    )
                    .build()
                    .also { instance = it }
            }
        }
    }
}
