package com.trailmate.srilanka

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.trailmate.srilanka.data.local.TripEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.NumberFormat
import java.util.Locale

private data class ToolkitPlace(val name: String, val lat: Double, val lon: Double)
private val toolkitPlaces = listOf(
    ToolkitPlace("Colombo", 6.9271, 79.8612), ToolkitPlace("Kandy", 7.2906, 80.6337),
    ToolkitPlace("Ella", 6.8721, 81.0466), ToolkitPlace("Sigiriya", 7.9570, 80.7603),
    ToolkitPlace("Galle", 6.0260, 80.2168), ToolkitPlace("Mirissa", 5.9483, 80.4716),
    ToolkitPlace("Nuwara Eliya", 6.9497, 80.7891), ToolkitPlace("Negombo", 7.2083, 79.8358)
)

@Composable
internal fun ToolkitScreen(trips: List<TripEntity>, journalCount: Int, savedCount: Int, currentCoordinates: Pair<Double, Double>?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf("Currency") }
    var amount by remember { mutableStateOf("100") }
    var currency by remember { mutableStateOf("USD") }
    var rateText by remember { mutableStateOf("Tap refresh to load the latest available rate.") }
    var rate by remember { mutableDoubleStateOf(0.0) }
    var rateLoading by remember { mutableStateOf(false) }
    var sourceText by remember { mutableStateOf("Hello, how are you?") }
    var translated by remember { mutableStateOf("") }
    var translating by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf("si") }
    var people by remember { mutableStateOf("4") }
    var expenses by remember { mutableStateOf("12000") }
    var expenseNote by remember { mutableStateOf("Trip expenses") }
    var chosenPlace by remember { mutableStateOf("Ella") }
    var envText by remember { mutableStateOf("Choose a destination and tap refresh for live UV, air-quality and sunrise/sunset data.") }
    var envLoading by remember { mutableStateOf(false) }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedTrip by remember { mutableStateOf<TripEntity?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val packingItems = listOf(
        "NIC / passport and booking details", "Phone and charger", "Power bank", "Water bottle",
        "Weather-appropriate clothes", "Comfortable shoes", "Personal medication / first aid",
        "Sunscreen and insect repellent", "Cash and bank card", "Reusable bag and toiletries"
    )
    val packedItems = remember { mutableStateMapOf<String, Boolean>() }

    fun loadRate() {
        rateLoading = true; rateText = "Loading exchange rate…"
        scope.launch {
            try {
                val json = withContext(Dispatchers.IO) { URL("https://open.er-api.com/v6/latest/${URLEncoder.encode(currency, "UTF-8")}").readText() }
                val root = JSONObject(json)
                val r = root.optJSONObject("rates")?.optDouble("LKR", 0.0) ?: 0.0
                if (root.optString("result") == "success" && r > 0) { rate = r; rateText = "1 $currency = ${"%.2f".format(r)} LKR · ${root.optString("time_last_update_utc", "Latest update")}" }
                else rateText = "Rate unavailable right now. Check your connection and retry."
            } catch (_: Exception) { rateText = "Could not load live rates. Check internet and retry." }
            rateLoading = false
        }
    }
    fun translate() {
        translating = true; translated = "Translating…"
        scope.launch {
            try {
                val q = URLEncoder.encode(sourceText, "UTF-8")
                val json = withContext(Dispatchers.IO) { URL("https://api.mymemory.translated.net/get?q=$q&langpair=en|$language").readText() }
                translated = JSONObject(json).optJSONObject("responseData")?.optString("translatedText").orEmpty().ifBlank { "No translation returned." }
            } catch (_: Exception) { translated = "Translation needs an internet connection. Try again." }
            translating = false
        }
    }
    fun loadEnvironment() {
        envLoading = true; envText = "Loading live environmental data…"
        scope.launch {
            try {
                val place = toolkitPlaces.find { it.name == chosenPlace }
                val latitude = if (chosenPlace == "Current location") currentCoordinates?.first else place?.lat
                val longitude = if (chosenPlace == "Current location") currentCoordinates?.second else place?.lon
                require(latitude != null && longitude != null) { "Location is not available" }
                val placeName = place?.name ?: "Current location"
                val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&daily=sunrise,sunset,uv_index_max&timezone=auto&forecast_days=1"
                val airUrl = "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$latitude&longitude=$longitude&current=us_aqi,european_aqi&timezone=auto"
                val conditions: String = withContext<String>(Dispatchers.IO) {
                    val forecast = JSONObject(URL(forecastUrl).readText())
                    val air = JSONObject(URL(airUrl).readText())
                    val daily = forecast.optJSONObject("daily")
                    val current = air.optJSONObject("current")
                    "Sunrise: ${daily?.optJSONArray("sunrise")?.optString(0) ?: "—"}\nSunset: ${daily?.optJSONArray("sunset")?.optString(0) ?: "—"}\nMaximum UV index today: ${daily?.optJSONArray("uv_index_max")?.optDouble(0, Double.NaN)?.let { if (it.isNaN()) "—" else "%.1f".format(it) } ?: "—"}\nUS Air Quality Index: ${current?.optInt("us_aqi", -1)?.let { if (it < 0) "—" else it.toString() } ?: "—"}\nEuropean AQI: ${current?.optInt("european_aqi", -1)?.let { if (it < 0) "—" else it.toString() } ?: "—"}"
                }
                envText = "$placeName\n$conditions\n\nForecast values can change; check local conditions before outdoor activities."
            } catch (_: Exception) { envText = "Live data could not be loaded. Check internet and retry. The app does not estimate missing values." }
            envLoading = false
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF1D493D), onPrimary = Color.White,
            secondary = Color(0xFF477565), onSecondary = Color.White,
            background = Color(0xFFF4F7F4), onBackground = Color(0xFF17251F),
            surface = Color.White, onSurface = Color(0xFF17251F),
            surfaceVariant = Color(0xFFE8EFEA), onSurfaceVariant = Color(0xFF526159),
            outline = Color(0xFF9AA69F)
        )
    ) {
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFFF4F7F4)), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column {
                Text("TRAILMATE TOOLKIT", color = Color(0xFF718078), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Travel smarter,\nexplore deeper.", color = Color(0xFF17251F), fontSize = 30.sp, lineHeight = 35.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(5.dp)); Text("Helpful tools for your Sri Lankan adventure.", color = Color(0xFF718078), fontSize = 13.sp)
            }
        }
        item { ToolCard("Currency converter", "Live exchange rates to LKR", Icons.Default.CurrencyExchange, expanded == "Currency", { expanded = if (expanded == "Currency") "" else "Currency" }) {
            OutlinedTextField(amount, { amount = it }, label = { Text("Amount in $currency") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("USD", "EUR", "GBP", "AUD", "INR", "JPY").forEach { c -> FilterChip(selected = currency == c, onClick = { currency = c }, label = { Text(c) }) } }
            Button(onClick = { loadRate() }, enabled = !rateLoading, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D493D))) { Text(if (rateLoading) "Loading…" else "Refresh live rate") }
            Text(rateText, color = Color(0xFF718078), fontSize = 12.sp)
            val result = amount.toDoubleOrNull()?.takeIf { it >= 0 }?.times(rate)
            Text("${result?.let { NumberFormat.getNumberInstance(Locale.US).format(it) } ?: "—"} LKR", color = Color(0xFF102D27), fontWeight = FontWeight.Bold, fontSize = 23.sp)
            Text("Rates are indicative; your bank or exchange provider may use a different rate.", color = Color(0xFF718078), fontSize = 10.sp)
        } }
        item { ToolCard("Phrase translator", "English → Sinhala / Tamil", Icons.Default.Translate, expanded == "Translate", { expanded = if (expanded == "Translate") "" else "Translate" }) {
            OutlinedTextField(sourceText, { sourceText = it }, label = { Text("English phrase") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip(language == "si", { language = "si" }, label = { Text("Sinhala") }); FilterChip(language == "ta", { language = "ta" }, label = { Text("Tamil") }) }
            Button(onClick = { translate() }, enabled = !translating, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D493D))) { Text(if (translating) "Translating…" else "Translate online") }
            Text(translated, color = Color(0xFF17251F), fontWeight = FontWeight.Medium)
            Text("Machine translations may be imperfect. For emergencies, show the phrase to a local speaker.", color = Color(0xFF718078), fontSize = 10.sp)
        } }
        item { ToolCard("Split group expenses", "Calculate each person's share", Icons.Default.Groups, expanded == "Expenses", { expanded = if (expanded == "Expenses") "" else "Expenses" }) {
            OutlinedTextField(expenseNote, { expenseNote = it }, label = { Text("Expense description") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(expenses, { expenses = it }, label = { Text("Total expenses (LKR)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(people, { people = it }, label = { Text("Number of people") }, modifier = Modifier.fillMaxWidth())
            val total = expenses.toDoubleOrNull(); val count = people.toIntOrNull()
            Text(if (total != null && total >= 0 && count != null && count > 0) "Each person pays: ${NumberFormat.getNumberInstance(Locale.US).format(total / count)} LKR" else "Enter a valid total and at least 1 person.", color = Color(0xFF1D493D), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedButton(onClick = { if (total != null && total >= 0 && count != null && count > 0) shareText(context, "$expenseNote\nTotal: LKR $total\nPeople: $count\nEach person: LKR ${"%.2f".format(total / count)}") }) { Text("Share expense summary") }
        } }
        item { ToolCard("Sunrise, sunset & UV / air quality", "Live destination conditions", Icons.Default.WbSunny, expanded == "Environment", { expanded = if (expanded == "Environment") "" else "Environment" }) {
            if (currentCoordinates != null) FilterChip(selected = chosenPlace == "Current location", onClick = { chosenPlace = "Current location" }, label = { Text("Current location GPS") })
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) { toolkitPlaces.take(4).forEach { p -> FilterChip(selected = chosenPlace == p.name, onClick = { chosenPlace = p.name }, label = { Text(p.name) }) } }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) { toolkitPlaces.drop(4).forEach { p -> FilterChip(selected = chosenPlace == p.name, onClick = { chosenPlace = p.name }, label = { Text(p.name) }) } }
            Button(onClick = { loadEnvironment() }, enabled = !envLoading, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D493D))) { Text(if (envLoading) "Loading…" else "Refresh live conditions") }
            Text(envText, color = Color(0xFF17251F), fontSize = 13.sp, lineHeight = 20.sp)
            Text("Use sunscreen and check local alerts; AQI and UV are guidance, not emergency warnings.", color = Color(0xFF718078), fontSize = 10.sp)
        } }
        item { ToolCard("Transport guide", "Choose the right way to travel", Icons.Default.Train, expanded == "Transport", { expanded = if (expanded == "Transport") "" else "Transport" }) {
            GuideLine("🚆 Train", "Scenic and affordable for Kandy, Ella, Nanu Oya and coastal routes. Reserve popular scenic journeys early.")
            GuideLine("🚌 Bus", "Wide coverage and often low-cost. Confirm the route and final departure locally.")
            GuideLine("🚕 Tuk-tuk / taxi", "Useful for short hops. Agree on the fare or use a reputable ride app before departure.")
            GuideLine("🚗 Private driver", "Useful for multi-stop trips and luggage. Agree on price, stops and waiting time in advance.")
            GuideLine("🛵 Scooter", "Only ride with the correct licence, helmet and insurance; check road and weather conditions.")
        } }
        item { ToolCard("Food & stay guide", "Local favourites by destination", Icons.Default.Restaurant, expanded == "Food", { expanded = if (expanded == "Food") "" else "Food" }) {
            GuideLine("Ella", "Try local rice and curry, hoppers and tea-country cafés. Guesthouses and small hotels are common near the town and trail access.")
            GuideLine("Kandy", "Look for Sri Lankan rice and curry, short eats and fresh juices. Choose stays with clear transport access if visiting the hills.")
            GuideLine("Galle / Mirissa", "Seafood and coastal cafés are common. Ask about the catch, allergens and food handling; compare beachside and town stays.")
            GuideLine("Sigiriya", "Local rice and curry and village-style meals are widely offered. Consider stays near the main road for easier transfers.")
            GuideLine("Before booking", "Check recent reviews, cancellation terms, exact location, safe transport, drinking-water access and allergy handling. These are planning tips, not live listings.")
        } }
        item { ToolCard("Accessibility & safety", "Plan for different mobility needs", Icons.Default.Accessible, expanded == "Access", { expanded = if (expanded == "Access") "" else "Access" }) {
            GuideLine("Before you go", "Contact the venue to confirm step-free entrance, lift, accessible toilet, parking and room layout. Photos may not show every barrier.")
            GuideLine("Outdoor trails", "Ask about gradient, stairs, surface, distance, handrails and accessible transport. Some mountain and heritage sites have uneven steps.")
            GuideLine("Travel safety", "Share your itinerary with someone you trust, carry water and charged phone, and check official weather / park notices.")
            GuideLine("Emergency", "Sri Lanka Police emergency hotline: 119. For ambulance/fire emergency assistance, verify the current local service details before travel.")
        } }
        item { ToolCard("Achievements", "Celebrate your travel progress", Icons.Default.EmojiEvents, expanded == "Achievements", { expanded = if (expanded == "Achievements") "" else "Achievements" }) {
            val achievements = listOf("First trip planned" to (trips.isNotEmpty()), "Trip planner · 3 trips" to (trips.size >= 3), "Memory keeper · 1 journal" to (journalCount >= 1), "Story collector · 5 memories" to (journalCount >= 5), "Destination saver · 3 saved" to (savedCount >= 3))
            achievements.forEach { (title, unlocked) -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) { Icon(if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock, null, tint = if (unlocked) Color(0xFF357A54) else Color(0xFF9AA69F)); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(title, color = Color(0xFF17251F), fontWeight = FontWeight.SemiBold); Text(if (unlocked) "Unlocked" else "Keep exploring to unlock", color = Color(0xFF718078), fontSize = 11.sp) } } }
        } }
        item { ToolCard("Smart packing checklist", "Tick items before leaving home", Icons.Default.Luggage, expanded == "Packing", { expanded = if (expanded == "Packing") "" else "Packing" }) {
            val packedCount = packingItems.count { packedItems[it] == true }
            LinearProgressIndicator(progress = { packedCount.toFloat() / packingItems.size }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF1D493D), trackColor = Color(0xFFE0E8E2))
            Text("$packedCount of ${packingItems.size} items packed", color = Color(0xFF1D493D), fontWeight = FontWeight.Bold)
            packingItems.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = packedItems[item] == true, onCheckedChange = { packedItems[item] = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF1D493D)))
                    Text(item, color = Color(0xFF17251F), fontSize = 13.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { packedItems.clear() }) { Text("Reset list") }
                Button(onClick = { shareText(context, "TrailMate packing checklist\n" + packingItems.joinToString("\n") { item -> "${if (packedItems[item] == true) "[x]" else "[ ]"} $item" }) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D493D))) { Text("Share checklist") }
            }
            Text("Checklist is a practical reminder, not a guarantee that every trip-specific item is included.", color = Color(0xFF718078), fontSize = 10.sp)
        } }
        item { ToolCard("Emergency quick card", "Keep key details easy to share", Icons.Default.HealthAndSafety, expanded == "Emergency", { expanded = if (expanded == "Emergency") "" else "Emergency" }) {
            GuideLine("Police emergency", "119 — Sri Lanka Police")
            GuideLine("Before hiking or driving", "Share your destination and expected return time with a trusted person. Keep your phone charged and carry water.")
            GuideLine("Medical help", "Use the local emergency service or nearest hospital when needed. Confirm current service details for your area before departure.")
            OutlinedButton(onClick = { shareText(context, "TrailMate emergency travel note\nDestination: $chosenPlace\nPolice emergency: 119\nPlease contact me / my trusted person if I miss my planned check-in.\nThis note does not share live GPS location.") }) { Text("Share emergency travel note") }
        } }
        item { ToolCard("Shareable trip pass + QR", "Share your itinerary with a travel buddy", Icons.Default.QrCode2, expanded == "Pass", { expanded = if (expanded == "Pass") "" else "Pass" }) {
            if (trips.isEmpty()) Text("Add a trip in My Trips to create a trip pass.", color = Color(0xFF718078))
            else {
                trips.forEach { trip ->
                    OutlinedButton(onClick = { selectedTrip = trip; val payload = "TrailMate trip pass\n${trip.title}\nDestination: ${trip.destination}\nDates: ${trip.startDate} to ${trip.endDate}\nBudget: LKR ${trip.budgetLkr}\nMade with TrailMate Sri Lanka"; qrBitmap = makeQr(payload) }, modifier = Modifier.fillMaxWidth()) { Text("Create pass · ${trip.title}") }
                }
                selectedTrip?.let { trip ->
                    qrBitmap?.let { Image(it.asImageBitmap(), null, Modifier.size(190.dp).align(Alignment.CenterHorizontally).background(Color.White).padding(8.dp)) }
                    Text("${trip.title} · ${trip.destination}\n${trip.startDate} → ${trip.endDate}\nBudget: LKR ${NumberFormat.getNumberInstance(Locale.US).format(trip.budgetLkr)}", color = Color(0xFF17251F))
                    Button(onClick = { shareText(context, "TrailMate trip pass\n${trip.title}\nDestination: ${trip.destination}\nDates: ${trip.startDate} to ${trip.endDate}\nBudget: LKR ${trip.budgetLkr}\nMade with TrailMate Sri Lanka") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D493D))) { Text("Share trip details") }
                    Text("The QR contains the trip text only; it is not a live booking or tracking link.", color = Color(0xFF718078), fontSize = 10.sp)
                }
            }
        } }
        item { Spacer(Modifier.height(10.dp)); Text("Travel well. Leave only footprints. 🌿", color = Color(0xFF718078), modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
    }
    }
}

@Composable private fun ToolCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, open: Boolean, onToggle: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            TextButton(onClick = onToggle, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(icon, null, tint = Color(0xFF1D493D), modifier = Modifier.size(29.dp)); Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) { Text(title, color = Color(0xFF17251F), fontSize = 16.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Color(0xFF718078), fontSize = 11.sp) }
                Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Color(0xFF1D493D))
            }
            if (open) { Spacer(Modifier.height(12.dp)); content() }
        }
    }
}

@Composable private fun GuideLine(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) { Text(title, color = Color(0xFF1D493D), fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(body, color = Color(0xFF526159), fontSize = 12.sp, lineHeight = 18.sp) }
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
    context.startActivity(Intent.createChooser(intent, "Share with"))
}

private fun makeQr(text: String): Bitmap? = runCatching {
    val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 420, 420)
    Bitmap.createBitmap(420, 420, Bitmap.Config.RGB_565).also { bitmap ->
        for (x in 0 until 420) for (y in 0 until 420) bitmap.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
    }
}.getOrNull()
