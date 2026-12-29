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
import com.gullycricket.scorer.data.entity.PlayerEntity;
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
public final class PlayerDao_Impl implements PlayerDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PlayerEntity> __insertionAdapterOfPlayerEntity;

  private final EntityDeletionOrUpdateAdapter<PlayerEntity> __deletionAdapterOfPlayerEntity;

  private final EntityDeletionOrUpdateAdapter<PlayerEntity> __updateAdapterOfPlayerEntity;

  private final SharedSQLiteStatement __preparedStmtOfSetArchived;

  public PlayerDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPlayerEntity = new EntityInsertionAdapter<PlayerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `players` (`id`,`name`,`nickname`,`photoPath`,`battingStyle`,`bowlingStyle`,`isArchived`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final PlayerEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.nickname == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.nickname);
        }
        if (entity.photoPath == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.photoPath);
        }
        if (entity.battingStyle == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.battingStyle);
        }
        if (entity.bowlingStyle == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.bowlingStyle);
        }
        final int _tmp = entity.isArchived ? 1 : 0;
        statement.bindLong(7, _tmp);
        statement.bindLong(8, entity.createdAt);
      }
    };
    this.__deletionAdapterOfPlayerEntity = new EntityDeletionOrUpdateAdapter<PlayerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `players` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final PlayerEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfPlayerEntity = new EntityDeletionOrUpdateAdapter<PlayerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `players` SET `id` = ?,`name` = ?,`nickname` = ?,`photoPath` = ?,`battingStyle` = ?,`bowlingStyle` = ?,`isArchived` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final PlayerEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.nickname == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.nickname);
        }
        if (entity.photoPath == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.photoPath);
        }
        if (entity.battingStyle == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.battingStyle);
        }
        if (entity.bowlingStyle == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.bowlingStyle);
        }
        final int _tmp = entity.isArchived ? 1 : 0;
        statement.bindLong(7, _tmp);
        statement.bindLong(8, entity.createdAt);
        statement.bindLong(9, entity.id);
      }
    };
    this.__preparedStmtOfSetArchived = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE players SET isArchived = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final PlayerEntity player) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfPlayerEntity.insertAndReturnId(player);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final PlayerEntity player) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfPlayerEntity.handle(player);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final PlayerEntity player) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfPlayerEntity.handle(player);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void setArchived(final long playerId, final boolean archived) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfSetArchived.acquire();
    int _argIndex = 1;
    final int _tmp = archived ? 1 : 0;
    _stmt.bindLong(_argIndex, _tmp);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, playerId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfSetArchived.release(_stmt);
    }
  }

  @Override
  public LiveData<List<PlayerEntity>> getAllPlayersLive() {
    final String _sql = "SELECT * FROM players ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"players"}, false, new Callable<List<PlayerEntity>>() {
      @Override
      @Nullable
      public List<PlayerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfBattingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "battingStyle");
          final int _cursorIndexOfBowlingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingStyle");
          final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PlayerEntity> _result = new ArrayList<PlayerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PlayerEntity _item;
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PlayerEntity(_tmpName,_tmpCreatedAt);
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfNickname)) {
              _item.nickname = null;
            } else {
              _item.nickname = _cursor.getString(_cursorIndexOfNickname);
            }
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _item.photoPath = null;
            } else {
              _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            if (_cursor.isNull(_cursorIndexOfBattingStyle)) {
              _item.battingStyle = null;
            } else {
              _item.battingStyle = _cursor.getString(_cursorIndexOfBattingStyle);
            }
            if (_cursor.isNull(_cursorIndexOfBowlingStyle)) {
              _item.bowlingStyle = null;
            } else {
              _item.bowlingStyle = _cursor.getString(_cursorIndexOfBowlingStyle);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
            _item.isArchived = _tmp != 0;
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
  public List<PlayerEntity> getAllPlayersSync() {
    final String _sql = "SELECT * FROM players ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfBattingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "battingStyle");
      final int _cursorIndexOfBowlingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingStyle");
      final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final List<PlayerEntity> _result = new ArrayList<PlayerEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final PlayerEntity _item;
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item = new PlayerEntity(_tmpName,_tmpCreatedAt);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfNickname)) {
          _item.nickname = null;
        } else {
          _item.nickname = _cursor.getString(_cursorIndexOfNickname);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfBattingStyle)) {
          _item.battingStyle = null;
        } else {
          _item.battingStyle = _cursor.getString(_cursorIndexOfBattingStyle);
        }
        if (_cursor.isNull(_cursorIndexOfBowlingStyle)) {
          _item.bowlingStyle = null;
        } else {
          _item.bowlingStyle = _cursor.getString(_cursorIndexOfBowlingStyle);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
        _item.isArchived = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<PlayerEntity>> getActivePlayersLive() {
    final String _sql = "SELECT * FROM players WHERE isArchived = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"players"}, false, new Callable<List<PlayerEntity>>() {
      @Override
      @Nullable
      public List<PlayerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
          final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
          final int _cursorIndexOfBattingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "battingStyle");
          final int _cursorIndexOfBowlingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingStyle");
          final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PlayerEntity> _result = new ArrayList<PlayerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PlayerEntity _item;
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PlayerEntity(_tmpName,_tmpCreatedAt);
            _item.id = _cursor.getLong(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfNickname)) {
              _item.nickname = null;
            } else {
              _item.nickname = _cursor.getString(_cursorIndexOfNickname);
            }
            if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
              _item.photoPath = null;
            } else {
              _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
            }
            if (_cursor.isNull(_cursorIndexOfBattingStyle)) {
              _item.battingStyle = null;
            } else {
              _item.battingStyle = _cursor.getString(_cursorIndexOfBattingStyle);
            }
            if (_cursor.isNull(_cursorIndexOfBowlingStyle)) {
              _item.bowlingStyle = null;
            } else {
              _item.bowlingStyle = _cursor.getString(_cursorIndexOfBowlingStyle);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
            _item.isArchived = _tmp != 0;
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
  public List<PlayerEntity> getActivePlayersSync() {
    final String _sql = "SELECT * FROM players WHERE isArchived = 0 ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfBattingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "battingStyle");
      final int _cursorIndexOfBowlingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingStyle");
      final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final List<PlayerEntity> _result = new ArrayList<PlayerEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final PlayerEntity _item;
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item = new PlayerEntity(_tmpName,_tmpCreatedAt);
        _item.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfNickname)) {
          _item.nickname = null;
        } else {
          _item.nickname = _cursor.getString(_cursorIndexOfNickname);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfBattingStyle)) {
          _item.battingStyle = null;
        } else {
          _item.battingStyle = _cursor.getString(_cursorIndexOfBattingStyle);
        }
        if (_cursor.isNull(_cursorIndexOfBowlingStyle)) {
          _item.bowlingStyle = null;
        } else {
          _item.bowlingStyle = _cursor.getString(_cursorIndexOfBowlingStyle);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
        _item.isArchived = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public PlayerEntity getPlayerByIdSync(final long id) {
    final String _sql = "SELECT * FROM players WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfBattingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "battingStyle");
      final int _cursorIndexOfBowlingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingStyle");
      final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final PlayerEntity _result;
      if (_cursor.moveToFirst()) {
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result = new PlayerEntity(_tmpName,_tmpCreatedAt);
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfNickname)) {
          _result.nickname = null;
        } else {
          _result.nickname = _cursor.getString(_cursorIndexOfNickname);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfBattingStyle)) {
          _result.battingStyle = null;
        } else {
          _result.battingStyle = _cursor.getString(_cursorIndexOfBattingStyle);
        }
        if (_cursor.isNull(_cursorIndexOfBowlingStyle)) {
          _result.bowlingStyle = null;
        } else {
          _result.bowlingStyle = _cursor.getString(_cursorIndexOfBowlingStyle);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
        _result.isArchived = _tmp != 0;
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
  public PlayerEntity findByNameSync(final String name) {
    final String _sql = "SELECT * FROM players WHERE LOWER(TRIM(name)) = LOWER(TRIM(?)) LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (name == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, name);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfBattingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "battingStyle");
      final int _cursorIndexOfBowlingStyle = CursorUtil.getColumnIndexOrThrow(_cursor, "bowlingStyle");
      final int _cursorIndexOfIsArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "isArchived");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final PlayerEntity _result;
      if (_cursor.moveToFirst()) {
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result = new PlayerEntity(_tmpName,_tmpCreatedAt);
        _result.id = _cursor.getLong(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfNickname)) {
          _result.nickname = null;
        } else {
          _result.nickname = _cursor.getString(_cursorIndexOfNickname);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        if (_cursor.isNull(_cursorIndexOfBattingStyle)) {
          _result.battingStyle = null;
        } else {
          _result.battingStyle = _cursor.getString(_cursorIndexOfBattingStyle);
        }
        if (_cursor.isNull(_cursorIndexOfBowlingStyle)) {
          _result.bowlingStyle = null;
        } else {
          _result.bowlingStyle = _cursor.getString(_cursorIndexOfBowlingStyle);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsArchived);
        _result.isArchived = _tmp != 0;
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
