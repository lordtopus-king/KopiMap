package com.kopimap.app.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Double
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class CafeDao_Impl(
  __db: RoomDatabase,
) : CafeDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCafeEntity: EntityInsertAdapter<CafeEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfCafeEntity = object : EntityInsertAdapter<CafeEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `cafes` (`id`,`name`,`category`,`address`,`latitude`,`longitude`,`openHours`,`priceRange`,`rating`,`hasWifi`,`description`,`photoUri`,`createdBy`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CafeEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.category)
        statement.bindText(4, entity.address)
        statement.bindDouble(5, entity.latitude)
        statement.bindDouble(6, entity.longitude)
        statement.bindText(7, entity.openHours)
        statement.bindText(8, entity.priceRange)
        statement.bindDouble(9, entity.rating.toDouble())
        val _tmp: Int = if (entity.hasWifi) 1 else 0
        statement.bindLong(10, _tmp.toLong())
        statement.bindText(11, entity.description)
        statement.bindText(12, entity.photoUri)
        statement.bindText(13, entity.createdBy)
        statement.bindLong(14, entity.updatedAt)
      }
    }
  }

  public override suspend fun upsert(cafe: CafeEntity): Unit = performSuspending(__db, false, true)
      { _connection ->
    __insertAdapterOfCafeEntity.insert(_connection, cafe)
  }

  public override suspend fun upsertAll(cafes: List<CafeEntity>): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfCafeEntity.insert(_connection, cafes)
  }

  public override fun observeAll(): Flow<List<CafeEntity>> {
    val _sql: String = "SELECT * FROM cafes ORDER BY updatedAt DESC"
    return createFlow(__db, false, arrayOf("cafes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfAddress: Int = getColumnIndexOrThrow(_stmt, "address")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfOpenHours: Int = getColumnIndexOrThrow(_stmt, "openHours")
        val _columnIndexOfPriceRange: Int = getColumnIndexOrThrow(_stmt, "priceRange")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfHasWifi: Int = getColumnIndexOrThrow(_stmt, "hasWifi")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPhotoUri: Int = getColumnIndexOrThrow(_stmt, "photoUri")
        val _columnIndexOfCreatedBy: Int = getColumnIndexOrThrow(_stmt, "createdBy")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<CafeEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CafeEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpAddress: String
          _tmpAddress = _stmt.getText(_columnIndexOfAddress)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpOpenHours: String
          _tmpOpenHours = _stmt.getText(_columnIndexOfOpenHours)
          val _tmpPriceRange: String
          _tmpPriceRange = _stmt.getText(_columnIndexOfPriceRange)
          val _tmpRating: Float
          _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          val _tmpHasWifi: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfHasWifi).toInt()
          _tmpHasWifi = _tmp != 0
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPhotoUri: String
          _tmpPhotoUri = _stmt.getText(_columnIndexOfPhotoUri)
          val _tmpCreatedBy: String
          _tmpCreatedBy = _stmt.getText(_columnIndexOfCreatedBy)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item =
              CafeEntity(_tmpId,_tmpName,_tmpCategory,_tmpAddress,_tmpLatitude,_tmpLongitude,_tmpOpenHours,_tmpPriceRange,_tmpRating,_tmpHasWifi,_tmpDescription,_tmpPhotoUri,_tmpCreatedBy,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeById(id: String): Flow<CafeEntity?> {
    val _sql: String = "SELECT * FROM cafes WHERE id = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("cafes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfAddress: Int = getColumnIndexOrThrow(_stmt, "address")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfOpenHours: Int = getColumnIndexOrThrow(_stmt, "openHours")
        val _columnIndexOfPriceRange: Int = getColumnIndexOrThrow(_stmt, "priceRange")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfHasWifi: Int = getColumnIndexOrThrow(_stmt, "hasWifi")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPhotoUri: Int = getColumnIndexOrThrow(_stmt, "photoUri")
        val _columnIndexOfCreatedBy: Int = getColumnIndexOrThrow(_stmt, "createdBy")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: CafeEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpAddress: String
          _tmpAddress = _stmt.getText(_columnIndexOfAddress)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpOpenHours: String
          _tmpOpenHours = _stmt.getText(_columnIndexOfOpenHours)
          val _tmpPriceRange: String
          _tmpPriceRange = _stmt.getText(_columnIndexOfPriceRange)
          val _tmpRating: Float
          _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          val _tmpHasWifi: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfHasWifi).toInt()
          _tmpHasWifi = _tmp != 0
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPhotoUri: String
          _tmpPhotoUri = _stmt.getText(_columnIndexOfPhotoUri)
          val _tmpCreatedBy: String
          _tmpCreatedBy = _stmt.getText(_columnIndexOfCreatedBy)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              CafeEntity(_tmpId,_tmpName,_tmpCategory,_tmpAddress,_tmpLatitude,_tmpLongitude,_tmpOpenHours,_tmpPriceRange,_tmpRating,_tmpHasWifi,_tmpDescription,_tmpPhotoUri,_tmpCreatedBy,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: String): CafeEntity? {
    val _sql: String = "SELECT * FROM cafes WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfAddress: Int = getColumnIndexOrThrow(_stmt, "address")
        val _columnIndexOfLatitude: Int = getColumnIndexOrThrow(_stmt, "latitude")
        val _columnIndexOfLongitude: Int = getColumnIndexOrThrow(_stmt, "longitude")
        val _columnIndexOfOpenHours: Int = getColumnIndexOrThrow(_stmt, "openHours")
        val _columnIndexOfPriceRange: Int = getColumnIndexOrThrow(_stmt, "priceRange")
        val _columnIndexOfRating: Int = getColumnIndexOrThrow(_stmt, "rating")
        val _columnIndexOfHasWifi: Int = getColumnIndexOrThrow(_stmt, "hasWifi")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfPhotoUri: Int = getColumnIndexOrThrow(_stmt, "photoUri")
        val _columnIndexOfCreatedBy: Int = getColumnIndexOrThrow(_stmt, "createdBy")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: CafeEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpAddress: String
          _tmpAddress = _stmt.getText(_columnIndexOfAddress)
          val _tmpLatitude: Double
          _tmpLatitude = _stmt.getDouble(_columnIndexOfLatitude)
          val _tmpLongitude: Double
          _tmpLongitude = _stmt.getDouble(_columnIndexOfLongitude)
          val _tmpOpenHours: String
          _tmpOpenHours = _stmt.getText(_columnIndexOfOpenHours)
          val _tmpPriceRange: String
          _tmpPriceRange = _stmt.getText(_columnIndexOfPriceRange)
          val _tmpRating: Float
          _tmpRating = _stmt.getDouble(_columnIndexOfRating).toFloat()
          val _tmpHasWifi: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfHasWifi).toInt()
          _tmpHasWifi = _tmp != 0
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpPhotoUri: String
          _tmpPhotoUri = _stmt.getText(_columnIndexOfPhotoUri)
          val _tmpCreatedBy: String
          _tmpCreatedBy = _stmt.getText(_columnIndexOfCreatedBy)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              CafeEntity(_tmpId,_tmpName,_tmpCategory,_tmpAddress,_tmpLatitude,_tmpLongitude,_tmpOpenHours,_tmpPriceRange,_tmpRating,_tmpHasWifi,_tmpDescription,_tmpPhotoUri,_tmpCreatedBy,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
    val _sql: String = "SELECT COUNT(*) FROM cafes"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String) {
    val _sql: String = "DELETE FROM cafes WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
