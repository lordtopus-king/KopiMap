package com.kopimap.app.data.repository

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.kopimap.app.data.local.CafeDao
import com.kopimap.app.data.local.CafeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CafeRepository(
    private val context: Context,
    private val cafeDao: CafeDao
) {
    fun observeAllCafes(): Flow<List<CafeEntity>> = cafeDao.observeAll()

    fun observeCafeById(id: String): Flow<CafeEntity?> = cafeDao.observeById(id)

    suspend fun getCafeById(id: String): CafeEntity? = withContext(Dispatchers.IO) {
        cafeDao.getById(id)
    }

    fun isCloudSyncEnabled(): Boolean {
        return try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val samples = listOf(
            CafeEntity(
                id = "cafe-sample-1",
                name = "Kopi Senja Roastery",
                category = "Roastery",
                address = "Jl. Kemang Raya No. 45, Jakarta Selatan",
                latitude = -6.2607,
                longitude = 106.8135,
                openHours = "07:00 - 22:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.8f,
                hasWifi = true,
                description = "Roastery spesialis biji kopi Nusantara dengan area indoor luas, stopkontak di setiap meja, dan suasana tenang untuk bekerja.",
                photoUri = "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = System.currentTimeMillis() - 600000
            ),
            CafeEntity(
                id = "cafe-sample-2",
                name = "Ruang Seduh Co-Working Cafe",
                category = "Co-Working",
                address = "Jl. Sudirman Kav. 21, Jakarta Pusat",
                latitude = -6.2146,
                longitude = 106.8209,
                openHours = "08:00 - 23:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Kafe ramah laptop dengan Wi-Fi berkecepatan tinggi, ruang meeting kecil, dan menu espresso serta cold brew andalan.",
                photoUri = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = System.currentTimeMillis() - 500000
            ),
            CafeEntity(
                id = "cafe-sample-3",
                name = "Kedai Kopi Nusantara",
                category = "Coffee Shop",
                address = "Jl. Sabang No. 18, Menteng, Jakarta Pusat",
                latitude = -6.1859,
                longitude = 106.8245,
                openHours = "07:30 - 21:30",
                priceRange = "$ (< 25rb)",
                rating = 4.5f,
                hasWifi = true,
                description = "Kedai kopi hangat dengan harga terjangkau untuk mahasiswa. Tersedia kopi susu gula aren, V60 Gayo, dan camilan tradisional.",
                photoUri = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = System.currentTimeMillis() - 400000
            ),
            CafeEntity(
                id = "cafe-sample-4",
                name = "Croissant & Brew Bakery",
                category = "Bakery & Cafe",
                address = "Jl. Senopati No. 72, Kebayoran Baru, Jakarta Selatan",
                latitude = -6.2312,
                longitude = 106.8098,
                openHours = "06:30 - 20:00",
                priceRange = "$$$ (> 50rb)",
                rating = 4.9f,
                hasWifi = true,
                description = "Artisan bakery dengan croissant panggang segar setiap pagi dan pilihan latte art premium dengan interior bergaya minimalis.",
                photoUri = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = System.currentTimeMillis() - 300000
            ),
            CafeEntity(
                id = "cafe-sample-5",
                name = "Teras Sore Garden Cafe",
                category = "Dessert Cafe",
                address = "Jl. Tebet Barat Dalam No. 12, Jakarta Selatan",
                latitude = -6.2297,
                longitude = 106.8495,
                openHours = "10:00 - 22:30",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.6f,
                hasWifi = false,
                description = "Kafe berkonsep taman semi-outdoor yang cocok untuk bersantai sore bersama teman. Menu unggulan matcha tiramisu dan waffle.",
                photoUri = "https://images.unsplash.com/photo-1445116572660-236099ec97a0?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = System.currentTimeMillis() - 200000
            ),
            CafeEntity(
                id = "cafe-sample-6",
                name = "Kopi Pojok Kampus",
                category = "Coffee Shop",
                address = "Jl. Margonda Raya No. 110, Depok",
                latitude = -6.3728,
                longitude = 106.8321,
                openHours = "09:00 - 23:30",
                priceRange = "$ (< 25rb)",
                rating = 4.4f,
                hasWifi = true,
                description = "Tempat favorit mahasiswa mengerjakan tugas hingga larut malam. Harga bersahabat, banyak colokan listrik, dan kopi susu mantap.",
                photoUri = "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = System.currentTimeMillis() - 100000
            )
        )
        if (cafeDao.count() == 0) {
            cafeDao.upsertAll(samples)
        } else {
            // Isi foto default untuk data sample lama yang belum punya photoUri
            samples.forEach { sample ->
                val existing = cafeDao.getById(sample.id)
                if (existing != null && existing.photoUri.isBlank()) {
                    cafeDao.upsert(existing.copy(photoUri = sample.photoUri))
                }
            }
        }
    }

    suspend fun syncFromCloud(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isCloudSyncEnabled()) {
            seedInitialDataIfEmpty()
            return@withContext Result.success(Unit)
        }
        try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection(COLLECTION_CAFES)
                .get()
                .await()
            val remoteList = snapshot.documents.mapNotNull { doc ->
                doc.data?.let { CafeEntity.fromFirestoreMap(it, doc.id) }
            }
            if (remoteList.isNotEmpty()) {
                cafeDao.upsertAll(remoteList)
            } else {
                seedInitialDataIfEmpty()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            seedInitialDataIfEmpty()
            Result.failure(
                Exception("Gagal sinkronisasi cloud (menampilkan data offline): ${e.localizedMessage ?: "Periksa koneksi."}")
            )
        }
    }

    suspend fun saveCafe(cafe: CafeEntity): Result<Unit> = withContext(Dispatchers.IO) {
        val updatedCafe = cafe.copy(updatedAt = System.currentTimeMillis())
        try {
            cafeDao.upsert(updatedCafe)
            if (isCloudSyncEnabled()) {
                try {
                    FirebaseFirestore.getInstance()
                        .collection(COLLECTION_CAFES)
                        .document(updatedCafe.id)
                        .set(updatedCafe.toFirestoreMap())
                        .await()
                } catch (_: Exception) {
                    // Tetap tersimpan di cache Room lokal meskipun offline
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan data kafe: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteCafe(cafeId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            cafeDao.deleteById(cafeId)
            if (isCloudSyncEnabled()) {
                try {
                    FirebaseFirestore.getInstance()
                        .collection(COLLECTION_CAFES)
                        .document(cafeId)
                        .delete()
                        .await()
                } catch (_: Exception) {
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus kafe: ${e.localizedMessage}"))
        }
    }

    companion object {
        private const val COLLECTION_CAFES = "cafes"
    }
}
