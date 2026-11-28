package com.ultragram.android.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultragram.android.data.AppSettings
import com.ultragram.android.data.WebSocketManager
import com.ultragram.android.data.model.User
import com.ultragram.android.data.network.NetworkModule
import com.ultragram.android.data.network.friendlyMessage
import com.ultragram.android.ui.theme.*
import kotlinx.coroutines.launch

private val BgDeep = Color(0xFF05050A)
private val BgCard = Color(0xFF0F0F1A)
private val BgField = Color(0xFF16162A)
private val BorderSubtle = Color(0xFF2A2A4A)
private val GradientStart = Color(0xFF8657FF)
private val GradientEnd = Color(0xFF3C8DFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: androidx.navigation.NavController) {
    var user by remember { mutableStateOf<User?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadProfile() {
        loading = true
        error = null
        scope.launch {
            try {
                val me = NetworkModule.api.me()
                user = me
                displayName = me.profile?.displayName ?: ""
                bio = me.profile?.bio ?: ""
            } catch (e: Exception) {
                error = e.friendlyMessage()
                if (e is retrofit2.HttpException && e.code() == 401) {
                    AppSettings.clearSession()
                    navController.navigate("auth") {
                        popUpTo("profile") { inclusive = true }
                    }
                }
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadProfile() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDeep),
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            try { NetworkModule.api.logout() } catch (_: Exception) { }
                            AppSettings.clearSession()
                            WebSocketManager.disconnect()
                            navController.navigate("auth") {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Выйти", tint = UgMuted)
                    }
                }
            )
        },
        containerColor = BgDeep
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (loading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GradientStart)
                }
                return@Column
            }
            error?.let {
                Text(it, color = UgDanger)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { loadProfile() }) { Text("Повторить") }
                return@Column
            }

            val u = user ?: return@Column
            val verified = u.verification != "Unverified"

            // Avatar
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(colors = listOf(GradientStart, GradientEnd))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    (u.profile?.displayName ?: "U").take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 36.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                u.profile?.displayName ?: "Без имени",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                u.profile?.username?.let { "@$it" } ?: "username не задан",
                color = UgMuted,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(8.dp))

            // Verification badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (verified) Color(0xFF22C55E).copy(alpha = 0.15f) else UgMuted.copy(alpha = 0.15f)
            ) {
                Text(
                    if (verified) "✓ ${u.verification}" else "Не верифицирован",
                    color = if (verified) Color(0xFF22C55E) else UgMuted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(Modifier.height(20.dp))

            // Info cards
            InfoCard(label = "Роли", value = if (u.roles.isEmpty()) "нет" else u.roles.joinToString(", "))
            u.phone?.let { InfoCard(label = "Телефон", value = it) }
            u.email?.let { InfoCard(label = "Email", value = it) }
            InfoCard(label = "Баланс", value = "${u.balance} огоньков 🔥")

            Spacer(Modifier.height(24.dp))

            // Edit section
            if (editing) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BgCard)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Редактирование", fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Отображаемое имя") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GradientStart,
                                unfocusedBorderColor = BorderSubtle,
                                focusedContainerColor = BgField,
                                unfocusedContainerColor = BgField,
                                cursorColor = GradientStart
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("О себе") },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GradientStart,
                                unfocusedBorderColor = BorderSubtle,
                                focusedContainerColor = BgField,
                                unfocusedContainerColor = BgField,
                                cursorColor = GradientStart
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = !saving,
                                onClick = {
                                    saving = true
                                    saveMessage = null
                                    scope.launch {
                                        try {
                                            NetworkModule.api.updateProfile(
                                                mapOf(
                                                    "display_name" to displayName.trim(),
                                                    "bio" to bio.trim()
                                                )
                                            )
                                            saveMessage = "Профиль сохранён"
                                            editing = false
                                            loadProfile()
                                        } catch (e: Exception) {
                                            saveMessage = e.friendlyMessage()
                                        } finally {
                                            saving = false
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = GradientStart)
                            ) {
                                Text(if (saving) "Сохранение…" else "Сохранить")
                            }
                            OutlinedButton(
                                onClick = { editing = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Отмена")
                            }
                        }
                    }
                }
            } else {
                Button(
                    onClick = { editing = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GradientStart)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Редактировать профиль")
                }
            }

            saveMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = if (it.contains("сохранён")) Color(0xFF22C55E) else UgDanger)
            }

            Spacer(Modifier.height(24.dp))

            // About section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("О приложении", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Text("UltraGram Android ${com.ultragram.android.BuildConfig.VERSION_NAME} (${com.ultragram.android.BuildConfig.VERSION_CODE})", color = UgMuted)
                    Text("NoInfoTeam", color = UgMuted)
                    Text("OWN PLATFORM. OWN ECOSYSTEM. OWN FUTURE.", color = UgMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = UgMuted, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.White, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF05050A)
@Composable
fun ProfileScreenPreview() {
    UltraGramTheme {
    }
}
