package com.osthar.keyboard.emoji

enum class EmojiCategory(val title: String, val icon: String) {
    RECENT("Recent", "🕒"),
    SMILEYS_PEOPLE("Smileys & People", "😀"),
    ANIMALS_NATURE("Animals & Nature", "🐶"),
    FOOD_DRINK("Food & Drink", "🍎"),
    TRAVEL_PLACES("Travel & Places", "🚗"),
    ACTIVITIES("Activities", "⚽"),
    OBJECTS("Objects", "⌚"),
    SYMBOLS("Symbols", "❤️"),
    FLAGS("Flags", "🇱🇰"),
    NEW_2024_2025("New 2024/2025", "🫠")
}

data class EmojiEntry(
    val emoji: String,
    val category: EmojiCategory,
    val keywords: String,
    val supportsSkinTone: Boolean = false
)
