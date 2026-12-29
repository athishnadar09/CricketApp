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
import com.gullycricket.scorer.data.entity.BallEventEntity;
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
public final class BallEventDao_Impl implements BallEventDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BallEventEntity> __insertionAdapterOfBallEventEntity;

  private final EntityDeletionOrUpdateAdapter<BallEventEntity> __deletionAdapterOfBallEventEntity;

  private final EntityDeletionOrUpdateAdapter<BallEventEntity> __updateAdapterOfBallEventEntity;

  public BallEventDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBallEventEntity = new EntityInsertionAdapter<BallEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `ball_events` (`id`,`inningsId`,`sequenceNumber`,`eventType`,`strikerId`,`nonStrikerId`,`bowlerId`,`runsScored`,`isDeclared`,`extraType`,`extraRuns`,`isWicket`,`wicketType`,`dismissedPlayerId`,`fielderId`,`newPlayerId`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final BallEventEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.inningsId);
        statement.bindLong(3, entity.sequenceNumber);
        if (entity.eventType == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.eventType);
        }
        statement.bindLong(5, entity.strikerId);
        statement.bindLong(6, entity.nonStrikerId);
        statement.bindLong(7, entity.bowlerId);
        statement.bindLong(8, entity.runsScored);
        final int _tmp = entity.isDeclared ? 1 : 0;
        statement.bindLong(9, _tmp);
        if (entity.extraType == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.extraType);
        }
        statement.bindLong(11, entity.extraRuns);
        final int _tmp_1 = entity.isWicket ? 1 : 0;
        statement.bindLong(12, _tmp_1);
        if (entity.wicketType == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.wicketType);
        }
        statement.bindLong(14, entity.dismissedPlayerId);
        statement.bindLong(15, entity.fielderId);
        statement.bindLong(16, entity.newPlayerId);
        statement.bindLong(17, entity.timestamp);
      }
    };
    this.__deletionAdapterOfBallEventEntity = new EntityDeletionOrUpdateAdapter<BallEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `ball_events` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final BallEventEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfBallEventEntity = new EntityDeletionOrUpdateAdapter<BallEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `ball_events` SET `id` = ?,`inningsId` = ?,`sequenceNumber` = ?,`eventType` = ?,`strikerId` = ?,`nonStrikerId` = ?,`bowlerId` = ?,`runsScored` = ?,`isDeclared` = ?,`extraType` = ?,`extraRuns` = ?,`isWicket` = ?,`wicketType` = ?,`dismissedPlayerId` = ?,`fielderId` = ?,`newPlayerId` = ?,`timestamp` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final BallEventEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.inningsId);
        statement.bindLong(3, entity.sequenceNumber);
        if (entity.eventType == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.eventType);
        }
        statement.bindLong(5, entity.strikerId);
        statement.bindLong(6, entity.nonStrikerId);
        statement.bindLong(7, entity.bowlerId);
        statement.bindLong(8, entity.runsScored);
        final int _tmp = entity.isDeclared ? 1 : 0;
        statement.bindLong(9, _tmp);
        if (entity.extraType == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.extraType);
        }
        statement.bindLong(11, entity.extraRuns);
        final int _tmp_1 = entity.isWicket ? 1 : 0;
        statement.bindLong(12, _tmp_1);
        if (entity.wicketType == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.wicketType);
        }
        statement.bindLong(14, entity.dismissedPlayerId);
        statement.bindLong(15, entity.fielderId);
        statement.bindLong(16, entity.newPlayerId);
        statement.bindLong(17, entity.timestamp);
        statement.bindLong(18, entity.id);
      }
    };
  }

  @Override
  public long insert(final BallEventEntity event) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfBallEventEntity.insertAndReturnId(event);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final BallEventEntity event) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfBallEventEntity.handle(event);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final BallEventEntity event) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfBallEventEntity.handle(event);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<BallEventEntity>> getEventsForInningsLive(final long inningsId) {
    final String _sql = "SELECT * FROM ball_events WHERE inningsId = ? ORDER BY sequenceNumber ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, inningsId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"ball_events"}, false, new Callable<List<BallEventEntity>>() {
      @Override
      @Nullable
      public List<BallEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfInningsId = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsId");
          final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "strikerId");
          final int _cursorIndexOfNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "nonStrikerId");
          final int _cursorIndexOfBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlerId");
          final int _cursorIndexOfRunsScored = CursorUtil.getColumnIndexOrThrow(_cursor, "runsScored");
          final int _cursorIndexOfIsDeclared = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeclared");
          final int _cursorIndexOfExtraType = CursorUtil.getColumnIndexOrThrow(_cursor, "extraType");
          final int _cursorIndexOfExtraRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "extraRuns");
          final int _cursorIndexOfIsWicket = CursorUtil.getColumnIndexOrThrow(_cursor, "isWicket");
          final int _cursorIndexOfWicketType = CursorUtil.getColumnIndexOrThrow(_cursor, "wicketType");
          final int _cursorIndexOfDismissedPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "dismissedPlayerId");
          final int _cursorIndexOfFielderId = CursorUtil.getColumnIndexOrThrow(_cursor, "fielderId");
          final int _cursorIndexOfNewPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "newPlayerId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<BallEventEntity> _result = new ArrayList<BallEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BallEventEntity _item;
            _item = new BallEventEntity();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            _item.inningsId = _cursor.getLong(_cursorIndexOfInningsId);
            _item.sequenceNumber = _cursor.getInt(_cursorIndexOfSequenceNumber);
            if (_cursor.isNull(_cursorIndexOfEventType)) {
              _item.eventType = null;
            } else {
              _item.eventType = _cursor.getString(_cursorIndexOfEventType);
            }
            _item.strikerId = _cursor.getLong(_cursorIndexOfStrikerId);
            _item.nonStrikerId = _cursor.getLong(_cursorIndexOfNonStrikerId);
            _item.bowlerId = _cursor.getLong(_cursorIndexOfBowlerId);
            _item.runsScored = _cursor.getInt(_cursorIndexOfRunsScored);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDeclared);
            _item.isDeclared = _tmp != 0;
            if (_cursor.isNull(_cursorIndexOfExtraType)) {
              _item.extraType = null;
            } else {
              _item.extraType = _cursor.getString(_cursorIndexOfExtraType);
            }
            _item.extraRuns = _cursor.getInt(_cursorIndexOfExtraRuns);
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsWicket);
            _item.isWicket = _tmp_1 != 0;
            if (_cursor.isNull(_cursorIndexOfWicketType)) {
              _item.wicketType = null;
            } else {
              _item.wicketType = _cursor.getString(_cursorIndexOfWicketType);
            }
            _item.dismissedPlayerId = _cursor.getLong(_cursorIndexOfDismissedPlayerId);
            _item.fielderId = _cursor.getLong(_cursorIndexOfFielderId);
            _item.newPlayerId = _cursor.getLong(_cursorIndexOfNewPlayerId);
            _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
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
  public List<BallEventEntity> getEventsForInningsSync(final long inningsId) {
    final String _sql = "SELECT * FROM ball_events WHERE inningsId = ? ORDER BY sequenceNumber ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, inningsId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfInningsId = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsId");
      final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
      final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
      final int _cursorIndexOfStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "strikerId");
      final int _cursorIndexOfNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "nonStrikerId");
      final int _cursorIndexOfBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlerId");
      final int _cursorIndexOfRunsScored = CursorUtil.getColumnIndexOrThrow(_cursor, "runsScored");
      final int _cursorIndexOfIsDeclared = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeclared");
      final int _cursorIndexOfExtraType = CursorUtil.getColumnIndexOrThrow(_cursor, "extraType");
      final int _cursorIndexOfExtraRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "extraRuns");
      final int _cursorIndexOfIsWicket = CursorUtil.getColumnIndexOrThrow(_cursor, "isWicket");
      final int _cursorIndexOfWicketType = CursorUtil.getColumnIndexOrThrow(_cursor, "wicketType");
      final int _cursorIndexOfDismissedPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "dismissedPlayerId");
      final int _cursorIndexOfFielderId = CursorUtil.getColumnIndexOrThrow(_cursor, "fielderId");
      final int _cursorIndexOfNewPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "newPlayerId");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final List<BallEventEntity> _result = new ArrayList<BallEventEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final BallEventEntity _item;
        _item = new BallEventEntity();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.inningsId = _cursor.getLong(_cursorIndexOfInningsId);
        _item.sequenceNumber = _cursor.getInt(_cursorIndexOfSequenceNumber);
        if (_cursor.isNull(_cursorIndexOfEventType)) {
          _item.eventType = null;
        } else {
          _item.eventType = _cursor.getString(_cursorIndexOfEventType);
        }
        _item.strikerId = _cursor.getLong(_cursorIndexOfStrikerId);
        _item.nonStrikerId = _cursor.getLong(_cursorIndexOfNonStrikerId);
        _item.bowlerId = _cursor.getLong(_cursorIndexOfBowlerId);
        _item.runsScored = _cursor.getInt(_cursorIndexOfRunsScored);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsDeclared);
        _item.isDeclared = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfExtraType)) {
          _item.extraType = null;
        } else {
          _item.extraType = _cursor.getString(_cursorIndexOfExtraType);
        }
        _item.extraRuns = _cursor.getInt(_cursorIndexOfExtraRuns);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsWicket);
        _item.isWicket = _tmp_1 != 0;
        if (_cursor.isNull(_cursorIndexOfWicketType)) {
          _item.wicketType = null;
        } else {
          _item.wicketType = _cursor.getString(_cursorIndexOfWicketType);
        }
        _item.dismissedPlayerId = _cursor.getLong(_cursorIndexOfDismissedPlayerId);
        _item.fielderId = _cursor.getLong(_cursorIndexOfFielderId);
        _item.newPlayerId = _cursor.getLong(_cursorIndexOfNewPlayerId);
        _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public BallEventEntity getLastEventForInningsSync(final long inningsId) {
    final String _sql = "SELECT * FROM ball_events WHERE inningsId = ? ORDER BY sequenceNumber DESC, id DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, inningsId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfInningsId = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsId");
      final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
      final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
      final int _cursorIndexOfStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "strikerId");
      final int _cursorIndexOfNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "nonStrikerId");
      final int _cursorIndexOfBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlerId");
      final int _cursorIndexOfRunsScored = CursorUtil.getColumnIndexOrThrow(_cursor, "runsScored");
      final int _cursorIndexOfIsDeclared = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeclared");
      final int _cursorIndexOfExtraType = CursorUtil.getColumnIndexOrThrow(_cursor, "extraType");
      final int _cursorIndexOfExtraRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "extraRuns");
      final int _cursorIndexOfIsWicket = CursorUtil.getColumnIndexOrThrow(_cursor, "isWicket");
      final int _cursorIndexOfWicketType = CursorUtil.getColumnIndexOrThrow(_cursor, "wicketType");
      final int _cursorIndexOfDismissedPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "dismissedPlayerId");
      final int _cursorIndexOfFielderId = CursorUtil.getColumnIndexOrThrow(_cursor, "fielderId");
      final int _cursorIndexOfNewPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "newPlayerId");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final BallEventEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new BallEventEntity();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        _result.inningsId = _cursor.getLong(_cursorIndexOfInningsId);
        _result.sequenceNumber = _cursor.getInt(_cursorIndexOfSequenceNumber);
        if (_cursor.isNull(_cursorIndexOfEventType)) {
          _result.eventType = null;
        } else {
          _result.eventType = _cursor.getString(_cursorIndexOfEventType);
        }
        _result.strikerId = _cursor.getLong(_cursorIndexOfStrikerId);
        _result.nonStrikerId = _cursor.getLong(_cursorIndexOfNonStrikerId);
        _result.bowlerId = _cursor.getLong(_cursorIndexOfBowlerId);
        _result.runsScored = _cursor.getInt(_cursorIndexOfRunsScored);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsDeclared);
        _result.isDeclared = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfExtraType)) {
          _result.extraType = null;
        } else {
          _result.extraType = _cursor.getString(_cursorIndexOfExtraType);
        }
        _result.extraRuns = _cursor.getInt(_cursorIndexOfExtraRuns);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsWicket);
        _result.isWicket = _tmp_1 != 0;
        if (_cursor.isNull(_cursorIndexOfWicketType)) {
          _result.wicketType = null;
        } else {
          _result.wicketType = _cursor.getString(_cursorIndexOfWicketType);
        }
        _result.dismissedPlayerId = _cursor.getLong(_cursorIndexOfDismissedPlayerId);
        _result.fielderId = _cursor.getLong(_cursorIndexOfFielderId);
        _result.newPlayerId = _cursor.getLong(_cursorIndexOfNewPlayerId);
        _result.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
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
  public int getMaxSequenceNumberSync(final long inningsId) {
    final String _sql = "SELECT COALESCE(MAX(sequenceNumber), 0) FROM ball_events WHERE inningsId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, inningsId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<BallEventEntity> getAllEventsSync() {
    final String _sql = "SELECT * FROM ball_events ORDER BY inningsId ASC, sequenceNumber ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfInningsId = CursorUtil.getColumnIndexOrThrow(_cursor, "inningsId");
      final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
      final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
      final int _cursorIndexOfStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "strikerId");
      final int _cursorIndexOfNonStrikerId = CursorUtil.getColumnIndexOrThrow(_cursor, "nonStrikerId");
      final int _cursorIndexOfBowlerId = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlerId");
      final int _cursorIndexOfRunsScored = CursorUtil.getColumnIndexOrThrow(_cursor, "runsScored");
      final int _cursorIndexOfIsDeclared = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeclared");
      final int _cursorIndexOfExtraType = CursorUtil.getColumnIndexOrThrow(_cursor, "extraType");
      final int _cursorIndexOfExtraRuns = CursorUtil.getColumnIndexOrThrow(_cursor, "extraRuns");
      final int _cursorIndexOfIsWicket = CursorUtil.getColumnIndexOrThrow(_cursor, "isWicket");
      final int _cursorIndexOfWicketType = CursorUtil.getColumnIndexOrThrow(_cursor, "wicketType");
      final int _cursorIndexOfDismissedPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "dismissedPlayerId");
      final int _cursorIndexOfFielderId = CursorUtil.getColumnIndexOrThrow(_cursor, "fielderId");
      final int _cursorIndexOfNewPlayerId = CursorUtil.getColumnIndexOrThrow(_cursor, "newPlayerId");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final List<BallEventEntity> _result = new ArrayList<BallEventEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final BallEventEntity _item;
        _item = new BallEventEntity();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.inningsId = _cursor.getLong(_cursorIndexOfInningsId);
        _item.sequenceNumber = _cursor.getInt(_cursorIndexOfSequenceNumber);
        if (_cursor.isNull(_cursorIndexOfEventType)) {
          _item.eventType = null;
        } else {
          _item.eventType = _cursor.getString(_cursorIndexOfEventType);
        }
        _item.strikerId = _cursor.getLong(_cursorIndexOfStrikerId);
        _item.nonStrikerId = _cursor.getLong(_cursorIndexOfNonStrikerId);
        _item.bowlerId = _cursor.getLong(_cursorIndexOfBowlerId);
        _item.runsScored = _cursor.getInt(_cursorIndexOfRunsScored);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsDeclared);
        _item.isDeclared = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfExtraType)) {
          _item.extraType = null;
        } else {
          _item.extraType = _cursor.getString(_cursorIndexOfExtraType);
        }
        _item.extraRuns = _cursor.getInt(_cursorIndexOfExtraRuns);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfIsWicket);
        _item.isWicket = _tmp_1 != 0;
        if (_cursor.isNull(_cursorIndexOfWicketType)) {
          _item.wicketType = null;
        } else {
          _item.wicketType = _cursor.getString(_cursorIndexOfWicketType);
        }
        _item.dismissedPlayerId = _cursor.getLong(_cursorIndexOfDismissedPlayerId);
        _item.fielderId = _cursor.getLong(_cursorIndexOfFielderId);
        _item.newPlayerId = _cursor.getLong(_cursorIndexOfNewPlayerId);
        _item.timestamp = _cursor.getLong(_cursorIndexOfTimestamp);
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
