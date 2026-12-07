package com.invoicechat.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.invoicechat.app.data.local.entity.BusinessProfileEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BusinessProfileDao_Impl implements BusinessProfileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BusinessProfileEntity> __insertionAdapterOfBusinessProfileEntity;

  public BusinessProfileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBusinessProfileEntity = new EntityInsertionAdapter<BusinessProfileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `business_profile` (`id`,`name`,`logoUri`,`address`,`phone`,`email`,`trn`,`bankName`,`accountName`,`iban`,`paymentTermsDefault`,`accentColorHex`,`signatureUri`,`defaultCurrency`,`vatEnabled`,`vatRatePercent`,`invoicePrefix`,`invoiceCounter`,`quotePrefix`,`quoteCounter`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BusinessProfileEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        if (entity.getLogoUri() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getLogoUri());
        }
        statement.bindString(4, entity.getAddress());
        statement.bindString(5, entity.getPhone());
        statement.bindString(6, entity.getEmail());
        statement.bindString(7, entity.getTrn());
        statement.bindString(8, entity.getBankName());
        statement.bindString(9, entity.getAccountName());
        statement.bindString(10, entity.getIban());
        statement.bindString(11, entity.getPaymentTermsDefault());
        statement.bindString(12, entity.getAccentColorHex());
        if (entity.getSignatureUri() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getSignatureUri());
        }
        statement.bindString(14, entity.getDefaultCurrency());
        final int _tmp = entity.getVatEnabled() ? 1 : 0;
        statement.bindLong(15, _tmp);
        statement.bindDouble(16, entity.getVatRatePercent());
        statement.bindString(17, entity.getInvoicePrefix());
        statement.bindLong(18, entity.getInvoiceCounter());
        statement.bindString(19, entity.getQuotePrefix());
        statement.bindLong(20, entity.getQuoteCounter());
      }
    };
  }

  @Override
  public Object insertOrUpdate(final BusinessProfileEntity profile,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBusinessProfileEntity.insert(profile);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<BusinessProfileEntity> getProfileFlow() {
    final String _sql = "SELECT * FROM business_profile WHERE id = 1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"business_profile"}, new Callable<BusinessProfileEntity>() {
      @Override
      @Nullable
      public BusinessProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLogoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "logoUri");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfTrn = CursorUtil.getColumnIndexOrThrow(_cursor, "trn");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfAccountName = CursorUtil.getColumnIndexOrThrow(_cursor, "accountName");
          final int _cursorIndexOfIban = CursorUtil.getColumnIndexOrThrow(_cursor, "iban");
          final int _cursorIndexOfPaymentTermsDefault = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentTermsDefault");
          final int _cursorIndexOfAccentColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "accentColorHex");
          final int _cursorIndexOfSignatureUri = CursorUtil.getColumnIndexOrThrow(_cursor, "signatureUri");
          final int _cursorIndexOfDefaultCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "defaultCurrency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfInvoicePrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "invoicePrefix");
          final int _cursorIndexOfInvoiceCounter = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceCounter");
          final int _cursorIndexOfQuotePrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "quotePrefix");
          final int _cursorIndexOfQuoteCounter = CursorUtil.getColumnIndexOrThrow(_cursor, "quoteCounter");
          final BusinessProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpLogoUri;
            if (_cursor.isNull(_cursorIndexOfLogoUri)) {
              _tmpLogoUri = null;
            } else {
              _tmpLogoUri = _cursor.getString(_cursorIndexOfLogoUri);
            }
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpTrn;
            _tmpTrn = _cursor.getString(_cursorIndexOfTrn);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpAccountName;
            _tmpAccountName = _cursor.getString(_cursorIndexOfAccountName);
            final String _tmpIban;
            _tmpIban = _cursor.getString(_cursorIndexOfIban);
            final String _tmpPaymentTermsDefault;
            _tmpPaymentTermsDefault = _cursor.getString(_cursorIndexOfPaymentTermsDefault);
            final String _tmpAccentColorHex;
            _tmpAccentColorHex = _cursor.getString(_cursorIndexOfAccentColorHex);
            final String _tmpSignatureUri;
            if (_cursor.isNull(_cursorIndexOfSignatureUri)) {
              _tmpSignatureUri = null;
            } else {
              _tmpSignatureUri = _cursor.getString(_cursorIndexOfSignatureUri);
            }
            final String _tmpDefaultCurrency;
            _tmpDefaultCurrency = _cursor.getString(_cursorIndexOfDefaultCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final String _tmpInvoicePrefix;
            _tmpInvoicePrefix = _cursor.getString(_cursorIndexOfInvoicePrefix);
            final int _tmpInvoiceCounter;
            _tmpInvoiceCounter = _cursor.getInt(_cursorIndexOfInvoiceCounter);
            final String _tmpQuotePrefix;
            _tmpQuotePrefix = _cursor.getString(_cursorIndexOfQuotePrefix);
            final int _tmpQuoteCounter;
            _tmpQuoteCounter = _cursor.getInt(_cursorIndexOfQuoteCounter);
            _result = new BusinessProfileEntity(_tmpId,_tmpName,_tmpLogoUri,_tmpAddress,_tmpPhone,_tmpEmail,_tmpTrn,_tmpBankName,_tmpAccountName,_tmpIban,_tmpPaymentTermsDefault,_tmpAccentColorHex,_tmpSignatureUri,_tmpDefaultCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpInvoicePrefix,_tmpInvoiceCounter,_tmpQuotePrefix,_tmpQuoteCounter);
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
  public Object getProfile(final Continuation<? super BusinessProfileEntity> $completion) {
    final String _sql = "SELECT * FROM business_profile WHERE id = 1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BusinessProfileEntity>() {
      @Override
      @Nullable
      public BusinessProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfLogoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "logoUri");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfTrn = CursorUtil.getColumnIndexOrThrow(_cursor, "trn");
          final int _cursorIndexOfBankName = CursorUtil.getColumnIndexOrThrow(_cursor, "bankName");
          final int _cursorIndexOfAccountName = CursorUtil.getColumnIndexOrThrow(_cursor, "accountName");
          final int _cursorIndexOfIban = CursorUtil.getColumnIndexOrThrow(_cursor, "iban");
          final int _cursorIndexOfPaymentTermsDefault = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentTermsDefault");
          final int _cursorIndexOfAccentColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "accentColorHex");
          final int _cursorIndexOfSignatureUri = CursorUtil.getColumnIndexOrThrow(_cursor, "signatureUri");
          final int _cursorIndexOfDefaultCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "defaultCurrency");
          final int _cursorIndexOfVatEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "vatEnabled");
          final int _cursorIndexOfVatRatePercent = CursorUtil.getColumnIndexOrThrow(_cursor, "vatRatePercent");
          final int _cursorIndexOfInvoicePrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "invoicePrefix");
          final int _cursorIndexOfInvoiceCounter = CursorUtil.getColumnIndexOrThrow(_cursor, "invoiceCounter");
          final int _cursorIndexOfQuotePrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "quotePrefix");
          final int _cursorIndexOfQuoteCounter = CursorUtil.getColumnIndexOrThrow(_cursor, "quoteCounter");
          final BusinessProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpLogoUri;
            if (_cursor.isNull(_cursorIndexOfLogoUri)) {
              _tmpLogoUri = null;
            } else {
              _tmpLogoUri = _cursor.getString(_cursorIndexOfLogoUri);
            }
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpTrn;
            _tmpTrn = _cursor.getString(_cursorIndexOfTrn);
            final String _tmpBankName;
            _tmpBankName = _cursor.getString(_cursorIndexOfBankName);
            final String _tmpAccountName;
            _tmpAccountName = _cursor.getString(_cursorIndexOfAccountName);
            final String _tmpIban;
            _tmpIban = _cursor.getString(_cursorIndexOfIban);
            final String _tmpPaymentTermsDefault;
            _tmpPaymentTermsDefault = _cursor.getString(_cursorIndexOfPaymentTermsDefault);
            final String _tmpAccentColorHex;
            _tmpAccentColorHex = _cursor.getString(_cursorIndexOfAccentColorHex);
            final String _tmpSignatureUri;
            if (_cursor.isNull(_cursorIndexOfSignatureUri)) {
              _tmpSignatureUri = null;
            } else {
              _tmpSignatureUri = _cursor.getString(_cursorIndexOfSignatureUri);
            }
            final String _tmpDefaultCurrency;
            _tmpDefaultCurrency = _cursor.getString(_cursorIndexOfDefaultCurrency);
            final boolean _tmpVatEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfVatEnabled);
            _tmpVatEnabled = _tmp != 0;
            final double _tmpVatRatePercent;
            _tmpVatRatePercent = _cursor.getDouble(_cursorIndexOfVatRatePercent);
            final String _tmpInvoicePrefix;
            _tmpInvoicePrefix = _cursor.getString(_cursorIndexOfInvoicePrefix);
            final int _tmpInvoiceCounter;
            _tmpInvoiceCounter = _cursor.getInt(_cursorIndexOfInvoiceCounter);
            final String _tmpQuotePrefix;
            _tmpQuotePrefix = _cursor.getString(_cursorIndexOfQuotePrefix);
            final int _tmpQuoteCounter;
            _tmpQuoteCounter = _cursor.getInt(_cursorIndexOfQuoteCounter);
            _result = new BusinessProfileEntity(_tmpId,_tmpName,_tmpLogoUri,_tmpAddress,_tmpPhone,_tmpEmail,_tmpTrn,_tmpBankName,_tmpAccountName,_tmpIban,_tmpPaymentTermsDefault,_tmpAccentColorHex,_tmpSignatureUri,_tmpDefaultCurrency,_tmpVatEnabled,_tmpVatRatePercent,_tmpInvoicePrefix,_tmpInvoiceCounter,_tmpQuotePrefix,_tmpQuoteCounter);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
