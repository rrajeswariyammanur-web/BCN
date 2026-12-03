package com.bcn.broadband

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Groups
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

private val Navy = Color(0xFF102A43)
private val Blue = Color(0xFF1769AA)
private val Pale = Color(0xFFF3F7FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BCNApp() }
    }
}

@Composable
fun BCNApp() {
    var selectedRole by remember { mutableStateOf<String?>(null) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            secondary = Color(0xFF19A7A0),
            background = Pale
        )
    ) {
        if (selectedRole == null) {
            WelcomeScreen(
                onAdmin = { selectedRole = "Admin" },
                onAgent = { selectedRole = "Collection Agents" }
            )
        } else {
            RolePlaceholder(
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
                    .fillMaxWidth(0.72f)
                    .height(150.dp)
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .padding(12.dp)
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
