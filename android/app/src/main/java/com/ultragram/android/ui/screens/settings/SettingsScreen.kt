package com.ultragram.android.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultragram.android.BuildConfig
import com.ultragram.android.data.AppSettings
import com.ultragram.android.data.WebSocketManager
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
fun SettingsScreen(navController: androidx.navigation.NavController) {
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDeep),
                actions = {
                    IconButton(onClick = {
                        AppSettings.clearSession()
                        WebSocketManager.disconnect()
                        navController.navigate("auth") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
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
                .padding(16.dp)
        ) {
            // Account section
            SectionHeader("Аккаунт")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                Text(
                    if (AppSettings.isLoggedIn()) "Выполнен вход" else "Вход не выполнен",
                    color = if (AppSettings.isLoggedIn()) Color(0xFF22C55E) else UgMuted,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        AppSettings.clearSession()
                        WebSocketManager.disconnect()
                        navController.navigate("auth") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = UgDanger.copy(alpha = 0.8f))
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Выйти из аккаунта")
                }
            }

            Spacer(Modifier.height(24.dp))

            // About section
            SectionHeader("О приложении")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                InfoRow("Продукт", "UltraGram")
                InfoRow("Компания", "NoInfoTeam")
                InfoRow("Версия", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                InfoRow("Пакет", BuildConfig.APPLICATION_ID)
                InfoRow("Сборка", if (BuildConfig.DEBUG) "debug (HTTP для разработки)" else "release (только HTTPS)")
                Spacer(Modifier.height(8.dp))
                Text(
                    "OWN PLATFORM. OWN ECOSYSTEM. OWN FUTURE.",
                    color = UgMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Spacer(Modifier.height(24.dp))

            // Legal documents
            SectionHeader("Документы")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                LegalItem("Политика конфиденциальности")
                LegalItem("Условия использования")
                LegalItem("Правила сообщества")
                LegalItem("Политика безопасности")
                LegalItem("Удаление аккаунта")
                LegalItem("Авторские права")
            }

            Spacer(Modifier.height(24.dp))

            // Company
            SectionHeader("Компания")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                Text("NoInfoTeam", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text(
                    "UltraGram — самостоятельная платформа общения. Не является клиентом других сервисов.",
                    color = UgMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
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

@Composable
private fun LegalItem(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text("→", color = UgMuted)
    }
    HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
}

@Preview(showBackground = true, backgroundColor = 0xFF05050A)
@Composable
fun SettingsScreenPreview() {
    UltraGramTheme {
    }
}
