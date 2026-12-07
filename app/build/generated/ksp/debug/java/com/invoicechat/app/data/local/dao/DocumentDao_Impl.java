package com.invoicechat.app.data.local.dao;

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
import com.invoicechat.app.data.local.Converters;
import com.invoicechat.app.data.local.entity.DocumentEntity;
import com.invoicechat.app.data.local.entity.DocumentItemEntity;
import com.invoicechat.app.data.model.DocStatus;
import com.invoicechat.app.data.model.DocType;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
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
public final class DocumentDao_Impl implements DocumentDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DocumentEntity> __insertionAdapterOfDocumentEntity;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<DocumentItemEntity> __insertionAdapterOfDocumentItemEntity;

  private final EntityDeletionOrUpdateAdapter<DocumentEntity> __deletionAdapterOfDocumentEntity;

  private final EntityDeletionOrUpdateAdapter<DocumentEntity> __updateAdapterOfDocumentEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteItemsForDocument;

  private final SharedSQLiteStatement __preparedStmtOfUpdateDocumentStatus;

  public DocumentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDocumentEntity = new EntityInsertionAdapter<DocumentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `documents` (`id`,`docType`,`docNumber`,`clientId`,`issueDate`,`dueDate`,`validUntilDate`,`status`,`subtotal`,`vatAmount`,`documentDiscountAmount`,`grandTotal`,`notes`,`terms`,`currency`,`vatEnabled`,`vatRatePercent`,`isBilingual`,`convertedFromQuoteId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DocumentEntity entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromDocType(entity.getDocType());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getDocNumber());
        statement.bindLong(4, entity.getClientId());
        statement.bindLong(5, entity.getIssueDate());
        statement.bindLong(6, entity.getDueDate());
        if (entity.getValidUntilDate() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getValidUntilDate());
        }
        final String _tmp_1 = __converters.fromDocStatus(entity.getStatus());
        statement.bindString(8, _tmp_1);
        statement.bindDouble(9, entity.getSubtotal());
        statement.bindDouble(10, entity.getVatAmount());
        statement.bindDouble(11, entity.getDocumentDiscountAmount());
        statement.bindDouble(12, entity.getGrandTotal());
        statement.bindString(13, entity.getNotes());
        statement.bindString(14, entity.getTerms());
        statement.bindString(15, entity.getCurrency());
        final int _tmp_2 = entity.getVatEnabled() ? 1 : 0;
        statement.bindLong(16, _tmp_2);
        statement.bindDouble(17, entity.getVatRatePercent());
        final int _tmp_3 = entity.isBilingual() ? 1 : 0;
        statement.bindLong(18, _tmp_3);
        if (entity.getConvertedFromQuoteId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindLong(19, entity.getConvertedFromQuoteId());
        }
        statement.bindLong(20, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfDocumentItemEntity = new EntityInsertionAdapter<DocumentItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `document_items` (`id`,`documentId`,`description`,`quantity`,`unit`,`unitPrice`,`discountPercent`,`discountAmount`,`lineTotal`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DocumentItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getDocumentId());
        statement.bindString(3, entity.getDescription());
        statement.bindDouble(4, entity.getQuantity());
        statement.bindString(5, entity.getUnit());
        statement.bindDouble(6, entity.getUnitPrice());
        statement.bindDouble(7, entity.getDiscountPercent());
        statement.bindDouble(8, entity.getDiscountAmount());
        statement.bindDouble(9, entity.getLineTotal());
      }
    };
    this.__deletionAdapterOfDocumentEntity = new EntityDeletionOrUpdateAdapter<DocumentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `documents` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DocumentEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfDocumentEntity = new EntityDeletionOrUpdateAdapter<DocumentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `documents` SET `id` = ?,`docType` = ?,`docNumber` = ?,`clientId` = ?,`issueDate` = ?,`dueDate` = ?,`validUntilDate` = ?,`status` = ?,`subtotal` = ?,`vatAmount` = ?,`documentDiscountAmount` = ?,`grandTotal` = ?,`notes` = ?,`terms` = ?,`currency` = ?,`vatEnabled` = ?,`vatRatePercent` = ?,`isBilingual` = ?,`convertedFromQuoteId` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DocumentEntity entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromDocType(entity.getDocType());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getDocNumber());
        statement.bindLong(4, entity.getClientId());
        statement.bindLong(5, entity.getIssueDate());
        statement.bindLong(6, entity.getDueDate());
        if (entity.getValidUntilDate() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getValidUntilDate());
        }
        final String _tmp_1 = __converters.fromDocStatus(entity.getStatus());
        statement.bindString(8, _tmp_1);
        statement.bindDouble(9, entity.getSubtotal());
        statement.bindDouble(10, entity.getVatAmount());
        statement.bindDouble(11, entity.getDocumentDiscountAmount());
        statement.bindDouble(12, entity.getGrandTotal());
        statement.bindString(13, entity.getNotes());
        statement.bindString(14, entity.getTerms());
        statement.bindString(15, entity.getCurrency());
        final int _tmp_2 = entity.getVatEnabled() ? 1 : 0;
        statement.bindLong(16, _tmp_2);
        statement.bindDouble(17, entity.getVatRatePercent());
        final int _tmp_3 = entity.isBilingual() ? 1 : 0;
        statement.bindLong(18, _tmp_3);
        if (entity.getConvertedFromQuoteId() == null) {
          statement.bindNull(19);
        } else {
          statement.bindLong(19, entity.getConvertedFromQuoteId());
        }
        statement.bindLong(20, entity.getCreatedAt());
        statement.bindLong(21, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteItemsForDocument = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM document_items WHERE documentId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateDocumentStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE documents SET status = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertDocument(final DocumentEntity document,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfDocumentEntity.insertAndReturnId(document);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertDocumentItems(final List<DocumentItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDocumentItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteDocument(final DocumentEntity document,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfDocumentEntity.handle(document);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateDocument(final DocumentEntity document,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDocumentEntity.handle(document);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteItemsForDocument(final long documentId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteItemsForDocument.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, documentId);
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
          __preparedStmtOfDeleteItemsForDocument.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateDocumentStatus(final long documentId, final DocStatus status,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateDocumentStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromDocStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, documentId);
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
          __preparedStmtOfUpdateDocumentStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DocumentEntity>> getAllDocumentsFlow() {
    final String _sql = "SELECT * FROM documents ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"documents"}, new Callable<List<DocumentEntity>>() {
      @Override
      @NonNull
      public List<DocumentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocType = CursorUtil.getColumnIndexOrThrow(_cursor, "docType");
          final int _cursorIndexOfDocNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "docNumber");
          final int _cursorIndexOfClientId = CursorUtil.getColumnIndexOrThrow(_cursor, "clientId");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfValidUntilDate = CursorUtil.getColumnIndexOrThrow(_cursor, "validUntilDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfVatAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "vatAmount");
          final int _cursorIndexOfDocumentDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "documentDiscountAmount");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "terms");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfIsBilingual = CursorUtil.getColumnIndexOrThrow(_cursor, "isBilingual");
          final int _cursorIndexOfConvertedFromQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "convertedFromQuoteId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<DocumentEntity> _result = new ArrayList<DocumentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DocType _tmpDocType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfDocType);
            _tmpDocType = __converters.toDocType(_tmp);
            final String _tmpDocNumber;
            _tmpDocNumber = _cursor.getString(_cursorIndexOfDocNumber);
            final long _tmpClientId;
            _tmpClientId = _cursor.getLong(_cursorIndexOfClientId);
            final long _tmpIssueDate;
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final Long _tmpValidUntilDate;
            if (_cursor.isNull(_cursorIndexOfValidUntilDate)) {
              _tmpValidUntilDate = null;
            } else {
              _tmpValidUntilDate = _cursor.getLong(_cursorIndexOfValidUntilDate);
            }
            final DocStatus _tmpStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toDocStatus(_tmp_1);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpVatAmount;
            _tmpVatAmount = _cursor.getDouble(_cursorIndexOfVatAmount);
            final double _tmpDocumentDiscountAmount;
            _tmpDocumentDiscountAmount = _cursor.getDouble(_cursorIndexOfDocumentDiscountAmount);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTerms;
            _tmpTerms = _cursor.getString(_cursorIndexOfTerms);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp_2 != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final boolean _tmpIsBilingual;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsBilingual);
            _tmpIsBilingual = _tmp_3 != 0;
            final Long _tmpConvertedFromQuoteId;
            if (_cursor.isNull(_cursorIndexOfConvertedFromQuoteId)) {
              _tmpConvertedFromQuoteId = null;
            } else {
              _tmpConvertedFromQuoteId = _cursor.getLong(_cursorIndexOfConvertedFromQuoteId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new DocumentEntity(_tmpId,_tmpDocType,_tmpDocNumber,_tmpClientId,_tmpIssueDate,_tmpDueDate,_tmpValidUntilDate,_tmpStatus,_tmpSubtotal,_tmpVatAmount,_tmpDocumentDiscountAmount,_tmpGrandTotal,_tmpNotes,_tmpTerms,_tmpCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpIsBilingual,_tmpConvertedFromQuoteId,_tmpCreatedAt);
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
  public Object getDocumentById(final long id,
      final Continuation<? super DocumentEntity> $completion) {
    final String _sql = "SELECT * FROM documents WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DocumentEntity>() {
      @Override
      @Nullable
      public DocumentEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocType = CursorUtil.getColumnIndexOrThrow(_cursor, "docType");
          final int _cursorIndexOfDocNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "docNumber");
          final int _cursorIndexOfClientId = CursorUtil.getColumnIndexOrThrow(_cursor, "clientId");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfValidUntilDate = CursorUtil.getColumnIndexOrThrow(_cursor, "validUntilDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfVatAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "vatAmount");
          final int _cursorIndexOfDocumentDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "documentDiscountAmount");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "terms");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfIsBilingual = CursorUtil.getColumnIndexOrThrow(_cursor, "isBilingual");
          final int _cursorIndexOfConvertedFromQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "convertedFromQuoteId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final DocumentEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DocType _tmpDocType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfDocType);
            _tmpDocType = __converters.toDocType(_tmp);
            final String _tmpDocNumber;
            _tmpDocNumber = _cursor.getString(_cursorIndexOfDocNumber);
            final long _tmpClientId;
            _tmpClientId = _cursor.getLong(_cursorIndexOfClientId);
            final long _tmpIssueDate;
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final Long _tmpValidUntilDate;
            if (_cursor.isNull(_cursorIndexOfValidUntilDate)) {
              _tmpValidUntilDate = null;
            } else {
              _tmpValidUntilDate = _cursor.getLong(_cursorIndexOfValidUntilDate);
            }
            final DocStatus _tmpStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toDocStatus(_tmp_1);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpVatAmount;
            _tmpVatAmount = _cursor.getDouble(_cursorIndexOfVatAmount);
            final double _tmpDocumentDiscountAmount;
            _tmpDocumentDiscountAmount = _cursor.getDouble(_cursorIndexOfDocumentDiscountAmount);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTerms;
            _tmpTerms = _cursor.getString(_cursorIndexOfTerms);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp_2 != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final boolean _tmpIsBilingual;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsBilingual);
            _tmpIsBilingual = _tmp_3 != 0;
            final Long _tmpConvertedFromQuoteId;
            if (_cursor.isNull(_cursorIndexOfConvertedFromQuoteId)) {
              _tmpConvertedFromQuoteId = null;
            } else {
              _tmpConvertedFromQuoteId = _cursor.getLong(_cursorIndexOfConvertedFromQuoteId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new DocumentEntity(_tmpId,_tmpDocType,_tmpDocNumber,_tmpClientId,_tmpIssueDate,_tmpDueDate,_tmpValidUntilDate,_tmpStatus,_tmpSubtotal,_tmpVatAmount,_tmpDocumentDiscountAmount,_tmpGrandTotal,_tmpNotes,_tmpTerms,_tmpCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpIsBilingual,_tmpConvertedFromQuoteId,_tmpCreatedAt);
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
  public Flow<List<DocumentEntity>> getDocumentsForClientFlow(final long clientId) {
    final String _sql = "SELECT * FROM documents WHERE clientId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, clientId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"documents"}, new Callable<List<DocumentEntity>>() {
      @Override
      @NonNull
      public List<DocumentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocType = CursorUtil.getColumnIndexOrThrow(_cursor, "docType");
          final int _cursorIndexOfDocNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "docNumber");
          final int _cursorIndexOfClientId = CursorUtil.getColumnIndexOrThrow(_cursor, "clientId");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfValidUntilDate = CursorUtil.getColumnIndexOrThrow(_cursor, "validUntilDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfVatAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "vatAmount");
          final int _cursorIndexOfDocumentDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "documentDiscountAmount");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "terms");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfIsBilingual = CursorUtil.getColumnIndexOrThrow(_cursor, "isBilingual");
          final int _cursorIndexOfConvertedFromQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "convertedFromQuoteId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<DocumentEntity> _result = new ArrayList<DocumentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DocType _tmpDocType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfDocType);
            _tmpDocType = __converters.toDocType(_tmp);
            final String _tmpDocNumber;
            _tmpDocNumber = _cursor.getString(_cursorIndexOfDocNumber);
            final long _tmpClientId;
            _tmpClientId = _cursor.getLong(_cursorIndexOfClientId);
            final long _tmpIssueDate;
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final Long _tmpValidUntilDate;
            if (_cursor.isNull(_cursorIndexOfValidUntilDate)) {
              _tmpValidUntilDate = null;
            } else {
              _tmpValidUntilDate = _cursor.getLong(_cursorIndexOfValidUntilDate);
            }
            final DocStatus _tmpStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toDocStatus(_tmp_1);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpVatAmount;
            _tmpVatAmount = _cursor.getDouble(_cursorIndexOfVatAmount);
            final double _tmpDocumentDiscountAmount;
            _tmpDocumentDiscountAmount = _cursor.getDouble(_cursorIndexOfDocumentDiscountAmount);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTerms;
            _tmpTerms = _cursor.getString(_cursorIndexOfTerms);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp_2 != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final boolean _tmpIsBilingual;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsBilingual);
            _tmpIsBilingual = _tmp_3 != 0;
            final Long _tmpConvertedFromQuoteId;
            if (_cursor.isNull(_cursorIndexOfConvertedFromQuoteId)) {
              _tmpConvertedFromQuoteId = null;
            } else {
              _tmpConvertedFromQuoteId = _cursor.getLong(_cursorIndexOfConvertedFromQuoteId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new DocumentEntity(_tmpId,_tmpDocType,_tmpDocNumber,_tmpClientId,_tmpIssueDate,_tmpDueDate,_tmpValidUntilDate,_tmpStatus,_tmpSubtotal,_tmpVatAmount,_tmpDocumentDiscountAmount,_tmpGrandTotal,_tmpNotes,_tmpTerms,_tmpCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpIsBilingual,_tmpConvertedFromQuoteId,_tmpCreatedAt);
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
  public Flow<List<DocumentEntity>> getDocumentsByTypeFlow(final DocType type) {
    final String _sql = "SELECT * FROM documents WHERE docType = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromDocType(type);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"documents"}, new Callable<List<DocumentEntity>>() {
      @Override
      @NonNull
      public List<DocumentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocType = CursorUtil.getColumnIndexOrThrow(_cursor, "docType");
          final int _cursorIndexOfDocNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "docNumber");
          final int _cursorIndexOfClientId = CursorUtil.getColumnIndexOrThrow(_cursor, "clientId");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfValidUntilDate = CursorUtil.getColumnIndexOrThrow(_cursor, "validUntilDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfVatAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "vatAmount");
          final int _cursorIndexOfDocumentDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "documentDiscountAmount");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "terms");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfIsBilingual = CursorUtil.getColumnIndexOrThrow(_cursor, "isBilingual");
          final int _cursorIndexOfConvertedFromQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "convertedFromQuoteId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<DocumentEntity> _result = new ArrayList<DocumentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DocType _tmpDocType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfDocType);
            _tmpDocType = __converters.toDocType(_tmp_1);
            final String _tmpDocNumber;
            _tmpDocNumber = _cursor.getString(_cursorIndexOfDocNumber);
            final long _tmpClientId;
            _tmpClientId = _cursor.getLong(_cursorIndexOfClientId);
            final long _tmpIssueDate;
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final Long _tmpValidUntilDate;
            if (_cursor.isNull(_cursorIndexOfValidUntilDate)) {
              _tmpValidUntilDate = null;
            } else {
              _tmpValidUntilDate = _cursor.getLong(_cursorIndexOfValidUntilDate);
            }
            final DocStatus _tmpStatus;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toDocStatus(_tmp_2);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpVatAmount;
            _tmpVatAmount = _cursor.getDouble(_cursorIndexOfVatAmount);
            final double _tmpDocumentDiscountAmount;
            _tmpDocumentDiscountAmount = _cursor.getDouble(_cursorIndexOfDocumentDiscountAmount);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTerms;
            _tmpTerms = _cursor.getString(_cursorIndexOfTerms);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp_3 != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final boolean _tmpIsBilingual;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsBilingual);
            _tmpIsBilingual = _tmp_4 != 0;
            final Long _tmpConvertedFromQuoteId;
            if (_cursor.isNull(_cursorIndexOfConvertedFromQuoteId)) {
              _tmpConvertedFromQuoteId = null;
            } else {
              _tmpConvertedFromQuoteId = _cursor.getLong(_cursorIndexOfConvertedFromQuoteId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new DocumentEntity(_tmpId,_tmpDocType,_tmpDocNumber,_tmpClientId,_tmpIssueDate,_tmpDueDate,_tmpValidUntilDate,_tmpStatus,_tmpSubtotal,_tmpVatAmount,_tmpDocumentDiscountAmount,_tmpGrandTotal,_tmpNotes,_tmpTerms,_tmpCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpIsBilingual,_tmpConvertedFromQuoteId,_tmpCreatedAt);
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
  public Object getItemsForDocument(final long documentId,
      final Continuation<? super List<DocumentItemEntity>> $completion) {
    final String _sql = "SELECT * FROM document_items WHERE documentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, documentId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DocumentItemEntity>>() {
      @Override
      @NonNull
      public List<DocumentItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocumentId = CursorUtil.getColumnIndexOrThrow(_cursor, "documentId");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "discountAmount");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final List<DocumentItemEntity> _result = new ArrayList<DocumentItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpDocumentId;
            _tmpDocumentId = _cursor.getLong(_cursorIndexOfDocumentId);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpDiscountPercent;
            _tmpDiscountPercent = _cursor.getDouble(_cursorIndexOfDiscountPercent);
            final double _tmpDiscountAmount;
            _tmpDiscountAmount = _cursor.getDouble(_cursorIndexOfDiscountAmount);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            _item = new DocumentItemEntity(_tmpId,_tmpDocumentId,_tmpDescription,_tmpQuantity,_tmpUnit,_tmpUnitPrice,_tmpDiscountPercent,_tmpDiscountAmount,_tmpLineTotal);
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

  @Override
  public Flow<List<DocumentItemEntity>> getItemsForDocumentFlow(final long documentId) {
    final String _sql = "SELECT * FROM document_items WHERE documentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, documentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"document_items"}, new Callable<List<DocumentItemEntity>>() {
      @Override
      @NonNull
      public List<DocumentItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocumentId = CursorUtil.getColumnIndexOrThrow(_cursor, "documentId");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "discountAmount");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final List<DocumentItemEntity> _result = new ArrayList<DocumentItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpDocumentId;
            _tmpDocumentId = _cursor.getLong(_cursorIndexOfDocumentId);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpDiscountPercent;
            _tmpDiscountPercent = _cursor.getDouble(_cursorIndexOfDiscountPercent);
            final double _tmpDiscountAmount;
            _tmpDiscountAmount = _cursor.getDouble(_cursorIndexOfDiscountAmount);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            _item = new DocumentItemEntity(_tmpId,_tmpDocumentId,_tmpDescription,_tmpQuantity,_tmpUnit,_tmpUnitPrice,_tmpDiscountPercent,_tmpDiscountAmount,_tmpLineTotal);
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
  public Object getAllDocumentsList(final Continuation<? super List<DocumentEntity>> $completion) {
    final String _sql = "SELECT * FROM documents";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DocumentEntity>>() {
      @Override
      @NonNull
      public List<DocumentEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocType = CursorUtil.getColumnIndexOrThrow(_cursor, "docType");
          final int _cursorIndexOfDocNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "docNumber");
          final int _cursorIndexOfClientId = CursorUtil.getColumnIndexOrThrow(_cursor, "clientId");
          final int _cursorIndexOfIssueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDate");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfValidUntilDate = CursorUtil.getColumnIndexOrThrow(_cursor, "validUntilDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfVatAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "vatAmount");
          final int _cursorIndexOfDocumentDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "documentDiscountAmount");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "terms");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfIsBilingual = CursorUtil.getColumnIndexOrThrow(_cursor, "isBilingual");
          final int _cursorIndexOfConvertedFromQuoteId = CursorUtil.getColumnIndexOrThrow(_cursor, "convertedFromQuoteId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<DocumentEntity> _result = new ArrayList<DocumentEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final DocType _tmpDocType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfDocType);
            _tmpDocType = __converters.toDocType(_tmp);
            final String _tmpDocNumber;
            _tmpDocNumber = _cursor.getString(_cursorIndexOfDocNumber);
            final long _tmpClientId;
            _tmpClientId = _cursor.getLong(_cursorIndexOfClientId);
            final long _tmpIssueDate;
            _tmpIssueDate = _cursor.getLong(_cursorIndexOfIssueDate);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final Long _tmpValidUntilDate;
            if (_cursor.isNull(_cursorIndexOfValidUntilDate)) {
              _tmpValidUntilDate = null;
            } else {
              _tmpValidUntilDate = _cursor.getLong(_cursorIndexOfValidUntilDate);
            }
            final DocStatus _tmpStatus;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toDocStatus(_tmp_1);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpVatAmount;
            _tmpVatAmount = _cursor.getDouble(_cursorIndexOfVatAmount);
            final double _tmpDocumentDiscountAmount;
            _tmpDocumentDiscountAmount = _cursor.getDouble(_cursorIndexOfDocumentDiscountAmount);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTerms;
            _tmpTerms = _cursor.getString(_cursorIndexOfTerms);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp_2 != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final boolean _tmpIsBilingual;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsBilingual);
            _tmpIsBilingual = _tmp_3 != 0;
            final Long _tmpConvertedFromQuoteId;
            if (_cursor.isNull(_cursorIndexOfConvertedFromQuoteId)) {
              _tmpConvertedFromQuoteId = null;
            } else {
              _tmpConvertedFromQuoteId = _cursor.getLong(_cursorIndexOfConvertedFromQuoteId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new DocumentEntity(_tmpId,_tmpDocType,_tmpDocNumber,_tmpClientId,_tmpIssueDate,_tmpDueDate,_tmpValidUntilDate,_tmpStatus,_tmpSubtotal,_tmpVatAmount,_tmpDocumentDiscountAmount,_tmpGrandTotal,_tmpNotes,_tmpTerms,_tmpCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpIsBilingual,_tmpConvertedFromQuoteId,_tmpCreatedAt);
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

  @Override
  public Object getAllDocumentItemsList(
      final Continuation<? super List<DocumentItemEntity>> $completion) {
    final String _sql = "SELECT * FROM document_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DocumentItemEntity>>() {
      @Override
      @NonNull
      public List<DocumentItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDocumentId = CursorUtil.getColumnIndexOrThrow(_cursor, "documentId");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfDiscountPercent = CursorUtil.getColumnIndexOrThrow(_cursor, "discountPercent");
          final int _cursorIndexOfDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "discountAmount");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final List<DocumentItemEntity> _result = new ArrayList<DocumentItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DocumentItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpDocumentId;
            _tmpDocumentId = _cursor.getLong(_cursorIndexOfDocumentId);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpDiscountPercent;
            _tmpDiscountPercent = _cursor.getDouble(_cursorIndexOfDiscountPercent);
            final double _tmpDiscountAmount;
            _tmpDiscountAmount = _cursor.getDouble(_cursorIndexOfDiscountAmount);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            _item = new DocumentItemEntity(_tmpId,_tmpDocumentId,_tmpDescription,_tmpQuantity,_tmpUnit,_tmpUnitPrice,_tmpDiscountPercent,_tmpDiscountAmount,_tmpLineTotal);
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
