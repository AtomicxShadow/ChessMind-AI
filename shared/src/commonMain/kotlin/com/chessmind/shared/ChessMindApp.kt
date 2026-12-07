package com.chessmind.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFD6B46A)
private val Bg = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)
private val Panel2 = Color(0xFF25272D)
private val Muted = Color(0xFFAAA7A0)
private val Cream = Color(0xFFF4F0E6)

interface ApiKeyStore {
    val secureStorageAvailable: Boolean
    fun get(name: String): String?
    fun put(name: String, value: String)
    fun remove(name: String)
}

private enum class AppTab(val title: String, val glyph: String) {
    HOME("Ana Sayfa", "⌂"), LIVE("Canlı", "◉"), GAMES("Oyunlar", "♟"),
    ANALYSIS("Analiz", "▦"), COACH("AI Koç", "✦")
}
private enum class Provider(val title: String, val defaultModel: String) {
    GEMINI("Google Gemini", "gemini-2.5-flash"),
    DEEPSEEK("DeepSeek", "deepseek-chat"),
    GROQ("Groq", "llama-3.3-70b-versatile"),
    CUSTOM("Özel OpenAI uyumlu API", "")
}

@Composable
fun ChessMindApp(store: ApiKeyStore, browserPreview: Boolean = false) {
    var tab by remember { mutableStateOf(AppTab.HOME) }
    var settings by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, secondary = Gold, background = Bg, surface = Panel,
        onBackground = Cream, onSurface = Cream, onPrimary = Bg
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            if (settings) {
                AiSettings(store, browserPreview) { settings = false }
            } else {
                Scaffold(
                    containerColor = Bg,
                    bottomBar = {
                        NavigationBar(containerColor = Panel) {
                            AppTab.entries.forEach { item ->
                                NavigationBarItem(
                                    selected = tab == item,
                                    onClick = { tab = item },
                                    icon = { Text(item.glyph, color = if (tab == item) Gold else Muted, fontSize = 20.sp) },
                                    label = { Text(item.title, fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Gold, selectedTextColor = Gold,
                                        indicatorColor = Color(0xFF383226),
                                        unselectedIconColor = Muted, unselectedTextColor = Muted
                                    )
                                )
                            }
                        }
                    }
                ) { inset ->
                    Box(Modifier.fillMaxSize().padding(inset)) {
                        when (tab) {
                            AppTab.HOME -> Home({ settings = true }, { tab = it })
                            AppTab.LIVE -> Live()
                            AppTab.GAMES -> Games()
                            AppTab.ANALYSIS -> Analysis()
                            AppTab.COACH -> Coach()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        content = content
    )
}
@Composable
private fun PageHeader(kicker: String, title: String, action: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(kicker.uppercase(), color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text(title, color = Cream, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        action?.invoke()
    }
}
@Composable
private fun Heading(kicker: String, title: String) {
    Column {
        Text(kicker, color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(title, color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
private fun InfoCard(title: String, subtitle: String, tag: String = "") {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        if (tag.isNotBlank()) Text(tag, color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
private fun Home(onSettings: () -> Unit, navigate: (AppTab) -> Unit) {
    Page {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = Color(0xFF30291D),
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.size(43.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("♟", color = Gold, fontSize = 25.sp)
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("CHESSMIND", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("Satranç çalışma alanın", color = Muted, fontSize = 11.sp)
            }
            Surface(
                onClick = onSettings,
                color = Panel,
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.size(43.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("⚙", color = Cream, fontSize = 21.sp)
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().padding(top = 5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("HOŞ GELDİN", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Text("Oyununun kontrolü\nsende olsun.", color = Cream, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
            Text("Analiz et, keşfet ve her partiden yeni bir şey öğren.", color = Muted, fontSize = 13.sp)
        }

        Surface(
            color = Panel,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF51432A), RoundedCornerShape(22.dp))
        ) {
            Box {
                Box(
                    Modifier.align(Alignment.TopEnd).size(130.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0x553F3523), Color.Transparent)),
                            RoundedCornerShape(bottomStart = 100.dp)
                        )
                )
                Column(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFF332B1D), shape = RoundedCornerShape(8.dp)) {
                            Text("  ♛  ANALİZ & GELİŞİM  ", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 7.dp))
                        }
                        Spacer(Modifier.weight(1f))
                        Text("01 / 05", color = Muted, fontSize = 10.sp)
                    }
                    Text("Her hamlenin\nbir nedeni var.", color = Cream, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Tahtayı incele, kritik fikirleri keşfet ve satranç anlayışını geliştir.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Button(
                        onClick = { navigate(AppTab.ANALYSIS) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg),
                        contentPadding = PaddingValues(horizontal = 17.dp, vertical = 11.dp)
                    ) {
                        Text("Analiz tahtasını aç  →", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("ÇALIŞMA ALANI", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Text("Nereye geçiyoruz?", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text("4 MODÜL", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("Canlı maçlar", "Turnuvaları takip et", "◉", "CANLI", Modifier.weight(1f)) { navigate(AppTab.LIVE) }
            Tile("Analiz tahtası", "Pozisyonu incele", "▦", "STOCKFISH", Modifier.weight(1f)) { navigate(AppTab.ANALYSIS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("Oyun arşivi", "Geçmiş partilerin", "♟", "CHESS.COM", Modifier.weight(1f)) { navigate(AppTab.GAMES) }
            Tile("AI koç", "Satranç soruların", "✦", "AI ASİSTAN", Modifier.weight(1f)) { navigate(AppTab.COACH) }
        }

        Column(
            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(17.dp)).padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SİSTEM DURUMU", color = Cream, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("BİLGİ", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            StatusLine("Stockfish 19", "Yerel motor entegrasyonu", "HAZIRLIKTA")
            Divider(color = Color(0xFF34363B))
            StatusLine("AI sağlayıcıları", "Gemini · DeepSeek · Groq", "AYARLANABİLİR")
            Divider(color = Color(0xFF34363B))
            StatusLine("Canlı turnuvalar", "Veri bağlantısı bekleniyor", "GELİŞTİRİLİYOR")
        }
        Text("ChessMind AI  •  Ortak Compose arayüzü", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun StatusLine(title: String, detail: String, status: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Cream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 10.sp)
        }
        Text(status, color = Gold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Tile(
    title: String,
    subtitle: String,
    glyph: String,
    tag: String,
    modifier: Modifier = Modifier,
    click: () -> Unit
) {
    Surface(
        onClick = click,
        color = Panel,
        shape = RoundedCornerShape(17.dp),
        modifier = modifier.border(1.dp, Color(0xFF303238), RoundedCornerShape(17.dp))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFF30291D), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(glyph, color = Gold, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(tag, color = Gold, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            }
            Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
    }
}
@Composable
private fun Live() {
    Page {
        PageHeader("CANLI MERKEZ", "Turnuvalar")
        Surface(color = Panel, shape = RoundedCornerShape(17.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CANLI YAYINLAR", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Satranç dünyasından maçları tek ekranda takip et.", color = Cream, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Turnuva veri sağlayıcısı henüz bağlanmadı. Gerçek yayınlar bağlantı hazır olduğunda burada görünecek.", color = Muted, fontSize = 12.sp)
            }
        }
        Heading("KEŞFET", "Turnuva kategorileri")
        InfoCard("Dünya Şampiyonası", "Klasik ve hızlı formatlar", "YAKINDA")
        InfoCard("Adaylar Turnuvası", "Şampiyonluk adayları", "YAKINDA")
        InfoCard("Diğer canlı turnuvalar", "Erişilebilir yayınlar", "YAKINDA")
        Heading("MAÇ DENEYİMİ", "Maç ekranında olacaklar")
        InfoCard("Canlı satranç tahtası", "Hamle geldikçe otomatik güncelleme", "PLAN")
        InfoCard("Otomatik AI yorumları", "Önemli hamlelerin açıklaması", "PLAN")
        InfoCard("Maça özel sohbet", "Pozisyon hakkında soru sor", "PLAN")
    }
}
@Composable
private fun Games() {
    Page {
        PageHeader("OYUN KÜTÜPHANESİ", "Oyunlarım")
        Text("Chess.com veya Lichess hesabını bağlayarak oyun arşivini incele.", color = Muted, fontSize = 13.sp)
        InfoCard("Chess.com", "Kullanıcı adıyla herkese açık oyunları getir", "BAĞLANACAK")
        InfoCard("Lichess", "Oyun geçmişini ve PGN kayıtlarını getir", "BAĞLANACAK")
        Heading("İNCELEME ARAÇLARI", "Her oyundan öğren")
        InfoCard("Oyun analizi", "Hamle kalitesi ve kritik anlar")
        InfoCard("Hamle sınıflandırma", "En iyi · İyi · Hata · Kaçırılan fırsat")
        Text("Hesap bağlantıları henüz etkin değil. Bu ekran arayüz taslağıdır.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun Analysis() {
    Page {
        PageHeader("TAHTA STÜDYOSU", "Analiz tahtası")
        PlatformAnalysisBoard()
        Text("Stockfish bağlantısı henüz eklenmedi. Tahtanın kurallar motoru Android tarafında çalışır; web önizlemesi görsel arayüzü gösterir.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun Coach() {
    var question by remember { mutableStateOf("") }
    Page {
        PageHeader("KİŞİSEL SATRANÇ ASİSTANI", "AI Koç")
        Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("✦  HAMLELERİN ARKASINDAKİ FİKRİ KEŞFET", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Bir pozisyonu anlamak için doğru soruyu sor.", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("AI koç; Stockfish değerlendirmesi, aday hamleler ve oyun bağlamıyla desteklenecek.", color = Muted, fontSize = 12.sp)
            }
        }
        Heading("ÖRNEK SORULAR", "Neler sorabilirsin?")
        listOf("Bu hamlenin amacı ne?", "Rakibin tehdidi nedir?", "Hangi taşım kötü konumda?", "Bu pozisyonda planım ne olmalı?").forEach {
            Row(Modifier.fillMaxWidth().background(Panel2, RoundedCornerShape(12.dp)).padding(13.dp)) {
                Text("✦", color = Gold); Spacer(Modifier.width(10.dp)); Text(it, color = Cream, fontSize = 13.sp)
            }
        }
        OutlinedTextField(question, { question = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Satranç hakkında bir şey sor...") }, minLines = 2)
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)) {
            Text("AI koça gönder  →")
        }
        Text("Sohbet, gerçek AI bağlantısı eklendiğinde etkinleştirilecek.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun AiSettings(store: ApiKeyStore, browserPreview: Boolean, onBack: () -> Unit) {
    var provider by remember { mutableStateOf(Provider.GEMINI) }
    var key by remember { mutableStateOf("") }
    var model by remember { mutableStateOf(Provider.GEMINI.defaultModel) }
    var reveal by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    LaunchedEffect(provider) {
        key = if (store.secureStorageAvailable) store.get(provider.name).orEmpty() else ""
        model = store.get(provider.name + "_MODEL") ?: provider.defaultModel
        message = if (key.isNotBlank()) "Kayıtlı anahtar bulundu." else ""
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Geri", color = Gold) }
            Text("Yapay Zekâ Ayarları", color = Cream, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Text("Her sağlayıcının API anahtarını ayrı ayrı kaydedebilirsin.", color = Muted, fontSize = 13.sp)
        Text("AI sağlayıcısı", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(provider.title, Modifier.weight(1f), color = Cream); Text("⌄", color = Gold)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                Provider.entries.forEach { item -> DropdownMenuItem(text = { Text(item.title) }, onClick = { provider = item; menu = false }) }
            }
        }
        Text("API token", color = Gold, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            key, { key = it; message = "" }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("API anahtarını buraya yapıştır") }, singleLine = true,
            visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { TextButton(onClick = { reveal = !reveal }) { Text(if (reveal) "Gizle" else "Göster", color = Gold) } }
        )
        Text("Model adı", color = Gold, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(model, { model = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Model kimliği") })
        Button(
            onClick = {
                if (browserPreview || !store.secureStorageAvailable) message = "Web önizlemesinde API anahtarı kaydedilmez. Güvenlik için Android uygulamasını kullan."
                else if (key.isBlank()) message = "Önce API anahtarı gir."
                else try {
                    store.put(provider.name, key.trim())
                    store.put(provider.name + "_MODEL", model.trim())
                    message = "Anahtar cihazda şifreli olarak kaydedildi."
                } catch (_: Exception) { message = "Kaydedilemedi. Güvenli depolamayı kontrol et." }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)
        ) { Text("Kaydet", fontWeight = FontWeight.Bold) }
        OutlinedButton(
            onClick = {
                if (store.secureStorageAvailable) {
                    store.remove(provider.name); store.remove(provider.name + "_MODEL")
                }
                key = ""; message = if (browserPreview) "Web önizlemesinde kayıtlı anahtar yok." else "Bu sağlayıcının anahtarı silindi."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Bu sağlayıcının anahtarını sil", color = Color(0xFFFFB4AB)) }
        if (message.isNotBlank()) Text(message, color = Gold, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Güvenlik", color = Gold, fontWeight = FontWeight.Bold)
                Text(
                    if (browserPreview) "Bu web sayfası yalnızca arayüz önizlemesidir. API anahtarları tarayıcıda saklanmaz ve herhangi bir sunucuya gönderilmez."
                    else "API anahtarları Android Keystore tabanlı şifreleme ile yerel cihazda tutulur. Anahtarları GitHub'a veya başka kişilere gönderme.",
                    color = Muted, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
expect fun PlatformAnalysisBoard()
