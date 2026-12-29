package com.gullycricket.scorer.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.gullycricket.scorer.data.dao.BallEventDao;
import com.gullycricket.scorer.data.dao.InningsDao;
import com.gullycricket.scorer.data.dao.MatchDao;
import com.gullycricket.scorer.data.dao.PlayerDao;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.entity.PlayerEntity;

@Database(
    entities = {
        PlayerEntity.class,
        MatchEntity.class,
        MatchPlayerEntity.class,
        InningsEntity.class,
        BallEventEntity.class
    },
    version = 3,
    exportSchema = true
)
public abstract class CricketDatabase extends RoomDatabase {
    private static volatile CricketDatabase INSTANCE;

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE ball_events ADD COLUMN fielderId INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE matches ADD COLUMN tossCallerTeam TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE matches ADD COLUMN tossCall TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE matches ADD COLUMN tossCoinResult TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE matches ADD COLUMN manOfTheMatchOverridePlayerId INTEGER NOT NULL DEFAULT 0");
        }
    };

    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE players ADD COLUMN nickname TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE players ADD COLUMN photoPath TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE players ADD COLUMN battingStyle TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE players ADD COLUMN bowlingStyle TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE players ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0");
        }
    };

    public abstract PlayerDao playerDao();
    public abstract MatchDao matchDao();
    public abstract InningsDao inningsDao();
    public abstract BallEventDao ballEventDao();

    public static CricketDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (CricketDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            CricketDatabase.class,
                            "gully_cricket_db"
                        )
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}
