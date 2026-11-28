package com.meetnote.app.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Recording : Screen("recording")
    object Library : Screen("library")
    data class MeetingDetail(val meetingId: String = "{meetingId}") : Screen("detail/$meetingId") {
        fun createRoute(id: String) = "detail/$id"
    }
    object Settings : Screen("settings")
    object Extras : Screen("extras")
    object Test : Screen("test")
}
