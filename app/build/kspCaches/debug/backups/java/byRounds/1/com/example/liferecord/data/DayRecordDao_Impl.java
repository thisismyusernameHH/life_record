package com.example.liferecord.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class DayRecordDao_Impl implements DayRecordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DayRecord> __insertionAdapterOfDayRecord;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<DayRecord> __updateAdapterOfDayRecord;

  private final SharedSQLiteStatement __preparedStmtOfDeleteRecord;

  public DayRecordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDayRecord = new EntityInsertionAdapter<DayRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `day_records` (`date`,`colorCategory`,`note`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DayRecord entity) {
        statement.bindString(1, entity.getDate());
        final String _tmp = __converters.fromColorCategory(entity.getColorCategory());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getNote());
      }
    };
    this.__updateAdapterOfDayRecord = new EntityDeletionOrUpdateAdapter<DayRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `day_records` SET `date` = ?,`colorCategory` = ?,`note` = ? WHERE `date` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DayRecord entity) {
        statement.bindString(1, entity.getDate());
        final String _tmp = __converters.fromColorCategory(entity.getColorCategory());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getNote());
        statement.bindString(4, entity.getDate());
      }
    };
    this.__preparedStmtOfDeleteRecord = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM day_records WHERE date = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertRecord(final DayRecord record, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDayRecord.insert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateRecord(final DayRecord record, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDayRecord.handle(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteRecord(final String date, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteRecord.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, date);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteRecord.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecord(final String date, final Continuation<? super DayRecord> $completion) {
    final String _sql = "SELECT * FROM day_records WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, date);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DayRecord>() {
      @Override
      @Nullable
      public DayRecord call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfColorCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "colorCategory");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final DayRecord _result;
          if (_cursor.moveToFirst()) {
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final ColorCategory _tmpColorCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfColorCategory);
            _tmpColorCategory = __converters.toColorCategory(_tmp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _result = new DayRecord(_tmpDate,_tmpColorCategory,_tmpNote);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DayRecord>> getRecordsInRange(final String startDate, final String endDate) {
    final String _sql = "SELECT * FROM day_records WHERE date >= ? AND date <= ? ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, startDate);
    _argIndex = 2;
    _statement.bindString(_argIndex, endDate);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"day_records"}, new Callable<List<DayRecord>>() {
      @Override
      @NonNull
      public List<DayRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfColorCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "colorCategory");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<DayRecord> _result = new ArrayList<DayRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayRecord _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final ColorCategory _tmpColorCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfColorCategory);
            _tmpColorCategory = __converters.toColorCategory(_tmp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _item = new DayRecord(_tmpDate,_tmpColorCategory,_tmpNote);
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
  public Flow<List<DayRecord>> getAllRecords() {
    final String _sql = "SELECT * FROM day_records ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"day_records"}, new Callable<List<DayRecord>>() {
      @Override
      @NonNull
      public List<DayRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfColorCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "colorCategory");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<DayRecord> _result = new ArrayList<DayRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayRecord _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final ColorCategory _tmpColorCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfColorCategory);
            _tmpColorCategory = __converters.toColorCategory(_tmp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _item = new DayRecord(_tmpDate,_tmpColorCategory,_tmpNote);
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
  public Object getAllRecordsOnce(final Continuation<? super List<DayRecord>> $completion) {
    final String _sql = "SELECT * FROM day_records ORDER BY date";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DayRecord>>() {
      @Override
      @NonNull
      public List<DayRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfColorCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "colorCategory");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<DayRecord> _result = new ArrayList<DayRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DayRecord _item;
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final ColorCategory _tmpColorCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfColorCategory);
            _tmpColorCategory = __converters.toColorCategory(_tmp);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _item = new DayRecord(_tmpDate,_tmpColorCategory,_tmpNote);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
