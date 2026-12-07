package com.invoicechat.app.data.local;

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
import com.invoicechat.app.data.local.dao.BusinessProfileDao;
import com.invoicechat.app.data.local.dao.BusinessProfileDao_Impl;
import com.invoicechat.app.data.local.dao.CatalogDao;
import com.invoicechat.app.data.local.dao.CatalogDao_Impl;
import com.invoicechat.app.data.local.dao.ClientDao;
import com.invoicechat.app.data.local.dao.ClientDao_Impl;
import com.invoicechat.app.data.local.dao.DocumentDao;
import com.invoicechat.app.data.local.dao.DocumentDao_Impl;
import com.invoicechat.app.data.local.dao.PaymentDao;
import com.invoicechat.app.data.local.dao.PaymentDao_Impl;
import com.invoicechat.app.data.local.dao.TemplateDao;
import com.invoicechat.app.data.local.dao.TemplateDao_Impl;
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
public final class AppDatabase_Impl extends AppDatabase {
  private volatile BusinessProfileDao _businessProfileDao;

  private volatile ClientDao _clientDao;

  private volatile DocumentDao _documentDao;

  private volatile CatalogDao _catalogDao;

  private volatile PaymentDao _paymentDao;

  private volatile TemplateDao _templateDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `business_profile` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `logoUri` TEXT, `address` TEXT NOT NULL, `phone` TEXT NOT NULL, `email` TEXT NOT NULL, `trn` TEXT NOT NULL, `bankName` TEXT NOT NULL, `accountName` TEXT NOT NULL, `iban` TEXT NOT NULL, `paymentTermsDefault` TEXT NOT NULL, `accentColorHex` TEXT NOT NULL, `signatureUri` TEXT, `defaultCurrency` TEXT NOT NULL, `vatEnabled` INTEGER NOT NULL, `vatRatePercent` REAL NOT NULL, `invoicePrefix` TEXT NOT NULL, `invoiceCounter` INTEGER NOT NULL, `quotePrefix` TEXT NOT NULL, `quoteCounter` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `clients` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `company` TEXT NOT NULL, `whatsappNumber` TEXT NOT NULL, `email` TEXT NOT NULL, `address` TEXT NOT NULL, `trn` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `documents` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `docType` TEXT NOT NULL, `docNumber` TEXT NOT NULL, `clientId` INTEGER NOT NULL, `issueDate` INTEGER NOT NULL, `dueDate` INTEGER NOT NULL, `validUntilDate` INTEGER, `status` TEXT NOT NULL, `subtotal` REAL NOT NULL, `vatAmount` REAL NOT NULL, `documentDiscountAmount` REAL NOT NULL, `grandTotal` REAL NOT NULL, `notes` TEXT NOT NULL, `terms` TEXT NOT NULL, `currency` TEXT NOT NULL, `vatEnabled` INTEGER NOT NULL, `vatRatePercent` REAL NOT NULL, `isBilingual` INTEGER NOT NULL, `convertedFromQuoteId` INTEGER, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `document_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `documentId` INTEGER NOT NULL, `description` TEXT NOT NULL, `quantity` REAL NOT NULL, `unit` TEXT NOT NULL, `unitPrice` REAL NOT NULL, `discountPercent` REAL NOT NULL, `discountAmount` REAL NOT NULL, `lineTotal` REAL NOT NULL, FOREIGN KEY(`documentId`) REFERENCES `documents`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_document_items_documentId` ON `document_items` (`documentId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `catalog_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `unitPrice` REAL NOT NULL, `defaultUnit` TEXT NOT NULL, `category` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `documentId` INTEGER NOT NULL, `amount` REAL NOT NULL, `paymentDate` INTEGER NOT NULL, `method` TEXT NOT NULL, `referenceNumber` TEXT NOT NULL, `notes` TEXT NOT NULL, FOREIGN KEY(`documentId`) REFERENCES `documents`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_documentId` ON `payments` (`documentId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `message_templates` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `typeKey` TEXT NOT NULL, `content` TEXT NOT NULL, `isDefault` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'b13d613d3e03fd144e2f145b3f140a3d')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `business_profile`");
        db.execSQL("DROP TABLE IF EXISTS `clients`");
        db.execSQL("DROP TABLE IF EXISTS `documents`");
        db.execSQL("DROP TABLE IF EXISTS `document_items`");
        db.execSQL("DROP TABLE IF EXISTS `catalog_items`");
        db.execSQL("DROP TABLE IF EXISTS `payments`");
        db.execSQL("DROP TABLE IF EXISTS `message_templates`");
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
        final HashMap<String, TableInfo.Column> _columnsBusinessProfile = new HashMap<String, TableInfo.Column>(20);
        _columnsBusinessProfile.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("logoUri", new TableInfo.Column("logoUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("email", new TableInfo.Column("email", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("trn", new TableInfo.Column("trn", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("bankName", new TableInfo.Column("bankName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("accountName", new TableInfo.Column("accountName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("iban", new TableInfo.Column("iban", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("paymentTermsDefault", new TableInfo.Column("paymentTermsDefault", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("accentColorHex", new TableInfo.Column("accentColorHex", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("signatureUri", new TableInfo.Column("signatureUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("defaultCurrency", new TableInfo.Column("defaultCurrency", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("vatEnabled", new TableInfo.Column("vatEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("vatRatePercent", new TableInfo.Column("vatRatePercent", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("invoicePrefix", new TableInfo.Column("invoicePrefix", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("invoiceCounter", new TableInfo.Column("invoiceCounter", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("quotePrefix", new TableInfo.Column("quotePrefix", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBusinessProfile.put("quoteCounter", new TableInfo.Column("quoteCounter", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBusinessProfile = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBusinessProfile = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoBusinessProfile = new TableInfo("business_profile", _columnsBusinessProfile, _foreignKeysBusinessProfile, _indicesBusinessProfile);
        final TableInfo _existingBusinessProfile = TableInfo.read(db, "business_profile");
        if (!_infoBusinessProfile.equals(_existingBusinessProfile)) {
          return new RoomOpenHelper.ValidationResult(false, "business_profile(com.invoicechat.app.data.local.entity.BusinessProfileEntity).\n"
                  + " Expected:\n" + _infoBusinessProfile + "\n"
                  + " Found:\n" + _existingBusinessProfile);
        }
        final HashMap<String, TableInfo.Column> _columnsClients = new HashMap<String, TableInfo.Column>(8);
        _columnsClients.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("company", new TableInfo.Column("company", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("whatsappNumber", new TableInfo.Column("whatsappNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("email", new TableInfo.Column("email", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("trn", new TableInfo.Column("trn", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClients.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysClients = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesClients = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoClients = new TableInfo("clients", _columnsClients, _foreignKeysClients, _indicesClients);
        final TableInfo _existingClients = TableInfo.read(db, "clients");
        if (!_infoClients.equals(_existingClients)) {
          return new RoomOpenHelper.ValidationResult(false, "clients(com.invoicechat.app.data.local.entity.ClientEntity).\n"
                  + " Expected:\n" + _infoClients + "\n"
                  + " Found:\n" + _existingClients);
        }
        final HashMap<String, TableInfo.Column> _columnsDocuments = new HashMap<String, TableInfo.Column>(20);
        _columnsDocuments.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("docType", new TableInfo.Column("docType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("docNumber", new TableInfo.Column("docNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("clientId", new TableInfo.Column("clientId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("issueDate", new TableInfo.Column("issueDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("dueDate", new TableInfo.Column("dueDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("validUntilDate", new TableInfo.Column("validUntilDate", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("subtotal", new TableInfo.Column("subtotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("vatAmount", new TableInfo.Column("vatAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("documentDiscountAmount", new TableInfo.Column("documentDiscountAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("grandTotal", new TableInfo.Column("grandTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("terms", new TableInfo.Column("terms", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("currency", new TableInfo.Column("currency", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("vatEnabled", new TableInfo.Column("vatEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("vatRatePercent", new TableInfo.Column("vatRatePercent", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("isBilingual", new TableInfo.Column("isBilingual", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("convertedFromQuoteId", new TableInfo.Column("convertedFromQuoteId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocuments.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDocuments = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDocuments = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDocuments = new TableInfo("documents", _columnsDocuments, _foreignKeysDocuments, _indicesDocuments);
        final TableInfo _existingDocuments = TableInfo.read(db, "documents");
        if (!_infoDocuments.equals(_existingDocuments)) {
          return new RoomOpenHelper.ValidationResult(false, "documents(com.invoicechat.app.data.local.entity.DocumentEntity).\n"
                  + " Expected:\n" + _infoDocuments + "\n"
                  + " Found:\n" + _existingDocuments);
        }
        final HashMap<String, TableInfo.Column> _columnsDocumentItems = new HashMap<String, TableInfo.Column>(9);
        _columnsDocumentItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("documentId", new TableInfo.Column("documentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("quantity", new TableInfo.Column("quantity", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("unit", new TableInfo.Column("unit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("unitPrice", new TableInfo.Column("unitPrice", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("discountPercent", new TableInfo.Column("discountPercent", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("discountAmount", new TableInfo.Column("discountAmount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDocumentItems.put("lineTotal", new TableInfo.Column("lineTotal", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDocumentItems = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysDocumentItems.add(new TableInfo.ForeignKey("documents", "CASCADE", "NO ACTION", Arrays.asList("documentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesDocumentItems = new HashSet<TableInfo.Index>(1);
        _indicesDocumentItems.add(new TableInfo.Index("index_document_items_documentId", false, Arrays.asList("documentId"), Arrays.asList("ASC")));
        final TableInfo _infoDocumentItems = new TableInfo("document_items", _columnsDocumentItems, _foreignKeysDocumentItems, _indicesDocumentItems);
        final TableInfo _existingDocumentItems = TableInfo.read(db, "document_items");
        if (!_infoDocumentItems.equals(_existingDocumentItems)) {
          return new RoomOpenHelper.ValidationResult(false, "document_items(com.invoicechat.app.data.local.entity.DocumentItemEntity).\n"
                  + " Expected:\n" + _infoDocumentItems + "\n"
                  + " Found:\n" + _existingDocumentItems);
        }
        final HashMap<String, TableInfo.Column> _columnsCatalogItems = new HashMap<String, TableInfo.Column>(6);
        _columnsCatalogItems.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCatalogItems.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCatalogItems.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCatalogItems.put("unitPrice", new TableInfo.Column("unitPrice", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCatalogItems.put("defaultUnit", new TableInfo.Column("defaultUnit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCatalogItems.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCatalogItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCatalogItems = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCatalogItems = new TableInfo("catalog_items", _columnsCatalogItems, _foreignKeysCatalogItems, _indicesCatalogItems);
        final TableInfo _existingCatalogItems = TableInfo.read(db, "catalog_items");
        if (!_infoCatalogItems.equals(_existingCatalogItems)) {
          return new RoomOpenHelper.ValidationResult(false, "catalog_items(com.invoicechat.app.data.local.entity.CatalogItemEntity).\n"
                  + " Expected:\n" + _infoCatalogItems + "\n"
                  + " Found:\n" + _existingCatalogItems);
        }
        final HashMap<String, TableInfo.Column> _columnsPayments = new HashMap<String, TableInfo.Column>(7);
        _columnsPayments.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPayments.put("documentId", new TableInfo.Column("documentId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPayments.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPayments.put("paymentDate", new TableInfo.Column("paymentDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPayments.put("method", new TableInfo.Column("method", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPayments.put("referenceNumber", new TableInfo.Column("referenceNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPayments.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPayments = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysPayments.add(new TableInfo.ForeignKey("documents", "CASCADE", "NO ACTION", Arrays.asList("documentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesPayments = new HashSet<TableInfo.Index>(1);
        _indicesPayments.add(new TableInfo.Index("index_payments_documentId", false, Arrays.asList("documentId"), Arrays.asList("ASC")));
        final TableInfo _infoPayments = new TableInfo("payments", _columnsPayments, _foreignKeysPayments, _indicesPayments);
        final TableInfo _existingPayments = TableInfo.read(db, "payments");
        if (!_infoPayments.equals(_existingPayments)) {
          return new RoomOpenHelper.ValidationResult(false, "payments(com.invoicechat.app.data.local.entity.PaymentEntity).\n"
                  + " Expected:\n" + _infoPayments + "\n"
                  + " Found:\n" + _existingPayments);
        }
        final HashMap<String, TableInfo.Column> _columnsMessageTemplates = new HashMap<String, TableInfo.Column>(5);
        _columnsMessageTemplates.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessageTemplates.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessageTemplates.put("typeKey", new TableInfo.Column("typeKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessageTemplates.put("content", new TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMessageTemplates.put("isDefault", new TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMessageTemplates = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMessageTemplates = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMessageTemplates = new TableInfo("message_templates", _columnsMessageTemplates, _foreignKeysMessageTemplates, _indicesMessageTemplates);
        final TableInfo _existingMessageTemplates = TableInfo.read(db, "message_templates");
        if (!_infoMessageTemplates.equals(_existingMessageTemplates)) {
          return new RoomOpenHelper.ValidationResult(false, "message_templates(com.invoicechat.app.data.local.entity.TemplateEntity).\n"
                  + " Expected:\n" + _infoMessageTemplates + "\n"
                  + " Found:\n" + _existingMessageTemplates);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "b13d613d3e03fd144e2f145b3f140a3d", "fdea5f17daaf42d7c793d52938b27718");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "business_profile","clients","documents","document_items","catalog_items","payments","message_templates");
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
      _db.execSQL("DELETE FROM `business_profile`");
      _db.execSQL("DELETE FROM `clients`");
      _db.execSQL("DELETE FROM `documents`");
      _db.execSQL("DELETE FROM `document_items`");
      _db.execSQL("DELETE FROM `catalog_items`");
      _db.execSQL("DELETE FROM `payments`");
      _db.execSQL("DELETE FROM `message_templates`");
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
    _typeConvertersMap.put(BusinessProfileDao.class, BusinessProfileDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ClientDao.class, ClientDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DocumentDao.class, DocumentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CatalogDao.class, CatalogDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PaymentDao.class, PaymentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TemplateDao.class, TemplateDao_Impl.getRequiredConverters());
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
  public BusinessProfileDao businessProfileDao() {
    if (_businessProfileDao != null) {
      return _businessProfileDao;
    } else {
      synchronized(this) {
        if(_businessProfileDao == null) {
          _businessProfileDao = new BusinessProfileDao_Impl(this);
        }
        return _businessProfileDao;
      }
    }
  }

  @Override
  public ClientDao clientDao() {
    if (_clientDao != null) {
      return _clientDao;
    } else {
      synchronized(this) {
        if(_clientDao == null) {
          _clientDao = new ClientDao_Impl(this);
        }
        return _clientDao;
      }
    }
  }

  @Override
  public DocumentDao documentDao() {
    if (_documentDao != null) {
      return _documentDao;
    } else {
      synchronized(this) {
        if(_documentDao == null) {
          _documentDao = new DocumentDao_Impl(this);
        }
        return _documentDao;
      }
    }
  }

  @Override
  public CatalogDao catalogDao() {
    if (_catalogDao != null) {
      return _catalogDao;
    } else {
      synchronized(this) {
        if(_catalogDao == null) {
          _catalogDao = new CatalogDao_Impl(this);
        }
        return _catalogDao;
      }
    }
  }

  @Override
  public PaymentDao paymentDao() {
    if (_paymentDao != null) {
      return _paymentDao;
    } else {
      synchronized(this) {
        if(_paymentDao == null) {
          _paymentDao = new PaymentDao_Impl(this);
        }
        return _paymentDao;
      }
    }
  }

  @Override
  public TemplateDao templateDao() {
    if (_templateDao != null) {
      return _templateDao;
    } else {
      synchronized(this) {
        if(_templateDao == null) {
          _templateDao = new TemplateDao_Impl(this);
        }
        return _templateDao;
      }
    }
  }
}
