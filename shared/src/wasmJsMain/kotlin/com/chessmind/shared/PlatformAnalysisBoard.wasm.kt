package com.chessmind.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val WebGold = Color(0xFFD6B46A)
private val WebPanel = Color(0xFF1B1D22)
private val WebCream = Color(0xFFF4F0E6)
private val WebMuted = Color(0xFFAAA7A0)

@Composable
actual fun PlatformAnalysisBoard() {
    val start = listOf(
        listOf("♜","♞","♝","♛","♚","♝","♞","♜"),
        List(8) { "♟" }, List(8) { "" }, List(8) { "" },
        List(8) { "" }, List(8) { "" }, List(8) { "♙" },
        listOf("♖","♘","♗","♕","♔","♗","♘","♖")
    )
    var selected by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("WEB TAHTA ÖNİZLEMESİ", color = WebGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("Başlangıç pozisyonu", color = WebCream, fontWeight = FontWeight.SemiBold)
            }
            Text("GÖRSEL", color = WebGold, fontSize = 9.sp)
        }
        Column(Modifier.fillMaxWidth().aspectRatio(1f).background(Color(0xFF82976A), RoundedCornerShape(5.dp)).padding(2.dp)) {
            for (rank in 0..7) {
                Row(Modifier.weight(1f)) {
                    for (file in 0..7) {
                        val square = "${'a' + file}${8 - rank}"
                        val light = (rank + file) % 2 == 1
                        Box(
                            Modifier.weight(1f).fillMaxHeight()
                                .background(if (selected == square) Color(0xFFE7C65A) else if (light) Color(0xFFEEEED2) else Color(0xFF82976A))
                                .clickable { selected = square },
                            contentAlignment = Alignment.Center
                        ) {
                            val piece = start[rank][file]
                            if (piece.isNotEmpty()) Text(piece, color = Color(0xFF171717), fontSize = 29.sp)
                            if (file == 0) Text("${8-rank}", Modifier.align(Alignment.TopStart).padding(2.dp), color = if (light) Color(0xFF82976A) else Color(0xFFEEEED2), fontSize = 8.sp)
                            if (rank == 7) Text("${'a'+file}", Modifier.align(Alignment.BottomEnd).padding(2.dp), color = if (light) Color(0xFF82976A) else Color(0xFFEEEED2), fontSize = 8.sp)
                        }
                    }
                }
            }
        }
        Surface(color = WebPanel, shape = RoundedCornerShape(12.dp)) {
            Text(selected?.let { "Seçili kare: $it" } ?: "Bir kareye dokunarak seçebilirsin.", Modifier.fillMaxWidth().padding(12.dp), color = WebMuted, fontSize = 11.sp)
        }
        Text("Web önizlemesi ortak ekran tasarımını gösterir. Hamle kuralları ve motor bağlantısı web hedefi için ayrıca uyarlanacak.", color = WebMuted, fontSize = 10.sp)
    }
}
