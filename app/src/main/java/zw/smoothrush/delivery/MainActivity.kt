package zw.smoothrush.delivery

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Motorcycle
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private val RushYellow = Color(0xFFFFB000)
private val RushBlack = Color(0xFF101010)
private val RushWhite = Color(0xFFFFFBF2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmoothRushApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmoothRushApp() {
    var selected by remember { mutableStateOf(0) }
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SMOOTHRUSH", fontWeight = FontWeight.Black, color = RushYellow) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RushBlack)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = RushBlack, contentColor = RushYellow) {
                NavigationBarItem(selected == 0, { selected = 0 }, icon = { Icon(Icons.Default.Route, null) }, label = { Text("Book delivery") }, colors = navColors())
                NavigationBarItem(selected == 1, { selected = 1 }, icon = { Icon(Icons.Default.Motorcycle, null) }, label = { Text("Register bike") }, colors = navColors())
                NavigationBarItem(selected == 2, { selected = 2 }, icon = { Icon(Icons.Default.DeliveryDining, null) }, label = { Text("About") }, colors = navColors())
            }
        },
        containerColor = RushWhite
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (selected) {
                0 -> BookingScreen(context)
                1 -> RiderRegistrationScreen(context)
                else -> AboutScreen()
            }
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(selectedIconColor = RushYellow, selectedTextColor = RushYellow, indicatorColor = Color(0xFF393020), unselectedIconColor = Color.White, unselectedTextColor = Color.LightGray)

@Composable
private fun BrandStrip() {
    Image(painterResource(R.drawable.smoothrush_poster), contentDescription = "SmoothRush delivery brand poster", modifier = Modifier.fillMaxWidth().height(190.dp), contentScale = ContentScale.Crop)
}

@Composable
private fun BookingScreen(context: Context) {
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var parcel by remember { mutableStateOf("Parcel delivery") }
    var baseFare by remember { mutableStateOf("1.00") }
    var perKm by remember { mutableStateOf("0.50") }
    var note by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    val km = distance.toDoubleOrNull()
    val base = baseFare.toDoubleOrNull() ?: 0.0
    val rate = perKm.toDoubleOrNull() ?: 0.0
    val fare = if (km != null && km > 0) base + km * rate else null

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BrandStrip()
        Text("Book a SmoothRush delivery", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Door-to-door deliveries across Harare and nationwide.", color = Color.DarkGray)
        RushField("Customer name", customer, { customer = it })
        RushField("Mobile number", phone, { phone = it }, keyboard = KeyboardType.Phone)
        RushField("Pickup location / address", pickup, { pickup = it })
        RushField("Destination location / address", destination, { destination = it })
        OutlinedTextField(value = parcel, onValueChange = { parcel = it }, label = { Text("Service (e.g. parcel, documents, errands)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Text("Fare estimate", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        RushField("Trip distance in kilometres", distance, { distance = it }, keyboard = KeyboardType.Decimal)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { RushField("Base fare (USD)", baseFare, { baseFare = it }, keyboard = KeyboardType.Decimal) }
            Box(Modifier.weight(1f)) { RushField("Rate per km (USD)", perKm, { perKm = it }, keyboard = KeyboardType.Decimal) }
        }
        Card(colors = CardDefaults.cardColors(containerColor = RushBlack), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("ESTIMATED FARE", color = RushYellow, fontWeight = FontWeight.Bold)
                Text(fare?.let { "US$" + String.format(Locale.US, "%.2f", it) } ?: "Enter trip distance", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text("Sample pricing only. Final tariff must be approved by SmoothRush.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            }
        }
        RushField("Extra instructions (optional)", note, { note = it })
        Button(onClick = {
            if (customer.isNotBlank() && phone.isNotBlank() && pickup.isNotBlank() && destination.isNotBlank() && fare != null) {
                val order = JSONObject().apply {
                    put("customer", customer); put("phone", phone); put("pickup", pickup); put("destination", destination)
                    put("service", parcel); put("distanceKm", km); put("estimatedFareUsd", fare); put("notes", note)
                    put("createdAt", System.currentTimeMillis())
                }
                appendRecord(context, "orders", order)
                submitted = true
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = RushYellow, contentColor = RushBlack), shape = RoundedCornerShape(12.dp)) {
            Text("SUBMIT DELIVERY REQUEST", fontWeight = FontWeight.Bold)
        }
        if (submitted) {
            Text("Request saved on this phone. To arrange dispatch, contact SmoothRush on WhatsApp.", color = Color(0xFF176B36), fontWeight = FontWeight.SemiBold)
            Button(onClick = { openWhatsApp(context, "Hello SmoothRush, I have submitted a delivery request. Name: $customer. Pickup: $pickup. Destination: $destination. Estimated fare: US$${String.format(Locale.US, "%.2f", fare)}") }, modifier = Modifier.fillMaxWidth()) { Text("CONTACT SMOOTHRUSH ON WHATSAPP") }
        }
        Text("Fare formula: base fare + (distance × rate per kilometre). Enter the road distance from your preferred maps app. The app does not yet calculate live road distance automatically.", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
    }
}

@Composable
private fun RiderRegistrationScreen(context: Context) {
    var fullName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var licence by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("Harare") }
    var fee by remember { mutableStateOf("To be confirmed") }
    var done by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Motorcycle partner registration", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Apply to join the SmoothRush delivery network. Registration fee and approval are confirmed by SmoothRush management.", color = Color.DarkGray)
        RushField("Full name", fullName, { fullName = it })
        RushField("Mobile / WhatsApp number", mobile, { mobile = it }, keyboard = KeyboardType.Phone)
        RushField("National ID number", nationalId, { nationalId = it })
        RushField("Motorcycle make", make, { make = it }, hint = "e.g. Honda")
        RushField("Motorcycle model", model, { model = it })
        RushField("Registration / number plate", plate, { plate = it })
        RushField("Driver's licence details", licence, { licence = it })
        RushField("Operating area", area, { area = it })
        RushField("Registration fee", fee, { fee = it })
        Button(onClick = {
            if (fullName.isNotBlank() && mobile.isNotBlank() && make.isNotBlank() && model.isNotBlank() && plate.isNotBlank()) {
                val rider = JSONObject().apply {
                    put("fullName", fullName); put("mobile", mobile); put("nationalId", nationalId); put("motorcycleMake", make)
                    put("motorcycleModel", model); put("numberPlate", plate); put("licenceDetails", licence); put("operatingArea", area)
                    put("registrationFee", fee); put("submittedAt", System.currentTimeMillis())
                }
                appendRecord(context, "riders", rider); done = true
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = RushYellow, contentColor = RushBlack)) { Text("SUBMIT PARTNER APPLICATION", fontWeight = FontWeight.Bold) }
        if (done) Text("Application saved on this phone. Contact SmoothRush to verify documents, confirm the low-cost registration fee and complete approval.", color = Color(0xFF176B36), fontWeight = FontWeight.SemiBold)
        Text("For privacy, collect ID and licence details only through a secure production system. This prototype stores submissions locally on the device and does not transmit them to SmoothRush.", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
    }
}

@Composable
private fun AboutScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BrandStrip()
        Text("We deliver more than parcels. We deliver trust.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("SmoothRush services")
        listOf("Door-to-door deliveries", "Parcel and document delivery", "Buying on your behalf", "Errands and more").forEach { Text("•  $it", style = MaterialTheme.typography.bodyLarge) }
        Divider()
        Text("Call / WhatsApp", fontWeight = FontWeight.Bold)
        Text("077 306 2948\n077 642 8004", style = MaterialTheme.typography.titleLarge)
        Text("Harare and nationwide deliveries")
        Text("www.smoothrush.co.zw")
    }
}

@Composable
private fun RushField(label: String, value: String, onValue: (String) -> Unit, keyboard: KeyboardType = KeyboardType.Text, hint: String = "") {
    OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label) }, placeholder = { if (hint.isNotBlank()) Text(hint) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(12.dp))
}

private fun appendRecord(context: Context, key: String, item: JSONObject) {
    val prefs = context.getSharedPreferences("smoothrush_local", Context.MODE_PRIVATE)
    val records = JSONArray(prefs.getString(key, "[]") ?: "[]")
    records.put(item)
    prefs.edit().putString(key, records.toString()).apply()
}

private fun openWhatsApp(context: Context, message: String) {
    val url = "https://wa.me/263773062948?text=" + Uri.encode(message)
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
