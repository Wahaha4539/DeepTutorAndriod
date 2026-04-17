package com.deeptutor.android.navigation

sealed class AppDestination(val route: String) {
    data object Conversation : AppDestination("conversation")
    data object Knowledge : AppDestination("knowledge")
    data object Learning : AppDestination("learning")
    data object Notes : AppDestination("notes")
    data object Persona : AppDestination("persona")
}
