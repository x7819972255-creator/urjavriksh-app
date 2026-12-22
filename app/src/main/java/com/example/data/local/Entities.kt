package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ProductCategory(val key: String) {
    POWER_PACKS("POWER_PACKS"),
    SOLAR_BATTERIES("SOLAR_BATTERIES"),
    BMS_MODULES("BMS_MODULES"),
    CHARGERS_ACCESSORIES("CHARGERS_ACCESSORIES")
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameHi: String,
    val shortTag: String,
    val shortTagHi: String,
    val categoryKey: String,
    val priceInr: Int,
    val mrpInr: Int,
    val stockStatus: String,
    val isInStock: Boolean,
    val isComingSoon: Boolean,
    val isFeatured: Boolean,
    val rating: Float,
    val reviewCount: Int,
    val capacityWh: Int,
    val summary: String,
    val summaryHi: String,
    val imageUrisPipe: String, // Pipe-separated drawable://, content://, or https:// URIs
    val imageLabelsPipe: String,
    val specsJsonPipe: String, // "Key::Value||Key::Value"
    val dispatchNote: String
) {
    val imageUris: List<String>
        get() = imageUrisPipe.split("||").map { it.trim() }.filter { it.isNotEmpty() }

    val imageLabels: List<String>
        get() = imageLabelsPipe.split("||").map { it.trim() }.filter { it.isNotEmpty() }

    val specs: List<Pair<String, String>>
        get() = specsJsonPipe.split("||").mapNotNull { row ->
            val parts = row.split("::")
            if (parts.size == 2) parts[0].trim() to parts[1].trim() else null
        }

    val savingsInr: Int
        get() = (mrpInr - priceInr).coerceAtLeast(0)

    val discountPercent: Int
        get() = if (mrpInr > 0 && mrpInr > priceInr) {
            (((mrpInr - priceInr) * 100f) / mrpInr).toInt()
        } else 0

    val category: ProductCategory
        get() = ProductCategory.entries.find { it.key == categoryKey } ?: ProductCategory.POWER_PACKS
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "warranty_records")
data class WarrantyRecordEntity(
    @PrimaryKey val serialNumber: String,
    val modelName: String,
    val status: String, // "Active" or "Expired"
    val manufacturingDate: String,
    val saleDate: String,
    val expiryDate: String,
    val batchCode: String
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val brandName: String = "Urjavriksh",
    val website: String = "www.urjavriksh.com",
    val whatsappNumber: String = "919876543210",
    val supportPhone: String = "+91 98765 43210",
    val upiId: String = "urjavriksh@upi",
    val googleSheetCsvUrl: String = "",
    val lastSheetSyncText: String = "Using built-in sample registry",
    val dispatchLocation: String = "Kashipur, Udham Singh Nagar, Uttarakhand"
)
