package com.kopimap.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "cafes")
data class CafeEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val openHours: String = "",
    val priceRange: String = "",
    val rating: Float = 4.5f,
    val hasWifi: Boolean = true,
    val description: String = "",
    val photoUri: String = "",
    val createdBy: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name,
        "category" to category,
        "address" to address,
        "latitude" to latitude,
        "longitude" to longitude,
        "openHours" to openHours,
        "priceRange" to priceRange,
        "rating" to rating.toDouble(),
        "hasWifi" to hasWifi,
        "description" to description,
        "photoUri" to photoUri,
        "createdBy" to createdBy,
        "updatedAt" to updatedAt
    )

    companion object {
        fun fromFirestoreMap(map: Map<String, Any>, docId: String): CafeEntity {
            return CafeEntity(
                id = (map["id"] as? String)?.ifBlank { docId } ?: docId,
                name = map["name"] as? String ?: "",
                category = map["category"] as? String ?: "",
                address = map["address"] as? String ?: "",
                latitude = (map["latitude"] as? Number)?.toDouble() ?: 0.0,
                longitude = (map["longitude"] as? Number)?.toDouble() ?: 0.0,
                openHours = map["openHours"] as? String ?: "",
                priceRange = map["priceRange"] as? String ?: "",
                rating = (map["rating"] as? Number)?.toFloat() ?: 4.0f,
                hasWifi = map["hasWifi"] as? Boolean ?: false,
                description = map["description"] as? String ?: "",
                photoUri = map["photoUri"] as? String ?: "",
                createdBy = map["createdBy"] as? String ?: "",
                updatedAt = (map["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
            )
        }
    }
}
