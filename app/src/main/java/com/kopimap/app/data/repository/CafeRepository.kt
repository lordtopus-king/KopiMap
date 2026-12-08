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
        val now = System.currentTimeMillis()
        val samples = listOf(
            // Medan (8 kafe)
            CafeEntity(
                id = "cafe-medan-1",
                name = "Macehat Coffee",
                category = "Roastery",
                address = "Jl. Karo No. 20, Petisah Tengah, Medan",
                latitude = 3.5897,
                longitude = 98.6642,
                openHours = "10:30 - 20:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.8f,
                hasWifi = true,
                description = "Roastery legendaris di Medan yang terkenal dengan Avocado Coffee Float dan pilihan single origin Sumatra.",
                photoUri = "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 10000
            ),
            CafeEntity(
                id = "cafe-medan-2",
                name = "Coffeenatics Medan",
                category = "Roastery",
                address = "Jl. Teuku Cik Ditiro No. 8K, Madras Hulu, Medan",
                latitude = 3.5806,
                longitude = 98.6728,
                openHours = "07:30 - 22:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.9f,
                hasWifi = true,
                description = "Specialty coffee roastery modern dengan manual brew presisi, ruang minimalis terang, dan menu brunch.",
                photoUri = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 20000
            ),
            CafeEntity(
                id = "cafe-medan-3",
                name = "The Thirty-Six (The 36)",
                category = "Co-Working",
                address = "Jl. Multatuli No. 36, Hamdan, Medan Maimun",
                latitude = 3.5772,
                longitude = 98.6789,
                openHours = "08:00 - 23:00",
                priceRange = "$$$ (> 50rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Kafe dua lantai bergaya industrial dengan meja kerja luas, banyak colokan listrik, dan Wi-Fi kencang.",
                photoUri = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 30000
            ),
            CafeEntity(
                id = "cafe-medan-4",
                name = "Kopi Ong Medan",
                category = "Coffee Shop",
                address = "Jl. Dr. Mansyur No. 39, Padang Bulan Selayang, Medan",
                latitude = 3.5678,
                longitude = 98.6531,
                openHours = "09:00 - 23:30",
                priceRange = "$ (< 25rb)",
                rating = 4.6f,
                hasWifi = true,
                description = "Tempat nongkrong favorit mahasiswa USU dengan kopi susu gula aren, area outdoor sejuk, dan harga ramah kantong.",
                photoUri = "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 40000
            ),
            CafeEntity(
                id = "cafe-medan-5",
                name = "Sosmed Cafe Abdullah Lubis",
                category = "Dessert Cafe",
                address = "Jl. Abdullah Lubis No. 8, Petisah Hulu, Medan",
                latitude = 3.5789,
                longitude = 98.6634,
                openHours = "11:00 - 22:30",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.5f,
                hasWifi = true,
                description = "Kafe tematik populer di Medan dengan aneka dessert, roti panggang kekinian, dan minuman cokelat serta kopi.",
                photoUri = "https://images.unsplash.com/photo-1445116572660-236099ec97a0?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 50000
            ),
            CafeEntity(
                id = "cafe-medan-6",
                name = "Habitat Coffee & Bakery",
                category = "Bakery & Cafe",
                address = "Jl. Abdullah Lubis No. 14, Medan Baru, Medan",
                latitude = 3.5781,
                longitude = 98.6641,
                openHours = "07:00 - 21:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.8f,
                hasWifi = true,
                description = "Artisan bakery dan coffee bar dengan croissant hangat setiap pagi, sourdough, serta latte lembut.",
                photoUri = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 60000
            ),
            CafeEntity(
                id = "cafe-medan-7",
                name = "Kopiloka Ring Road",
                category = "Co-Working",
                address = "Jl. Gagak Hitam Ring Road No. 88, Medan Sunggal",
                latitude = 3.5742,
                longitude = 98.6275,
                openHours = "08:00 - 23:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.6f,
                hasWifi = true,
                description = "Ruang kerja nyaman dengan ruang meeting privat, AC sejuk, dan menu espresso serta cold brew.",
                photoUri = "https://images.unsplash.com/photo-1521017432531-fbd92d768814?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 70000
            ),
            CafeEntity(
                id = "cafe-medan-8",
                name = "Kopi Tiam Kok Tong Pemuda",
                category = "Coffee Shop",
                address = "Jl. Pemuda No. 16, Aur, Medan Maimun",
                latitude = 3.5844,
                longitude = 98.6815,
                openHours = "07:00 - 21:00",
                priceRange = "$ (< 25rb)",
                rating = 4.7f,
                hasWifi = false,
                description = "Kedai kopi klasik khas Sumatra Utara dengan kopi hitam robusta pekat dan roti bakar srikaya.",
                photoUri = "https://images.unsplash.com/photo-1442512595331-e89e73853f31?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 80000
            ),

            // Lhokseumawe (8 kafe)
            CafeEntity(
                id = "cafe-lsm-1",
                name = "Station Coffee Premium",
                category = "Coffee Shop",
                address = "Jl. Merdeka Barat, Simpang Empat, Lhokseumawe",
                latitude = 5.1803,
                longitude = 97.1476,
                openHours = "07:00 - 00:00",
                priceRange = "$ (< 25rb)",
                rating = 4.8f,
                hasWifi = true,
                description = "Kafe ikonik pusat kota Lhokseumawe dengan kopi sanger espresso, area luas, dan suasana ramai malam hari.",
                photoUri = "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 90000
            ),
            CafeEntity(
                id = "cafe-lsm-2",
                name = "DR Kupi Lhokseumawe",
                category = "Coffee Shop",
                address = "Jl. Darussalam, Kampung Jawa Lama, Lhokseumawe",
                latitude = 5.1821,
                longitude = 97.1432,
                openHours = "07:30 - 23:30",
                priceRange = "$ (< 25rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Warkop modern favorit warga Lhokseumawe untuk menikmati sanger dingin, kopi tarik, dan mie Aceh.",
                photoUri = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 100000
            ),
            CafeEntity(
                id = "cafe-lsm-3",
                name = "Platinum Coffee Lhokseumawe",
                category = "Co-Working",
                address = "Jl. Merdeka Timur No. 24, Kuta Blang, Lhokseumawe",
                latitude = 5.1788,
                longitude = 97.1524,
                openHours = "08:00 - 23:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Kafe ber-AC nyaman untuk kerja remote dan diskusi kelompok dengan Wi-Fi stabil dan menu kopi Gayo.",
                photoUri = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 110000
            ),
            CafeEntity(
                id = "cafe-lsm-4",
                name = "Kopi Khop Ujong Blang",
                category = "Coffee Shop",
                address = "Jl. Pantai Ujong Blang, Banda Sakti, Lhokseumawe",
                latitude = 5.1912,
                longitude = 97.1468,
                openHours = "10:00 - 22:30",
                priceRange = "$ (< 25rb)",
                rating = 4.6f,
                hasWifi = false,
                description = "Kedai kopi pinggir pantai dengan angin laut sepoi-sepoi, menyajikan kopi khop khas Aceh dan kelapa muda.",
                photoUri = "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 120000
            ),
            CafeEntity(
                id = "cafe-lsm-5",
                name = "Sanger Roastery Lhokseumawe",
                category = "Roastery",
                address = "Jl. Pase No. 15, Keude Aceh, Lhokseumawe",
                latitude = 5.1840,
                longitude = 97.1501,
                openHours = "08:30 - 22:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.8f,
                hasWifi = true,
                description = "Micro-roastery lokal yang menyangrai biji Arabika Gayo segar untuk V60, Japanese iced coffee, dan espresso.",
                photoUri = "https://images.unsplash.com/photo-1442512595331-e89e73853f31?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 130000
            ),
            CafeEntity(
                id = "cafe-lsm-6",
                name = "Cunda Co-Working Coffee",
                category = "Co-Working",
                address = "Jl. Medan - Banda Aceh, Uteunkot, Muara Dua, Lhokseumawe",
                latitude = 5.1665,
                longitude = 97.1318,
                openHours = "08:00 - 23:00",
                priceRange = "$ (< 25rb)",
                rating = 4.5f,
                hasWifi = true,
                description = "Kafe dekat kawasan kampus dengan meja panjang, colokan lengkap, dan kopi susu aren ramah mahasiswa.",
                photoUri = "https://images.unsplash.com/photo-1521017432531-fbd92d768814?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 140000
            ),
            CafeEntity(
                id = "cafe-lsm-7",
                name = "Pesisir Bake & Brew",
                category = "Bakery & Cafe",
                address = "Jl. Iskandar Muda No. 9, Banda Sakti, Lhokseumawe",
                latitude = 5.1834,
                longitude = 97.1479,
                openHours = "07:30 - 21:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.6f,
                hasWifi = true,
                description = "Kafe roti dan pastry modern dengan pilihan Danish pastry, cinnamon roll, serta cappuccino.",
                photoUri = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 150000
            ),
            CafeEntity(
                id = "cafe-lsm-8",
                name = "Senja Waduk Dessert Cafe",
                category = "Dessert Cafe",
                address = "Jl. Lingkar Waduk Pusong, Banda Sakti, Lhokseumawe",
                latitude = 5.1755,
                longitude = 97.1419,
                openHours = "14:00 - 23:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Spot santai sore menghadap waduk dengan menu waffle, matcha latte, dan tiramisu dingin.",
                photoUri = "https://images.unsplash.com/photo-1445116572660-236099ec97a0?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 160000
            ),

            // Banda Aceh (8 kafe)
            CafeEntity(
                id = "cafe-bna-1",
                name = "Warkop Solong Ulee Kareng",
                category = "Coffee Shop",
                address = "Jl. T. Iskandar No. 13, Ulee Kareng, Banda Aceh",
                latitude = 5.5458,
                longitude = 95.3514,
                openHours = "06:30 - 23:00",
                priceRange = "$ (< 25rb)",
                rating = 4.9f,
                hasWifi = true,
                description = "Warung kopi paling ikonik di Banda Aceh sejak 1974 dengan racikan kopi saring Ulee Kareng yang harum dan khas.",
                photoUri = "https://images.unsplash.com/photo-1442512595331-e89e73853f31?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 170000
            ),
            CafeEntity(
                id = "cafe-bna-2",
                name = "Dhapu Kupi Simpang Surabaya",
                category = "Coffee Shop",
                address = "Jl. T. Hasan Dek, Simpang Surabaya, Banda Aceh",
                latitude = 5.5416,
                longitude = 95.3248,
                openHours = "07:00 - 00:00",
                priceRange = "$ (< 25rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Kafe luas bergaya modern-tradisional Aceh yang selalu ramai untuk ngopi sanger dan makan bersama.",
                photoUri = "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 180000
            ),
            CafeEntity(
                id = "cafe-bna-3",
                name = "Zakir Kupi Lampineung",
                category = "Co-Working",
                address = "Jl. T. Nyak Arief, Lampineung, Banda Aceh",
                latitude = 5.5632,
                longitude = 95.3447,
                openHours = "07:00 - 00:00",
                priceRange = "$ (< 25rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Spot favorit pekerja dan mahasiswa Banda Aceh dengan area indoor-outdoor lega, Wi-Fi cepat, dan sanger espresso.",
                photoUri = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 190000
            ),
            CafeEntity(
                id = "cafe-bna-4",
                name = "Kopi Gayo Specialty Roastery",
                category = "Roastery",
                address = "Jl. Teuku Umar No. 42, Setui, Banda Aceh",
                latitude = 5.5489,
                longitude = 95.3112,
                openHours = "08:00 - 22:00",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.9f,
                hasWifi = true,
                description = "Roastery khusus biji Arabika Gayo Wine, Honey, dan Natural dengan slow bar dan edukasi seduh manual.",
                photoUri = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 200000
            ),
            CafeEntity(
                id = "cafe-bna-5",
                name = "3in1 Coffee & Space Batoh",
                category = "Co-Working",
                address = "Jl. Dr. Mr. Mohd Hasan, Batoh, Banda Aceh",
                latitude = 5.5298,
                longitude = 95.3285,
                openHours = "08:00 - 23:30",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.6f,
                hasWifi = true,
                description = "Kafe estetik berkonsep ruang produktif dengan ruang ber-AC tenang, kopi susu signature, dan camilan hangat.",
                photoUri = "https://images.unsplash.com/photo-1521017432531-fbd92d768814?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 210000
            ),
            CafeEntity(
                id = "cafe-bna-6",
                name = "Kuta Raja Artisan Bakery & Cafe",
                category = "Bakery & Cafe",
                address = "Jl. T. Panglima Polem No. 55, Peunayong, Banda Aceh",
                latitude = 5.5579,
                longitude = 95.3218,
                openHours = "07:00 - 21:30",
                priceRange = "$$ (25rb - 50rb)",
                rating = 4.8f,
                hasWifi = true,
                description = "Bakery & kafe modern di pusat Peunayong dengan butter croissant, cheesecake, dan kopi Arabika Gayo.",
                photoUri = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 220000
            ),
            CafeEntity(
                id = "cafe-bna-7",
                name = "Canai Mamak & Dessert House",
                category = "Dessert Cafe",
                address = "Jl. T. Daud Beureueh No. 102, Kuta Alam, Banda Aceh",
                latitude = 5.5594,
                longitude = 95.3316,
                openHours = "10:00 - 23:00",
                priceRange = "$ (< 25rb)",
                rating = 4.6f,
                hasWifi = true,
                description = "Perpaduan roti canai manis, martabak mini, es krim kopi, dan teh tarik dingin khas Banda Aceh.",
                photoUri = "https://images.unsplash.com/photo-1445116572660-236099ec97a0?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 230000
            ),
            CafeEntity(
                id = "cafe-bna-8",
                name = "Rumoh Kupi Darussalam",
                category = "Coffee Shop",
                address = "Jl. T. Nyak Arief, Kopelma Darussalam, Banda Aceh",
                latitude = 5.5706,
                longitude = 95.3688,
                openHours = "07:30 - 23:30",
                priceRange = "$ (< 25rb)",
                rating = 4.7f,
                hasWifi = true,
                description = "Kafe favorit mahasiswa USK dan UIN Ar-Raniry dengan sanger Arabika, ruang diskusi, dan harga mahasiswa.",
                photoUri = "https://images.unsplash.com/photo-1511920170033-f8396924c348?auto=format&fit=crop&w=900&q=80",
                createdBy = "system@kopimap.app",
                updatedAt = now - 240000
            )
        )

        // Bersihkan sample lama Jakarta agar direktori fokus di Medan, Lhokseumawe & Banda Aceh
        (1..6).forEach { idx ->
            cafeDao.deleteById("cafe-sample-$idx")
        }

        // Masukkan kafe Medan, Lhokseumawe & Banda Aceh yang belum ada di database lokal
        val toInsert = samples.filter { cafeDao.getById(it.id) == null }
        if (toInsert.isNotEmpty()) {
            cafeDao.upsertAll(toInsert)
        }
    }

    suspend fun syncFromCloud(): Result<Unit> = withContext(Dispatchers.IO) {
        seedInitialDataIfEmpty()
        if (!isCloudSyncEnabled()) {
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
            }
            Result.success(Unit)
        } catch (e: Exception) {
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
