package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.local.StoreSettingsEntity
import com.example.ui.components.ProductImage
import com.example.ui.components.RatingChip
import com.example.ui.components.SavingsBadge
import com.example.ui.components.TrustBadgesGrid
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun ProductDetailScreen(
    product: ProductEntity,
    settings: StoreSettingsEntity,
    language: AppLanguage,
    strings: AppStrings,
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val images = product.imageUris.ifEmpty { listOf("drawable://img_powerpack_front") }
    val labels = product.imageLabels
    val pagerState = rememberPagerState(pageCount = { images.size })
    var zoomUri by remember { mutableStateOf<String?>(null) }

    // Pincode estimator state
    var pincode by remember { mutableStateOf("") }
    var pincodeResult by remember { mutableStateOf<String?>(null) }
    var pincodeError by remember { mutableStateOf<String?>(null) }

    // Interactive Backup Calculator state (default 384Wh for flagship 2S 60Ah)
    val effectiveWh = if (product.capacityWh > 0) product.capacityWh else 384
    var loadWattsText by remember { mutableStateOf("30") }
    val loadWatts = loadWattsText.toDoubleOrNull()?.coerceIn(1.0, 2000.0) ?: 30.0
    val usableWh = effectiveWh * 0.85
    val totalHours = usableWh / loadWatts
    val wholeHours = floor(totalHours).toInt()
    val minutes = ((totalHours - wholeHours) * 60.0).roundToInt().let {
        if (it == 60) 59 else it
    }

    // Safety tips accordion
    var safetyExpanded by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.EN) product.name else product.nameHi,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Swipeable Photo Gallery
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(275.dp)
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                ProductImage(
                                    uri = images[page],
                                    contentDescription = labels.getOrElse(page) { product.name },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { zoomUri = images[page] },
                                    contentScale = ContentScale.Crop
                                )
                            }
                            RatingChip(
                                rating = product.rating,
                                reviewCount = product.reviewCount,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            )
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .clip(CircleShape)
                                    .clickable { zoomUri = images[pagerState.currentPage] },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ZoomIn,
                                        contentDescription = stringResource(R.string.cd_zoom_image),
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${pagerState.currentPage + 1}/${images.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = Color.White
                                    )
                                }
                            }
                            val currentLabel = labels.getOrNull(pagerState.currentPage)
                            if (!currentLabel.isNullOrBlank()) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(10.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    color = CharcoalDark.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = currentLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(images.size) { index ->
                                val selected = pagerState.currentPage == index
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (selected) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) SolarGreen else Color(0xFFCBD5E1))
                                )
                            }
                        }
                    }
                }

                // Price, Stock, Title Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (product.isInStock) SolarGreenContainer else Color(0xFFFEF3C7)
                                ) {
                                    Text(
                                        text = if (product.isInStock) strings.inStock else strings.comingSoon,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (product.isInStock) SolarGreenDark else Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = product.dispatchNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = if (language == AppLanguage.EN) product.name else product.nameHi,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = formatInr(product.priceInr),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (product.mrpInr > product.priceInr) {
                                    Text(
                                        text = "MRP ${formatInr(product.mrpInr)}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            textDecoration = TextDecoration.LineThrough,
                                            fontFamily = JetBrainsMono
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 5.dp)
                                    )
                                }
                            }

                            if (product.savingsInr > 0 && !product.isComingSoon) {
                                SavingsBadge(product.savingsInr, product.discountPercent)
                            }

                            Text(
                                text = if (language == AppLanguage.EN) product.summary else product.summaryHi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Trust Badges
                item {
                    TrustBadgesGrid(
                        strings = strings,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Pincode Delivery Checker
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = SolarGreen)
                                Text(
                                    text = strings.deliveryCheckTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = pincode,
                                    onValueChange = {
                                        if (it.length <= 6 && it.all(Char::isDigit)) {
                                            pincode = it
                                            pincodeError = null
                                        }
                                    },
                                    placeholder = { Text(strings.pincodePlaceholder) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pincode_input")
                                )
                                Button(
                                    onClick = {
                                        if (pincode.length != 6) {
                                            pincodeError = "Enter a valid 6-digit Indian pincode"
                                            pincodeResult = null
                                        } else {
                                            pincodeError = null
                                            pincodeResult = when {
                                                pincode.startsWith("244") || pincode.startsWith("263") || pincode.startsWith("248") ->
                                                    "Express Dispatch from Kashipur: Estimated delivery in 1–3 working days!"
                                                pincode.startsWith("110") || pincode.startsWith("122") || pincode.startsWith("201") || pincode.startsWith("246") ->
                                                    "North India / NCR: Estimated delivery in 2–4 working days."
                                                else ->
                                                    "Pan-India Dispatch from Uttarakhand: Estimated delivery in 5–8 working days."
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("pincode_check_button")
                                ) {
                                    Text(strings.checkButton)
                                }
                            }
                            pincodeError?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            pincodeResult?.let {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                    Text(it, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = SuccessGreen)
                                }
                            }
                        }
                    }
                }

                // Complete Specifications Table
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = strings.specsTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                product.specs.forEachIndexed { idx, (key, value) ->
                                    val bg = if (idx % 2 == 0) SolarGreenSoftSurface else MaterialTheme.colorScheme.surface
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(bg)
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(0.95f)
                                        )
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1.35f)
                                        )
                                    }
                                    if (idx < product.specs.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Backup Time Calculator
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, SolarGreen.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SolarGreenContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Calculate, contentDescription = null, tint = SolarGreenDark)
                                }
                                Column {
                                    Text(
                                        text = strings.backupCalcTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Formula: (${effectiveWh}Wh × 0.85) ÷ Load Watts",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val presets = listOf(
                                    "10W LED Bulb" to "10",
                                    "15W Wi-Fi Router" to "15",
                                    "30W DC Fan" to "30",
                                    "50W LED TV" to "50",
                                    "80W Laptop" to "80"
                                )
                                items(presets) { (label, w) ->
                                    FilterChip(
                                        selected = loadWattsText == w,
                                        onClick = { loadWattsText = w },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = loadWattsText,
                                onValueChange = { input ->
                                    if (input.isEmpty() || input.all { it.isDigit() || it == '.' }) {
                                        loadWattsText = input.take(5)
                                    }
                                },
                                label = { Text(strings.loadWattsLabel) },
                                suffix = { Text("W", fontWeight = FontWeight.Bold) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("backup_watts_input")
                            )

                            Slider(
                                value = loadWatts.toFloat().coerceIn(5f, 200f),
                                onValueChange = { loadWattsText = it.roundToInt().toString() },
                                valueRange = 5f..200f,
                                colors = SliderDefaults.colors(
                                    thumbColor = AmberGold,
                                    activeTrackColor = SolarGreen
                                )
                            )

                            // Step-by-step output card
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CharcoalDark,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "ESTIMATED RUNTIME",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AmberGold
                                    )
                                    Text(
                                        text = "$wholeHours hrs $minutes min",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.testTag("backup_result_text")
                                    )
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "Step 1: %dWh × 0.85 usable = %.1fWh\nStep 2: %.1fWh ÷ %.0fW load = %.2f hrs",
                                            effectiveWh, usableWh, usableWh, loadWatts, totalHours
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    }
                }

                // Safety & Charging Tips Accordion
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { safetyExpanded = !safetyExpanded }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Security, contentDescription = null, tint = SolarGreen)
                                    Text(
                                        text = strings.safetyTipsTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Icon(
                                    imageVector = if (safetyExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null
                                )
                            }
                            AnimatedVisibility(visible = safetyExpanded) {
                                Column(
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SafetyTipRow("Use only a dedicated 7.3V CC/CV LiFePO4 charger (never 12V lead-acid chargers).")
                                    SafetyTipRow("Ensure proper ventilation and keep away from direct rainwater or extreme heat.")
                                    SafetyTipRow("Always keep battery terminals properly insulated to prevent accidental short circuits.")
                                    SafetyTipRow("Use thick gauge copper wire (14 AWG or thicker) for heavy continuous loads.")
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Action Buttons
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (product.isComingSoon) {
                        Button(
                            onClick = {
                                openWhatsApp(
                                    context,
                                    settings.whatsappNumber,
                                    "Namaste Urjavriksh! I am interested in:\n• ${product.name}\nPlease share booking timeline & final pricing."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.enquireWhatsApp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onAddToCart,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, SolarGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_add_cart_button")
                        ) {
                            Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.addToCart,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = onBuyNow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = CharcoalDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_buy_now_button")
                        ) {
                            Text(
                                text = strings.buyNow,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = {
                                openWhatsApp(
                                    context,
                                    settings.whatsappNumber,
                                    "Namaste Urjavriksh! I want to order:\n• ${product.name}\n• Price: ${formatInr(product.priceInr)}\nPlease confirm dispatch from Kashipur."
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WhatsAppGreen)
                                .testTag("detail_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Chat,
                                contentDescription = strings.orderOnWhatsApp,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Zoom Preview Dialog
    if (zoomUri != null) {
        Dialog(
            onDismissRequest = { zoomUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { zoomUri = null }
            ) {
                ProductImage(
                    uri = zoomUri.orEmpty(),
                    contentDescription = stringResource(R.string.cd_product_image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = { zoomUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SafetyTipRow(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Filled.BatteryChargingFull,
            contentDescription = null,
            tint = AmberGold,
            modifier = Modifier
                .size(16.dp)
                .padding(top = 2.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
