package com.gullycricket.scorer.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.gullycricket.scorer.data.dao.BallEventDao;
import com.gullycricket.scorer.data.dao.BallEventDao_Impl;
import com.gullycricket.scorer.data.dao.InningsDao;
import com.gullycricket.scorer.data.dao.InningsDao_Impl;
import com.gullycricket.scorer.data.dao.MatchDao;
import com.gullycricket.scorer.data.dao.MatchDao_Impl;
import com.gullycricket.scorer.data.dao.PlayerDao;
import com.gullycricket.scorer.data.dao.PlayerDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CricketDatabase_Impl extends CricketDatabase {
  private volatile PlayerDao _playerDao;

  private volatile MatchDao _matchDao;

  private volatile InningsDao _inningsDao;

  private volatile BallEventDao _ballEventDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(3) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `players` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `nickname` TEXT, `photoPath` TEXT, `battingStyle` TEXT, `bowlingStyle` TEXT, `isArchived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `matches` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `teamAName` TEXT NOT NULL, `teamBName` TEXT NOT NULL, `totalOvers` INTEGER NOT NULL, `ballsPerOver` INTEGER NOT NULL, `maxOversPerBowler` INTEGER NOT NULL, `tossWinnerTeam` TEXT, `tossDecision` TEXT, `tossCallerTeam` TEXT, `tossCall` TEXT, `tossCoinResult` TEXT, `status` TEXT NOT NULL, `winnerSummary` TEXT, `manOfTheMatchOverridePlayerId` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, `strikeChangesOn1D` INTEGER, `wideRuns` INTEGER, `wideRebowl` INTEGER, `noBallRuns` INTEGER, `noBallRebowl` INTEGER, `freeHitEnabled` INTEGER, `lastManBatting` INTEGER, `sixIsOut` INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `match_players` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `matchId` INTEGER NOT NULL, `playerId` INTEGER NOT NULL, `teamSide` TEXT NOT NULL, `battingOrderA` INTEGER NOT NULL, `battingOrderB` INTEGER NOT NULL, FOREIGN KEY(`matchId`) REFERENCES `matches`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_match_players_matchId` ON `match_players` (`matchId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_match_players_playerId` ON `match_players` (`playerId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `innings` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `matchId` INTEGER NOT NULL, `inningsNumber` INTEGER NOT NULL, `battingTeam` TEXT NOT NULL, `bowlingTeam` TEXT NOT NULL, `openingStrikerId` INTEGER NOT NULL, `openingNonStrikerId` INTEGER NOT NULL, `openingBowlerId` INTEGER NOT NULL, `targetRuns` INTEGER NOT NULL, `isCompleted` INTEGER NOT NULL, FOREIGN KEY(`matchId`) REFERENCES `matches`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_innings_matchId` ON `innings` (`matchId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ball_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `inningsId` INTEGER NOT NULL, `sequenceNumber` INTEGER NOT NULL, `eventType` TEXT NOT NULL, `strikerId` INTEGER NOT NULL, `nonStrikerId` INTEGER NOT NULL, `bowlerId` INTEGER NOT NULL, `runsScored` INTEGER NOT NULL, `isDeclared` INTEGER NOT NULL, `extraType` TEXT NOT NULL, `extraRuns` INTEGER NOT NULL, `isWicket` INTEGER NOT NULL, `wicketType` TEXT, `dismissedPlayerId` INTEGER NOT NULL, `fielderId` INTEGER NOT NULL, `newPlayerId` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, FOREIGN KEY(`inningsId`) REFERENCES `innings`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ball_events_inningsId` ON `ball_events` (`inningsId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'd601826f8d3ef4e9503f8f1fb9d81194')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `players`");
        db.execSQL("DROP TABLE IF EXISTS `matches`");
        db.execSQL("DROP TABLE IF EXISTS `match_players`");
        db.execSQL("DROP TABLE IF EXISTS `innings`");
        db.execSQL("DROP TABLE IF EXISTS `ball_events`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsPlayers = new HashMap<String, TableInfo.Column>(8);
        _columnsPlayers.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("nickname", new TableInfo.Column("nickname", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("photoPath", new TableInfo.Column("photoPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("battingStyle", new TableInfo.Column("battingStyle", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("bowlingStyle", new TableInfo.Column("bowlingStyle", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("isArchived", new TableInfo.Column("isArchived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayers.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPlayers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPlayers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPlayers = new TableInfo("players", _columnsPlayers, _foreignKeysPlayers, _indicesPlayers);
        final TableInfo _existingPlayers = TableInfo.read(db, "players");
        if (!_infoPlayers.equals(_existingPlayers)) {
          return new RoomOpenHelper.ValidationResult(false, "players(com.gullycricket.scorer.data.entity.PlayerEntity).\n"
                  + " Expected:\n" + _infoPlayers + "\n"
                  + " Found:\n" + _existingPlayers);
        }
        final HashMap<String, TableInfo.Column> _columnsMatches = new HashMap<String, TableInfo.Column>(24);
        _columnsMatches.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("teamAName", new TableInfo.Column("teamAName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("teamBName", new TableInfo.Column("teamBName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("totalOvers", new TableInfo.Column("totalOvers", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("ballsPerOver", new TableInfo.Column("ballsPerOver", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("maxOversPerBowler", new TableInfo.Column("maxOversPerBowler", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("tossWinnerTeam", new TableInfo.Column("tossWinnerTeam", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("tossDecision", new TableInfo.Column("tossDecision", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("tossCallerTeam", new TableInfo.Column("tossCallerTeam", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("tossCall", new TableInfo.Column("tossCall", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("tossCoinResult", new TableInfo.Column("tossCoinResult", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("winnerSummary", new TableInfo.Column("winnerSummary", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("manOfTheMatchOverridePlayerId", new TableInfo.Column("manOfTheMatchOverridePlayerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("completedAt", new TableInfo.Column("completedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("strikeChangesOn1D", new TableInfo.Column("strikeChangesOn1D", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("wideRuns", new TableInfo.Column("wideRuns", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("wideRebowl", new TableInfo.Column("wideRebowl", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("noBallRuns", new TableInfo.Column("noBallRuns", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("noBallRebowl", new TableInfo.Column("noBallRebowl", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("freeHitEnabled", new TableInfo.Column("freeHitEnabled", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("lastManBatting", new TableInfo.Column("lastManBatting", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatches.put("sixIsOut", new TableInfo.Column("sixIsOut", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMatches = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMatches = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMatches = new TableInfo("matches", _columnsMatches, _foreignKeysMatches, _indicesMatches);
        final TableInfo _existingMatches = TableInfo.read(db, "matches");
        if (!_infoMatches.equals(_existingMatches)) {
          return new RoomOpenHelper.ValidationResult(false, "matches(com.gullycricket.scorer.data.entity.MatchEntity).\n"
                  + " Expected:\n" + _infoMatches + "\n"
                  + " Found:\n" + _existingMatches);
        }
        final HashMap<String, TableInfo.Column> _columnsMatchPlayers = new HashMap<String, TableInfo.Column>(6);
        _columnsMatchPlayers.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatchPlayers.put("matchId", new TableInfo.Column("matchId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatchPlayers.put("playerId", new TableInfo.Column("playerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatchPlayers.put("teamSide", new TableInfo.Column("teamSide", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatchPlayers.put("battingOrderA", new TableInfo.Column("battingOrderA", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMatchPlayers.put("battingOrderB", new TableInfo.Column("battingOrderB", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMatchPlayers = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysMatchPlayers.add(new TableInfo.ForeignKey("matches", "CASCADE", "NO ACTION", Arrays.asList("matchId"), Arrays.asList("id")));
        _foreignKeysMatchPlayers.add(new TableInfo.ForeignKey("players", "CASCADE", "NO ACTION", Arrays.asList("playerId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesMatchPlayers = new HashSet<TableInfo.Index>(2);
        _indicesMatchPlayers.add(new TableInfo.Index("index_match_players_matchId", false, Arrays.asList("matchId"), Arrays.asList("ASC")));
        _indicesMatchPlayers.add(new TableInfo.Index("index_match_players_playerId", false, Arrays.asList("playerId"), Arrays.asList("ASC")));
        final TableInfo _infoMatchPlayers = new TableInfo("match_players", _columnsMatchPlayers, _foreignKeysMatchPlayers, _indicesMatchPlayers);
        final TableInfo _existingMatchPlayers = TableInfo.read(db, "match_players");
        if (!_infoMatchPlayers.equals(_existingMatchPlayers)) {
          return new RoomOpenHelper.ValidationResult(false, "match_players(com.gullycricket.scorer.data.entity.MatchPlayerEntity).\n"
                  + " Expected:\n" + _infoMatchPlayers + "\n"
                  + " Found:\n" + _existingMatchPlayers);
        }
        final HashMap<String, TableInfo.Column> _columnsInnings = new HashMap<String, TableInfo.Column>(10);
        _columnsInnings.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("matchId", new TableInfo.Column("matchId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("inningsNumber", new TableInfo.Column("inningsNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("battingTeam", new TableInfo.Column("battingTeam", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("bowlingTeam", new TableInfo.Column("bowlingTeam", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("openingStrikerId", new TableInfo.Column("openingStrikerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("openingNonStrikerId", new TableInfo.Column("openingNonStrikerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("openingBowlerId", new TableInfo.Column("openingBowlerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("targetRuns", new TableInfo.Column("targetRuns", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsInnings.put("isCompleted", new TableInfo.Column("isCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysInnings = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysInnings.add(new TableInfo.ForeignKey("matches", "CASCADE", "NO ACTION", Arrays.asList("matchId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesInnings = new HashSet<TableInfo.Index>(1);
        _indicesInnings.add(new TableInfo.Index("index_innings_matchId", false, Arrays.asList("matchId"), Arrays.asList("ASC")));
        final TableInfo _infoInnings = new TableInfo("innings", _columnsInnings, _foreignKeysInnings, _indicesInnings);
        final TableInfo _existingInnings = TableInfo.read(db, "innings");
        if (!_infoInnings.equals(_existingInnings)) {
          return new RoomOpenHelper.ValidationResult(false, "innings(com.gullycricket.scorer.data.entity.InningsEntity).\n"
                  + " Expected:\n" + _infoInnings + "\n"
                  + " Found:\n" + _existingInnings);
        }
        final HashMap<String, TableInfo.Column> _columnsBallEvents = new HashMap<String, TableInfo.Column>(17);
        _columnsBallEvents.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("inningsId", new TableInfo.Column("inningsId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("sequenceNumber", new TableInfo.Column("sequenceNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("eventType", new TableInfo.Column("eventType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("strikerId", new TableInfo.Column("strikerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("nonStrikerId", new TableInfo.Column("nonStrikerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("bowlerId", new TableInfo.Column("bowlerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("runsScored", new TableInfo.Column("runsScored", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("isDeclared", new TableInfo.Column("isDeclared", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("extraType", new TableInfo.Column("extraType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("extraRuns", new TableInfo.Column("extraRuns", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("isWicket", new TableInfo.Column("isWicket", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("wicketType", new TableInfo.Column("wicketType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("dismissedPlayerId", new TableInfo.Column("dismissedPlayerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("fielderId", new TableInfo.Column("fielderId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("newPlayerId", new TableInfo.Column("newPlayerId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBallEvents.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBallEvents = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysBallEvents.add(new TableInfo.ForeignKey("innings", "CASCADE", "NO ACTION", Arrays.asList("inningsId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesBallEvents = new HashSet<TableInfo.Index>(1);
        _indicesBallEvents.add(new TableInfo.Index("index_ball_events_inningsId", false, Arrays.asList("inningsId"), Arrays.asList("ASC")));
        final TableInfo _infoBallEvents = new TableInfo("ball_events", _columnsBallEvents, _foreignKeysBallEvents, _indicesBallEvents);
        final TableInfo _existingBallEvents = TableInfo.read(db, "ball_events");
        if (!_infoBallEvents.equals(_existingBallEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "ball_events(com.gullycricket.scorer.data.entity.BallEventEntity).\n"
                  + " Expected:\n" + _infoBallEvents + "\n"
                  + " Found:\n" + _existingBallEvents);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "d601826f8d3ef4e9503f8f1fb9d81194", "6dc38c91421b225bf0a225765aec6dfc");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "players","matches","match_players","innings","ball_events");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `players`");
      _db.execSQL("DELETE FROM `matches`");
      _db.execSQL("DELETE FROM `match_players`");
      _db.execSQL("DELETE FROM `innings`");
      _db.execSQL("DELETE FROM `ball_events`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(PlayerDao.class, PlayerDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MatchDao.class, MatchDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(InningsDao.class, InningsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BallEventDao.class, BallEventDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public PlayerDao playerDao() {
    if (_playerDao != null) {
      return _playerDao;
    } else {
      synchronized(this) {
        if(_playerDao == null) {
          _playerDao = new PlayerDao_Impl(this);
        }
        return _playerDao;
      }
    }
  }

  @Override
  public MatchDao matchDao() {
    if (_matchDao != null) {
      return _matchDao;
    } else {
      synchronized(this) {
        if(_matchDao == null) {
          _matchDao = new MatchDao_Impl(this);
        }
        return _matchDao;
      }
    }
  }

  @Override
  public InningsDao inningsDao() {
    if (_inningsDao != null) {
      return _inningsDao;
    } else {
      synchronized(this) {
        if(_inningsDao == null) {
          _inningsDao = new InningsDao_Impl(this);
        }
        return _inningsDao;
      }
    }
  }

  @Override
  public BallEventDao ballEventDao() {
    if (_ballEventDao != null) {
      return _ballEventDao;
    } else {
      synchronized(this) {
        if(_ballEventDao == null) {
          _ballEventDao = new BallEventDao_Impl(this);
        }
        return _ballEventDao;
      }
    }
  }
}
