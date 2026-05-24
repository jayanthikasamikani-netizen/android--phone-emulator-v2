package com.example.model

import androidx.compose.ui.graphics.vector.ImageVector

data class AppItem(
    val id: String,
    val name: String,
    val iconName: String, // String representation to map to material icons
    val category: String,
    val developer: String,
    val description: String,
    val size: String,
    val rating: Double,
    val downloadCount: String,
    val isInstalled: Boolean = false,
    val isDownloading: Boolean = false,
    val installProgress: Float = 0f
) {
    companion object {
        fun getPlayStoreApps(): List<AppItem> {
            return listOf(
                AppItem(
                    id = "com.youtube",
                    name = "YouTube",
                    iconName = "YouTube",
                    category = "Entertainment",
                    developer = "Google LLC",
                    description = "Watch videos, subscribe to your favorite channels, and browse the world's video platform.",
                    size = "25 MB",
                    rating = 4.8,
                    downloadCount = "10B+",
                    isInstalled = true
                ),
                AppItem(
                    id = "com.assistant.ai",
                    name = "Gemini Assistant",
                    iconName = "SmartAssistant",
                    category = "AI & Chat",
                    developer = "Google AI Studio",
                    description = "Talk directly with Gemini. Ask questions, plan trips, translate text, or compose recipes using cutting-edge AI.",
                    size = "18 MB",
                    rating = 4.9,
                    downloadCount = "10B+"
                ),
                AppItem(
                    id = "com.retro.calculator",
                    name = "Glass Calculator",
                    iconName = "Calculate",
                    category = "Tools",
                    developer = "M3 Utilities Corp",
                    description = "A responsive glassmorphism pocket calculator. Run computations with delightful tactile feedback and styled scrollable paper histories.",
                    size = "4.2 MB",
                    rating = 4.7,
                    downloadCount = "100M+"
                ),
                AppItem(
                    id = "com.aipad.notes",
                    name = "My AIPad",
                    iconName = "EditNote",
                    category = "Productivity",
                    developer = "Creative Workspace Studio",
                    description = "A neat, functional personal notepad. Keep track of thoughts, lists, passwords, or journals directly on your simulated phone storage.",
                    size = "8.1 MB",
                    rating = 4.6,
                    downloadCount = "50M+"
                ),
                AppItem(
                    id = "com.instabrowse.web",
                    name = "InstaBrowse",
                    iconName = "Language",
                    category = "Tools",
                    developer = "OpenWeb Foundation",
                    description = "A lightweight mobile web browser simulation. Enter any URL or search word to explore virtual dynamic search outputs.",
                    size = "12 MB",
                    rating = 4.5,
                    downloadCount = "500M+",
                    isInstalled = true
                ),
                AppItem(
                    id = "com.colorpong.game",
                    name = "Neon Pong Pro",
                    iconName = "SportsEsports",
                    category = "Games",
                    developer = "Retro Pixel Games Ltd",
                    description = "A fun, responsive retro paddle arcade game. Bounce the neon ball, compete against an adaptive phone AI, and secure the highest score!",
                    size = "15 MB",
                    rating = 4.8,
                    downloadCount = "10M+"
                ),
                AppItem(
                    id = "com.zengarden",
                    name = "Zen Breathing",
                    iconName = "SelfImprovement",
                    category = "Health & Wellness",
                    developer = "Mindfulness Labs",
                    description = "Synchronize your breathing with smooth visual expansion rings. Calms your heart rate and lets you pause from your busy daily routine.",
                    size = "6.7 MB",
                    rating = 4.9,
                    downloadCount = "5M+"
                )
            )
        }
    }
}

data class NoteItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
