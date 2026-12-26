package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PrayerTimeEntity::class,
        CityEntity::class,
        AdhanSettingEntity::class,
        AdhkarCategoryEntity::class,
        DhikrEntity::class,
        AdhkarProgressEntity::class,
        QuranSurahEntity::class,
        QuranAyahEntity::class,
        QuranBookmarkEntity::class,
        QuranReadingProgressEntity::class,
        QuranDownloadEntity::class,
        ReciterEntity::class,
        HadithEntity::class,
        AllahNameEntity::class,
        TasbeehCounterEntity::class,
        TasbeehSessionEntity::class,
        HijriEventEntity::class,
        DailyWorshipEntity::class,
        FastingRecordEntity::class,
        ZakatCalculationEntity::class,
        NotificationSettingEntity::class,
        FavoriteEntity::class,
        KhatmahHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TaimDatabase : RoomDatabase() {
    abstract fun prayerDao(): PrayerDao
    abstract fun quranDao(): QuranDao
    abstract fun contentDao(): ContentDao
    abstract fun worshipDao(): WorshipDao

    companion object {
        @Volatile
        private var INSTANCE: TaimDatabase? = null

        fun getInstance(context: Context): TaimDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaimDatabase::class.java,
                    "taim_quran.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
