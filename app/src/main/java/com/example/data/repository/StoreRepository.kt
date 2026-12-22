package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.local.SeedData
import com.example.data.local.StoreSettingsDao
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.WarrantyDao
import com.example.data.local.WarrantyRecordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class StoreRepository(
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val warrantyDao: WarrantyDao,
    private val settingsDao: StoreSettingsDao
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val products: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.getAllCartItems()
    val warranties: Flow<List<WarrantyRecordEntity>> = warrantyDao.getAllWarranties()
    val settings: Flow<StoreSettingsEntity> = settingsDao.observeSettings().map {
        it ?: StoreSettingsEntity()
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (productDao.count() == 0) {
            productDao.insertAll(SeedData.products)
        }
        if (warrantyDao.count() == 0) {
            warrantyDao.insertAll(SeedData.warranties)
        }
        if (settingsDao.getSettings() == null) {
            settingsDao.upsert(StoreSettingsEntity())
        }
    }

    suspend fun saveProduct(product: ProductEntity) = withContext(Dispatchers.IO) {
        productDao.upsert(product)
    }

    suspend fun addToCart(productId: String, delta: Int = 1) = withContext(Dispatchers.IO) {
        val existing = cartDao.getByProductId(productId)
        val newQty = (existing?.quantity ?: 0) + delta
        if (newQty <= 0) {
            cartDao.deleteByProductId(productId)
        } else {
            cartDao.upsert(CartItemEntity(productId = productId, quantity = newQty))
        }
    }

    suspend fun setCartQuantity(productId: String, quantity: Int) = withContext(Dispatchers.IO) {
        if (quantity <= 0) {
            cartDao.deleteByProductId(productId)
        } else {
            cartDao.upsert(CartItemEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun removeFromCart(productId: String) = withContext(Dispatchers.IO) {
        cartDao.deleteByProductId(productId)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        cartDao.clearAll()
    }

    suspend fun lookupWarranty(serial: String): WarrantyRecordEntity? = withContext(Dispatchers.IO) {
        warrantyDao.findBySerial(serial.trim().uppercase())
    }

    suspend fun saveWarranty(record: WarrantyRecordEntity) = withContext(Dispatchers.IO) {
        warrantyDao.upsert(record.copy(serialNumber = record.serialNumber.trim().uppercase()))
    }

    suspend fun deleteWarranty(serial: String) = withContext(Dispatchers.IO) {
        warrantyDao.deleteBySerial(serial)
    }

    suspend fun saveSettings(settings: StoreSettingsEntity) = withContext(Dispatchers.IO) {
        settingsDao.upsert(settings)
    }

    /**
     * Fetches warranty records from a published read-only Google Sheet CSV URL.
     * Expected header/columns (no customer phone numbers or private addresses):
     * serialNumber,modelName,status,manufacturingDate,saleDate,expiryDate,batchCode
     */
    suspend fun syncWarrantiesFromGoogleSheetCsv(url: String): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = url.trim()
                require(trimmed.startsWith("https://")) {
                    "Please enter a valid HTTPS Google Sheet CSV URL."
                }
                val request = Request.Builder().url(trimmed).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code} fetching sheet CSV")
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = parseWarrantyCsv(body)
                    if (parsed.isEmpty()) {
                        error("No valid rows found. Expected: serialNumber,modelName,status,mfgDate,saleDate,expiryDate,batchCode")
                    }
                    warrantyDao.insertAll(parsed)
                    val current = settingsDao.getSettings() ?: StoreSettingsEntity()
                    settingsDao.upsert(
                        current.copy(
                            googleSheetCsvUrl = trimmed,
                            lastSheetSyncText = "Synced ${parsed.size} records from Sheet"
                        )
                    )
                    parsed.size
                }
            }
        }

    private fun parseWarrantyCsv(csv: String): List<WarrantyRecordEntity> {
        val lines = csv.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.isEmpty()) return emptyList()
        val dataLines = if (lines.first().lowercase().contains("serial")) lines.drop(1) else lines
        return dataLines.mapNotNull { line ->
            val cols = line.split(",").map { it.trim().trim('"') }
            if (cols.size >= 6 && cols[0].isNotBlank()) {
                WarrantyRecordEntity(
                    serialNumber = cols[0].uppercase(),
                    modelName = cols.getOrElse(1) { "6.4V 60Ah 2S LiFePO4" },
                    status = cols.getOrElse(2) { "Active" }.ifBlank { "Active" },
                    manufacturingDate = cols.getOrElse(3) { "-" },
                    saleDate = cols.getOrElse(4) { "-" },
                    expiryDate = cols.getOrElse(5) { "-" },
                    batchCode = cols.getOrElse(6) { "SHEET-SYNC" }.ifBlank { "SHEET-SYNC" }
                )
            } else {
                null
            }
        }
    }
}
