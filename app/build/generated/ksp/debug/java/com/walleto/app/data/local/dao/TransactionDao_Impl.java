package com.walleto.app.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.walleto.app.data.local.entity.TransactionEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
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
public final class TransactionDao_Impl implements TransactionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TransactionEntity> __insertionAdapterOfTransactionEntity;

  private final EntityDeletionOrUpdateAdapter<TransactionEntity> __updateAdapterOfTransactionEntity;

  public TransactionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTransactionEntity = new EntityInsertionAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `transactions` (`id`,`amount`,`merchantName`,`category`,`dateMillis`,`notes`,`type`,`captureMethod`,`isAutoPredicted`,`ocrConfidence`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindDouble(2, entity.getAmount());
        statement.bindString(3, entity.getMerchantName());
        statement.bindString(4, entity.getCategory());
        statement.bindLong(5, entity.getDateMillis());
        statement.bindString(6, entity.getNotes());
        statement.bindString(7, entity.getType());
        statement.bindString(8, entity.getCaptureMethod());
        final int _tmp = entity.isAutoPredicted() ? 1 : 0;
        statement.bindLong(9, _tmp);
        if (entity.getOcrConfidence() == null) {
          statement.bindNull(10);
        } else {
          statement.bindDouble(10, entity.getOcrConfidence());
        }
      }
    };
    this.__updateAdapterOfTransactionEntity = new EntityDeletionOrUpdateAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `transactions` SET `id` = ?,`amount` = ?,`merchantName` = ?,`category` = ?,`dateMillis` = ?,`notes` = ?,`type` = ?,`captureMethod` = ?,`isAutoPredicted` = ?,`ocrConfidence` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindDouble(2, entity.getAmount());
        statement.bindString(3, entity.getMerchantName());
        statement.bindString(4, entity.getCategory());
        statement.bindLong(5, entity.getDateMillis());
        statement.bindString(6, entity.getNotes());
        statement.bindString(7, entity.getType());
        statement.bindString(8, entity.getCaptureMethod());
        final int _tmp = entity.isAutoPredicted() ? 1 : 0;
        statement.bindLong(9, _tmp);
        if (entity.getOcrConfidence() == null) {
          statement.bindNull(10);
        } else {
          statement.bindDouble(10, entity.getOcrConfidence());
        }
        statement.bindLong(11, entity.getId());
      }
    };
  }

  @Override
  public Object insertTransaction(final TransactionEntity transaction,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTransactionEntity.insert(transaction);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTransaction(final TransactionEntity transaction,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTransactionEntity.handle(transaction);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TransactionEntity>> getAllTransactions() {
    final String _sql = "SELECT * FROM transactions ORDER BY dateMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"transactions"}, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfMerchantName = CursorUtil.getColumnIndexOrThrow(_cursor, "merchantName");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfDateMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "dateMillis");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfCaptureMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "captureMethod");
          final int _cursorIndexOfIsAutoPredicted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAutoPredicted");
          final int _cursorIndexOfOcrConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "ocrConfidence");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpMerchantName;
            _tmpMerchantName = _cursor.getString(_cursorIndexOfMerchantName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final long _tmpDateMillis;
            _tmpDateMillis = _cursor.getLong(_cursorIndexOfDateMillis);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpCaptureMethod;
            _tmpCaptureMethod = _cursor.getString(_cursorIndexOfCaptureMethod);
            final boolean _tmpIsAutoPredicted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsAutoPredicted);
            _tmpIsAutoPredicted = _tmp != 0;
            final Float _tmpOcrConfidence;
            if (_cursor.isNull(_cursorIndexOfOcrConfidence)) {
              _tmpOcrConfidence = null;
            } else {
              _tmpOcrConfidence = _cursor.getFloat(_cursorIndexOfOcrConfidence);
            }
            _item = new TransactionEntity(_tmpId,_tmpAmount,_tmpMerchantName,_tmpCategory,_tmpDateMillis,_tmpNotes,_tmpType,_tmpCaptureMethod,_tmpIsAutoPredicted,_tmpOcrConfidence);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
