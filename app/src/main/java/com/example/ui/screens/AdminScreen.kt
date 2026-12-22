package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.WarrantyRecordEntity
import com.example.ui.components.ProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SolarGreen
import com.example.ui.theme.SolarGreenContainer
import com.example.ui.theme.SolarGreenDark

@Composable
fun AdminScreen(
    products: List<ProductEntity>,
    settings: StoreSettingsEntity,
    warranties: List<WarrantyRecordEntity>,
    sheetSyncInProgress: Boolean,
    onBack: () -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onSaveSettings: (StoreSettingsEntity) -> Unit,
    onSaveWarranty: (WarrantyRecordEntity) -> Unit,
    onDeleteWarranty: (String) -> Unit,
    onSyncSheet: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Surface(color = CharcoalDark) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Store Admin Panel",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Edit prices, photos, UPI, WhatsApp & warranties",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CharcoalDark,
                    contentColor = AmberGold
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Products", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Store Info", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Warranties", fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> AdminProductsTab(products = products, onEdit = { editingProduct = it })
            1 -> AdminStoreSettingsTab(
                settings = settings,
                syncing = sheetSyncInProgress,
                onSave = onSaveSettings,
                onSyncSheet = onSyncSheet
            )
            2 -> AdminWarrantiesTab(
                warranties = warranties,
                onAddWarranty = onSaveWarranty,
                onDeleteWarranty = onDeleteWarranty
            )
        }
    }

    editingProduct?.let { product ->
        EditProductDialog(
            product = product,
            onDismiss = { editingProduct = null },
            onSave = {
                onSaveProduct(it)
                editingProduct = null
            }
        )
    }
}

@Composable
private fun AdminProductsTab(
    products: List<ProductEntity>,
    onEdit: (ProductEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(products, key = { it.id }) { prod ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProductImage(
                        uri = prod.imageUris.firstOrNull().orEmpty(),
                        contentDescription = prod.name,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = prod.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 2
                        )
                        Text(
                            text = "${formatInr(prod.priceInr)}  (MRP ${formatInr(prod.mrpInr)})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = SolarGreen
                        )
                        Text(
                            text = "Status: ${prod.stockStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onEdit(prod) },
                        modifier = Modifier.testTag("admin_edit_${prod.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit product", tint = SolarGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProductDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var priceText by remember { mutableStateOf(product.priceInr.toString()) }
    var mrpText by remember { mutableStateOf(product.mrpInr.toString()) }
    var isInStock by remember { mutableStateOf(product.isInStock) }
    var isComingSoon by remember { mutableStateOf(product.isComingSoon) }
    var stockLabel by remember { mutableStateOf(product.stockStatus) }
    var primaryImageUri by remember { mutableStateOf(product.imageUris.firstOrNull().orEmpty()) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            primaryImageUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Product", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.name, style = MaterialTheme.typography.labelMedium, color = SolarGreen)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { if (it.all(Char::isDigit)) priceText = it },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mrpText,
                        onValueChange = { if (it.all(Char::isDigit)) mrpText = it },
                        label = { Text("MRP (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = primaryImageUri,
                    onValueChange = { primaryImageUri = it },
                    label = { Text("Primary Photo URL / URI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Photo from Gallery")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("In Stock", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isInStock,
                        onCheckedChange = {
                            isInStock = it
                            if (it) {
                                isComingSoon = false
                                stockLabel = "In Stock"
                            } else {
                                stockLabel = "Out of Stock"
                            }
                        }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Coming Soon / Enquiry", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isComingSoon,
                        onCheckedChange = {
                            isComingSoon = it
                            if (it) {
                                isInStock = false
                                stockLabel = "Coming Soon"
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newPrice = priceText.toIntOrNull()?.coerceAtLeast(1) ?: product.priceInr
                    val newMrp = mrpText.toIntOrNull()?.coerceAtLeast(newPrice) ?: product.mrpInr
                    val existingRest = product.imageUris.drop(1)
                    val updatedUris = listOf(primaryImageUri.trim().ifBlank { "drawable://img_powerpack_front" }) + existingRest
                    onSave(
                        product.copy(
                            priceInr = newPrice,
                            mrpInr = newMrp,
                            isInStock = isInStock,
                            isComingSoon = isComingSoon,
                            stockStatus = stockLabel,
                            imageUrisPipe = updatedUris.joinToString("||")
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = SolarGreen)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminStoreSettingsTab(
    settings: StoreSettingsEntity,
    syncing: Boolean,
    onSave: (StoreSettingsEntity) -> Unit,
    onSyncSheet: (String) -> Unit
) {
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsappNumber) }
    var phone by remember(settings) { mutableStateOf(settings.supportPhone) }
    var upi by remember(settings) { mutableStateOf(settings.upiId) }
    var website by remember(settings) { mutableStateOf(settings.website) }
    var sheetUrl by remember(settings) { mutableStateOf(settings.googleSheetCsvUrl) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Business & Ordering Details", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it },
                        label = { Text("WhatsApp Number (with 91)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Support Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = upi,
                        onValueChange = { upi = it },
                        label = { Text("UPI ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = website,
                        onValueChange = { website = it },
                        label = { Text("Website") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSave(
                                settings.copy(
                                    whatsappNumber = whatsapp.trim(),
                                    supportPhone = phone.trim(),
                                    upiId = upi.trim(),
                                    website = website.trim(),
                                    googleSheetCsvUrl = sheetUrl.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Store Info", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Google Sheet Warranty Sync (Read-Only CSV)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "Columns: serialNumber,modelName,status,manufacturingDate,saleDate,expiryDate,batchCode",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = sheetUrl,
                        onValueChange = { sheetUrl = it },
                        placeholder = { Text("https://docs.google.com/spreadsheets/.../pub?output=csv") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Last status: ${settings.lastSheetSyncText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarGreen
                    )
                    OutlinedButton(
                        onClick = { onSyncSheet(sheetUrl) },
                        enabled = !syncing && sheetUrl.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (syncing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync Warranties from Sheet", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminWarrantiesTab(
    warranties: List<WarrantyRecordEntity>,
    onAddWarranty: (WarrantyRecordEntity) -> Unit,
    onDeleteWarranty: (String) -> Unit
) {
    var serial by remember { mutableStateOf("UV-2S60-005") }
    var model by remember { mutableStateOf("6.4V 60Ah 2S LiFePO4") }
    var status by remember { mutableStateOf("Active") }
    var mfgDate by remember { mutableStateOf("20 Dec 2026") }
    var saleDate by remember { mutableStateOf("22 Dec 2026") }
    var expiryDate by remember { mutableStateOf("22 Dec 2027") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add Warranty Serial", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = serial,
                            onValueChange = { serial = it.uppercase() },
                            label = { Text("Serial No.") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = status,
                            onValueChange = { status = it },
                            label = { Text("Status") },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mfgDate,
                            onValueChange = { mfgDate = it },
                            label = { Text("Mfg") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = saleDate,
                            onValueChange = { saleDate = it },
                            label = { Text("Sale") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("Expiry") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            if (serial.isNotBlank()) {
                                onAddWarranty(
                                    WarrantyRecordEntity(
                                        serialNumber = serial.trim().uppercase(),
                                        modelName = model.trim(),
                                        status = status.trim().ifBlank { "Active" },
                                        manufacturingDate = mfgDate.trim(),
                                        saleDate = saleDate.trim(),
                                        expiryDate = expiryDate.trim(),
                                        batchCode = "KSP-ADMIN"
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add / Update Serial", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(warranties, key = { it.serialNumber }) { record ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = record.serialNumber,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = SolarGreenDark
                        )
                        Text(
                            text = "${record.modelName} • ${record.status}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Exp: ${record.expiryDate}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteWarranty(record.serialNumber) }) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete serial",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
