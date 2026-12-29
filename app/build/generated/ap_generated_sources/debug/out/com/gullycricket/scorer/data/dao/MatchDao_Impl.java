package com.gullycricket.scorer.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MatchDao_Impl implements MatchDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MatchEntity> __insertionAdapterOfMatchEntity;

  private final EntityInsertionAdapter<MatchPlayerEntity> __insertionAdapterOfMatchPlayerEntity;

  private final EntityDeletionOrUpdateAdapter<MatchEntity> __deletionAdapterOfMatchEntity;

  private final EntityDeletionOrUpdateAdapter<MatchEntity> __updateAdapterOfMatchEntity;

  private final EntityDeletionOrUpdateAdapter<MatchPlayerEntity> __updateAdapterOfMatchPlayerEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteMatchPlayerById;

  public MatchDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMatchEntity = new EntityInsertionAdapter<MatchEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `matches` (`id`,`teamAName`,`teamBName`,`totalOvers`,`ballsPerOver`,`maxOversPerBowler`,`tossWinnerTeam`,`tossDecision`,`tossCallerTeam`,`tossCall`,`tossCoinResult`,`status`,`winnerSummary`,`manOfTheMatchOverridePlayerId`,`createdAt`,`completedAt`,`strikeChangesOn1D`,`wideRuns`,`wideRebowl`,`noBallRuns`,`noBallRebowl`,`freeHitEnabled`,`lastManBatting`,`sixIsOut`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MatchEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.teamAName == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.teamAName);
        }
        if (entity.teamBName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.teamBName);
        }
        statement.bindLong(4, entity.totalOvers);
        statement.bindLong(5, entity.ballsPerOver);
        statement.bindLong(6, entity.maxOversPerBowler);
        if (entity.tossWinnerTeam == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.tossWinnerTeam);
        }
        if (entity.tossDecision == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.tossDecision);
        }
        if (entity.tossCallerTeam == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.tossCallerTeam);
        }
        if (entity.tossCall == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.tossCall);
        }
        if (entity.tossCoinResult == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.tossCoinResult);
        }
        if (entity.status == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.status);
        }
        if (entity.winnerSummary == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.winnerSummary);
        }
        statement.bindLong(14, entity.manOfTheMatchOverridePlayerId);
        statement.bindLong(15, entity.createdAt);
        statement.bindLong(16, entity.completedAt);
        final HouseRules _tmpHouseRules = entity.houseRules;
        if (_tmpHouseRules != null) {
          final int _tmp = _tmpHouseRules.strikeChangesOn1D ? 1 : 0;
          statement.bindLong(17, _tmp);
          statement.bindLong(18, _tmpHouseRules.wideRuns);
          final int _tmp_1 = _tmpHouseRules.wideRebowl ? 1 : 0;
          statement.bindLong(19, _tmp_1);
          statement.bindLong(20, _tmpHouseRules.noBallRuns);
          final int _tmp_2 = _tmpHouseRules.noBallRebowl ? 1 : 0;
          statement.bindLong(21, _tmp_2);
          final int _tmp_3 = _tmpHouseRules.freeHitEnabled ? 1 : 0;
          statement.bindLong(22, _tmp_3);
          final int _tmp_4 = _tmpHouseRules.lastManBatting ? 1 : 0;
          statement.bindLong(23, _tmp_4);
          final int _tmp_5 = _tmpHouseRules.sixIsOut ? 1 : 0;
          statement.bindLong(24, _tmp_5);
        } else {
          statement.bindNull(17);
          statement.bindNull(18);
          statement.bindNull(19);
          statement.bindNull(20);
          statement.bindNull(21);
          statement.bindNull(22);
          statement.bindNull(23);
          statement.bindNull(24);
        }
      }
    };
    this.__insertionAdapterOfMatchPlayerEntity = new EntityInsertionAdapter<MatchPlayerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `match_players` (`id`,`matchId`,`playerId`,`teamSide`,`battingOrderA`,`battingOrderB`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MatchPlayerEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.matchId);
        statement.bindLong(3, entity.playerId);
        if (entity.teamSide == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.teamSide);
        }
        statement.bindLong(5, entity.battingOrderA);
        statement.bindLong(6, entity.battingOrderB);
      }
    };
    this.__deletionAdapterOfMatchEntity = new EntityDeletionOrUpdateAdapter<MatchEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `matches` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MatchEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfMatchEntity = new EntityDeletionOrUpdateAdapter<MatchEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `matches` SET `id` = ?,`teamAName` = ?,`teamBName` = ?,`totalOvers` = ?,`ballsPerOver` = ?,`maxOversPerBowler` = ?,`tossWinnerTeam` = ?,`tossDecision` = ?,`tossCallerTeam` = ?,`tossCall` = ?,`tossCoinResult` = ?,`status` = ?,`winnerSummary` = ?,`manOfTheMatchOverridePlayerId` = ?,`createdAt` = ?,`completedAt` = ?,`strikeChangesOn1D` = ?,`wideRuns` = ?,`wideRebowl` = ?,`noBallRuns` = ?,`noBallRebowl` = ?,`freeHitEnabled` = ?,`lastManBatting` = ?,`sixIsOut` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MatchEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.teamAName == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.teamAName);
        }
        if (entity.teamBName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.teamBName);
        }
        statement.bindLong(4, entity.totalOvers);
        statement.bindLong(5, entity.ballsPerOver);
        statement.bindLong(6, entity.maxOversPerBowler);
        if (entity.tossWinnerTeam == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.tossWinnerTeam);
        }
        if (entity.tossDecision == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.tossDecision);
        }
        if (entity.tossCallerTeam == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.tossCallerTeam);
        }
        if (entity.tossCall == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.tossCall);
        }
        if (entity.tossCoinResult == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.tossCoinResult);
        }
        if (entity.status == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.status);
        }
        if (entity.winnerSummary == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.winnerSummary);
        }
        statement.bindLong(14, entity.manOfTheMatchOverridePlayerId);
        statement.bindLong(15, entity.createdAt);
        statement.bindLong(16, entity.completedAt);
        final HouseRules _tmpHouseRules = entity.houseRules;
        if (_tmpHouseRules != null) {
          final int _tmp = _tmpHouseRules.strikeChangesOn1D ? 1 : 0;
          statement.bindLong(17, _tmp);
          statement.bindLong(18, _tmpHouseRules.wideRuns);
          final int _tmp_1 = _tmpHouseRules.wideRebowl ? 1 : 0;
          statement.bindLong(19, _tmp_1);
          statement.bindLong(20, _tmpHouseRules.noBallRuns);
          final int _tmp_2 = _tmpHouseRules.noBallRebowl ? 1 : 0;
          statement.bindLong(21, _tmp_2);
          final int _tmp_3 = _tmpHouseRules.freeHitEnabled ? 1 : 0;
          statement.bindLong(22, _tmp_3);
          final int _tmp_4 = _tmpHouseRules.lastManBatting ? 1 : 0;
          statement.bindLong(23, _tmp_4);
          final int _tmp_5 = _tmpHouseRules.sixIsOut ? 1 : 0;
          statement.bindLong(24, _tmp_5);
        } else {
          statement.bindNull(17);
          statement.bindNull(18);
          statement.bindNull(19);
          statement.bindNull(20);
          statement.bindNull(21);
          statement.bindNull(22);
          statement.bindNull(23);
          statement.bindNull(24);
        }
        statement.bindLong(25, entity.id);
      }
    };
    this.__updateAdapterOfMatchPlayerEntity = new EntityDeletionOrUpdateAdapter<MatchPlayerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `match_players` SET `id` = ?,`matchId` = ?,`playerId` = ?,`teamSide` = ?,`battingOrderA` = ?,`battingOrderB` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MatchPlayerEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.matchId);
        statement.bindLong(3, entity.playerId);
        if (entity.teamSide == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.teamSide);
        }
        statement.bindLong(5, entity.battingOrderA);
        statement.bindLong(6, entity.battingOrderB);
        statement.bindLong(7, entity.id);
      }
    };
    this.__preparedStmtOfDeleteMatchPlayerById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM match_players WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insertMatch(final MatchEntity match) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfMatchEntity.insertAndReturnId(match);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public long insertMatchPlayer(final MatchPlayerEntity matchPlayer) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfMatchPlayerEntity.insertAndReturnId(matchPlayer);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteMatch(final MatchEntity match) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfMatchEntity.handle(match);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateMatch(final MatchEntity match) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfMatchEntity.handle(match);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateMatchPlayer(final MatchPlayerEntity matchPlayer) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfMatchPlayerEntity.handle(matchPlayer);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteMatchPlayerById(final long matchPlayerId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteMatchPlayerById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, matchPlayerId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteMatchPlayerById.release(_stmt);
    }
  }

  @Override
  public LiveData<List<MatchEntity>> getAllMatchesLive() {
    final String _sql = "SELECT * FROM matches ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"matches"}, false, new Callable<List<MatchEntity>>() {
      @Override
      @Nullable
      public List<MatchEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTeamAName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamAName");
          final int _cursorIndexOfTeamBName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamBName");
          final int _cursorIndexOfTotalOvers = CursorUtil.getColumnIndexOrThrow(_cursor, "totalOvers");
          final int _cursorIndexOfBallsPerOver = CursorUtil.getColumnIndexOrThrow(_cursor, "ballsPerOver");
          final int _cursorIndexOfMaxOversPerBowler = CursorUtil.getColumnIndexOrThrow(_cursor, "maxOversPerBowler");
          final int _cursorIndexOfTossWinnerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossWinnerTeam");
          final int _cursorIndexOfTossDecision = CursorUtil.getColumnIndexOrThrow(_cursor, "tossDecision");
          final int _cursorIndexOfTossCallerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCallerTeam");
          final int _cursorIndexOfTossCall = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCall");
          final int _cursorIndexOfTossCoinResult = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCoinResult");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfWinnerSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "winnerSummary");
          final int _cursorIndexOfManOfTheMatchOverridePlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "manOfTheMatchOverridePlayerId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfStrikeChangesOn1D = CursorUtil.getColumnIndexOrThrow(_cursor, "strikeChangesOn1D");
          final int _cursorIndexOfWideRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRuns");
          final int _cursorIndexOfWideRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRebowl");
          final int _cursorIndexOfNoBallRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRuns");
          final int _cursorIndexOfNoBallRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRebowl");
          final int _cursorIndexOfFreeHitEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "freeHitEnabled");
          final int _cursorIndexOfLastManBatting = CursorUtil.getColumnIndexOrThrow(_cursor, "lastManBatting");
          final int _cursorIndexOfSixIsOut = CursorUtil.getColumnIndexOrThrow(_cursor, "sixIsOut");
          final List<MatchEntity> _result = new ArrayList<MatchEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MatchEntity _item;
            final HouseRules _tmpHouseRules;
            if (!(_cursor.isNull(_cursorIndexOfStrikeChangesOn1D) && _cursor.isNull(_cursorIndexOfWideRuns) && _cursor.isNull(_cursorIndexOfWideRebowl) && _cursor.isNull(_cursorIndexOfNoBallRuns) && _cursor.isNull(_cursorIndexOfNoBallRebowl) && _cursor.isNull(_cursorIndexOfFreeHitEnabled) && _cursor.isNull(_cursorIndexOfLastManBatting) && _cursor.isNull(_cursorIndexOfSixIsOut))) {
              _tmpHouseRules = new HouseRules();
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfStrikeChangesOn1D);
              _tmpHouseRules.strikeChangesOn1D = _tmp != 0;
              _tmpHouseRules.wideRuns = _cursor.getInt(_cursorIndexOfWideRuns);
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfWideRebowl);
              _tmpHouseRules.wideRebowl = _tmp_1 != 0;
              _tmpHouseRules.noBallRuns = _cursor.getInt(_cursorIndexOfNoBallRuns);
              final int _tmp_2;
              _tmp_2 = _cursor.getInt(_cursorIndexOfNoBallRebowl);
              _tmpHouseRules.noBallRebowl = _tmp_2 != 0;
              final int _tmp_3;
              _tmp_3 = _cursor.getInt(_cursorIndexOfFreeHitEnabled);
              _tmpHouseRules.freeHitEnabled = _tmp_3 != 0;
              final int _tmp_4;
              _tmp_4 = _cursor.getInt(_cursorIndexOfLastManBatting);
              _tmpHouseRules.lastManBatting = _tmp_4 != 0;
              final int _tmp_5;
              _tmp_5 = _cursor.getInt(_cursorIndexOfSixIsOut);
              _tmpHouseRules.sixIsOut = _tmp_5 != 0;
            } else {
              _tmpHouseRules = null;
            }
            _item = new MatchEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfTeamAName)) {
              _item.teamAName = null;
            } else {
              _item.teamAName = _cursor.getString(_cursorIndexOfTeamAName);
            }
            if (_cursor.isNull(_cursorIndexOfTeamBName)) {
              _item.teamBName = null;
            } else {
              _item.teamBName = _cursor.getString(_cursorIndexOfTeamBName);
            }
            _item.totalOvers = _cursor.getInt(_cursorIndexOfTotalOvers);
            _item.ballsPerOver = _cursor.getInt(_cursorIndexOfBallsPerOver);
            _item.maxOversPerBowler = _cursor.getInt(_cursorIndexOfMaxOversPerBowler);
            if (_cursor.isNull(_cursorIndexOfTossWinnerTeam)) {
              _item.tossWinnerTeam = null;
            } else {
              _item.tossWinnerTeam = _cursor.getString(_cursorIndexOfTossWinnerTeam);
            }
            if (_cursor.isNull(_cursorIndexOfTossDecision)) {
              _item.tossDecision = null;
            } else {
              _item.tossDecision = _cursor.getString(_cursorIndexOfTossDecision);
            }
            if (_cursor.isNull(_cursorIndexOfTossCallerTeam)) {
              _item.tossCallerTeam = null;
            } else {
              _item.tossCallerTeam = _cursor.getString(_cursorIndexOfTossCallerTeam);
            }
            if (_cursor.isNull(_cursorIndexOfTossCall)) {
              _item.tossCall = null;
            } else {
              _item.tossCall = _cursor.getString(_cursorIndexOfTossCall);
            }
            if (_cursor.isNull(_cursorIndexOfTossCoinResult)) {
              _item.tossCoinResult = null;
            } else {
              _item.tossCoinResult = _cursor.getString(_cursorIndexOfTossCoinResult);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _item.status = null;
            } else {
              _item.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfWinnerSummary)) {
              _item.winnerSummary = null;
            } else {
              _item.winnerSummary = _cursor.getString(_cursorIndexOfWinnerSummary);
            }
            _item.manOfTheMatchOverridePlayerId = _cursor.getLong(_cursorIndexOfManOfTheMatchOverridePlayerId);
            _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.completedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _item.houseRules = _tmpHouseRules;
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<MatchEntity> getAllMatchesSync() {
    final String _sql = "SELECT * FROM matches ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTeamAName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamAName");
      final int _cursorIndexOfTeamBName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamBName");
      final int _cursorIndexOfTotalOvers = CursorUtil.getColumnIndexOrThrow(_cursor, "totalOvers");
      final int _cursorIndexOfBallsPerOver = CursorUtil.getColumnIndexOrThrow(_cursor, "ballsPerOver");
      final int _cursorIndexOfMaxOversPerBowler = CursorUtil.getColumnIndexOrThrow(_cursor, "maxOversPerBowler");
      final int _cursorIndexOfTossWinnerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossWinnerTeam");
      final int _cursorIndexOfTossDecision = CursorUtil.getColumnIndexOrThrow(_cursor, "tossDecision");
      final int _cursorIndexOfTossCallerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCallerTeam");
      final int _cursorIndexOfTossCall = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCall");
      final int _cursorIndexOfTossCoinResult = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCoinResult");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfWinnerSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "winnerSummary");
      final int _cursorIndexOfManOfTheMatchOverridePlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "manOfTheMatchOverridePlayerId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
      final int _cursorIndexOfStrikeChangesOn1D = CursorUtil.getColumnIndexOrThrow(_cursor, "strikeChangesOn1D");
      final int _cursorIndexOfWideRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRuns");
      final int _cursorIndexOfWideRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRebowl");
      final int _cursorIndexOfNoBallRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRuns");
      final int _cursorIndexOfNoBallRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRebowl");
      final int _cursorIndexOfFreeHitEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "freeHitEnabled");
      final int _cursorIndexOfLastManBatting = CursorUtil.getColumnIndexOrThrow(_cursor, "lastManBatting");
      final int _cursorIndexOfSixIsOut = CursorUtil.getColumnIndexOrThrow(_cursor, "sixIsOut");
      final List<MatchEntity> _result = new ArrayList<MatchEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final MatchEntity _item;
        final HouseRules _tmpHouseRules;
        if (!(_cursor.isNull(_cursorIndexOfStrikeChangesOn1D) && _cursor.isNull(_cursorIndexOfWideRuns) && _cursor.isNull(_cursorIndexOfWideRebowl) && _cursor.isNull(_cursorIndexOfNoBallRuns) && _cursor.isNull(_cursorIndexOfNoBallRebowl) && _cursor.isNull(_cursorIndexOfFreeHitEnabled) && _cursor.isNull(_cursorIndexOfLastManBatting) && _cursor.isNull(_cursorIndexOfSixIsOut))) {
          _tmpHouseRules = new HouseRules();
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfStrikeChangesOn1D);
          _tmpHouseRules.strikeChangesOn1D = _tmp != 0;
          _tmpHouseRules.wideRuns = _cursor.getInt(_cursorIndexOfWideRuns);
          final int _tmp_1;
          _tmp_1 = _cursor.getInt(_cursorIndexOfWideRebowl);
          _tmpHouseRules.wideRebowl = _tmp_1 != 0;
          _tmpHouseRules.noBallRuns = _cursor.getInt(_cursorIndexOfNoBallRuns);
          final int _tmp_2;
          _tmp_2 = _cursor.getInt(_cursorIndexOfNoBallRebowl);
          _tmpHouseRules.noBallRebowl = _tmp_2 != 0;
          final int _tmp_3;
          _tmp_3 = _cursor.getInt(_cursorIndexOfFreeHitEnabled);
          _tmpHouseRules.freeHitEnabled = _tmp_3 != 0;
          final int _tmp_4;
          _tmp_4 = _cursor.getInt(_cursorIndexOfLastManBatting);
          _tmpHouseRules.lastManBatting = _tmp_4 != 0;
          final int _tmp_5;
          _tmp_5 = _cursor.getInt(_cursorIndexOfSixIsOut);
          _tmpHouseRules.sixIsOut = _tmp_5 != 0;
        } else {
          _tmpHouseRules = null;
        }
        _item = new MatchEntity();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTeamAName)) {
          _item.teamAName = null;
        } else {
          _item.teamAName = _cursor.getString(_cursorIndexOfTeamAName);
        }
        if (_cursor.isNull(_cursorIndexOfTeamBName)) {
          _item.teamBName = null;
        } else {
          _item.teamBName = _cursor.getString(_cursorIndexOfTeamBName);
        }
        _item.totalOvers = _cursor.getInt(_cursorIndexOfTotalOvers);
        _item.ballsPerOver = _cursor.getInt(_cursorIndexOfBallsPerOver);
        _item.maxOversPerBowler = _cursor.getInt(_cursorIndexOfMaxOversPerBowler);
        if (_cursor.isNull(_cursorIndexOfTossWinnerTeam)) {
          _item.tossWinnerTeam = null;
        } else {
          _item.tossWinnerTeam = _cursor.getString(_cursorIndexOfTossWinnerTeam);
        }
        if (_cursor.isNull(_cursorIndexOfTossDecision)) {
          _item.tossDecision = null;
        } else {
          _item.tossDecision = _cursor.getString(_cursorIndexOfTossDecision);
        }
        if (_cursor.isNull(_cursorIndexOfTossCallerTeam)) {
          _item.tossCallerTeam = null;
        } else {
          _item.tossCallerTeam = _cursor.getString(_cursorIndexOfTossCallerTeam);
        }
        if (_cursor.isNull(_cursorIndexOfTossCall)) {
          _item.tossCall = null;
        } else {
          _item.tossCall = _cursor.getString(_cursorIndexOfTossCall);
        }
        if (_cursor.isNull(_cursorIndexOfTossCoinResult)) {
          _item.tossCoinResult = null;
        } else {
          _item.tossCoinResult = _cursor.getString(_cursorIndexOfTossCoinResult);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfWinnerSummary)) {
          _item.winnerSummary = null;
        } else {
          _item.winnerSummary = _cursor.getString(_cursorIndexOfWinnerSummary);
        }
        _item.manOfTheMatchOverridePlayerId = _cursor.getLong(_cursorIndexOfManOfTheMatchOverridePlayerId);
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.completedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
        _item.houseRules = _tmpHouseRules;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<MatchEntity> getMatchByIdLive(final long matchId) {
    final String _sql = "SELECT * FROM matches WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"matches"}, false, new Callable<MatchEntity>() {
      @Override
      @Nullable
      public MatchEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTeamAName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamAName");
          final int _cursorIndexOfTeamBName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamBName");
          final int _cursorIndexOfTotalOvers = CursorUtil.getColumnIndexOrThrow(_cursor, "totalOvers");
          final int _cursorIndexOfBallsPerOver = CursorUtil.getColumnIndexOrThrow(_cursor, "ballsPerOver");
          final int _cursorIndexOfMaxOversPerBowler = CursorUtil.getColumnIndexOrThrow(_cursor, "maxOversPerBowler");
          final int _cursorIndexOfTossWinnerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossWinnerTeam");
          final int _cursorIndexOfTossDecision = CursorUtil.getColumnIndexOrThrow(_cursor, "tossDecision");
          final int _cursorIndexOfTossCallerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCallerTeam");
          final int _cursorIndexOfTossCall = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCall");
          final int _cursorIndexOfTossCoinResult = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCoinResult");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfWinnerSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "winnerSummary");
          final int _cursorIndexOfManOfTheMatchOverridePlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "manOfTheMatchOverridePlayerId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
          final int _cursorIndexOfStrikeChangesOn1D = CursorUtil.getColumnIndexOrThrow(_cursor, "strikeChangesOn1D");
          final int _cursorIndexOfWideRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRuns");
          final int _cursorIndexOfWideRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRebowl");
          final int _cursorIndexOfNoBallRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRuns");
          final int _cursorIndexOfNoBallRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRebowl");
          final int _cursorIndexOfFreeHitEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "freeHitEnabled");
          final int _cursorIndexOfLastManBatting = CursorUtil.getColumnIndexOrThrow(_cursor, "lastManBatting");
          final int _cursorIndexOfSixIsOut = CursorUtil.getColumnIndexOrThrow(_cursor, "sixIsOut");
          final MatchEntity _result;
          if (_cursor.moveToFirst()) {
            final HouseRules _tmpHouseRules;
            if (!(_cursor.isNull(_cursorIndexOfStrikeChangesOn1D) && _cursor.isNull(_cursorIndexOfWideRuns) && _cursor.isNull(_cursorIndexOfWideRebowl) && _cursor.isNull(_cursorIndexOfNoBallRuns) && _cursor.isNull(_cursorIndexOfNoBallRebowl) && _cursor.isNull(_cursorIndexOfFreeHitEnabled) && _cursor.isNull(_cursorIndexOfLastManBatting) && _cursor.isNull(_cursorIndexOfSixIsOut))) {
              _tmpHouseRules = new HouseRules();
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfStrikeChangesOn1D);
              _tmpHouseRules.strikeChangesOn1D = _tmp != 0;
              _tmpHouseRules.wideRuns = _cursor.getInt(_cursorIndexOfWideRuns);
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfWideRebowl);
              _tmpHouseRules.wideRebowl = _tmp_1 != 0;
              _tmpHouseRules.noBallRuns = _cursor.getInt(_cursorIndexOfNoBallRuns);
              final int _tmp_2;
              _tmp_2 = _cursor.getInt(_cursorIndexOfNoBallRebowl);
              _tmpHouseRules.noBallRebowl = _tmp_2 != 0;
              final int _tmp_3;
              _tmp_3 = _cursor.getInt(_cursorIndexOfFreeHitEnabled);
              _tmpHouseRules.freeHitEnabled = _tmp_3 != 0;
              final int _tmp_4;
              _tmp_4 = _cursor.getInt(_cursorIndexOfLastManBatting);
              _tmpHouseRules.lastManBatting = _tmp_4 != 0;
              final int _tmp_5;
              _tmp_5 = _cursor.getInt(_cursorIndexOfSixIsOut);
              _tmpHouseRules.sixIsOut = _tmp_5 != 0;
            } else {
              _tmpHouseRules = null;
            }
            _result = new MatchEntity();
            _result.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfTeamAName)) {
              _result.teamAName = null;
            } else {
              _result.teamAName = _cursor.getString(_cursorIndexOfTeamAName);
            }
            if (_cursor.isNull(_cursorIndexOfTeamBName)) {
              _result.teamBName = null;
            } else {
              _result.teamBName = _cursor.getString(_cursorIndexOfTeamBName);
            }
            _result.totalOvers = _cursor.getInt(_cursorIndexOfTotalOvers);
            _result.ballsPerOver = _cursor.getInt(_cursorIndexOfBallsPerOver);
            _result.maxOversPerBowler = _cursor.getInt(_cursorIndexOfMaxOversPerBowler);
            if (_cursor.isNull(_cursorIndexOfTossWinnerTeam)) {
              _result.tossWinnerTeam = null;
            } else {
              _result.tossWinnerTeam = _cursor.getString(_cursorIndexOfTossWinnerTeam);
            }
            if (_cursor.isNull(_cursorIndexOfTossDecision)) {
              _result.tossDecision = null;
            } else {
              _result.tossDecision = _cursor.getString(_cursorIndexOfTossDecision);
            }
            if (_cursor.isNull(_cursorIndexOfTossCallerTeam)) {
              _result.tossCallerTeam = null;
            } else {
              _result.tossCallerTeam = _cursor.getString(_cursorIndexOfTossCallerTeam);
            }
            if (_cursor.isNull(_cursorIndexOfTossCall)) {
              _result.tossCall = null;
            } else {
              _result.tossCall = _cursor.getString(_cursorIndexOfTossCall);
            }
            if (_cursor.isNull(_cursorIndexOfTossCoinResult)) {
              _result.tossCoinResult = null;
            } else {
              _result.tossCoinResult = _cursor.getString(_cursorIndexOfTossCoinResult);
            }
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _result.status = null;
            } else {
              _result.status = _cursor.getString(_cursorIndexOfStatus);
            }
            if (_cursor.isNull(_cursorIndexOfWinnerSummary)) {
              _result.winnerSummary = null;
            } else {
              _result.winnerSummary = _cursor.getString(_cursorIndexOfWinnerSummary);
            }
            _result.manOfTheMatchOverridePlayerId = _cursor.getLong(_cursorIndexOfManOfTheMatchOverridePlayerId);
            _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result.completedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
            _result.houseRules = _tmpHouseRules;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public MatchEntity getMatchByIdSync(final long matchId) {
    final String _sql = "SELECT * FROM matches WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTeamAName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamAName");
      final int _cursorIndexOfTeamBName = CursorUtil.getColumnIndexOrThrow(_cursor, "teamBName");
      final int _cursorIndexOfTotalOvers = CursorUtil.getColumnIndexOrThrow(_cursor, "totalOvers");
      final int _cursorIndexOfBallsPerOver = CursorUtil.getColumnIndexOrThrow(_cursor, "ballsPerOver");
      final int _cursorIndexOfMaxOversPerBowler = CursorUtil.getColumnIndexOrThrow(_cursor, "maxOversPerBowler");
      final int _cursorIndexOfTossWinnerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossWinnerTeam");
      final int _cursorIndexOfTossDecision = CursorUtil.getColumnIndexOrThrow(_cursor, "tossDecision");
      final int _cursorIndexOfTossCallerTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCallerTeam");
      final int _cursorIndexOfTossCall = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCall");
      final int _cursorIndexOfTossCoinResult = CursorUtil.getColumnIndexOrThrow(_cursor, "tossCoinResult");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfWinnerSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "winnerSummary");
      final int _cursorIndexOfManOfTheMatchOverridePlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "manOfTheMatchOverridePlayerId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completedAt");
      final int _cursorIndexOfStrikeChangesOn1D = CursorUtil.getColumnIndexOrThrow(_cursor, "strikeChangesOn1D");
      final int _cursorIndexOfWideRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRuns");
      final int _cursorIndexOfWideRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "wideRebowl");
      final int _cursorIndexOfNoBallRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRuns");
      final int _cursorIndexOfNoBallRebowl = CursorUtil.getColumnIndexOrThrow(_cursor, "noBallRebowl");
      final int _cursorIndexOfFreeHitEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "freeHitEnabled");
      final int _cursorIndexOfLastManBatting = CursorUtil.getColumnIndexOrThrow(_cursor, "lastManBatting");
      final int _cursorIndexOfSixIsOut = CursorUtil.getColumnIndexOrThrow(_cursor, "sixIsOut");
      final MatchEntity _result;
      if (_cursor.moveToFirst()) {
        final HouseRules _tmpHouseRules;
        if (!(_cursor.isNull(_cursorIndexOfStrikeChangesOn1D) && _cursor.isNull(_cursorIndexOfWideRuns) && _cursor.isNull(_cursorIndexOfWideRebowl) && _cursor.isNull(_cursorIndexOfNoBallRuns) && _cursor.isNull(_cursorIndexOfNoBallRebowl) && _cursor.isNull(_cursorIndexOfFreeHitEnabled) && _cursor.isNull(_cursorIndexOfLastManBatting) && _cursor.isNull(_cursorIndexOfSixIsOut))) {
          _tmpHouseRules = new HouseRules();
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfStrikeChangesOn1D);
          _tmpHouseRules.strikeChangesOn1D = _tmp != 0;
          _tmpHouseRules.wideRuns = _cursor.getInt(_cursorIndexOfWideRuns);
          final int _tmp_1;
          _tmp_1 = _cursor.getInt(_cursorIndexOfWideRebowl);
          _tmpHouseRules.wideRebowl = _tmp_1 != 0;
          _tmpHouseRules.noBallRuns = _cursor.getInt(_cursorIndexOfNoBallRuns);
          final int _tmp_2;
          _tmp_2 = _cursor.getInt(_cursorIndexOfNoBallRebowl);
          _tmpHouseRules.noBallRebowl = _tmp_2 != 0;
          final int _tmp_3;
          _tmp_3 = _cursor.getInt(_cursorIndexOfFreeHitEnabled);
          _tmpHouseRules.freeHitEnabled = _tmp_3 != 0;
          final int _tmp_4;
          _tmp_4 = _cursor.getInt(_cursorIndexOfLastManBatting);
          _tmpHouseRules.lastManBatting = _tmp_4 != 0;
          final int _tmp_5;
          _tmp_5 = _cursor.getInt(_cursorIndexOfSixIsOut);
          _tmpHouseRules.sixIsOut = _tmp_5 != 0;
        } else {
          _tmpHouseRules = null;
        }
        _result = new MatchEntity();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTeamAName)) {
          _result.teamAName = null;
        } else {
          _result.teamAName = _cursor.getString(_cursorIndexOfTeamAName);
        }
        if (_cursor.isNull(_cursorIndexOfTeamBName)) {
          _result.teamBName = null;
        } else {
          _result.teamBName = _cursor.getString(_cursorIndexOfTeamBName);
        }
        _result.totalOvers = _cursor.getInt(_cursorIndexOfTotalOvers);
        _result.ballsPerOver = _cursor.getInt(_cursorIndexOfBallsPerOver);
        _result.maxOversPerBowler = _cursor.getInt(_cursorIndexOfMaxOversPerBowler);
        if (_cursor.isNull(_cursorIndexOfTossWinnerTeam)) {
          _result.tossWinnerTeam = null;
        } else {
          _result.tossWinnerTeam = _cursor.getString(_cursorIndexOfTossWinnerTeam);
        }
        if (_cursor.isNull(_cursorIndexOfTossDecision)) {
          _result.tossDecision = null;
        } else {
          _result.tossDecision = _cursor.getString(_cursorIndexOfTossDecision);
        }
        if (_cursor.isNull(_cursorIndexOfTossCallerTeam)) {
          _result.tossCallerTeam = null;
        } else {
          _result.tossCallerTeam = _cursor.getString(_cursorIndexOfTossCallerTeam);
        }
        if (_cursor.isNull(_cursorIndexOfTossCall)) {
          _result.tossCall = null;
        } else {
          _result.tossCall = _cursor.getString(_cursorIndexOfTossCall);
        }
        if (_cursor.isNull(_cursorIndexOfTossCoinResult)) {
          _result.tossCoinResult = null;
        } else {
          _result.tossCoinResult = _cursor.getString(_cursorIndexOfTossCoinResult);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfWinnerSummary)) {
          _result.winnerSummary = null;
        } else {
          _result.winnerSummary = _cursor.getString(_cursorIndexOfWinnerSummary);
        }
        _result.manOfTheMatchOverridePlayerId = _cursor.getLong(_cursorIndexOfManOfTheMatchOverridePlayerId);
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.completedAt = _cursor.getLong(_cursorIndexOfCompletedAt);
        _result.houseRules = _tmpHouseRules;
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<MatchPlayerWithDetails>> getMatchPlayersLive(final long matchId) {
    final String _sql = "SELECT mp.id AS matchPlayerId, mp.matchId, mp.playerId, p.name AS playerName, mp.teamSide, mp.battingOrderA, mp.battingOrderB FROM match_players mp INNER JOIN players p ON mp.playerId = p.id WHERE mp.matchId = ? ORDER BY mp.id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"match_players",
        "players"}, false, new Callable<List<MatchPlayerWithDetails>>() {
      @Override
      @Nullable
      public List<MatchPlayerWithDetails> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfMatchPlayerId = 0;
          final int _cursorIndexOfMatchId = 1;
          final int _cursorIndexOfPlayerId = 2;
          final int _cursorIndexOfPlayerName = 3;
          final int _cursorIndexOfTeamSide = 4;
          final int _cursorIndexOfBattingOrderA = 5;
          final int _cursorIndexOfBattingOrderB = 6;
          final List<MatchPlayerWithDetails> _result = new ArrayList<MatchPlayerWithDetails>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MatchPlayerWithDetails _item;
            _item = new MatchPlayerWithDetails();
            _item.matchPlayerId = _cursor.getLong(_cursorIndexOfMatchPlayerId);
            _item.matchId = _cursor.getLong(_cursorIndexOfMatchId);
            _item.playerId = _cursor.getLong(_cursorIndexOfPlayerId);
            if (_cursor.isNull(_cursorIndexOfPlayerName)) {
              _item.playerName = null;
            } else {
              _item.playerName = _cursor.getString(_cursorIndexOfPlayerName);
            }
            if (_cursor.isNull(_cursorIndexOfTeamSide)) {
              _item.teamSide = null;
            } else {
              _item.teamSide = _cursor.getString(_cursorIndexOfTeamSide);
            }
            _item.battingOrderA = _cursor.getInt(_cursorIndexOfBattingOrderA);
            _item.battingOrderB = _cursor.getInt(_cursorIndexOfBattingOrderB);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public List<MatchPlayerWithDetails> getMatchPlayersSync(final long matchId) {
    final String _sql = "SELECT mp.id AS matchPlayerId, mp.matchId, mp.playerId, p.name AS playerName, mp.teamSide, mp.battingOrderA, mp.battingOrderB FROM match_players mp INNER JOIN players p ON mp.playerId = p.id WHERE mp.matchId = ? ORDER BY mp.id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfMatchPlayerId = 0;
      final int _cursorIndexOfMatchId = 1;
      final int _cursorIndexOfPlayerId = 2;
      final int _cursorIndexOfPlayerName = 3;
      final int _cursorIndexOfTeamSide = 4;
      final int _cursorIndexOfBattingOrderA = 5;
      final int _cursorIndexOfBattingOrderB = 6;
      final List<MatchPlayerWithDetails> _result = new ArrayList<MatchPlayerWithDetails>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final MatchPlayerWithDetails _item;
        _item = new MatchPlayerWithDetails();
        _item.matchPlayerId = _cursor.getLong(_cursorIndexOfMatchPlayerId);
        _item.matchId = _cursor.getLong(_cursorIndexOfMatchId);
        _item.playerId = _cursor.getLong(_cursorIndexOfPlayerId);
        if (_cursor.isNull(_cursorIndexOfPlayerName)) {
          _item.playerName = null;
        } else {
          _item.playerName = _cursor.getString(_cursorIndexOfPlayerName);
        }
        if (_cursor.isNull(_cursorIndexOfTeamSide)) {
          _item.teamSide = null;
        } else {
          _item.teamSide = _cursor.getString(_cursorIndexOfTeamSide);
        }
        _item.battingOrderA = _cursor.getInt(_cursorIndexOfBattingOrderA);
        _item.battingOrderB = _cursor.getInt(_cursorIndexOfBattingOrderB);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
