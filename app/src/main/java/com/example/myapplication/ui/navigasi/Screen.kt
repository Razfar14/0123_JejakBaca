package com.example.myapplication.ui.navigasi

sealed class Screen(val route: String, val title: String) {
    data object Login : Screen("login", "Masuk")
    data object Register : Screen("register", "Daftar")
    data object Home : Screen("home", "Bacaan")
    data object Forum : Screen("forum", "Forum")
    data object News : Screen("news", "Berita")
    data object ReadingForm : Screen("reading_form?readingId={readingId}", "Form Bacaan") {
        fun createAddRoute() = "reading_form"
        fun createEditRoute(readingId: String) = "reading_form?readingId=$readingId"
    }
    data object ReadingDetail : Screen("reading_detail/{readingId}", "Detail Bacaan") {
        fun createRoute(readingId: String) = "reading_detail/$readingId"
    }
}
