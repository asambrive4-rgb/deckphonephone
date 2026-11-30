package com.example.deckphonephone.deck.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CategoryEntity::class,
        ActionCardEntity::class,
    ],
    version = 7,
    exportSchema = false,
)
abstract class DeckDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao

    companion object {
        @Volatile
        private var instance: DeckDatabase? = null

        fun get(context: Context): DeckDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeckDatabase::class.java,
                    "deckdeckdeck.db",
                ).addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7,
                ).build().also { instance = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE action_cards ADD COLUMN bluetooth_device_name TEXT")
                db.execSQL("ALTER TABLE action_cards ADD COLUMN bluetooth_device_address TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE action_cards ADD COLUMN routine_steps TEXT")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE action_cards_without_routine_steps (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        action_type TEXT NOT NULL,
                        text_value TEXT,
                        url_value TEXT,
                        bluetooth_device_name TEXT,
                        bluetooth_device_address TEXT,
                        is_enabled INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        FOREIGN KEY(category_id) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO action_cards_without_routine_steps (
                        id,
                        category_id,
                        title,
                        description,
                        action_type,
                        text_value,
                        url_value,
                        bluetooth_device_name,
                        bluetooth_device_address,
                        is_enabled,
                        created_at
                    )
                    SELECT
                        id,
                        category_id,
                        title,
                        description,
                        action_type,
                        text_value,
                        url_value,
                        bluetooth_device_name,
                        bluetooth_device_address,
                        is_enabled,
                        created_at
                    FROM action_cards
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE action_cards")
                db.execSQL("ALTER TABLE action_cards_without_routine_steps RENAME TO action_cards")
                db.execSQL("CREATE INDEX index_action_cards_category_id ON action_cards(category_id)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE action_cards_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category_id INTEGER,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        action_type TEXT NOT NULL,
                        text_value TEXT,
                        url_value TEXT,
                        bluetooth_device_name TEXT,
                        bluetooth_device_address TEXT,
                        is_enabled INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        FOREIGN KEY(category_id) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO action_cards_new (
                        id,
                        category_id,
                        title,
                        description,
                        action_type,
                        text_value,
                        url_value,
                        bluetooth_device_name,
                        bluetooth_device_address,
                        is_enabled,
                        created_at
                    )
                    SELECT
                        id,
                        category_id,
                        title,
                        description,
                        action_type,
                        text_value,
                        url_value,
                        bluetooth_device_name,
                        bluetooth_device_address,
                        is_enabled,
                        created_at
                    FROM action_cards
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE action_cards")
                db.execSQL("ALTER TABLE action_cards_new RENAME TO action_cards")
                db.execSQL("CREATE INDEX index_action_cards_category_id ON action_cards(category_id)")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE categories ADD COLUMN order_index INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE action_cards ADD COLUMN order_index INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE categories SET order_index = id")
                db.execSQL("UPDATE action_cards SET order_index = id")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE action_cards ADD COLUMN app_package_name TEXT")
                db.execSQL("ALTER TABLE action_cards ADD COLUMN app_label TEXT")
            }
        }
    }
}