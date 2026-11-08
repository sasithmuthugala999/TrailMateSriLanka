package com.trailmate.srilanka

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.trailmate.srilanka.data.local.*
import com.trailmate.srilanka.data.remote.WeatherApi
import com.trailmate.srilanka.data.repository.TrailMateRepository
import com.trailmate.srilanka.location.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Forest = Color(0xFF102D27)
private val Forest2 = Color(0xFF1D493D)
private val Mint = Color(0xFFD6F4A7)
private val Cream = Color(0xFFF6F4EC)
private val Ink = Color(0xFF17251F)
private val Muted = Color(0xFF718078)
private val Gold = Color(0xFFE7B96A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = TrailMateDatabase.get(applicationContext)
        val repo = TrailMateRepository(db.dao(), WeatherApi.create())
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = TrailMateViewModel(repo) as T
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Mint, background = Forest, surface = Forest2, onPrimary = Forest, onBackground = Cream, onSurface = Cream)) {
                val vm: TrailMateViewModel = viewModel(factory = factory)
                TrailMateApp(vm)
            }
        }
    }
}

class TrailMateViewModel(private val repo: TrailMateRepository) : ViewModel() {
    val trips = repo.trips.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val journal = repo.journal.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val favourites = repo.favourites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    var weatherText by mutableStateOf<String?>(null); private set
    var weatherLoading by mutableStateOf(false); private set
    var weatherError by mutableStateOf<String?>(null); private set
    var lastCoordinates by mutableStateOf<Pair<Double, Double>?>(null); private set
    var weatherPlace by mutableStateOf("Your location"); private set
    fun saveTrip(title: String, destination: String, start: String, end: String, budget: String, notes: String, editing: TripEntity? = null) {
        val safeTitle = title.trim(); val safeDestination = destination.trim(); val amount = budget.toDoubleOrNull()
        if (safeTitle.isBlank() || safeDestination.isBlank() || amount == null || amount < 0 || start.isBlank() || end.isBlank()) return
        viewModelScope.launch {
            val entity = TripEntity(id = editing?.id ?: 0, title = safeTitle, destination = safeDestination, startDate = start.trim(), endDate = end.trim(), budgetLkr = amount, notes = notes.trim(), createdAt = editing?.createdAt ?: System.currentTimeMillis())
            if (editing == null) repo.addTrip(entity) else repo.updateTrip(entity)
        }
    }
    fun deleteTrip(trip: TripEntity) = viewModelScope.launch { repo.deleteTrip(trip) }
    fun saveJournal(title: String, note: String, photoPath: String, coordinates: Pair<Double, Double>?) {
        if (title.isBlank() || note.isBlank()) return
        viewModelScope.launch { repo.addJournal(JournalEntity(title = title.trim(), note = note.trim(), photoPath = photoPath, latitude = coordinates?.first, longitude = coordinates?.second)) }
    }
    fun deleteJournal(entry: JournalEntity) = viewModelScope.launch { repo.deleteJournal(entry) }
    fun toggleFavourite(id: String, name: String) = viewModelScope.launch { repo.toggleFavourite(id, name) }
    fun loadWeather(coords: Pair<Double, Double>?, placeName: String = "Your location") {
        if (coords == null) { weatherError = "Allow location access and try again."; return }
        lastCoordinates = coords; weatherPlace = placeName; weatherLoading = true; weatherError = null
        viewModelScope.launch {
            try {
                val response = repo.getWeather(coords.first, coords.second).current
                weatherText = response?.let { "$placeName · ${weatherDescription(it.weather_code)} · ${it.temperature_2m ?: "—"}°C · Humidity ${it.relative_humidity_2m ?: "—"}% · Wind ${it.wind_speed_10m ?: "—"} km/h" } ?: "$placeName · Weather data unavailable"
            } catch (_: Exception) { weatherError = "Could not load live weather. Check your connection and retry." }
            finally { weatherLoading = false }
        }
    }
}

private fun weatherDescription(code: Int?): String = when (code) {
    0 -> "Clear sky"
    1, 2 -> "Mostly clear"
    3 -> "Cloudy"
    45, 48 -> "Misty"
    51, 53, 55, 56, 57 -> "Drizzle"
    61, 63, 65, 66, 67 -> "Rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95, 96, 99 -> "Thunderstorm"
    null -> "Current conditions"
    else -> "Variable conditions"
}

private data class Destination(val id: String, val name: String, val region: String, val tag: String, val image: String, val description: String, val latitude: Double, val longitude: Double)
private val destinations = listOf(
    Destination("ella", "Ella Highlands", "Badulla District", "MOUNTAIN ESCAPE", "https://images.unsplash.com/photo-1722673185864-561d25eebfea?auto=format&fit=crop&w=1200&q=85", "Tea-covered hills, scenic hikes and slow mornings.", 6.8721, 81.0466),
    Destination("sigiriya", "Sigiriya Rock", "Central Province", "CULTURE & HISTORY", "https://images.unsplash.com/photo-1588598198321-9735fd5d4c7b?w=1200&q=85", "Ancient wonder rising above a lush green landscape.", 7.9570, 80.7603),
    Destination("mirissa", "Mirissa Coast", "Southern Province", "OCEAN RESET", "https://images.unsplash.com/photo-1734279135136-dcaca9fdffaf?auto=format&fit=crop&w=1200&q=85", "Golden beaches, turquoise water and sunset walks.", 5.9483, 80.4716),
    Destination("horton", "Horton Plains", "Nuwara Eliya", "WILD & FREE", "https://images.unsplash.com/photo-1472396961693-142e6e269027?w=1200&q=85", "Misty trails and extraordinary highland views.", 6.8020, 80.8020),
    Destination("galle", "Galle Fort", "Southern Province", "SLOW TRAVEL", "https://images.unsplash.com/photo-1704797390325-b057758d8c3d?auto=format&fit=crop&w=1200&q=85", "Colonial lanes, little cafés and ocean-side sunsets.", 6.0260, 80.2168),
    Destination("kandy", "Kandy Lake", "Central Province", "CITY & CULTURE", "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=85", "Lake-side strolls, heritage and hill-country culture.", 7.2906, 80.6337),
    Destination("negombo", "Negombo Lagoon", "Western Province", "COASTAL ESCAPE", "https://images.unsplash.com/photo-1519046904884-53103b34b206?w=1200&q=85", "Lagoon views, fishing boats and breezy coastal sunsets.", 7.2083, 79.8358)
)
private fun distanceKm(from: Pair<Double, Double>, to: Destination): Double {
    val earth = 6371.0
    val dLat = Math.toRadians(to.latitude - from.first)
    val dLon = Math.toRadians(to.longitude - from.second)
    val a = kotlin.math.sin(dLat / 2).let { it * it } + kotlin.math.cos(Math.toRadians(from.first)) * kotlin.math.cos(Math.toRadians(to.latitude)) * kotlin.math.sin(dLon / 2).let { it * it }
    return earth * 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1 - a).coerceAtLeast(0.0)))
}

@Composable
private fun TrailMateApp(vm: TrailMateViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authStore = remember { AuthStore(context) }
    var signedIn by remember { mutableStateOf(authStore.isSignedIn()) }
    val trips by vm.trips.collectAsState(); val journal by vm.journal.collectAsState(); val favourites by vm.favourites.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var splashVisible by remember { mutableStateOf(true) }
    LaunchedEffect(signedIn) { if (signedIn) { splashVisible = true; delay(1900); splashVisible = false } }
    var showTripDialog by remember { mutableStateOf(false) }
    var showJournalDialog by remember { mutableStateOf(false) }
    var editingTrip by remember { mutableStateOf<TripEntity?>(null) }
    var activeDestination by remember { mutableStateOf<Destination?>(null) }
    var currentCoordinates by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var cameraBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var journalTitle by remember { mutableStateOf("") }; var journalNote by remember { mutableStateOf("") }
    var permissionMessage by remember { mutableStateOf<String?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        cameraBitmap = bitmap
        if (bitmap != null) showJournalDialog = true
    }
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true || result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val coords = LocationHelper(context).currentCoordinates()
                currentCoordinates = coords
                if (coords == null) permissionMessage = "Your device did not return a GPS position. Turn on Location services, check that the emulator has a simulated location, then tap Find again."
                else vm.loadWeather(coords)
            }
        } else permissionMessage = "Location permission was not granted. Allow location access in app settings to use nearby places and live weather."
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) cameraLauncher.launch(null) else permissionMessage = "Camera permission was denied. You can still use the rest of TrailMate."
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun requestLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) scope.launch {
            val coords = LocationHelper(context).currentCoordinates()
            currentCoordinates = coords
            if (coords == null) permissionMessage = "Your device did not return a GPS position. Turn on Location services, check that the emulator has a simulated location, then tap Find again."
            else vm.loadWeather(coords)
        } else locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    if (!signedIn) AuthScreen(store = authStore, onSuccess = { signedIn = true }) else if (splashVisible) SplashScreen() else Scaffold(containerColor = Cream, bottomBar = {
        NavigationBar(containerColor = Forest, contentColor = Mint, tonalElevation = 0.dp) {
            val tabs = listOf("Discover" to Icons.Default.Home, "Explore" to Icons.Default.Explore, "My Trips" to Icons.Default.FlightTakeoff, "Journal" to Icons.Default.MenuBook, "Toolkit" to Icons.Default.Terrain, "Profile" to Icons.Default.PersonOutline)
            tabs.forEachIndexed { index, pair -> NavigationBarItem(selected = selectedTab == index, onClick = { selectedTab = index; activeDestination = null }, icon = { Icon(pair.second, contentDescription = pair.first) }, label = { Text(pair.first, fontSize = 10.sp, maxLines = 1) }, colors = androidx.compose.material3.NavigationBarItemDefaults.colors(selectedIconColor = Mint, selectedTextColor = Mint, indicatorColor = Forest2, unselectedIconColor = Color(0xFF9DB0A6), unselectedTextColor = Color(0xFF9DB0A6))) }
        }
    }, floatingActionButton = {
        if (selectedTab == 2 || selectedTab == 3) FloatingActionButton(onClick = { if (selectedTab == 2) { editingTrip = null; showTripDialog = true } else { cameraBitmap = null; cameraPermission.launch(Manifest.permission.CAMERA) } }, containerColor = Mint, contentColor = Forest, shape = CircleShape) { Icon(Icons.Default.Add, contentDescription = "Add") }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            AnimatedContent(targetState = selectedTab to activeDestination, transitionSpec = { (fadeIn(tween(220)) + slideInHorizontally { it / 12 }) togetherWith (fadeOut(tween(150)) + slideOutHorizontally { -it / 12 }) }, label = "screen-transition") { (tab, destination) ->
                when {
                    destination != null -> DestinationDetail(destination, isSaved = favourites.any { it.destinationId == destination.id }, weatherText = if (vm.weatherPlace == destination.name) vm.weatherText else null, weatherLoading = vm.weatherLoading && vm.weatherPlace == destination.name, weatherError = if (vm.weatherPlace == destination.name) vm.weatherError else null, onBack = { activeDestination = null }, onFavourite = { vm.toggleFavourite(destination.id, destination.name) }, onPlan = { editingTrip = null; showTripDialog = true }, onWeather = { vm.loadWeather(destination.latitude to destination.longitude, destination.name) })
                    tab == 0 -> DiscoverScreen(onDestination = { activeDestination = it }, tripsCount = trips.size, journalCount = journal.size, onPlan = { editingTrip = null; showTripDialog = true }, weatherText = if (vm.weatherPlace == "Your location") vm.weatherText else null, weatherLoading = vm.weatherLoading && vm.weatherPlace == "Your location", weatherError = if (vm.weatherPlace == "Your location") vm.weatherError else null, onWeather = { requestLocation() }, coordinates = currentCoordinates, onLocation = { requestLocation() })
                    tab == 1 -> ExploreScreen(onDestination = { activeDestination = it }, onLocation = { requestLocation() }, coordinates = currentCoordinates, weatherText = if (vm.weatherPlace == "Your location") vm.weatherText else null, weatherLoading = vm.weatherLoading && vm.weatherPlace == "Your location", weatherError = if (vm.weatherPlace == "Your location") vm.weatherError else null)
                    tab == 2 -> TripsScreen(trips = trips, onAdd = { editingTrip = null; showTripDialog = true }, onEdit = { editingTrip = it; showTripDialog = true }, onDelete = { trip -> TripReminderScheduler.cancel(context, trip.title); vm.deleteTrip(trip) })
                    tab == 3 -> JournalScreen(entries = journal, onAdd = { cameraBitmap = null; cameraPermission.launch(Manifest.permission.CAMERA) }, onDelete = vm::deleteJournal)
                    tab == 4 -> ToolkitScreen(trips = trips, journalCount = journal.size, savedCount = favourites.size, currentCoordinates = currentCoordinates)
                    else -> ProfileScreen(tripsCount = trips.size, journalCount = journal.size, savedCount = favourites.size, displayName = authStore.displayName(), email = authStore.email(), onSignOut = { authStore.signOut(); signedIn = false })
                }
            }
        }
    }
    if (showTripDialog) TripDialog(existing = editingTrip, onDismiss = { showTripDialog = false }, onSave = { title, dest, start, end, budget, notes ->
        editingTrip?.let { old -> if (old.title != title) TripReminderScheduler.cancel(context, old.title) }
        vm.saveTrip(title, dest, start, end, budget, notes, editingTrip)
        TripReminderScheduler.schedule(context, title, dest, start)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        showTripDialog = false
    })
    if (showJournalDialog) JournalDialog(bitmap = cameraBitmap, title = journalTitle, note = journalNote, onTitle = { journalTitle = it }, onNote = { journalNote = it }, onDismiss = { showJournalDialog = false }, onSave = {
        val path = cameraBitmap?.let { bitmap -> runCatching { val file = java.io.File(context.filesDir, "journal_${System.currentTimeMillis()}.jpg"); file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, it) }; file.absolutePath }.getOrDefault("") } ?: ""
        vm.saveJournal(journalTitle, journalNote, path, currentCoordinates); journalTitle = ""; journalNote = ""; cameraBitmap = null; showJournalDialog = false
    }, onLocation = { requestLocation() })
    permissionMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { permissionMessage = null },
            title = { Text("Location / permission notice", color = Ink) },
            text = { Text(message, color = Ink) },
            confirmButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        val intent = if (message.contains("permission", ignoreCase = true))
                            android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${context.packageName}"))
                        else android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                        runCatching { context.startActivity(intent) }
                        permissionMessage = null
                    }) { Text("Open settings", color = Forest2) }
                    TextButton(onClick = { permissionMessage = null }) { Text("Close", color = Forest2) }
                }
            },
            containerColor = Cream
        )
    }
}

@Composable private fun DiscoverScreen(onDestination: (Destination) -> Unit, tripsCount: Int, journalCount: Int, onPlan: () -> Unit, weatherText: String?, weatherLoading: Boolean, weatherError: String?, onWeather: () -> Unit, coordinates: Pair<Double, Double>?, onLocation: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Cream)) {
        // Pinned cinematic background: it stays behind the scrolling home feed instead of sitting in a card.
        AsyncImage("https://images.unsplash.com/photo-1722673185864-561d25eebfea?auto=format&fit=crop&w=1200&q=85", null,
            Modifier.fillMaxWidth().height(455.dp).align(Alignment.TopCenter), contentScale = ContentScale.Crop)
        YouTubeNatureBackground(Modifier.fillMaxWidth().height(455.dp).align(Alignment.TopCenter))
        AnimatedForestOverlay(Modifier.fillMaxWidth().height(455.dp).align(Alignment.TopCenter))
        Box(Modifier.fillMaxWidth().height(455.dp).align(Alignment.TopCenter).background(Brush.verticalGradient(listOf(Color(0x55081D18), Color(0x99081D18), Color(0xFFF6F4EC)))))
        LazyColumn(contentPadding = PaddingValues(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            item { Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = Mint, modifier = Modifier.size(44.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Explore, null, tint = Forest, modifier = Modifier.size(27.dp)) } }
                    Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text("TRAILMATE", color = Color.White, fontWeight = FontWeight.Black, letterSpacing = 2.sp, fontSize = 16.sp); Text("SRI LANKA", color = Color(0xFFD6E9DD), letterSpacing = 3.sp, fontSize = 9.sp) }
                    Surface(color = Color(0xAA102D27), shape = CircleShape) { Text("✦  YOUR GUIDE", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Mint, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                }
                Spacer(Modifier.height(28.dp)); Text("Find your\nkind of escape.", color = Color.White, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                Spacer(Modifier.height(8.dp)); Text("Little roads. Big memories. All across Sri Lanka.", color = Color(0xFFE4EEE7), fontSize = 13.sp)
                Spacer(Modifier.height(13.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Surface(color = Color(0xAA102D27), shape = RoundedCornerShape(50.dp)) { Row(Modifier.padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) { Surface(color = Mint, shape = CircleShape, modifier = Modifier.size(6.dp)) {}; Spacer(Modifier.width(7.dp)); Text("SRI LANKA · LIVE NATURE FILM", color = Color.White, fontSize = 9.sp, letterSpacing = .7.sp, fontWeight = FontWeight.Bold) } } }
            } }
            item { Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Made for your next story", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Curated escapes for every mood", color = Muted, fontSize = 12.sp) }; Text("VIEW ALL  ↗", color = Forest2, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onDestination(destinations[0]) }) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) { items(destinations) { destination -> DestinationCard(destination, onClick = { onDestination(destination) }, compact = true) } }
            } }
            item { Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Your travel dashboard", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { StatCard("MY TRIPS", tripsCount.toString(), Icons.Default.FlightTakeoff, Modifier.weight(1f)); StatCard("MEMORIES", journalCount.toString(), Icons.Default.CameraAlt, Modifier.weight(1f)) }
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Forest), modifier = Modifier.fillMaxWidth().clickable { onPlan() }) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Surface(color = Forest2, shape = RoundedCornerShape(15.dp), modifier = Modifier.size(48.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.FlightTakeoff, null, tint = Mint) } }; Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text("Build your next trip", color = Cream, fontWeight = FontWeight.Bold); Text("Dates, destinations and budget — all in one place", color = Color(0xFFB7C8BD), fontSize = 11.sp) }; Icon(Icons.Default.Add, null, tint = Mint) }
                }
            } }
            item { NearbyPlaces(coordinates = coordinates, onLocation = onLocation, onDestination = onDestination) }
            item { WeatherCard(weatherText, weatherLoading, weatherError, onWeather, Modifier.padding(horizontal = 20.dp)) }
            item { PremiumFeaturePanel() }
        }
    }
}

@Composable private fun YouTubeNatureBackground(modifier: Modifier = Modifier) {
    AndroidView(modifier = modifier, factory = { ctx ->
        WebView(ctx).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            val html = """<!doctype html><html><head><meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1"><style>html,body{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:#102d27}iframe{position:absolute;top:50%;left:50%;width:177.78vh;height:100vh;min-width:100%;min-height:56.25vw;transform:translate(-50%,-50%);border:0;pointer-events:none}</style></head><body><iframe src="https://www.youtube-nocookie.com/embed/IPpiw_LWDBA?autoplay=1&mute=1&controls=0&loop=1&playlist=IPpiw_LWDBA&playsinline=1&rel=0&modestbranding=1&iv_load_policy=3&disablekb=1" title="Sri Lanka nature background" allow="autoplay; encrypted-media; picture-in-picture" referrerpolicy="strict-origin-when-cross-origin"></iframe></body></html>"""
            loadDataWithBaseURL("https://www.youtube-nocookie.com", html, "text/html", "UTF-8", null)
        }
    }, update = { })
}

@Composable private fun PremiumFeaturePanel() {
    Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp), colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("MADE FOR THE WAY YOU TRAVEL", color = Mint, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Text("Every trip deserves a story.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Save favourite places, plan your budget, check destination weather and capture memories with GPS context.", color = Color(0xFFD1DED5), fontSize = 12.sp, lineHeight = 19.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { InfoChip("Offline trips"); InfoChip("Live weather"); InfoChip("Travel journal") }
        }
    }
}

@Composable private fun HeroImage(onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(26.dp)).clickable(onClick = onClick)) {
        AsyncImage("https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=1300", null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD071B16)))))
        Surface(color = Mint.copy(alpha = .95f), shape = RoundedCornerShape(50.dp), modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) { Text("✦  EDITOR'S PICK", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
        Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) { Text("THE HIGHLANDS ARE CALLING", color = Mint, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(5.dp)); Text("Ella, but make it\nunforgettable.", color = Color.White, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(12.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocationOn, null, tint = Mint, modifier = Modifier.size(15.dp)); Text("Badulla District  ·  3–4 days", color = Color.White, fontSize = 12.sp); Spacer(Modifier.weight(1f)); Surface(color = Mint, shape = CircleShape) { Icon(Icons.Default.Explore, null, tint = Forest, modifier = Modifier.padding(11.dp).size(20.dp)) } } }
    }
}

@Composable private fun DestinationCard(destination: Destination, onClick: () -> Unit, compact: Boolean = false) {
    val width = if (compact) 220.dp else 300.dp
    Card(modifier = Modifier.width(width).animateContentSize().clickable(onClick = onClick), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column {
            Box(Modifier.fillMaxWidth().height(if (compact) 142.dp else 190.dp)) {
                AsyncImage(destination.image, destination.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x55000000)))))
                Surface(color = Color(0xEFFFFFFF), shape = RoundedCornerShape(50.dp), modifier = Modifier.align(Alignment.TopStart).padding(10.dp)) { Text(destination.tag, Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = Forest2, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp) }
            }
            Column(Modifier.padding(14.dp)) { Text(destination.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp); Spacer(Modifier.height(4.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocationOn, null, tint = Forest2, modifier = Modifier.size(13.dp)); Text(destination.region, color = Muted, fontSize = 11.sp) }; Spacer(Modifier.height(7.dp)); Text(destination.description, color = Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable private fun ExploreScreen(onDestination: (Destination) -> Unit, onLocation: () -> Unit, coordinates: Pair<Double, Double>?, weatherText: String?, weatherLoading: Boolean, weatherError: String?) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Header("Explore Sri Lanka", "Find your next place to pause.") }
        item { Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(24.dp)) { Column(Modifier.padding(20.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.MyLocation, null, tint = Mint); Spacer(Modifier.width(9.dp)); Text("YOUR LOCATION", color = Mint, fontSize = 11.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold) }; Spacer(Modifier.height(12.dp)); Text(if (coordinates == null) "Discover places around you" else "Coordinates captured ✓", color = Cream, fontWeight = FontWeight.Bold, fontSize = 19.sp); Text(if (coordinates == null) "Allow location access to add GPS context and fetch live local weather." else "${coordinates.first}, ${coordinates.second}", color = Color(0xFFB9C9C0), fontSize = 12.sp); Spacer(Modifier.height(15.dp)); Button(onClick = onLocation, colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Forest)) { Icon(Icons.Default.MyLocation, null, modifier = Modifier.size(17.dp)); Spacer(Modifier.width(7.dp)); Text("Use my location") }; WeatherCard(weatherText, weatherLoading, weatherError, onLocation) } } }
        item { NearbyPlaces(coordinates = coordinates, onLocation = onLocation, onDestination = onDestination) }
        item { Text("Explore by mood", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
        items(destinations) { DestinationCard(it, onClick = { onDestination(it) }) }
    }
}

@Composable private fun DestinationDetail(destination: Destination, isSaved: Boolean, weatherText: String?, weatherLoading: Boolean, weatherError: String?, onBack: () -> Unit, onFavourite: () -> Unit, onPlan: () -> Unit, onWeather: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 30.dp)) {
        item { Box(Modifier.fillMaxWidth().height(340.dp)) { AsyncImage(destination.image, destination.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop); Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent, Color(0xDD071B16))))); Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Surface(color = Color(0xBB102D27), shape = CircleShape, modifier = Modifier.clickable(onClick = onBack)) { Text("‹", Modifier.padding(horizontal = 17.dp, vertical = 6.dp), color = Color.White, fontSize = 30.sp) }; Spacer(Modifier.weight(1f)); Surface(color = Color(0xBB102D27), shape = CircleShape, modifier = Modifier.clickable(onClick = onFavourite)) { Icon(if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (isSaved) Color(0xFFFF8C82) else Color.White, modifier = Modifier.padding(12.dp)) } }; Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) { Text(destination.tag, color = Mint, letterSpacing = 2.sp, fontWeight = FontWeight.Bold, fontSize = 10.sp); Text(destination.name, color = Color.White, fontSize = 33.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.LocationOn, null, tint = Mint, modifier = Modifier.size(15.dp)); Text(destination.region, color = Color.White, fontSize = 13.sp) } } } }
        item { Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) { Text("Your next chapter starts here", color = Ink, fontWeight = FontWeight.Bold, fontSize = 22.sp); Text(destination.description + " Plan a visit that fits your pace, save this place for later, and keep your memories together in TrailMate.", color = Muted, fontSize = 14.sp, lineHeight = 22.sp); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { InfoChip("✦  Local discovery"); InfoChip("⌁  Flexible plans") }; Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EFE5)), shape = RoundedCornerShape(20.dp)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Terrain, null, tint = Forest2, modifier = Modifier.size(28.dp)); Spacer(Modifier.width(12.dp)); Column { Text("Travel thoughtfully", color = Ink, fontWeight = FontWeight.Bold); Text("Check weather and local conditions before heading out.", color = Muted, fontSize = 12.sp) } } }; Button(onClick = onPlan, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Forest), shape = RoundedCornerShape(15.dp)) { Icon(Icons.Default.FlightTakeoff, null); Spacer(Modifier.width(8.dp)); Text("Plan a trip here", fontWeight = FontWeight.Bold) }; TextButton(onClick = onWeather, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.WbSunny, null); Spacer(Modifier.width(7.dp)); Text("Check live weather for ${destination.name}") }; WeatherCard(weatherText, weatherLoading, weatherError, onWeather) } }
    }
}

@Composable private fun TripsScreen(trips: List<TripEntity>, onAdd: () -> Unit, onEdit: (TripEntity) -> Unit, onDelete: (TripEntity) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Header("My trips", "Your plans, saved on your device.") }
        item { Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(22.dp)) { Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("YOUR NEXT ADVENTURE", color = Mint, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold); Text("Make room for wonder.", color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Trips remain available offline.", color = Color(0xFFB9C9C0), fontSize = 12.sp) }; Icon(Icons.Default.FlightTakeoff, null, tint = Mint, modifier = Modifier.size(38.dp)) } } }
        if (trips.isEmpty()) item { EmptyState("No trips yet", "Create your first itinerary and keep every detail together.", "＋  Create my first trip", onAdd) }
        items(trips, key = { it.id }) { trip -> Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Color(0xFFE8EDE6))) { Column(Modifier.padding(17.dp)) { Row(verticalAlignment = Alignment.Top) { Column(Modifier.weight(1f)) { Text(trip.title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold); Text("⌖  ${trip.destination}", color = Forest2, fontSize = 13.sp) }; IconButton(onClick = { onDelete(trip) }) { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFB85E53)) } }; Spacer(Modifier.height(10.dp)); Divider(color = Color(0xFFE6EAE4)); Spacer(Modifier.height(10.dp)); Row { Column(Modifier.weight(1f)) { Text("DATES", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp); Text("${trip.startDate} — ${trip.endDate}", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }; Column { Text("BUDGET", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp); Text("LKR ${"%,.0f".format(trip.budgetLkr)}", color = Forest2, fontSize = 12.sp, fontWeight = FontWeight.Bold) } }; if (trip.notes.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(trip.notes, color = Muted, fontSize = 12.sp, maxLines = 2) }; TextButton(onClick = { onEdit(trip) }) { Text("Edit itinerary") } } } }
        item { Text("Tip: create, edit or delete a trip to demonstrate Room CRUD in your coursework.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable private fun JournalScreen(entries: List<JournalEntity>, onAdd: () -> Unit, onDelete: (JournalEntity) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Header("Travel journal", "Little moments. Kept forever.") }
        item { Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(22.dp)) { Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("CAPTURE THE FEELING", color = Mint, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold); Text("Your journey,\nin your own words.", color = Cream, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)); Text("Take a photo and add a note or GPS location.", color = Color(0xFFB9C9C0), fontSize = 12.sp) }; Surface(color = Forest2, shape = RoundedCornerShape(18.dp), modifier = Modifier.size(58.dp).clickable(onClick = onAdd)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.CameraAlt, null, tint = Mint, modifier = Modifier.size(28.dp)) } } } } }
        if (entries.isEmpty()) item { EmptyState("Your journal is waiting", "Capture a photo and add the story behind it.", "📷  Capture a memory", onAdd) }
        items(entries, key = { it.id }) { entry -> Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) { Column { if (entry.photoPath.isNotBlank()) { val bitmap = remember(entry.photoPath) { runCatching { android.graphics.BitmapFactory.decodeFile(entry.photoPath) }.getOrNull() }; if (bitmap != null) Image(bitmap.asImageBitmap(), null, Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Crop) }; Column(Modifier.padding(16.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Text(entry.title, Modifier.weight(1f), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold); IconButton(onClick = { onDelete(entry) }) { Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFB85E53)) } }; Text(entry.note, color = Muted, fontSize = 13.sp, lineHeight = 19.sp); if (entry.latitude != null && entry.longitude != null) { Spacer(Modifier.height(8.dp)); Text("⌖  ${entry.latitude}, ${entry.longitude}", color = Forest2, fontSize = 10.sp) } } } } }
    }
}

@Composable private fun ProfileScreen(tripsCount: Int, journalCount: Int, savedCount: Int, displayName: String, email: String, onSignOut: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Header("Your TrailMate", "A little space for your adventures.") }
        item { Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(26.dp)) { Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Surface(color = Mint, shape = CircleShape, modifier = Modifier.size(76.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Explore, null, tint = Forest, modifier = Modifier.size(42.dp)) } }; Spacer(Modifier.height(12.dp)); Text("THE CURIOUS EXPLORER", color = Mint, letterSpacing = 2.sp, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text("Welcome, $displayName", color = Cream, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text(email, color = Color(0xFFB9C9C0), fontSize = 12.sp) } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { StatCard("TRIPS", tripsCount.toString(), Icons.Default.FlightTakeoff, Modifier.weight(1f)); StatCard("MEMORIES", journalCount.toString(), Icons.Default.CameraAlt, Modifier.weight(1f)); StatCard("SAVED", savedCount.toString(), Icons.Default.Bookmark, Modifier.weight(1f)) } }
        item { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { Text("Built for real adventures", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp); FeatureLine("✓", "Offline-first", "Your saved plans stay on your device."); FeatureLine("⌖", "Location-aware", "GPS is requested only when you use location features."); FeatureLine("↻", "Live data", "Weather uses the public Open-Meteo API when online."); FeatureLine("▣", "Device-local account", "Password is stored as a salted PBKDF2 hash on this device.") } } }
        item { Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B3D35))) { Text("Sign out") } }
        item { Text("TrailMate Sri Lanka · Mobile Application Development CW1", color = Muted, fontSize = 11.sp) }
    }
}

@Composable private fun TripDialog(existing: TripEntity?, onDismiss: () -> Unit, onSave: (String, String, String, String, String, String) -> Unit) {
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }; var destination by remember(existing) { mutableStateOf(existing?.destination ?: "") }; var start by remember(existing) { mutableStateOf(existing?.startDate ?: "2026-11-01") }; var end by remember(existing) { mutableStateOf(existing?.endDate ?: "2026-11-03") }; var budget by remember(existing) { mutableStateOf(existing?.budgetLkr?.toLong()?.toString() ?: "25000") }; var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }; var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Cream, title = { Text(if (existing == null) "Plan a new trip" else "Edit trip", color = Ink, fontWeight = FontWeight.Bold) }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FormField(title, { title = it }, "Trip name *"); FormField(destination, { destination = it }, "Destination *"); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Box(Modifier.weight(1f)) { FormField(start, { start = it }, "Start (YYYY-MM-DD)") }; Box(Modifier.weight(1f)) { FormField(end, { end = it }, "End (YYYY-MM-DD)") } }; FormField(budget, { budget = it }, "Budget (LKR) *"); FormField(notes, { notes = it }, "Notes (optional)"); error?.let { Text(it, color = Color(0xFFB43E35), fontSize = 12.sp) }; Text("Dates use YYYY-MM-DD format.", color = Muted, fontSize = 10.sp)
    } }, confirmButton = { Button(onClick = { if (title.isBlank() || destination.isBlank() || start.isBlank() || end.isBlank() || budget.toDoubleOrNull() == null || budget.toDoubleOrNull()!! < 0) error = "Enter a name, destination, dates and a valid non-negative budget." else if (end < start) error = "End date must be on or after the start date." else onSave(title, destination, start, end, budget, notes) }, colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("Save trip") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Forest) } })
}

@Composable private fun JournalDialog(bitmap: android.graphics.Bitmap?, title: String, note: String, onTitle: (String) -> Unit, onNote: (String) -> Unit, onDismiss: () -> Unit, onSave: () -> Unit, onLocation: () -> Unit) {
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Cream, title = { Text("Save a memory", color = Ink, fontWeight = FontWeight.Bold) }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (bitmap != null) Image(bitmap.asImageBitmap(), null, Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
        else Text("No photo captured — you can still save a text memory.", color = Muted, fontSize = 12.sp)
        FormField(title, onTitle, "Memory title *"); FormField(note, onNote, "What happened? *", minLines = 3)
        TextButton(onClick = onLocation) { Icon(Icons.Default.MyLocation, null); Spacer(Modifier.width(5.dp)); Text("Attach current GPS location") }; error?.let { Text(it, color = Color(0xFFB43E35), fontSize = 12.sp) }
    } }, confirmButton = { Button(onClick = { if (title.isBlank() || note.isBlank()) error = "Add a title and a note before saving." else onSave() }, colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("Save memory") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Forest) } })
}

@Composable private fun FormField(value: String, onValue: (String) -> Unit, label: String, minLines: Int = 1) {
    OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label, fontSize = 12.sp) }, modifier = Modifier.fillMaxWidth(), minLines = minLines, shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Ink, unfocusedTextColor = Ink, focusedBorderColor = Forest2, unfocusedBorderColor = Color(0xFFD3DDD4), focusedLabelColor = Forest2, unfocusedLabelColor = Muted, cursorColor = Forest2))
}

@Composable private fun WeatherCard(weatherText: String?, loading: Boolean, error: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val condition = weatherText?.substringAfter("·", "")?.substringBefore("·")?.trim()?.lowercase().orEmpty()
    val isRain = condition.contains("rain") || condition.contains("drizzle") || condition.contains("storm")
    val isSunny = condition.contains("clear") || condition.contains("sunny")
    val windSpeed = Regex("Wind\\s+([0-9]+(?:\\.[0-9]+)?)").find(weatherText.orEmpty())?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: 0f
    val isWindy = windSpeed >= 18f
    val pulse = rememberInfiniteTransition(label = "weather-motion")
    val phase by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(if (isRain) 780 else 2400), RepeatMode.Restart), label = "weather-phase")
    val cardTint = when { isRain -> Color(0xFFDCE8F2); isSunny -> Color(0xFFF7EED6); isWindy -> Color(0xFFE1EFE9); else -> Color(0xFFE7EEE3) }
    Card(modifier = modifier.fillMaxWidth().animateContentSize(), colors = CardDefaults.cardColors(containerColor = cardTint), shape = RoundedCornerShape(22.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = .75f))) {
        Box {
            Canvas(Modifier.fillMaxWidth().height(112.dp)) {
                if (isRain) {
                    for (i in 0..17) {
                        val x = ((i * 41f + phase * 48f) % size.width)
                        val y = ((i * 19f + phase * size.height) % size.height)
                        drawLine(Color(0x665A91B6), Offset(x, y), Offset(x - 5f, y + 13f), strokeWidth = 2f, cap = StrokeCap.Round)
                    }
                } else if (isSunny) {
                    val center = Offset(size.width - 28.dp.toPx(), 18.dp.toPx())
                    drawCircle(Color(0x339C751C), 25.dp.toPx(), center)
                    drawCircle(Color(0x559C751C), 16.dp.toPx(), center)
                    for (i in 0..7) {
                        val a = i * Math.PI / 4.0
                        val r1 = 21.dp.toPx(); val r2 = 29.dp.toPx()
                        drawLine(Color(0x669C751C), Offset(center.x + kotlin.math.cos(a).toFloat()*r1, center.y + kotlin.math.sin(a).toFloat()*r1), Offset(center.x + kotlin.math.cos(a).toFloat()*r2, center.y + kotlin.math.sin(a).toFloat()*r2), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    }
                } else if (isWindy) {
                    for (i in 0..3) {
                        val y = 15.dp.toPx() + i * 19.dp.toPx()
                        val shift = phase * 32.dp.toPx()
                        drawLine(Color(0x55709B8D), Offset(size.width - 112.dp.toPx() + shift, y), Offset(size.width - 24.dp.toPx() + shift, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    }
                } else {
                    drawCircle(Color(0x22769A8A), 22.dp.toPx(), Offset(size.width - 34.dp.toPx(), 18.dp.toPx()))
                }
            }
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color.White.copy(alpha = .88f), shape = RoundedCornerShape(15.dp), modifier = Modifier.size(50.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(36.dp)) {
                            when {
                                isRain -> {
                                    drawCircle(Color(0xFF6B9EBE), 10.dp.toPx(), Offset(size.width * .48f, size.height * .34f))
                                    drawLine(Color(0xFF477FA3), Offset(size.width*.28f,size.height*.62f), Offset(size.width*.20f,size.height*.82f), strokeWidth=2.5.dp.toPx(), cap=StrokeCap.Round)
                                    drawLine(Color(0xFF477FA3), Offset(size.width*.53f,size.height*.62f), Offset(size.width*.45f,size.height*.82f), strokeWidth=2.5.dp.toPx(), cap=StrokeCap.Round)
                                    drawLine(Color(0xFF477FA3), Offset(size.width*.75f,size.height*.62f), Offset(size.width*.67f,size.height*.82f), strokeWidth=2.5.dp.toPx(), cap=StrokeCap.Round)
                                }
                                isSunny -> {
                                    drawCircle(Color(0xFFE8B84E), 9.dp.toPx(), Offset(size.width/2,size.height/2))
                                    for (i in 0..7) { val a=i*Math.PI/4; drawLine(Color(0xFFE8B84E), Offset(size.width/2+kotlin.math.cos(a).toFloat()*12.dp.toPx(),size.height/2+kotlin.math.sin(a).toFloat()*12.dp.toPx()),Offset(size.width/2+kotlin.math.cos(a).toFloat()*16.dp.toPx(),size.height/2+kotlin.math.sin(a).toFloat()*16.dp.toPx()),strokeWidth=2.dp.toPx(),cap=StrokeCap.Round) }
                                }
                                else -> {
                                    drawCircle(Color(0xFF9FB8B0), 10.dp.toPx(), Offset(size.width*.38f,size.height*.48f))
                                    drawCircle(Color(0xFF9FB8B0), 13.dp.toPx(), Offset(size.width*.57f,size.height*.42f))
                                    drawRoundRect(Color(0xFF9FB8B0), Offset(size.width*.20f,size.height*.47f), androidx.compose.ui.geometry.Size(size.width*.63f,size.height*.31f), cornerRadius=androidx.compose.ui.geometry.CornerRadius(10f,10f))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (weatherText == null) "Live weather" else if (weatherPlaceLabel(weatherText).isBlank()) "Live weather" else "Weather · ${weatherPlaceLabel(weatherText)}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    when {
                        loading -> Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = Forest2); Spacer(Modifier.width(7.dp)); Text("Fetching live conditions…", color = Muted, fontSize = 11.sp) }
                        weatherText != null -> Text(weatherText, color = Forest2, fontSize = 11.sp, lineHeight = 16.sp)
                        error != null -> Text(error, color = Color(0xFF9E433B), fontSize = 11.sp)
                        else -> Text("Choose a destination or share GPS to see local conditions.", color = Muted, fontSize = 11.sp)
                    }
                    if (weatherText == null || error != null) { Spacer(Modifier.height(5.dp)); Text("Load / refresh weather", color = Forest2, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onRetry).padding(vertical = 3.dp)) }
                }
                if (!loading && weatherText != null) IconButton(onClick = onRetry) { Icon(Icons.Default.Refresh, null, tint = Forest2) }
            }
        }
    }
}

private fun weatherPlaceLabel(text: String): String = text.substringBefore("·").trim()

@Composable private fun Header(title: String, subtitle: String) { Column(Modifier.fillMaxWidth().background(Forest).padding(horizontal = 22.dp, vertical = 24.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Explore, null, tint = Mint, modifier = Modifier.size(28.dp)); Spacer(Modifier.width(9.dp)); Text("TRAILMATE", color = Mint, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Black) }; Spacer(Modifier.height(20.dp)); Text(title, color = Cream, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.5).sp); Spacer(Modifier.height(5.dp)); Text(subtitle, color = Color(0xFFB8C8BE), fontSize = 13.sp) } }
@Composable private fun InfoChip(text: String) { Surface(color = Color(0xFFE8EFE5), shape = RoundedCornerShape(50.dp)) { Text(text, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Forest2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) } }
@Composable private fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) { Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, Color(0xFFE8EDE6))) { Column(Modifier.padding(14.dp)) { Icon(icon, null, tint = Forest2, modifier = Modifier.size(21.dp)); Spacer(Modifier.height(9.dp)); Text(value, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold); Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold) } } }
@Composable private fun EmptyState(title: String, subtitle: String, button: String, onClick: () -> Unit) { Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Surface(color = Color(0xFFE8EFE5), shape = CircleShape, modifier = Modifier.size(74.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Explore, null, tint = Forest2, modifier = Modifier.size(36.dp)) } }; Spacer(Modifier.height(14.dp)); Text(title, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(5.dp)); Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 18.sp); Spacer(Modifier.height(14.dp)); Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text(button) } } }
@Composable private fun FeatureLine(symbol: String, title: String, description: String) { Row(verticalAlignment = Alignment.Top) { Text(symbol, color = Forest2, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp)); Column { Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(description, color = Muted, fontSize = 11.sp) } } }


@Composable private fun AnimatedForestOverlay(modifier: Modifier = Modifier) {
    val motion = rememberInfiniteTransition(label = "forest-motion")
    val sway by motion.animateFloat(initialValue = -1f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(2600), repeatMode = RepeatMode.Reverse), label = "tree-sway")
    val drift by motion.animateFloat(initialValue = 0f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(5200), repeatMode = RepeatMode.Restart), label = "leaf-drift")
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val trunk = Color(0xAA09231B)
        val leaf = Color(0x887CBF78)
        fun tree(x: Float, baseY: Float, height: Float, width: Float, phase: Float) {
            val top = baseY - height
            drawLine(trunk, Offset(x, baseY), Offset(x + sway * width * .05f, top), strokeWidth = width * .10f, cap = StrokeCap.Round)
            for (i in 0..3) {
                val branchY = top + height * (0.30f + i * .14f)
                val direction = if (i % 2 == 0) -1f else 1f
                drawLine(trunk, Offset(x, branchY + height * .18f), Offset(x + direction * width * (.25f + i * .035f) + sway * width * .06f, branchY - height * .04f), strokeWidth = width * .045f, cap = StrokeCap.Round)
            }
            val canopy = listOf(-.22f, -.10f, .04f, .18f, .30f, -.16f, .12f)
            canopy.forEachIndexed { i, dx ->
                val cx = x + dx * width + sway * width * .035f * (i % 2 + 1)
                val cy = top + height * (0.02f + (i % 3) * .055f)
                drawCircle(leaf.copy(alpha = leaf.alpha * (if (i % 2 == 0) .9f else .65f)), radius = width * (.13f + (i % 3) * .025f), center = Offset(cx, cy))
            }
        }
        tree(w * .08f, h * 1.02f, h * .38f, w * .20f, 0f)
        tree(w * .93f, h * 1.01f, h * .48f, w * .23f, 1f)
        tree(w * .79f, h * 1.02f, h * .25f, w * .13f, 2f)
        for (i in 0..9) {
            val x = ((i * .137f + drift * .22f) % 1f) * w
            val y = h * (.30f + ((i * .119f + drift * .48f) % .56f))
            drawCircle(Color(0xAAE2F2A2), radius = (2.2f + (i % 3)), center = Offset(x, y))
        }
    }
}

@Composable private fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash-pulse")
    val scale by transition.animateFloat(initialValue = .94f, targetValue = 1.06f, animationSpec = infiniteRepeatable(animation = tween(950), repeatMode = RepeatMode.Reverse), label = "logo-scale")
    Box(Modifier.fillMaxSize().background(Forest)) {
        AsyncImage("https://images.unsplash.com/photo-1722673185864-561d25eebfea?auto=format&fit=crop&w=1200&q=85", null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        AnimatedForestOverlay(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x77081D18), Color(0xBB081D18), Color(0xF5081D18)))))
        Column(Modifier.align(Alignment.Center).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(color = Mint, shape = RoundedCornerShape(28.dp), modifier = Modifier.size(94.dp).scale(scale)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Explore, null, tint = Forest, modifier = Modifier.size(54.dp)) } }
            Spacer(Modifier.height(22.dp)); Text("TRAILMATE", color = Cream, fontSize = 27.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(7.dp)); Text("S R I   L A N K A", color = Mint, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp)); Text("Find your path. Feel the island.", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(7.dp)); Text("From misty highlands to golden shores — your next story starts here.", color = Color(0xFFE1E8E1), fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp)); CircularProgressIndicator(Modifier.size(22.dp), color = Mint, strokeWidth = 2.dp)
            Spacer(Modifier.height(12.dp)); Text("DISCOVER • PLAN • REMEMBER", color = Mint, fontSize = 9.sp, letterSpacing = 1.4.sp)
        }
    }
}

@Composable private fun NearbyPlaces(coordinates: Pair<Double, Double>?, onLocation: () -> Unit, onDestination: (Destination) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Close to you", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Discover a little adventure nearby", color = Muted, fontSize = 12.sp) }; Icon(Icons.Default.MyLocation, null, tint = Forest2) }
        if (coordinates == null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EFE5)), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Forest, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(48.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.LocationOn, null, tint = Mint) } }
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text("Find places around me", color = Ink, fontWeight = FontWeight.Bold); Text("Share location only when you choose to.", color = Muted, fontSize = 11.sp) }
                    Button(onClick = onLocation, colors = ButtonDefaults.buttonColors(containerColor = Forest), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) { Text("Find", color = Mint) }
                }
            }
        } else {
            Text("Based on your current GPS position · straight-line estimates", color = Muted, fontSize = 10.sp)
            val nearest = destinations.sortedBy { distanceKm(coordinates, it) }.take(3)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(nearest) { destination ->
                    Box(Modifier.width(225.dp)) {
                        DestinationCard(destination, onClick = { onDestination(destination) }, compact = true)
                        Surface(color = Forest.copy(alpha = .94f), shape = RoundedCornerShape(50.dp), modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                            Text("${distanceKm(coordinates, destination).toInt()} km away", Modifier.padding(horizontal = 9.dp, vertical = 6.dp), color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Text("Distances are approximate; open a destination for details.", color = Muted, fontSize = 10.sp)
            val context = LocalContext.current
            OutlinedButton(onClick = {
                val uri = android.net.Uri.parse("geo:${coordinates.first},${coordinates.second}?q=places%20to%20visit")
                runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri)) }
            }, modifier = Modifier.fillMaxWidth(), colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Forest2)) {
                Icon(Icons.Default.Explore, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Explore more places on Google Maps")
            }
        }
    }
}

@Composable private fun AuthScreen(store: AuthStore, onSuccess: () -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Forest)) {
        AsyncImage("https://images.unsplash.com/photo-1722673185864-561d25eebfea?auto=format&fit=crop&w=1200&q=85", null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        AnimatedForestOverlay(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x77081D18), Color(0xC9081D18), Color(0xF5081D18)))))
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            item {
                Surface(color = Mint, shape = RoundedCornerShape(24.dp), modifier = Modifier.size(76.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Explore, null, tint = Forest, modifier = Modifier.size(44.dp)) } }
                Spacer(Modifier.height(16.dp)); Text("TRAILMATE", color = Cream, fontSize = 25.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Black)
                Text("SRI LANKA", color = Mint, fontSize = 10.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp)); Text(if (isRegister) "Start your adventure." else "Welcome back, explorer.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp)); Text("Your island stories, plans and memories in one place.", color = Color(0xFFD9E5DD), fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Cream), shape = RoundedCornerShape(26.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isRegister) AuthField(name, { name = it }, "Your name", false)
                        AuthField(email, { email = it }, "Email address", false, KeyboardType.Email)
                        AuthField(password, { password = it }, "Password", true)
                        if (isRegister) Text("Use 8+ characters with at least one letter and one number.", color = Muted, fontSize = 10.sp)
                        error?.let { Text(it, color = Color(0xFFB3261E), fontSize = 12.sp) }
                        Button(onClick = {
                            busy = true
                            error = if (isRegister) store.register(name, email, password) else store.login(email, password)
                            busy = false
                            if (error == null) onSuccess()
                        }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Mint)) {
                            if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = Mint, strokeWidth = 2.dp) else Text(if (isRegister) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { isRegister = !isRegister; error = null }, modifier = Modifier.fillMaxWidth()) { Text(if (isRegister) "Already have an account? Sign in" else "New to TrailMate? Create an account", color = Forest2) }
                    }
                }
                Spacer(Modifier.height(16.dp)); Text("LOCAL ACCOUNT · PASSWORD HASHED ON THIS DEVICE", color = Color(0xFFC5D6CA), fontSize = 9.sp, letterSpacing = 1.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable private fun AuthField(value: String, onValue: (String) -> Unit, label: String, password: Boolean, keyboardType: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboardType),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Ink, unfocusedTextColor = Ink, disabledTextColor = Muted,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
            focusedBorderColor = Forest2, unfocusedBorderColor = Color(0xFFD3DDD4),
            focusedLabelColor = Forest2, unfocusedLabelColor = Muted,
            cursorColor = Forest2, focusedPlaceholderColor = Muted, unfocusedPlaceholderColor = Muted
        ))
}
