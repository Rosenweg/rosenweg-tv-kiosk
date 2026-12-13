// SPDX-License-Identifier: GPL-3.0-or-later
plugins {
    id("com.android.application") version "9.5.3" apply false
    // Nur Klassenpfad: AGP 9 nutzt sonst sein eingebautes Kotlin-Plugin, das JVM-Target 25 nicht kennt
    id("org.jetbrains.kotlin.android") version "2.5.0" apply false
}
