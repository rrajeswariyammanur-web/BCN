package com.bcn.broadband

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val Navy = Color(0xFF102A43)
private val Blue = Color(0xFF1769AA)
private val Pale = Color(0xFFF3F7FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BCNApp() }
    }
}

private enum class AgentPage { MENU, CURRENT_MONTH }

@Composable
fun BCNApp() {
    var selectedRole by remember { mutableStateOf<String?>(null) }
    var agentPage by remember { mutableStateOf(AgentPage.MENU) }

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
                    agentPage = AgentPage.MENU
                }
            )
            selectedRole == "Collection Agents" && agentPage == AgentPage.CURRENT_MONTH ->
                CurrentMonthCollectionScreen(onBack = { agentPage = AgentPage.MENU })
            selectedRole == "Collection Agents" ->
                CollectionAgentMenu(
                    onBack = { selectedRole = null },
                    onCurrentMonth = { agentPage = AgentPage.CURRENT_MONTH }
                )
            else -> RolePlaceholder(
                role = selectedRole!!,
                onBack = { selectedRole = null }
            )
        }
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
            model = "https://raw.githubusercontent.com/rrajeswariyammanur-web/BCN/main/assets/bcn-broadband-logo.png",
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(220.dp)
                .align(Alignment.Center)
                .alpha(0.07f)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = "https://raw.githubusercontent.com/rrajeswariyammanur-web/BCN/main/assets/bcn-broadband-logo.png",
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
private fun CollectionAgentMenu(onBack: () -> Unit, onCurrentMonth: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Collection Agents") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Pale
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Collection", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onCurrentMonth),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = Blue, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Current Month Collection", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("View this month's customer collection list", color = Color(0xFF64748B), fontSize = 12.sp)
                    }
                    Text("›", color = Blue, fontSize = 28.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrentMonthCollectionScreen(onBack: () -> Unit) {
    val month = remember {
        LocalDate.now().month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
    }
    var refreshCount by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Current Month Collection") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { refreshCount++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        containerColor = Pale
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(month, color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Customer collection list", color = Color(0xFF64748B), fontSize = 13.sp)
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Secure data connection required", color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "The collection screen is ready. We still need to configure secure access between this app and your Google Sheet before customer records can appear here.",
                            color = Color(0xFF526579),
                            fontSize = 13.sp
                        )
                        Text("Refresh requests: $refreshCount", color = Color(0xFF64748B), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RolePlaceholder(role: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(role) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Pale
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AsyncImage(
                model = "https://raw.githubusercontent.com/rrajeswariyammanur-web/BCN/main/assets/bcn-broadband-logo.png",
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(220.dp)
                    .align(Alignment.Center)
                    .alpha(0.07f)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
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
