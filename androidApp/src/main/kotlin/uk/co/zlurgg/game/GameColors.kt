package uk.co.zlurgg.game

import androidx.compose.ui.graphics.Color

// S62 — the game surface palette, shared across the root screen (GameScreen), the chat thread
// (ChatThread), and the map pane (MapGuessSurface). `internal` so all three files in this module see
// them; they were file-private in GameScreen.kt until the screen was split into components.
internal val INK = Color(0xFF222222)
internal val MUTED = Color(0xFF777777)
internal val ERROR_RED = Color(0xFFB00020)
internal val PAPER = Color(0xFFFAF7EF)
internal val BUTTON_BG = Color(0xFFEFEAE0)
internal val BUTTON_BG_DISABLED = Color(0xFFE5E1D6)
internal val DIVIDER = Color(0xFFD8D2C4)
internal val ACCENT = Color(0xFF8B6F2F)

// S62 — the player's guess bubble (right-aligned) — a warmer paper tone than Pip's white bubbles so the
// two speakers read apart at a glance.
internal val PLAYER_BUBBLE = Color(0xFFEADFC8)

// S63 — a win verdict bubble (right country / exact spot) — a soft green so a win reads unmistakably.
internal val WIN_BUBBLE = Color(0xFFDCEAD2)
