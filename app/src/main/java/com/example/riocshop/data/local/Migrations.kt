package com.example.riocshop.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cart_items` (
                `userId` INTEGER NOT NULL,
                `productId` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `price` REAL NOT NULL,
                `thumbnail` TEXT NOT NULL,
                `quantity` INTEGER NOT NULL,
                `addedAt` INTEGER NOT NULL,
                PRIMARY KEY(`userId`, `productId`)
            )
            """.trimIndent()
        )
    }
}