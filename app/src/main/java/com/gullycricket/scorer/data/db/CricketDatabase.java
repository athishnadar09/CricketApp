package com.gullycricket.scorer.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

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
    version = 1,
    exportSchema = true
)
public abstract class CricketDatabase extends RoomDatabase {
    private static volatile CricketDatabase INSTANCE;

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
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}
