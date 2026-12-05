package com.bcn.broadband

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage

private const val BCN_LOGO_URL =
    "https://raw.githubusercontent.com/rrajeswariyammanur-web/BCN/main/assets/bcn-broadband-logo.png"

private val Navy = Color(0xFF102A43)
private val Blue = Color(0xFF1769AA)
private val Pale = Color(0xFFF3F7FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BCNApp() }
    }
}

private enum class AgentPage { LOGIN, MENU, SEARCH_CUSTOMER, CUSTOMER_DETAILS, PAYMENT }

private val agentPageSaver = Saver<AgentPage, String>(
    save = { it.name },
    restore = { AgentPage.valueOf(it) }
)

private val customerDetailsSaver = listSaver<List<CustomerDetailField>, String>(
    save = { fields -> fields.flatMap { listOf(it.label, it.value) } },
    restore = { saved -> saved.chunked(2).map { CustomerDetailField(it[0], it[1]) } }
)

@Composable
fun BCNApp() {
    // Save navigation and agent session across Activity recreation (e.g. screen rotation).
    var selectedRole by rememberSaveable { mutableStateOf<String?>(null) }
    var agentPage by rememberSaveable(stateSaver = agentPageSaver) { mutableStateOf(AgentPage.MENU) }
    var selectedCustomerStb by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCustomerDetails by rememberSaveable(stateSaver = customerDetailsSaver) {
        mutableStateOf<List<CustomerDetailField>>(emptyList())
    }
    var loggedInAgentUserId by rememberSaveable { mutableStateOf<String?>(null) }
    var loggedInAdminUserId by rememberSaveable { mutableStateOf<String?>(null) }
    var adminPage by rememberSaveable { mutableStateOf("DASHBOARD") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            secondary = Color(0xFF19A7A0),
            background = Pale
        )
    ) {
        when {
            selectedRole == null -> WelcomeScreen(
                onAdmin = { selectedRole = "Admin" },
                onAgent = {
                    selectedRole = "Collection Agents"
                    loggedInAgentUserId = null
                    agentPage = AgentPage.LOGIN
                }
            )
            selectedRole == "Admin" && loggedInAdminUserId == null ->
                AdminLoginScreen(
                    onBack = { selectedRole = null; loggedInAdminUserId = null },
                    onLoginSuccess = { userId -> loggedInAdminUserId = userId }
                )
            selectedRole == "Admin" && loggedInAdminUserId != null && adminPage == "PAYMENTS" ->
                AdminPaymentsScreen(onBack = { adminPage = "DASHBOARD" })
            selectedRole == "Admin" && loggedInAdminUserId != null ->
                AdminDashboardScreen(
                    adminUserId = loggedInAdminUserId.orEmpty(),
                    onPayments = { adminPage = "PAYMENTS" },
                    onBack = { selectedRole = null; loggedInAdminUserId = null; adminPage = "DASHBOARD" }
                )
            selectedRole == "Collection Agents" && agentPage == AgentPage.LOGIN ->
                AgentLoginScreen(
                    onBack = { selectedRole = null },
                    onLoginSuccess = { userId ->
                        loggedInAgentUserId = userId
                        agentPage = AgentPage.MENU
                    }
                )
            selectedRole == "Collection Agents" && agentPage == AgentPage.CUSTOMER_DETAILS ->
                CustomerDetailsScreen(
                    stbNumber = selectedCustomerStb.orEmpty(),
                    onBack = { agentPage = AgentPage.SEARCH_CUSTOMER },
                    onPayment = { fields -> selectedCustomerDetails = fields; agentPage = AgentPage.PAYMENT }
                )
            selectedRole == "Collection Agents" && agentPage == AgentPage.PAYMENT ->
                PaymentScreen(
                    customerDetails = selectedCustomerDetails,
                    agentUserId = loggedInAgentUserId.orEmpty(),
                    onBack = { agentPage = AgentPage.CUSTOMER_DETAILS },
                    onPaymentSuccess = { agentPage = AgentPage.SEARCH_CUSTOMER }
                )
            selectedRole == "Collection Agents" && agentPage == AgentPage.SEARCH_CUSTOMER ->
                SearchCustomerScreen(
                    onBack = { agentPage = AgentPage.MENU },
                    onCustomerSelected = { customer ->
                        selectedCustomerStb = customer.stbNumber
                        agentPage = AgentPage.CUSTOMER_DETAILS
                    }
                )
            selectedRole == "Collection Agents" ->
                CollectionAgentMenu(
                    onBack = {
                        selectedRole = null
                        loggedInAgentUserId = null
                        agentPage = AgentPage.LOGIN
                    },
                    onSearchCustomer = { agentPage = AgentPage.SEARCH_CUSTOMER }
                )
            else -> RolePlaceholder(
                role = selectedRole!!,
                onBack = { selectedRole = null }
            )
        }
    }
}

@Composable
private fun WatermarkedPage(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Pale)
    ) {
        AsyncImage(
            model = BCN_LOGO_URL,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(240.dp)
                .align(Alignment.Center)
                .alpha(0.065f)
        )
        content()
    }
}

@Composable
fun WelcomeScreen(onAdmin: () -> Unit, onAgent: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B2239), Color(0xFF164E78), Color(0xFFF3F7FB))
                )
            )
    ) {
        AsyncImage(
            model = BCN_LOGO_URL,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(240.dp)
                .align(Alignment.Center)
                .alpha(0.075f)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = BCN_LOGO_URL,
                contentDescription = "BCN Broadband logo",
                modifier = Modifier
                    .fillMaxWidth(0.60f)
                    .height(126.dp)
            )
            Spacer(Modifier.height(26.dp))
            Text(
                text = "BCN BROADBAND",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = "Customer & Collection Management",
                color = Color(0xFFD9EAF7),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(42.dp))
            Text(
                text = "Choose your access",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(18.dp))
            RoleCard(
                title = "Admin",
                subtitle = "Administration",
                icon = { Icon(Icons.Default.AdminPanelSettings, null, tint = Blue, modifier = Modifier.size(32.dp)) },
                onClick = onAdmin
            )
            Spacer(Modifier.height(14.dp))
            RoleCard(
                title = "Collection Agents",
                subtitle = "Daily fee collection",
                icon = { Icon(Icons.Default.Groups, null, tint = Blue, modifier = Modifier.size(32.dp)) },
                onClick = onAgent
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Simple • Secure • Connected",
                color = Color(0xFFDBEAFE),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun RoleCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 5.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFFE8F2FB), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) { icon() }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF64748B), fontSize = 12.sp)
            }
            Text("›", color = Blue, fontSize = 30.sp, fontWeight = FontWeight.Light)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CollectionAgentMenu(onBack: () -> Unit, onSearchCustomer: () -> Unit) {
    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Collection Agents") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Collection", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onSearchCustomer),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Blue, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Search Customer", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Search using STB Number or Mobile Number", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                        Text("›", color = Blue, fontSize = 28.sp)
                    }
                }
            }
        }
    }
}

private const val BCN_SEARCH_API_URL =
    "https://script.google.com/macros/s/AKfycbyPTViTFjjlE9ZgEMhbmofHP-Qr9oFPUwT9SvPrgIas8uTMScsZM9b-Ac9tWL5WUcrc8g/exec"


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminLoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    var userId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val executor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }

    DisposableEffect(Unit) { onDispose { executor.shutdownNow() } }

    fun login() {
        val enteredUserId = userId.trim()
        val enteredPassword = password
        if (enteredUserId.isEmpty() || enteredPassword.isEmpty()) {
            errorMessage = "Please enter both Admin User ID and Password."
            return
        }
        isLoading = true
        errorMessage = null
        executor.execute {
            try {
                val payload = org.json.JSONObject()
                    .put("action", "adminLogin")
                    .put("userId", enteredUserId)
                    .put("password", enteredPassword)
                    .toString()
                val connection = (java.net.URL(BCN_SEARCH_API_URL).openConnection()
                    as java.net.HttpURLConnection)
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }

                var responseCode = connection.responseCode
                var responseText = if (responseCode in 200..299) connection.inputStream.bufferedReader().use { it.readText() }
                    else connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (responseCode in 300..399) {
                    val redirectUrl = connection.getHeaderField("Location")
                        ?: throw IllegalStateException("Admin login response redirect was missing.")
                    connection.disconnect()
                    val redirected = (java.net.URL(redirectUrl).openConnection() as java.net.HttpURLConnection)
                    redirected.requestMethod = "GET"
                    redirected.connectTimeout = 20000
                    redirected.readTimeout = 20000
                    responseCode = redirected.responseCode
                    responseText = if (responseCode in 200..299) redirected.inputStream.bufferedReader().use { it.readText() }
                        else redirected.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    redirected.disconnect()
                } else connection.disconnect()

                if (responseCode !in 200..299) {
                    throw IllegalStateException("Unable to contact Admin login service (HTTP $responseCode).")
                }
                val json = org.json.JSONObject(responseText)
                if (!json.optBoolean("success", false) || !json.optBoolean("authenticated", false)) {
                    throw IllegalStateException(json.optString("error", "Invalid Admin User ID or Password."))
                }
                val authenticatedUserId = json.optString("userId", enteredUserId)
                mainHandler.post {
                    isLoading = false
                    password = ""
                    onLoginSuccess(authenticatedUserId)
                }
            } catch (exception: Exception) {
                mainHandler.post {
                    errorMessage = exception.message ?: "Unable to connect. Please try again."
                    isLoading = false
                }
            }
        }
    }

    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Admin Login") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 4.dp
                ) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Admin Authentication", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Sign in using the Admin User ID and Password.", color = Color(0xFF64748B), fontSize = 13.sp)
                        OutlinedTextField(
                            value = userId,
                            onValueChange = { userId = it; errorMessage = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Admin User ID") },
                            singleLine = true,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMessage = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Password") },
                            singleLine = true,
                            enabled = !isLoading,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        errorMessage?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        }
                        Button(onClick = { login() }, enabled = !isLoading, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            if (isLoading) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(if (isLoading) "Verifying..." else "Login")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgentLoginScreen(
    onBack: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val executor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }

    DisposableEffect(Unit) {
        onDispose { executor.shutdownNow() }
    }

    fun login() {
        val enteredUserId = userId.trim()
        val enteredPassword = password
        if (enteredUserId.isEmpty() || enteredPassword.isEmpty()) {
            errorMessage = "Please enter both User ID and Password."
            return
        }

        isLoading = true
        errorMessage = null
        executor.execute {
            try {
                val payload = org.json.JSONObject()
                    .put("action", "login")
                    .put("userId", enteredUserId)
                    .put("password", enteredPassword)
                    .toString()
                val connection = (java.net.URL(BCN_SEARCH_API_URL).openConnection()
                    as java.net.HttpURLConnection)
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.outputStream.use { output ->
                    output.write(payload.toByteArray(Charsets.UTF_8))
                }

                var responseCode = connection.responseCode
                var responseText = if (responseCode in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                }

                // Apps Script ContentService may redirect the POST response to a
                // googleusercontent URL. Follow that redirect with GET so the
                // original POST is not accidentally submitted a second time.
                if (responseCode in 300..399) {
                    val redirectUrl = connection.getHeaderField("Location")
                        ?: throw IllegalStateException("Login response redirect was missing.")
                    connection.disconnect()
                    val redirected = (java.net.URL(redirectUrl).openConnection()
                        as java.net.HttpURLConnection)
                    redirected.requestMethod = "GET"
                    redirected.connectTimeout = 20000
                    redirected.readTimeout = 20000
                    responseCode = redirected.responseCode
                    responseText = if (responseCode in 200..299) {
                        redirected.inputStream.bufferedReader().use { it.readText() }
                    } else {
                        redirected.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    }
                    redirected.disconnect()
                } else {
                    connection.disconnect()
                }

                if (responseCode !in 200..299) {
                    throw IllegalStateException("Unable to contact login service (HTTP $responseCode).")
                }

                val json = org.json.JSONObject(responseText)
                if (!json.optBoolean("success", false) ||
                    !json.optBoolean("authenticated", false)
                ) {
                    val message = json.optString("error", "Invalid User ID or Password.")
                    throw IllegalStateException(message)
                }

                val authenticatedUserId = json.optString("userId", enteredUserId)
                mainHandler.post {
                    isLoading = false
                    password = ""
                    onLoginSuccess(authenticatedUserId)
                }
            } catch (exception: Exception) {
                mainHandler.post {
                    errorMessage = exception.message ?: "Unable to connect. Please try again."
                    isLoading = false
                }
            }
        }
    }

    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Agent Login") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Collection Agent Login",
                            color = Navy,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Sign in using the User ID and Password provided by Admin.",
                            color = Color(0xFF64748B),
                            fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = userId,
                            onValueChange = {
                                userId = it
                                errorMessage = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("User ID") },
                            singleLine = true,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Password") },
                            singleLine = true,
                            enabled = !isLoading,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = { login() },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(if (isLoading) "Signing in..." else "Login")
                        }
                    }
                }
            }
        }
    }
}

private data class CustomerSearchResult(
    val customerName: String,
    val mobileNumber: String,
    val stbNumber: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchCustomerScreen(
    onBack: () -> Unit,
    onCustomerSelected: (CustomerSearchResult) -> Unit
) {
    var searchValue by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<CustomerSearchResult>>(emptyList()) }
    var resultCount by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedCustomer by remember { mutableStateOf<CustomerSearchResult?>(null) }
    val executor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }

    DisposableEffect(Unit) {
        onDispose { executor.shutdownNow() }
    }

    fun searchCustomer() {
        val query = searchValue.trim()
        if (query.isEmpty()) {
            errorMessage = "Please enter an STB number or mobile number."
            results = emptyList()
            resultCount = null
            return
        }

        isLoading = true
        errorMessage = null
        results = emptyList()
        resultCount = null
        selectedCustomer = null

        executor.execute {
            try {
                val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
                val requestUrl = java.net.URL(
                    "$BCN_SEARCH_API_URL?action=search&q=$encodedQuery"
                )
                val connection = requestUrl.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                connection.setRequestProperty("Accept", "application/json")

                val responseCode = connection.responseCode
                val responseText = (
                    if (responseCode in 200..299) connection.inputStream
                    else connection.errorStream
                )?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()

                if (responseCode !in 200..299) {
                    throw IllegalStateException("Server returned HTTP $responseCode")
                }

                val json = org.json.JSONObject(responseText)
                if (!json.optBoolean("success", false)) {
                    throw IllegalStateException(
                        json.optString("error", "Unable to search customers.")
                    )
                }

                val jsonRows = json.optJSONArray("rows")
                val customers = mutableListOf<CustomerSearchResult>()
                if (jsonRows != null) {
                    for (index in 0 until jsonRows.length()) {
                        val item = jsonRows.getJSONObject(index)
                        customers.add(
                            CustomerSearchResult(
                                customerName = item.optString("customerName"),
                                mobileNumber = item.optString("mobileNumber"),
                                stbNumber = item.optString("stbNumber")
                            )
                        )
                    }
                }

                mainHandler.post {
                    results = customers
                    resultCount = json.optInt("count", customers.size)
                    isLoading = false
                }
            } catch (exception: Exception) {
                mainHandler.post {
                    errorMessage = exception.message
                        ?: "Unable to connect. Please try again."
                    isLoading = false
                }
            }
        }
    }

    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Search Customer") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Search Customer",
                    color = Navy,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = searchValue,
                    onValueChange = {
                        searchValue = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter STB Number/Mobile Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { searchCustomer() },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(if (isLoading) "Searching..." else "Submit", modifier = Modifier.padding(vertical = 4.dp))
                }

                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }

                resultCount?.let { count ->
                    Text(
                        text = "$count matching STB record(s) found",
                        color = Navy,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (results.isNotEmpty()) {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(results.size) { index ->
                            val customer = results[index]
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCustomerSelected(customer) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.96f),
                                shadowElevation = 2.dp,
                                border = if (selectedCustomer == customer)
                                    androidx.compose.foundation.BorderStroke(1.dp, Blue)
                                else null
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        customer.customerName,
                                        color = Navy,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text("Mobile: ${customer.mobileNumber}", color = Color(0xFF526579), fontSize = 13.sp)
                                    Text("STB: ${customer.stbNumber}", color = Color(0xFF526579), fontSize = 13.sp)
                                    Text(
                                        if (selectedCustomer == customer) "Selected" else "Tap to select",
                                        color = Blue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else if (resultCount == 0) {
                    Text("No matching customer records found.", color = Color(0xFF526579))
                }

            }
        }
    }
}


private data class CustomerDetailField(
    val label: String,
    val value: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerDetailsScreen(
    stbNumber: String,
    onBack: () -> Unit,
    onPayment: (List<CustomerDetailField>) -> Unit
) {
    var details by remember(stbNumber) { mutableStateOf<List<CustomerDetailField>>(emptyList()) }
    var isLoading by remember(stbNumber) { mutableStateOf(true) }
    var errorMessage by remember(stbNumber) { mutableStateOf<String?>(null) }
    val executor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }

    DisposableEffect(Unit) {
        onDispose { executor.shutdownNow() }
    }

    LaunchedEffect(stbNumber) {
        isLoading = true
        errorMessage = null
        executor.execute {
            try {
                val encodedStb = java.net.URLEncoder.encode(stbNumber, "UTF-8")
                val requestUrl = java.net.URL(
                    "$BCN_SEARCH_API_URL?action=details&q=$encodedStb"
                )
                val connection = requestUrl.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                connection.setRequestProperty("Accept", "application/json")

                val responseCode = connection.responseCode
                val responseText = (
                    if (responseCode in 200..299) connection.inputStream
                    else connection.errorStream
                )?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()

                if (responseCode !in 200..299) {
                    throw IllegalStateException("Server returned HTTP $responseCode")
                }

                val json = org.json.JSONObject(responseText)
                if (!json.optBoolean("success", false)) {
                    throw IllegalStateException(
                        json.optString("error", "Unable to load customer details.")
                    )
                }
                if (!json.optBoolean("found", false)) {
                    throw IllegalStateException(
                        json.optString("error", "Customer details not found.")
                    )
                }

                val jsonDetails = json.optJSONArray("details")
                    ?: throw IllegalStateException("Customer details were not returned.")
                val fields = mutableListOf<CustomerDetailField>()
                for (index in 0 until jsonDetails.length()) {
                    val item = jsonDetails.getJSONObject(index)
                    fields.add(
                        CustomerDetailField(
                            label = item.optString("label"),
                            value = item.optString("value")
                        )
                    )
                }

                mainHandler.post {
                    details = fields
                    isLoading = false
                }
            } catch (exception: Exception) {
                mainHandler.post {
                    errorMessage = exception.message
                        ?: "Unable to connect. Please try again."
                    isLoading = false
                }
            }
        }
    }

    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Customer Details") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "STB: $stbNumber",
                    color = Navy,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(10.dp))
                                Text("Loading customer details...", color = Color(0xFF526579))
                            }
                        }
                    }
                    errorMessage != null -> {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    else -> {
                        Button(onClick = { onPayment(details) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Text("Payment")
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Navy, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                .padding(horizontal = 12.dp, vertical = 11.dp)
                        ) {
                            Text(
                                "Field",
                                modifier = Modifier.weight(1f),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Value",
                                modifier = Modifier.weight(1.2f),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        androidx.compose.foundation.lazy.LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            items(details.size) { index ->
                                val field = details[index]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (index % 2 == 0) Color.White.copy(alpha = 0.97f)
                                            else Color(0xFFEAF1F7).copy(alpha = 0.97f)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = field.label,
                                        modifier = Modifier.weight(1f),
                                        color = Navy,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = field.value,
                                        modifier = Modifier.weight(1.2f),
                                        color = Color(0xFF334E68),
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentScreen(
    customerDetails: List<CustomerDetailField>,
    agentUserId: String,
    onBack: () -> Unit,
    onPaymentSuccess: () -> Unit
) {
    fun customerValue(label: String): String =
        customerDetails.firstOrNull { it.label.equals(label, ignoreCase = true) }?.value.orEmpty()
    val customerName = customerValue("Customer Name")
    val mobileNumber = customerValue("Mobile Number")
    val stbNumber = customerValue("STB Number")
    val area = customerValue("Area")
    var bill by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableStateOf("") }
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val months = listOf("JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER", "YEAR")
    val executor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    DisposableEffect(Unit) { onDispose { executor.shutdownNow() } }

    fun submitPayment() {
        val amountValue = amount.trim().replace(",", "").toDoubleOrNull()
        if (amountValue == null || amountValue <= 0.0) { errorMessage = "Please enter a valid amount greater than zero."; return }
        if (selectedMonth.isBlank()) { errorMessage = "Please select a month."; return }
        if (remarks.length > 100) { errorMessage = "Remarks cannot exceed 100 characters."; return }
        if (customerName.isBlank() || mobileNumber.isBlank() || stbNumber.isBlank() || agentUserId.isBlank()) {
            errorMessage = "Customer or agent information is missing. Please go back and try again."; return
        }
        isSubmitting = true
        errorMessage = null
        executor.execute {
            try {
                val payload = org.json.JSONObject()
                    .put("action", "submitPayment")
                    .put("customerName", customerName)
                    .put("mobileNumber", mobileNumber)
                    .put("stbNumber", stbNumber)
                    .put("area", area)
                    .put("agentUserId", agentUserId)
                    .put("amount", amountValue)
                    .put("bill", bill.trim())
                    .put("remarks", remarks.trim())
                    .put("month", selectedMonth)
                    .toString()
                val connection = java.net.URL(BCN_SEARCH_API_URL).openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.setRequestProperty("Accept", "application/json")
                connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                var responseCode = connection.responseCode
                var responseText = if (responseCode in 200..299) connection.inputStream.bufferedReader().use { it.readText() }
                    else connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (responseCode in 300..399) {
                    val redirectUrl = connection.getHeaderField("Location")
                        ?: throw IllegalStateException("Payment response redirect was missing.")
                    connection.disconnect()
                    val redirected = java.net.URL(redirectUrl).openConnection() as java.net.HttpURLConnection
                    redirected.requestMethod = "GET"
                    redirected.connectTimeout = 20000
                    redirected.readTimeout = 20000
                    responseCode = redirected.responseCode
                    responseText = if (responseCode in 200..299) redirected.inputStream.bufferedReader().use { it.readText() }
                        else redirected.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    redirected.disconnect()
                } else connection.disconnect()
                if (responseCode !in 200..299) throw IllegalStateException("Unable to submit payment (HTTP $responseCode).")
                val json = org.json.JSONObject(responseText)
                if (!json.optBoolean("success", false)) throw IllegalStateException(json.optString("error", "Payment submission failed."))
                mainHandler.post { isSubmitting = false; onPaymentSuccess() }
            } catch (exception: Exception) {
                mainHandler.post { errorMessage = exception.message ?: "Unable to submit payment. Please try again."; isSubmitting = false }
            }
        }
    }

    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Payment") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.96f), shadowElevation = 2.dp) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(customerName, color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Mobile: $mobileNumber", color = Color(0xFF526579), fontSize = 13.sp)
                        Text("STB: $stbNumber", color = Color(0xFF526579), fontSize = 13.sp)
                        Text("Area: $area", color = Color(0xFF526579), fontSize = 13.sp)
                        Text("Agent ID: $agentUserId", color = Color(0xFF526579), fontSize = 13.sp)
                    }
                }
                OutlinedTextField(
                    value = bill,
                    onValueChange = { bill = it; errorMessage = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Bill") },
                    singleLine = true, enabled = !isSubmitting, shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { if (it.length <= 100) { remarks = it; errorMessage = null } },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Remarks (max 100 characters)") },
                    supportingText = { Text("\${remarks.length}/100") },
                    minLines = 2, maxLines = 3, enabled = !isSubmitting, shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }; errorMessage = null },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Amount") },
                    singleLine = true, enabled = !isSubmitting, shape = RoundedCornerShape(12.dp)
                )
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { monthMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), enabled = !isSubmitting, shape = RoundedCornerShape(12.dp)) {
                        Text(if (selectedMonth.isBlank()) "Select Month" else selectedMonth)
                    }
                    DropdownMenu(expanded = monthMenuExpanded, onDismissRequest = { monthMenuExpanded = false }) {
                        months.forEach { month ->
                            DropdownMenuItem(text = { Text(month) }, onClick = { selectedMonth = month; monthMenuExpanded = false; errorMessage = null })
                        }
                    }
                }
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                Button(onClick = { submitPayment() }, enabled = !isSubmitting, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    if (isSubmitting) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(if (isSubmitting) "Submitting..." else "Submit Payment")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RolePlaceholder(role: String, onBack: () -> Unit) {
    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(role) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(role, color = Navy, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "This section is reserved for the $role features. We will add the login and functions after you share the detailed requirements.",
                    color = Color(0xFF526579),
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(24.dp))
                OutlinedButton(onClick = onBack) { Text("Back to home") }
            }
        }
    }
}


private data class AdminPaymentRow(
    val customerName: String,
    val stbNumber: String,
    val mobileNumber: String,
    val area: String
)


private fun xmlEscape(value: String): String =
    value.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

private fun writePaymentWorkbook(
    output: java.io.OutputStream,
    reportTitle: String,
    rows: List<AdminPaymentRow>
) {
    val allRows = mutableListOf(
        listOf("BCN BROADBAND - PAYMENT REPORT"),
        listOf(reportTitle),
        listOf("Customer Name", "STB Number", "Mobile Number", "Area")
    )
    rows.forEach { allRows.add(listOf(it.customerName, it.stbNumber, it.mobileNumber, it.area)) }

    fun columnName(index: Int): String {
        var n = index + 1
        val result = StringBuilder()
        while (n > 0) {
            val remainder = (n - 1) % 26
            result.insert(0, ('A'.code + remainder).toChar())
            n = (n - 1) / 26
        }
        return result.toString()
    }

    val sheetXml = StringBuilder()
    sheetXml.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
    sheetXml.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
    allRows.forEachIndexed { rowIndex, values ->
        val excelRow = rowIndex + 1
        sheetXml.append("""<row r="\${excelRow}">""")
        values.forEachIndexed { columnIndex, value ->
            val cellRef = columnName(columnIndex) + excelRow
            val style = if (rowIndex == 0 || rowIndex == 2) """ s="1"""" else ""
            sheetXml.append("""<c r="\${cellRef}" t="inlineStr"\${style}><is><t xml:space="preserve">\${xmlEscape(value)}</t></is></c>""")
        }
        sheetXml.append("</row>")
    }
    sheetXml.append("</sheetData></worksheet>")

    val zip = java.util.zip.ZipOutputStream(output)
    fun addEntry(name: String, content: String) {
        zip.putNextEntry(java.util.zip.ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    addEntry("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""")
    addEntry("_rels/.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
    addEntry("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Payment Report" sheetId="1" r:id="rId1"/></sheets></workbook>""")
    addEntry("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>""")
    addEntry("xl/worksheets/sheet1.xml", sheetXml.toString())
    zip.finish()
    zip.flush()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminDashboardScreen(adminUserId: String, onPayments: () -> Unit, onBack: () -> Unit) {
    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Admin Dashboard") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Welcome, " + adminUserId, color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onPayments),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 3.dp
                ) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Payments", modifier = Modifier.weight(1f), color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("›", color = Blue, fontSize = 28.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminPaymentsScreen(onBack: () -> Unit) {
    val periods = listOf("JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER", "YEAR")
    val types = listOf("PENDING", "NONPENDING")
    var selectedPeriod by rememberSaveable { mutableStateOf("JANUARY") }
    var selectedType by rememberSaveable { mutableStateOf("PENDING") }
    var periodExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf<List<AdminPaymentRow>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val executor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    var pdfRows by remember { mutableStateOf<List<AdminPaymentRow>>(emptyList()) }
    var pdfTitle by remember { mutableStateOf("") }
    var excelRows by remember { mutableStateOf<List<AdminPaymentRow>>(emptyList()) }
    var excelTitle by remember { mutableStateOf("") }

    val excelLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    writePaymentWorkbook(stream, excelTitle + " | Total: " + excelRows.size, excelRows)
                } ?: throw IllegalStateException("Unable to write the Excel file.")
                android.widget.Toast.makeText(context, "Excel file saved successfully.", android.widget.Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, e.message ?: "Unable to create Excel file.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            try {
                val pdf = android.graphics.pdf.PdfDocument()
                val normal = android.graphics.Paint().apply {
                    color = android.graphics.Color.BLACK
                    textSize = 9f
                    isAntiAlias = true
                }
                val heading = android.graphics.Paint(normal).apply {
                    textSize = 16f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
                val pageWidth = 595
                val pageHeight = 842
                val perPage = 34
                val pageCount = maxOf(1, (pdfRows.size + perPage - 1) / perPage)
                for (pageNumber in 0 until pageCount) {
                    val page = pdf.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber + 1).create())
                    val canvas = page.canvas
                    canvas.drawText("BCN BROADBAND - PAYMENT REPORT", 32f, 38f, heading)
                    canvas.drawText(pdfTitle + " | Total: " + pdfRows.size, 32f, 59f, normal)
                    canvas.drawText("Customer Name", 32f, 86f, normal)
                    canvas.drawText("STB Number", 260f, 86f, normal)
                    canvas.drawText("Mobile Number", 360f, 86f, normal)
                    canvas.drawText("Area", 485f, 86f, normal)
                    canvas.drawLine(32f, 94f, 560f, 94f, normal)
                    val start = pageNumber * perPage
                    val end = minOf(pdfRows.size, start + perPage)
                    var y = 114f
                    for (i in start until end) {
                        val row = pdfRows[i]
                        canvas.drawText(row.customerName.take(32), 32f, y, normal)
                        canvas.drawText(row.stbNumber.take(14), 260f, y, normal)
                        canvas.drawText(row.mobileNumber.take(14), 360f, y, normal)
                        canvas.drawText(row.area.take(12), 485f, y, normal)
                        canvas.drawLine(32f, y + 5f, 560f, y + 5f, normal)
                        y += 20f
                    }
                    canvas.drawText("Page " + (pageNumber + 1) + " of " + pageCount, 475f, 820f, normal)
                    pdf.finishPage(page)
                }
                context.contentResolver.openOutputStream(uri)?.use { pdf.writeTo(it) }
                    ?: throw IllegalStateException("Unable to write the PDF file.")
                pdf.close()
                android.widget.Toast.makeText(context, "PDF saved successfully.", android.widget.Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, e.message ?: "Unable to create PDF.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    DisposableEffect(Unit) { onDispose { executor.shutdownNow() } }

    fun loadReport() {
        isLoading = true
        errorMessage = null
        executor.execute {
            try {
                val requestUrl = BCN_SEARCH_API_URL + "?action=paymentReport&period=" +
                    java.net.URLEncoder.encode(selectedPeriod, "UTF-8") + "&type=" +
                    java.net.URLEncoder.encode(selectedType, "UTF-8")
                val connection = java.net.URL(requestUrl).openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                val code = connection.responseCode
                val response = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()
                if (code !in 200..299) throw IllegalStateException("Server returned HTTP " + code)
                val json = org.json.JSONObject(response)
                if (!json.optBoolean("success", false)) throw IllegalStateException(json.optString("error", "Unable to load report."))
                val array = json.optJSONArray("rows") ?: org.json.JSONArray()
                val result = mutableListOf<AdminPaymentRow>()
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    result.add(AdminPaymentRow(
                        item.optString("customerName"),
                        item.optString("stbNumber"),
                        item.optString("mobileNumber"),
                        item.optString("area")
                    ))
                }
                mainHandler.post { rows = result; isLoading = false }
            } catch (e: Exception) {
                mainHandler.post {
                    errorMessage = e.message ?: "Unable to load report."
                    rows = emptyList()
                    isLoading = false
                }
            }
        }
    }

    LaunchedEffect(selectedPeriod, selectedType) { loadReport() }

    WatermarkedPage {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Payments") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { periodExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Select Period: " + selectedPeriod)
                    }
                    DropdownMenu(expanded = periodExpanded, onDismissRequest = { periodExpanded = false }) {
                        periods.forEach { value ->
                            DropdownMenuItem(text = { Text(value) }, onClick = { selectedPeriod = value; periodExpanded = false })
                        }
                    }
                }
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { typeExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Select Type: " + selectedType)
                    }
                    DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        types.forEach { value ->
                            DropdownMenuItem(text = { Text(value) }, onClick = { selectedType = value; typeExpanded = false })
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedPeriod + " - " + selectedType + " (" + rows.size + ")", modifier = Modifier.weight(1f), color = Navy, fontWeight = FontWeight.Bold)
                    IconButton(
                        enabled = !isLoading && errorMessage == null,
                        onClick = {
                            pdfRows = rows.toList()
                            pdfTitle = selectedPeriod + " - " + selectedType
                            pdfLauncher.launch("BCN_" + selectedPeriod + "_" + selectedType + ".pdf")
                        }
                    ) {
                        Text("PDF", color = Color(0xFFB42318), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    IconButton(
                        enabled = !isLoading && errorMessage == null,
                        onClick = {
                            excelRows = rows.toList()
                            excelTitle = selectedPeriod + " - " + selectedType
                            excelLauncher.launch("BCN_" + selectedPeriod + "_" + selectedType + ".xlsx")
                        }
                    ) {
                        Text("XLSX", color = Color(0xFF16803C), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }
                when {
                    isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    errorMessage != null -> Text(errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
                    rows.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No customers found for this selection.", color = Color(0xFF526579))
                    }
                    else -> {
                        Row(Modifier.fillMaxWidth().background(Navy).padding(8.dp)) {
                            Text("Customer Name", Modifier.weight(1.25f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Text("STB Number", Modifier.weight(0.85f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Text("Mobile Number", Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Text("Area", Modifier.weight(0.8f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                        androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            items(rows.size) { index ->
                                val item = rows[index]
                                Row(Modifier.fillMaxWidth().background(if (index % 2 == 0) Color.White.copy(alpha = 0.96f) else Color(0xFFEAF1F7)).padding(8.dp)) {
                                    Text(item.customerName, Modifier.weight(1.25f), color = Navy, fontSize = 10.sp)
                                    Text(item.stbNumber, Modifier.weight(0.85f), color = Navy, fontSize = 10.sp)
                                    Text(item.mobileNumber, Modifier.weight(1f), color = Navy, fontSize = 10.sp)
                                    Text(item.area, Modifier.weight(0.8f), color = Navy, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
