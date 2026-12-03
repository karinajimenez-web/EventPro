package com.laura.eventpro.data;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class ReservationDao_Impl extends ReservationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ReservationEntity> __insertionAdapterOfReservationEntity;

  private final EntityInsertionAdapter<ReservationServiceCrossRef> __insertionAdapterOfReservationServiceCrossRef;

  private final EntityDeletionOrUpdateAdapter<ReservationEntity> __deletionAdapterOfReservationEntity;

  private final EntityDeletionOrUpdateAdapter<ReservationEntity> __updateAdapterOfReservationEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteRefs;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  public ReservationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfReservationEntity = new EntityInsertionAdapter<ReservationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `reservations` (`id`,`userId`,`client`,`email`,`eventType`,`date`,`guests`,`status`,`total`,`photoPath`,`city`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReservationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        statement.bindString(3, entity.getClient());
        statement.bindString(4, entity.getEmail());
        statement.bindString(5, entity.getEventType());
        statement.bindString(6, entity.getDate());
        statement.bindLong(7, entity.getGuests());
        statement.bindString(8, entity.getStatus());
        statement.bindLong(9, entity.getTotal());
        statement.bindString(10, entity.getPhotoPath());
        statement.bindString(11, entity.getCity());
        statement.bindLong(12, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfReservationServiceCrossRef = new EntityInsertionAdapter<ReservationServiceCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `reservation_services` (`reservationId`,`serviceId`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReservationServiceCrossRef entity) {
        statement.bindLong(1, entity.getReservationId());
        statement.bindLong(2, entity.getServiceId());
      }
    };
    this.__deletionAdapterOfReservationEntity = new EntityDeletionOrUpdateAdapter<ReservationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `reservations` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReservationEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfReservationEntity = new EntityDeletionOrUpdateAdapter<ReservationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `reservations` SET `id` = ?,`userId` = ?,`client` = ?,`email` = ?,`eventType` = ?,`date` = ?,`guests` = ?,`status` = ?,`total` = ?,`photoPath` = ?,`city` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReservationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        statement.bindString(3, entity.getClient());
        statement.bindString(4, entity.getEmail());
        statement.bindString(5, entity.getEventType());
        statement.bindString(6, entity.getDate());
        statement.bindLong(7, entity.getGuests());
        statement.bindString(8, entity.getStatus());
        statement.bindLong(9, entity.getTotal());
        statement.bindString(10, entity.getPhotoPath());
        statement.bindString(11, entity.getCity());
        statement.bindLong(12, entity.getCreatedAt());
        statement.bindLong(13, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteRefs = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM reservation_services WHERE reservationId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE reservations SET status = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ReservationEntity reservation,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReservationEntity.insertAndReturnId(reservation);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertRefs(final List<ReservationServiceCrossRef> refs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfReservationServiceCrossRef.insert(refs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final ReservationEntity reservation,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfReservationEntity.handle(reservation);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ReservationEntity reservation,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfReservationEntity.handle(reservation);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object saveWithServices(final ReservationEntity reservation, final List<Long> serviceIds,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> ReservationDao_Impl.super.saveWithServices(reservation, serviceIds, __cont), $completion);
  }

  @Override
  public Object deleteRefs(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteRefs.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteRefs.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStatus(final long id, final String status,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfUpdateStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ReservationWithServices>> observeAll() {
    final String _sql = "SELECT * FROM reservations ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"reservation_services", "services",
        "reservations"}, new Callable<List<ReservationWithServices>>() {
      @Override
      @NonNull
      public List<ReservationWithServices> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
            final int _cursorIndexOfClient = CursorUtil.getColumnIndexOrThrow(_cursor, "client");
            final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
            final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfGuests = CursorUtil.getColumnIndexOrThrow(_cursor, "guests");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
            final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<ServiceEntity>> _collectionServices = new LongSparseArray<ArrayList<ServiceEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionServices.containsKey(_tmpKey)) {
                _collectionServices.put(_tmpKey, new ArrayList<ServiceEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipservicesAscomLauraEventproDataServiceEntity(_collectionServices);
            final List<ReservationWithServices> _result = new ArrayList<ReservationWithServices>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ReservationWithServices _item;
              final ReservationEntity _tmpReservation;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpUserId;
              _tmpUserId = _cursor.getLong(_cursorIndexOfUserId);
              final String _tmpClient;
              _tmpClient = _cursor.getString(_cursorIndexOfClient);
              final String _tmpEmail;
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
              final String _tmpEventType;
              _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final int _tmpGuests;
              _tmpGuests = _cursor.getInt(_cursorIndexOfGuests);
              final String _tmpStatus;
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
              final int _tmpTotal;
              _tmpTotal = _cursor.getInt(_cursorIndexOfTotal);
              final String _tmpPhotoPath;
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
              final String _tmpCity;
              _tmpCity = _cursor.getString(_cursorIndexOfCity);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpReservation = new ReservationEntity(_tmpId,_tmpUserId,_tmpClient,_tmpEmail,_tmpEventType,_tmpDate,_tmpGuests,_tmpStatus,_tmpTotal,_tmpPhotoPath,_tmpCity,_tmpCreatedAt);
              final ArrayList<ServiceEntity> _tmpServicesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpServicesCollection = _collectionServices.get(_tmpKey_1);
              _item = new ReservationWithServices(_tmpReservation,_tmpServicesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ReservationWithServices>> observeByUser(final long userId) {
    final String _sql = "SELECT * FROM reservations WHERE userId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"reservation_services", "services",
        "reservations"}, new Callable<List<ReservationWithServices>>() {
      @Override
      @NonNull
      public List<ReservationWithServices> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
            final int _cursorIndexOfClient = CursorUtil.getColumnIndexOrThrow(_cursor, "client");
            final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
            final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
            final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
            final int _cursorIndexOfGuests = CursorUtil.getColumnIndexOrThrow(_cursor, "guests");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
            final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
            final int _cursorIndexOfCity = CursorUtil.getColumnIndexOrThrow(_cursor, "city");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final LongSparseArray<ArrayList<ServiceEntity>> _collectionServices = new LongSparseArray<ArrayList<ServiceEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionServices.containsKey(_tmpKey)) {
                _collectionServices.put(_tmpKey, new ArrayList<ServiceEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipservicesAscomLauraEventproDataServiceEntity(_collectionServices);
            final List<ReservationWithServices> _result = new ArrayList<ReservationWithServices>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ReservationWithServices _item;
              final ReservationEntity _tmpReservation;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpUserId;
              _tmpUserId = _cursor.getLong(_cursorIndexOfUserId);
              final String _tmpClient;
              _tmpClient = _cursor.getString(_cursorIndexOfClient);
              final String _tmpEmail;
              _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
              final String _tmpEventType;
              _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
              final String _tmpDate;
              _tmpDate = _cursor.getString(_cursorIndexOfDate);
              final int _tmpGuests;
              _tmpGuests = _cursor.getInt(_cursorIndexOfGuests);
              final String _tmpStatus;
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
              final int _tmpTotal;
              _tmpTotal = _cursor.getInt(_cursorIndexOfTotal);
              final String _tmpPhotoPath;
              _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
              final String _tmpCity;
              _tmpCity = _cursor.getString(_cursorIndexOfCity);
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              _tmpReservation = new ReservationEntity(_tmpId,_tmpUserId,_tmpClient,_tmpEmail,_tmpEventType,_tmpDate,_tmpGuests,_tmpStatus,_tmpTotal,_tmpPhotoPath,_tmpCity,_tmpCreatedAt);
              final ArrayList<ServiceEntity> _tmpServicesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpServicesCollection = _collectionServices.get(_tmpKey_1);
              _item = new ReservationWithServices(_tmpReservation,_tmpServicesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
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

  private void __fetchRelationshipservicesAscomLauraEventproDataServiceEntity(
      @NonNull final LongSparseArray<ArrayList<ServiceEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipservicesAscomLauraEventproDataServiceEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `services`.`id` AS `id`,`services`.`userId` AS `userId`,`services`.`name` AS `name`,`services`.`description` AS `description`,`services`.`price` AS `price`,`services`.`category` AS `category`,`services`.`perGuest` AS `perGuest`,_junction.`reservationId` FROM `reservation_services` AS _junction INNER JOIN `services` ON (_junction.`serviceId` = `services`.`id`) WHERE _junction.`reservationId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      // _junction.reservationId;
      final int _itemKeyIndex = 7;
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfUserId = 1;
      final int _cursorIndexOfName = 2;
      final int _cursorIndexOfDescription = 3;
      final int _cursorIndexOfPrice = 4;
      final int _cursorIndexOfCategory = 5;
      final int _cursorIndexOfPerGuest = 6;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<ServiceEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final ServiceEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpUserId;
          _tmpUserId = _cursor.getLong(_cursorIndexOfUserId);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final String _tmpDescription;
          _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
          final int _tmpPrice;
          _tmpPrice = _cursor.getInt(_cursorIndexOfPrice);
          final String _tmpCategory;
          _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
          final boolean _tmpPerGuest;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfPerGuest);
          _tmpPerGuest = _tmp != 0;
          _item_1 = new ServiceEntity(_tmpId,_tmpUserId,_tmpName,_tmpDescription,_tmpPrice,_tmpCategory,_tmpPerGuest);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
