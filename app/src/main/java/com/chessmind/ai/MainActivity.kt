package com.chessmind.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFD6B46A)
private val Background = Color(0xFF101114)
private val Panel = Color(0xFF1B1D22)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold,
                background = Background,
                surface = Panel,
                onBackground = Color(0xFFF4F0E6),
                onSurface = Color(0xFFF4F0E6)
            )) {
                ChessMindHome()
            }
        }
    }
}

@Composable
private fun ChessMindHome() {
    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("CHESSMIND", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("AI", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Text("♟", color = Gold, fontSize = 34.sp)
            }

            Text(
                "Satranç, sadece hamlelerden ibaret değil.",
                color = Color(0xFFD8D5CD),
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )

            FeatureCard("Canlı Maçlar", "Turnuvaları izle, hamleleri AI koçla yorumla.", "LIVE")
            FeatureCard("Oyunlarım", "Chess.com ve Lichess oyun arşivini incele.", "GAMES")
            FeatureCard("Analiz Tahtası", "Kendi varyantlarını oluştur ve Stockfish ile incele.", "ANALYSIS")
            FeatureCard("AI Koç", "Pozisyon hakkında doğal dille soru sor.", "COACH")

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "İlk geliştirme sürümü · Motor ve çevrimiçi servisler henüz bağlanmadı.",
                color = Color(0xFF99958C),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, tag: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFFAAA7A0), fontSize = 12.sp, lineHeight = 17.sp)
        }
        Text(tag, color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}
