package com.chessmind.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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

private enum class Provider(val label: String, val model: String) {
    GEMINI("Google Gemini", "gemini-2.5-flash"),
    DEEPSEEK("DeepSeek", "deepseek-chat"),
    GROQ("Groq", "llama-3.3-70b-versatile"),
    CUSTOM("Özel OpenAI uyumlu API", "")
}
private enum class Tab(val label: String, val icon: String) {
    HOME("Ana Sayfa", "⌂"), LIVE("Canlı", "◉"), GAMES("Oyunlar", "♟"),
    ANALYSIS("Analiz", "▦"), COACH("AI Koç", "✦")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SecureApiKeyStore(applicationContext)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold, secondary = Gold, background = Bg, surface = Panel,
                onBackground = Cream, onSurface = Cream, onPrimary = Bg
            )) { ChessMindApp(store) }
        }
    }
}

@Composable
private fun ChessMindApp(store: SecureApiKeyStore) {
    var tab by remember { mutableStateOf(Tab.HOME) }
    var settings by remember { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = Bg) {
        if (settings) AiSettings(store) { settings = false }
        else Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item, onClick = { tab = item },
                            icon = { Text(item.icon, color = if (tab == item) Gold else Muted, fontSize = 20.sp) },
                            label = { Text(item.label, fontSize = 10.sp) },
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
                    Tab.HOME -> Home({ settings = true }, { tab = it })
                    Tab.LIVE -> Live()
                    Tab.GAMES -> Games()
                    Tab.ANALYSIS -> Analysis()
                    Tab.COACH -> Coach()
                }
            }
        }
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp), content = content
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
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(15.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        if (tag.isNotBlank()) Text(tag, color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
private fun Home(onSettings: () -> Unit, navigate: (Tab) -> Unit) {
    Page {
        PageHeader("ChessMind AI", "Satranç merkeziniz") {
            TextButton(onClick = onSettings) { Text("⚙ Ayarlar", color = Gold) }
        }
        Surface(color = Panel, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("OYUNUN HER ANINI ANLA", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                        Text("Bir hamleden fazlası.", color = Cream, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("♟", color = Gold, fontSize = 48.sp)
                }
                Text("Canlı turnuva yorumları, derin analiz ve kişisel AI koçun tek yerde.", color = Muted, fontSize = 13.sp)
                Button(onClick = { navigate(Tab.LIVE) }, colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)) {
                    Text("Canlı maçları keşfet  →", fontWeight = FontWeight.Bold)
                }
            }
        }
        Heading("ÇALIŞMA ALANI", "Hızlı erişim")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("Canlı maçlar", "Turnuva yayınları", "◉", Modifier.weight(1f)) { navigate(Tab.LIVE) }
            Tile("Analiz tahtası", "Pozisyon incele", "▦", Modifier.weight(1f)) { navigate(Tab.ANALYSIS) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("Oyun arşivi", "Geçmiş maçların", "♟", Modifier.weight(1f)) { navigate(Tab.GAMES) }
            Tile("AI koç", "Sorularını sor", "✦", Modifier.weight(1f)) { navigate(Tab.COACH) }
        }
        Heading("SİSTEM", "ChessMind bileşenleri")
        InfoCard("Stockfish 19", "Yerel analiz motoru", "LOCAL")
        InfoCard("AI sağlayıcıları", "Gemini · DeepSeek · Groq", "AYARLANABİLİR")
        InfoCard("Canlı turnuvalar", "Gerçek veri bağlantısı geliştirilecek", "PLANLANDI")
        Text("Arayüz prototipi · Örnek içerikler gerçek maç verisi değildir.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun Tile(title: String, subtitle: String, icon: String, modifier: Modifier = Modifier, click: () -> Unit) {
    Surface(modifier.clickable(onClick = click), color = Panel, shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(icon, color = Gold, fontSize = 25.sp)
            Text(title, color = Cream, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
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
    var fen by remember { mutableStateOf(com.github.bhlangonijr.chesslib.Board().getFen()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var history by remember { mutableStateOf(listOf<String>()) }
    var moveText by remember { mutableStateOf(listOf<String>()) }
    val board = remember(fen) {
        com.github.bhlangonijr.chesslib.Board().apply { loadFromFen(fen) }
    }
    val legalMoves = board.legalMoves()
    val legalTargets = remember(fen, selected) {
        if (selected == null) emptySet()
        else legalMoves.filter { it.from.toString().equals(selected, true) }
            .map { it.to.toString().lowercase() }.toSet()
    }
    val sideLabel = if (board.getSideToMove().name == "WHITE") "Beyaz" else "Siyah"
    val gameStatus = when {
        board.isMated() -> "Şah mat"
        board.isStaleMate() -> "Pat"
        board.isKingAttacked() -> "$sideLabel şah altında"
        else -> "$sideLabel oynuyor"
    }

    fun resetBoard() {
        val fresh = com.github.bhlangonijr.chesslib.Board()
        fen = fresh.getFen()
        selected = null
        history = emptyList()
        moveText = emptyList()
    }

    fun tapSquare(square: String) {
        val piece = board.getPiece(com.github.bhlangonijr.chesslib.Square.valueOf(square.uppercase()))
        if (selected != null && square in legalTargets) {
            val move = legalMoves.firstOrNull {
                it.from.toString().equals(selected, true) &&
                    it.to.toString().equals(square, true)
            }
            if (move != null) {
                val before = fen
                val movingSide = sideLabel
                board.doMove(move)
                history = history + before
                moveText = moveText + "$movingSide: ${move}"
                fen = board.getFen()
                selected = null
                return
            }
        }
        val isOwnPiece = piece != com.github.bhlangonijr.chesslib.Piece.NONE &&
            piece.name.startsWith(if (sideLabel == "Beyaz") "WHITE_" else "BLACK_")
        selected = if (isOwnPiece) square else null
    }

    Page {
        PageHeader("TAHTA STÜDYOSU", "Analiz tahtası")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("BAŞLANGIÇ POZİSYONU / FEN", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(gameStatus, color = Cream, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            TextButton(onClick = { resetBoard() }) { Text("Yeni oyun", color = Gold) }
        }
        Column(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .background(Color(0xFF82976A), RoundedCornerShape(5.dp)).padding(2.dp)
        ) {
            for (rank in 7 downTo 0) {
                Row(Modifier.weight(1f)) {
                    for (file in 0..7) {
                        val square = "${'a' + file}${rank + 1}"
                        val piece = board.getPiece(
                            com.github.bhlangonijr.chesslib.Square.valueOf(square.uppercase())
                        )
                        val isLight = (rank + file) % 2 == 1
                        val isSelected = selected == square
                        val isTarget = square in legalTargets
                        val base = if (isLight) Color(0xFFEEEED2) else Color(0xFF82976A)
                        val squareColor = when {
                            isSelected -> Color(0xFFE7C65A)
                            isTarget -> if (isLight) Color(0xFFC9D6A5) else Color(0xFF6E8756)
                            else -> base
                        }
                        Box(
                            Modifier.weight(1f).fillMaxHeight()
                                .background(squareColor)
                                .clickable { tapSquare(square) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != com.github.bhlangonijr.chesslib.Piece.NONE) {
                                Text(
                                    pieceGlyph(piece.name),
                                    color = Color(0xFF171717),
                                    fontSize = 29.sp,
                                    lineHeight = 30.sp
                                )
                            } else if (isTarget) {
                                Box(
                                    Modifier.fillMaxSize(0.25f)
                                        .background(Color(0x66504B36), RoundedCornerShape(50))
                                )
                            }
                            if (file == 0) {
                                Text(
                                    "${rank + 1}",
                                    Modifier.align(Alignment.TopStart).padding(start = 2.dp, top = 1.dp),
                                    color = if (isLight) Color(0xFF82976A) else Color(0xFFEEEED2),
                                    fontSize = 8.sp, fontWeight = FontWeight.Bold
                                )
                            }
                            if (rank == 0) {
                                Text(
                                    "${'a' + file}",
                                    Modifier.align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 0.dp),
                                    color = if (isLight) Color(0xFF82976A) else Color(0xFFEEEED2),
                                    fontSize = 8.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (history.isNotEmpty()) {
                        fen = history.last()
                        history = history.dropLast(1)
                        moveText = moveText.dropLast(1)
                        selected = null
                    }
                },
                enabled = history.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) { Text("↶ Geri al", color = Gold) }
            OutlinedButton(onClick = { selected = null }, modifier = Modifier.weight(1f)) {
                Text("Seçimi temizle", color = Gold)
            }
            Button(
                onClick = { resetBoard() }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)
            ) { Text("Sıfırla") }
        }
        Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("POZİSYON BİLGİSİ", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("Sıra: $sideLabel · $gameStatus", color = Cream, fontWeight = FontWeight.SemiBold)
                Text("FEN", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(fen, color = Muted, fontSize = 10.sp)
                Text("HAMLE GEÇMİŞİ", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (moveText.isEmpty()) "Henüz hamle yapılmadı." else moveText.takeLast(12).joinToString("  ·  "),
                    color = Muted, fontSize = 11.sp
                )
                Text(
                    "Yasal hamleler, şah kontrolü, rok, geçerken alma ve terfi satranç kuralları kütüphanesiyle doğrulanır. Terfi hamleleri şu an otomatik vezire dönüşür.",
                    color = Muted, fontSize = 10.sp
                )
            }
        }
        Text("Stockfish bağlantısı henüz eklenmedi; bu ekrandaki hamle doğrulaması satranç kuralları kütüphanesiyle yapılır.", color = Muted, fontSize = 10.sp)
    }
}

private fun pieceGlyph(piece: String): String = when (piece) {
    "WHITE_KING" -> "♔"
    "WHITE_QUEEN" -> "♕"
    "WHITE_ROOK" -> "♖"
    "WHITE_BISHOP" -> "♗"
    "WHITE_KNIGHT" -> "♘"
    "WHITE_PAWN" -> "♙"
    "BLACK_KING" -> "♚"
    "BLACK_QUEEN" -> "♛"
    "BLACK_ROOK" -> "♜"
    "BLACK_BISHOP" -> "♝"
    "BLACK_KNIGHT" -> "♞"
    "BLACK_PAWN" -> "♟"
    else -> ""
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
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)) { Text("AI koça gönder  →") }
        Text("Sohbet, gerçek AI bağlantısı eklendiğinde etkinleştirilecek.", color = Muted, fontSize = 10.sp)
    }
}
@Composable
private fun AiSettings(store: SecureApiKeyStore, onBack: () -> Unit) {
    var provider by remember { mutableStateOf(Provider.GEMINI) }
    var key by remember { mutableStateOf("") }
    var model by remember { mutableStateOf(Provider.GEMINI.model) }
    var reveal by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf(false) }
    LaunchedEffect(provider) {
        key = store.get(provider.name).orEmpty()
        model = store.get(provider.name + "_MODEL") ?: provider.model
        message = if (key.isNotBlank()) "Kayıtlı anahtar bulundu." else ""
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Geri", color = Gold) }
            Text("Yapay Zekâ Ayarları", color = Cream, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Text("Her sağlayıcının API anahtarını ayrı ayrı kaydedebilirsin. Anahtarlar bu cihazda şifrelenerek saklanır.", color = Muted, fontSize = 13.sp)
        Text("AI sağlayıcısı", color = Gold, fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(provider.label, Modifier.weight(1f), color = Cream); Text("⌄", color = Gold)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                Provider.entries.forEach { item -> DropdownMenuItem(text = { Text(item.label) }, onClick = { provider = item; menu = false }) }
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
        Button(onClick = {
            if (key.isBlank()) message = "Önce API anahtarı gir."
            else try {
                store.put(provider.name, key.trim()); store.put(provider.name + "_MODEL", model.trim())
                message = "Anahtar şifreli olarak kaydedildi."
            } catch (_: Exception) { message = "Kaydedilemedi. Güvenli depolamayı kontrol et." }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Bg)) { Text("Kaydet", fontWeight = FontWeight.Bold) }
        OutlinedButton(onClick = {
            store.remove(provider.name); store.remove(provider.name + "_MODEL"); key = ""; message = "Bu sağlayıcının anahtarı silindi."
        }, modifier = Modifier.fillMaxWidth()) { Text("Bu sağlayıcının anahtarını sil", color = Color(0xFFFFB4AB)) }
        if (message.isNotBlank()) Text(message, color = Gold, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Güvenlik", color = Gold, fontWeight = FontWeight.Bold)
                Text("API anahtarları Android Keystore tabanlı şifreleme ile yerel cihazda tutulur. Anahtarları GitHub'a veya başka kişilere gönderme. Uygulama silinirse anahtarlara erişim kaybolabilir.", color = Muted, fontSize = 12.sp)
            }
        }
        Text("Gerçek bağlantı testi ve otomatik sağlayıcı değiştirme, API istemcileri eklendiğinde etkinleşecek.", color = Muted, fontSize = 11.sp)
    }
}
