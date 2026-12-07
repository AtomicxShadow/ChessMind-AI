package com.chessmind.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFD6B46A)
private val Background = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Muted = Color(0xFFAAA7A0)

private enum class AiProvider(val title: String, val defaultModel: String) {
    GEMINI("Google Gemini", "gemini-2.5-flash"),
    DEEPSEEK("DeepSeek", "deepseek-chat"),
    GROQ("Groq", "llama-3.3-70b-versatile"),
    CUSTOM("Özel OpenAI uyumlu API", "")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val keyStore = SecureApiKeyStore(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold,
                background = Background,
                surface = Panel,
                onBackground = Color(0xFFF4F0E6),
                onSurface = Color(0xFFF4F0E6)
            )) {
                ChessMindHome(keyStore)
            }
        }
    }
}

@Composable
private fun ChessMindHome(keyStore: SecureApiKeyStore) {
    var settingsOpen by remember { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = Background) {
        if (settingsOpen) {
            AiSettingsScreen(keyStore, onBack = { settingsOpen = false })
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CHESSMIND", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("AI", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { settingsOpen = true }) {
                        Text("⚙ Ayarlar", color = Gold)
                    }
                }
                Text("Satranç, sadece hamlelerden ibaret değil.", color = Color(0xFFD8D5CD), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                FeatureCard("Canlı Maçlar", "Turnuvaları izle, hamleleri AI koçla yorumla.", "LIVE")
                FeatureCard("Oyunlarım", "Chess.com ve Lichess oyun arşivini incele.", "GAMES")
                FeatureCard("Analiz Tahtası", "Kendi varyantlarını oluştur ve Stockfish ile incele.", "ANALYSIS")
                FeatureCard("AI Koç", "Pozisyon hakkında doğal dille soru sor.", "COACH")
                Text("Geliştirme sürümü · AI sağlayıcı ayarları hazırlanıyor.", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AiSettingsScreen(keyStore: SecureApiKeyStore, onBack: () -> Unit) {
    var provider by remember { mutableStateOf(AiProvider.GEMINI) }
    var apiKey by remember { mutableStateOf("") }
    var model by remember { mutableStateOf(AiProvider.GEMINI.defaultModel) }
    var showKey by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(provider) {
        apiKey = keyStore.get(provider.name).orEmpty()
        model = if (provider == AiProvider.CUSTOM) "" else provider.defaultModel
        savedMessage = if (apiKey.isNotBlank()) "Bu sağlayıcı için kayıtlı anahtar bulundu." else ""
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Geri", color = Gold) }
            Spacer(Modifier.width(8.dp))
            Text("Yapay Zekâ Ayarları", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Text("Her sağlayıcının API anahtarını ayrı ayrı kaydedebilirsin. Anahtarlar bu cihazda şifrelenerek saklanır.", color = Muted, fontSize = 13.sp)
        Text("AI sağlayıcısı", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { menuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(provider.title, modifier = Modifier.weight(1f), color = Color.White)
                Text("⌄", color = Gold)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                AiProvider.entries.forEach { item ->
                    DropdownMenuItem(text = { Text(item.title) }, onClick = {
                        provider = item
                        menuExpanded = false
                    })
                }
            }
        }
        Text("API token", color = Gold, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it; savedMessage = "" },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("API anahtarını buraya yapıştır") },
            singleLine = true,
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showKey = !showKey }) {
                    Text(if (showKey) "Gizle" else "Göster", color = Gold)
                }
            }
        )
        Text("Model adı", color = Gold, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Model kimliği") }
        )
        Button(
            onClick = {
                if (apiKey.isBlank()) {
                    savedMessage = "Önce bir API anahtarı gir."
                } else {
                    try {
                        keyStore.put(provider.name, apiKey.trim())
                        keyStore.put(provider.name + "_MODEL", model.trim())
                        savedMessage = "Anahtar bu cihaza şifreli olarak kaydedildi."
                    } catch (error: Exception) {
                        savedMessage = "Kaydedilemedi. Cihazın güvenli depolamasını kontrol et."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Background)
        ) { Text("Kaydet", fontWeight = FontWeight.Bold) }
        OutlinedButton(
            onClick = {
                keyStore.remove(provider.name)
                keyStore.remove(provider.name + "_MODEL")
                apiKey = ""
                savedMessage = "Bu sağlayıcının kayıtlı anahtarı silindi."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Bu sağlayıcının anahtarını sil", color = Color(0xFFFFB4AB)) }
        if (savedMessage.isNotBlank()) {
            Text(savedMessage, color = if (savedMessage.contains("silindi") || savedMessage.contains("kaydedildi") || savedMessage.contains("bulundu")) Gold else Color(0xFFFFB4AB), fontSize = 12.sp)
        }
        Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Güvenlik notu", color = Gold, fontWeight = FontWeight.Bold)
                Text("API anahtarları Android Keystore tabanlı şifreleme ile yerel cihazda tutulur. Anahtarları GitHub'a veya başka kişilere gönderme. Uygulama silinirse kayıtlı anahtarlar da erişilemez hâle gelebilir.", color = Muted, fontSize = 12.sp)
            }
        }
        Text("Bağlantı testi ve otomatik sağlayıcı değiştirme sonraki aşamada API istemcileri eklendiğinde etkinleştirilecek.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, tag: String) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
        Text(tag, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}
