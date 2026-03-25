package com.retroemulator.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tipos de console suportados
 */
enum class ConsoleType(val displayName: String, val folderName: String) {
    SNES("Super Nintendo", "snes"),
    GBA("Game Boy Advance", "gba")
}
