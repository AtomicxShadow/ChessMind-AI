package com.chessmind.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square

private val BoardGold = Color(0xFFD6B46A)
private val BoardBg = Color(0xFF101114)
private val BoardPanel = Color(0xFF1B1D22)
private val BoardMuted = Color(0xFFAAA7A0)
private val BoardCream = Color(0xFFF4F0E6)

@Composable
actual fun PlatformAnalysisBoard() {
    var fen by remember { mutableStateOf(Board().getFen()) }
    var selected by remember { mutableStateOf<String?>(null) }
    var history by remember { mutableStateOf(listOf<String>()) }
    val board = remember(fen) { Board().apply { loadFromFen(fen) } }
    val legal = board.legalMoves()
    val whiteTurn = board.getSideToMove().name == "WHITE"
    val targets = remember(fen, selected) {
        if (selected == null) emptySet()
        else legal.filter { it.from.toString().equals(selected, true) }
            .map { it.to.toString().lowercase() }.toSet()
    }
    val status = when {
        board.isMated() -> "Şah mat"
        board.isStaleMate() -> "Pat"
        board.isKingAttacked() -> if (whiteTurn) "Beyaz şah altında" else "Siyah şah altında"
        else -> if (whiteTurn) "Beyaz oynuyor" else "Siyah oynuyor"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("BAŞLANGIÇ POZİSYONU / FEN", color = BoardGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(status, color = BoardCream, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { fen = Board().getFen(); selected = null; history = emptyList() }) {
                Text("Yeni oyun", color = BoardGold)
            }
        }
        Column(Modifier.fillMaxWidth().aspectRatio(1f).background(Color(0xFF82976A), RoundedCornerShape(5.dp)).padding(2.dp)) {
            for (rank in 7 downTo 0) {
                Row(Modifier.weight(1f)) {
                    for (file in 0..7) {
                        val square = "${'a' + file}${rank + 1}"
                        val piece = board.getPiece(Square.valueOf(square.uppercase()))
                        val light = (rank + file) % 2 == 1
                        val target = square in targets
                        val squareColor = when {
                            selected == square -> Color(0xFFE7C65A)
                            target -> if (light) Color(0xFFC9D6A5) else Color(0xFF6E8756)
                            light -> Color(0xFFEEEED2)
                            else -> Color(0xFF82976A)
                        }
                        Box(
                            Modifier.weight(1f).fillMaxHeight().background(squareColor).clickable {
                                if (selected != null && target) {
                                    val move = legal.firstOrNull {
                                        it.from.toString().equals(selected, true) && it.to.toString().equals(square, true)
                                    }
                                    if (move != null) {
                                        history = history + fen
                                        board.doMove(move)
                                        fen = board.getFen()
                                        selected = null
                                    }
                                } else {
                                    val own = piece != Piece.NONE && piece.name.startsWith(if (whiteTurn) "WHITE_" else "BLACK_")
                                    selected = if (own) square else null
                                }
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != Piece.NONE) Text(glyph(piece.name), color = Color(0xFF171717), fontSize = 29.sp)
                            else if (target) Box(Modifier.fillMaxSize(.24f).background(Color(0x66504B36), RoundedCornerShape(50)))
                            if (file == 0) Text("${rank + 1}", Modifier.align(Alignment.TopStart).padding(2.dp), color = if (light) Color(0xFF82976A) else Color(0xFFEEEED2), fontSize = 8.sp)
                            if (rank == 0) Text("${'a' + file}", Modifier.align(Alignment.BottomEnd).padding(2.dp), color = if (light) Color(0xFF82976A) else Color(0xFFEEEED2), fontSize = 8.sp)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { if (history.isNotEmpty()) { fen = history.last(); history = history.dropLast(1); selected = null } },
                enabled = history.isNotEmpty(), modifier = Modifier.weight(1f)
            ) { Text("↶ Geri al", color = BoardGold) }
            OutlinedButton(onClick = { selected = null }, modifier = Modifier.weight(1f)) { Text("Seçimi temizle", color = BoardGold) }
            Button(onClick = { fen = Board().getFen(); selected = null; history = emptyList() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = BoardGold, contentColor = BoardBg)) { Text("Sıfırla") }
        }
        Surface(color = BoardPanel, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("POZİSYON BİLGİSİ", color = BoardGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("Sıra: ${if (whiteTurn) "Beyaz" else "Siyah"} · $status", color = BoardCream, fontWeight = FontWeight.SemiBold)
                Text("FEN", color = BoardGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text(fen, color = BoardMuted, fontSize = 10.sp)
                Text("Hamleler chesslib ile doğrulanır. Terfi hamlesi için özel seçim henüz eklenmedi.", color = BoardMuted, fontSize = 10.sp)
            }
        }
    }
}

private fun glyph(piece: String): String = when (piece) {
    "WHITE_KING" -> "♔"; "WHITE_QUEEN" -> "♕"; "WHITE_ROOK" -> "♖"
    "WHITE_BISHOP" -> "♗"; "WHITE_KNIGHT" -> "♘"; "WHITE_PAWN" -> "♙"
    "BLACK_KING" -> "♚"; "BLACK_QUEEN" -> "♛"; "BLACK_ROOK" -> "♜"
    "BLACK_BISHOP" -> "♝"; "BLACK_KNIGHT" -> "♞"; "BLACK_PAWN" -> "♟"
    else -> ""
}
