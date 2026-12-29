package com.gullycricket.scorer.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gullycricket.scorer.data.entity.InningsEntity;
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
public final class InningsDao_Impl implements InningsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<InningsEntity> __insertionAdapterOfInningsEntity;

  private final EntityDeletionOrUpdateAdapter<InningsEntity> __updateAdapterOfInningsEntity;

  public InningsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfInningsEntity = new EntityInsertionAdapter<InningsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `innings` (`id`,`matchId`,`inningsNumber`,`battingTeam`,`bowlingTeam`,`openingStrikerId`,`openingNonStrikerId`,`openingBowlerId`,`targetRuns`,`isCompleted`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final InningsEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.matchId);
        statement.bindLong(3, entity.inningsNumber);
        if (entity.battingTeam == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.battingTeam);
        }
        if (entity.bowlingTeam == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.bowlingTeam);
        }
        statement.bindLong(6, entity.openingStrikerId);
        statement.bindLong(7, entity.openingNonStrikerId);
        statement.bindLong(8, entity.openingBowlerId);
        statement.bindLong(9, entity.targetRuns);
        final int _tmp = entity.isCompleted ? 1 : 0;
        statement.bindLong(10, _tmp);
      }
    };
    this.__updateAdapterOfInningsEntity = new EntityDeletionOrUpdateAdapter<InningsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `innings` SET `id` = ?,`matchId` = ?,`inningsNumber` = ?,`battingTeam` = ?,`bowlingTeam` = ?,`openingStrikerId` = ?,`openingNonStrikerId` = ?,`openingBowlerId` = ?,`targetRuns` = ?,`isCompleted` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final InningsEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.matchId);
        statement.bindLong(3, entity.inningsNumber);
        if (entity.battingTeam == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.battingTeam);
        }
        if (entity.bowlingTeam == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.bowlingTeam);
        }
        statement.bindLong(6, entity.openingStrikerId);
        statement.bindLong(7, entity.openingNonStrikerId);
        statement.bindLong(8, entity.openingBowlerId);
        statement.bindLong(9, entity.targetRuns);
        final int _tmp = entity.isCompleted ? 1 : 0;
        statement.bindLong(10, _tmp);
        statement.bindLong(11, entity.id);
      }
    };
  }

  @Override
  public long insert(final InningsEntity innings) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfInningsEntity.insertAndReturnId(innings);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final InningsEntity innings) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfInningsEntity.handle(innings);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<InningsEntity>> getInningsForMatchLive(final long matchId) {
    final String _sql = "SELECT * FROM innings WHERE matchId = ? ORDER BY inningsNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"innings"}, false, new Callable<List<InningsEntity>>() {
      @Override
      @Nullable
      public List<InningsEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMatchId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchId");
          final int _cursorIndexOfInningsNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsNumber");
          final int _cursorIndexOfBattingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "battingTeam");
          final int _cursorIndexOfBowlingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingTeam");
          final int _cursorIndexOfOpeningStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingStrikerId");
          final int _cursorIndexOfOpeningNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingNonStrikerId");
          final int _cursorIndexOfOpeningBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBowlerId");
          final int _cursorIndexOfTargetRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "targetRuns");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final List<InningsEntity> _result = new ArrayList<InningsEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final InningsEntity _item;
            final long _tmpMatchId;
            _tmpMatchId = _cursor.getLong(_cursorIndexOfMatchId);
            final int _tmpInningsNumber;
            _tmpInningsNumber = _cursor.getInt(_cursorIndexOfInningsNumber);
            final String _tmpBattingTeam;
            if (_cursor.isNull(_cursorIndexOfBattingTeam)) {
              _tmpBattingTeam = null;
            } else {
              _tmpBattingTeam = _cursor.getString(_cursorIndexOfBattingTeam);
            }
            final String _tmpBowlingTeam;
            if (_cursor.isNull(_cursorIndexOfBowlingTeam)) {
              _tmpBowlingTeam = null;
            } else {
              _tmpBowlingTeam = _cursor.getString(_cursorIndexOfBowlingTeam);
            }
            final long _tmpOpeningStrikerId;
            _tmpOpeningStrikerId = _cursor.getLong(_cursorIndexOfOpeningStrikerId);
            final long _tmpOpeningNonStrikerId;
            _tmpOpeningNonStrikerId = _cursor.getLong(_cursorIndexOfOpeningNonStrikerId);
            final long _tmpOpeningBowlerId;
            _tmpOpeningBowlerId = _cursor.getLong(_cursorIndexOfOpeningBowlerId);
            final int _tmpTargetRuns;
            _tmpTargetRuns = _cursor.getInt(_cursorIndexOfTargetRuns);
            _item = new InningsEntity(_tmpMatchId,_tmpInningsNumber,_tmpBattingTeam,_tmpBowlingTeam,_tmpOpeningStrikerId,_tmpOpeningNonStrikerId,_tmpOpeningBowlerId,_tmpTargetRuns);
            _item.id = _cursor.getLong(_cursorIndexOfId);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
            _item.isCompleted = _tmp != 0;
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
  public List<InningsEntity> getInningsForMatchSync(final long matchId) {
    final String _sql = "SELECT * FROM innings WHERE matchId = ? ORDER BY inningsNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfMatchId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchId");
      final int _cursorIndexOfInningsNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsNumber");
      final int _cursorIndexOfBattingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "battingTeam");
      final int _cursorIndexOfBowlingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingTeam");
      final int _cursorIndexOfOpeningStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingStrikerId");
      final int _cursorIndexOfOpeningNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingNonStrikerId");
      final int _cursorIndexOfOpeningBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBowlerId");
      final int _cursorIndexOfTargetRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "targetRuns");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final List<InningsEntity> _result = new ArrayList<InningsEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final InningsEntity _item;
        final long _tmpMatchId;
        _tmpMatchId = _cursor.getLong(_cursorIndexOfMatchId);
        final int _tmpInningsNumber;
        _tmpInningsNumber = _cursor.getInt(_cursorIndexOfInningsNumber);
        final String _tmpBattingTeam;
        if (_cursor.isNull(_cursorIndexOfBattingTeam)) {
          _tmpBattingTeam = null;
        } else {
          _tmpBattingTeam = _cursor.getString(_cursorIndexOfBattingTeam);
        }
        final String _tmpBowlingTeam;
        if (_cursor.isNull(_cursorIndexOfBowlingTeam)) {
          _tmpBowlingTeam = null;
        } else {
          _tmpBowlingTeam = _cursor.getString(_cursorIndexOfBowlingTeam);
        }
        final long _tmpOpeningStrikerId;
        _tmpOpeningStrikerId = _cursor.getLong(_cursorIndexOfOpeningStrikerId);
        final long _tmpOpeningNonStrikerId;
        _tmpOpeningNonStrikerId = _cursor.getLong(_cursorIndexOfOpeningNonStrikerId);
        final long _tmpOpeningBowlerId;
        _tmpOpeningBowlerId = _cursor.getLong(_cursorIndexOfOpeningBowlerId);
        final int _tmpTargetRuns;
        _tmpTargetRuns = _cursor.getInt(_cursorIndexOfTargetRuns);
        _item = new InningsEntity(_tmpMatchId,_tmpInningsNumber,_tmpBattingTeam,_tmpBowlingTeam,_tmpOpeningStrikerId,_tmpOpeningNonStrikerId,_tmpOpeningBowlerId,_tmpTargetRuns);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _item.isCompleted = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public InningsEntity getInningsByIdSync(final long inningsId) {
    final String _sql = "SELECT * FROM innings WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, inningsId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfMatchId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchId");
      final int _cursorIndexOfInningsNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsNumber");
      final int _cursorIndexOfBattingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "battingTeam");
      final int _cursorIndexOfBowlingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingTeam");
      final int _cursorIndexOfOpeningStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingStrikerId");
      final int _cursorIndexOfOpeningNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingNonStrikerId");
      final int _cursorIndexOfOpeningBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBowlerId");
      final int _cursorIndexOfTargetRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "targetRuns");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final InningsEntity _result;
      if (_cursor.moveToFirst()) {
        final long _tmpMatchId;
        _tmpMatchId = _cursor.getLong(_cursorIndexOfMatchId);
        final int _tmpInningsNumber;
        _tmpInningsNumber = _cursor.getInt(_cursorIndexOfInningsNumber);
        final String _tmpBattingTeam;
        if (_cursor.isNull(_cursorIndexOfBattingTeam)) {
          _tmpBattingTeam = null;
        } else {
          _tmpBattingTeam = _cursor.getString(_cursorIndexOfBattingTeam);
        }
        final String _tmpBowlingTeam;
        if (_cursor.isNull(_cursorIndexOfBowlingTeam)) {
          _tmpBowlingTeam = null;
        } else {
          _tmpBowlingTeam = _cursor.getString(_cursorIndexOfBowlingTeam);
        }
        final long _tmpOpeningStrikerId;
        _tmpOpeningStrikerId = _cursor.getLong(_cursorIndexOfOpeningStrikerId);
        final long _tmpOpeningNonStrikerId;
        _tmpOpeningNonStrikerId = _cursor.getLong(_cursorIndexOfOpeningNonStrikerId);
        final long _tmpOpeningBowlerId;
        _tmpOpeningBowlerId = _cursor.getLong(_cursorIndexOfOpeningBowlerId);
        final int _tmpTargetRuns;
        _tmpTargetRuns = _cursor.getInt(_cursorIndexOfTargetRuns);
        _result = new InningsEntity(_tmpMatchId,_tmpInningsNumber,_tmpBattingTeam,_tmpBowlingTeam,_tmpOpeningStrikerId,_tmpOpeningNonStrikerId,_tmpOpeningBowlerId,_tmpTargetRuns);
        _result.id = _cursor.getLong(_cursorIndexOfId);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _result.isCompleted = _tmp != 0;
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
  public InningsEntity getInningsByNumberSync(final long matchId, final int inningsNumber) {
    final String _sql = "SELECT * FROM innings WHERE matchId = ? AND inningsNumber = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, matchId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, inningsNumber);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfMatchId = CursorUtil.getColumnIndexOrThrow(_cursor, "matchId");
      final int _cursorIndexOfInningsNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsNumber");
      final int _cursorIndexOfBattingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "battingTeam");
      final int _cursorIndexOfBowlingTeam = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingTeam");
      final int _cursorIndexOfOpeningStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingStrikerId");
      final int _cursorIndexOfOpeningNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingNonStrikerId");
      final int _cursorIndexOfOpeningBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "openingBowlerId");
      final int _cursorIndexOfTargetRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "targetRuns");
      final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
      final InningsEntity _result;
      if (_cursor.moveToFirst()) {
        final long _tmpMatchId;
        _tmpMatchId = _cursor.getLong(_cursorIndexOfMatchId);
        final int _tmpInningsNumber;
        _tmpInningsNumber = _cursor.getInt(_cursorIndexOfInningsNumber);
        final String _tmpBattingTeam;
        if (_cursor.isNull(_cursorIndexOfBattingTeam)) {
          _tmpBattingTeam = null;
        } else {
          _tmpBattingTeam = _cursor.getString(_cursorIndexOfBattingTeam);
        }
        final String _tmpBowlingTeam;
        if (_cursor.isNull(_cursorIndexOfBowlingTeam)) {
          _tmpBowlingTeam = null;
        } else {
          _tmpBowlingTeam = _cursor.getString(_cursorIndexOfBowlingTeam);
        }
        final long _tmpOpeningStrikerId;
        _tmpOpeningStrikerId = _cursor.getLong(_cursorIndexOfOpeningStrikerId);
        final long _tmpOpeningNonStrikerId;
        _tmpOpeningNonStrikerId = _cursor.getLong(_cursorIndexOfOpeningNonStrikerId);
        final long _tmpOpeningBowlerId;
        _tmpOpeningBowlerId = _cursor.getLong(_cursorIndexOfOpeningBowlerId);
        final int _tmpTargetRuns;
        _tmpTargetRuns = _cursor.getInt(_cursorIndexOfTargetRuns);
        _result = new InningsEntity(_tmpMatchId,_tmpInningsNumber,_tmpBattingTeam,_tmpBowlingTeam,_tmpOpeningStrikerId,_tmpOpeningNonStrikerId,_tmpOpeningBowlerId,_tmpTargetRuns);
        _result.id = _cursor.getLong(_cursorIndexOfId);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsCompleted);
        _result.isCompleted = _tmp != 0;
      } else {
        _result = null;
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
