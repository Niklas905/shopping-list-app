package de.niklasrueth.shoppinglist.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Neutrale Graustufen. Farbe kommt nur über die Punkte der Geschäfte in die App.
val Ink = Color(0xFF0F0F10)
val InkRaised = Color(0xFF1B1B1D)
val InkOverlay = Color(0xFF242427)
val InkSelected = Color(0xFF343438)
val Chalk = Color(0xFFF1F1EF)
val ChalkMuted = Color(0xFFA5A5A8)
val ChalkFaint = Color(0xFF7F7F84)
val Hairline = Color(0xFF303034)
val Brick = Color(0xFFE5837A)

// Gegenstücke für das helle Design
val Paper = Color(0xFFF1F1F3)
val PaperRaised = Color(0xFFFFFFFF)
val PaperOverlay = Color(0xFFF7F7F8)
val PaperSelected = Color(0xFFE4E4E7)
val Graphite = Color(0xFF1B1B1D)
val GraphiteMuted = Color(0xFF58585D)
val GraphiteFaint = Color(0xFF727277)
val HairlineLight = Color(0xFFE0E0E3)
val BrickDark = Color(0xFFB23C33)

/** Nimmt kräftigen Geschäftsfarben die Sättigung, damit sie nicht leuchten. */
fun Color.muted(): Color = lerp(this, Color(0xFF9A9A9A), 0.3f)
