package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StoreSettingsEntity
import com.example.ui.components.ProductImage
import com.example.ui.components.QuantityStepper
import com.example.ui.components.copyToClipboard
import com.example.ui.components.formatInr
import com.example.ui.components.openWhatsApp
import com.example.ui.strings.AppLanguage
import com.example.ui.strings.AppStrings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SolarGreen
import com.example.ui.theme.SolarGreenContainer
import com.example.ui.theme.SolarGreenDark
import com.example.ui.theme.SolarGreenSoftSurface
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.CartEntry

@Composable
fun CartCheckoutScreen(
    cartEntries: List<CartEntry>,
    settings: StoreSettingsEntity,
    language: AppLanguage,
    strings: AppStrings,
    onUpdateQty: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onBrowseProducts: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val subtotal = cartEntries.sumOf { it.lineTotalInr }

    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var villageCity by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("Uttarakhand") }
    var paymentMethod by remember { mutableStateOf("UPI") }
    var formError by remember { mutableStateOf<String?>(null) }
    var orderSummaryPreview by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = strings.cartTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (cartEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(SolarGreenContainer.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = SolarGreenDark,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = strings.emptyCartTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.emptyCartSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onBrowseProducts,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGreen),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_cart_browse_button")
                    ) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.browseProducts, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cart Items
                items(cartEntries, key = { it.product.id }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductImage(
                                uri = entry.product.imageUris.firstOrNull().orEmpty(),
                                contentDescription = entry.product.name,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.EN) entry.product.name else entry.product.nameHi,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onRemoveItem(entry.product.id) },
                                        modifier = Modifier.testTag("remove_cart_${entry.product.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_remove_item),
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    QuantityStepper(
                                        quantity = entry.quantity,
                                        onDecrease = { onUpdateQty(entry.product.id, entry.quantity - 1) },
                                        onIncrease = { onUpdateQty(entry.product.id, entry.quantity + 1) }
                                    )
                                    Text(
                                        text = formatInr(entry.lineTotalInr),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = SolarGreen
                                    )
                                }
                            }
                        }
                    }
                }

                // Price Breakdown Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SolarGreenSoftSurface,
                        border = BorderStroke(1.dp, SolarGreen.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.subtotal, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatInr(subtotal),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = SolarGreenDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    strings.shippingNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SolarGreenDark
                                )
                            }
                            HorizontalDivider(color = SolarGreen.copy(alpha = 0.2f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    strings.grandTotal,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    formatInr(subtotal),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = SolarGreen
                                )
                            }
                        }
                    }
                }

                // Delivery Address Form
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.deliveryAddressTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it; formError = null },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                            )
                            OutlinedTextField(
                                value = mobile,
                                onValueChange = {
                                    if (it.length <= 10 && it.all(Char::isDigit)) {
                                        mobile = it
                                        formError = null
                                    }
                                },
                                label = { Text("Mobile Number *") },
                                prefix = { Text("+91 ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                            )
                            OutlinedTextField(
                                value = villageCity,
                                onValueChange = { villageCity = it; formError = null },
                                label = { Text("Village / City / Area *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("checkout_city_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = district,
                                    onValueChange = { district = it },
                                    label = { Text("District") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = pincode,
                                    onValueChange = {
                                        if (it.length <= 6 && it.all(Char::isDigit)) {
                                            pincode = it
                                            formError = null
                                        }
                                    },
                                    label = { Text("Pincode *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(0.85f).testTag("checkout_pincode_input")
                                )
                            }
                            OutlinedTextField(
                                value = stateName,
                                onValueChange = { stateName = it },
                                label = { Text("State") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            formError?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                // Payment Preference
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.paymentPrefTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            val options = listOf(
                                "UPI" to "UPI (${settings.upiId})",
                                "Bank Transfer" to "Bank Transfer (NEFT / IMPS)",
                                "Cash on Delivery Request" to "Cash on Delivery Request"
                            )
                            options.forEach { (key, label) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { paymentMethod = key }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = paymentMethod == key,
                                        onClick = { paymentMethod = key },
                                        colors = RadioButtonDefaults.colors(selectedColor = SolarGreen)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (paymentMethod == key) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Place Order Button
                item {
                    Button(
                        onClick = {
                            when {
                                fullName.isBlank() -> formError = "Please enter your full name."
                                mobile.length != 10 -> formError = "Please enter a valid 10-digit mobile number."
                                villageCity.isBlank() -> formError = "Please enter your village or city."
                                pincode.length != 6 -> formError = "Please enter a valid 6-digit pincode."
                                else -> {
                                    val itemsText = cartEntries.joinToString("\n") {
                                        "• ${it.product.name} × ${it.quantity} = ${formatInr(it.lineTotalInr)}"
                                    }
                                    val summary = buildString {
                                        appendLine("*NEW ORDER — URJAVRIKSH*")
                                        appendLine("Website: ${settings.website}")
                                        appendLine()
                                        appendLine("*Items:*")
                                        appendLine(itemsText)
                                        appendLine()
                                        appendLine("*Estimated Total:* ${formatInr(subtotal)}")
                                        appendLine("*Payment Preference:* $paymentMethod")
                                        if (paymentMethod == "UPI") {
                                            appendLine("*UPI ID:* ${settings.upiId}")
                                        }
                                        appendLine()
                                        appendLine("*Delivery Address:*")
                                        appendLine("Name: ${fullName.trim()}")
                                        appendLine("Mobile: +91 $mobile")
                                        appendLine("Village/City: ${villageCity.trim()}")
                                        if (district.isNotBlank()) appendLine("District: ${district.trim()}")
                                        appendLine("State: ${stateName.trim()} - $pincode")
                                        appendLine()
                                        append("Please confirm dispatch from Kashipur, Uttarakhand.")
                                    }
                                    orderSummaryPreview = summary
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("place_order_whatsapp_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${strings.placeOrderWhatsApp} • ${formatInr(subtotal)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Copy-Ready Order Summary Preview Dialog
    if (orderSummaryPreview != null) {
        val text = orderSummaryPreview.orEmpty()
        AlertDialog(
            onDismissRequest = { orderSummaryPreview = null },
            icon = {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = WhatsAppGreen)
            },
            title = {
                Text("Order Summary Ready", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Review, copy, or send directly to Urjavriksh on WhatsApp:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val launched = openWhatsApp(context, settings.whatsappNumber, text)
                        if (!launched) {
                            copyToClipboard(context, "Urjavriksh Order", text)
                            onShowMessage("WhatsApp not found — order summary copied!")
                        }
                        orderSummaryPreview = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                ) {
                    Text("Send on WhatsApp", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        copyToClipboard(context, "Urjavriksh Order", text)
                        onShowMessage("Order summary copied to clipboard!")
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy")
                }
            }
        )
    }
}
