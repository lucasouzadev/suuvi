package app.suuvi.data

import android.content.Context
import androidx.room.Room

/** Acesso unico ao banco local. Antes do lancamento nao ha dados a preservar, entao migracao destrutiva. */
object SuuviDb {
    @Volatile private var instance: SuuviDatabase? = null

    fun get(context: Context): SuuviDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(context.applicationContext, SuuviDatabase::class.java, "suuvi.db")
            .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
            .fallbackToDestructiveMigration(true)
            .build().also { instance = it }
    }
}

/** 3 -> 4: nota opcional nas pecas salvas (nao perde os dados). */
private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_pieces ADD COLUMN note TEXT")
    }
}

/** 4 -> 5: faces da peca (varias imagens por peca). */
private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_pieces ADD COLUMN faces TEXT")
    }
}

/** 5 -> 6: pasta editavel (nome, @lugar, dia base). */
private val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `saved_folders` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `place` TEXT NOT NULL, `baseEpochDay` INTEGER NOT NULL, PRIMARY KEY(`id`))")
    }
}

/** 6 -> 7: coordenadas opcionais da peca (usar localizacao atual). */
private val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_pieces ADD COLUMN lat REAL")
        db.execSQL("ALTER TABLE saved_pieces ADD COLUMN lon REAL")
    }
}

/** 7 -> 8: formato da peca (recorte ou polaroid); pecas antigas ficam null = recorte. */
private val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_pieces ADD COLUMN format TEXT")
    }
}

/** 8 -> 9: tipo de objeto da peca (KindRules); pecas antigas ficam null = frente, lados, verso. */
private val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE saved_pieces ADD COLUMN kind TEXT")
    }
}
