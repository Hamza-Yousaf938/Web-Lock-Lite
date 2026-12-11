package com.example.weblocklite.navigation

// All screen names in one place
object Routes {
    // Bottom tab screens
    const val HOME = "home"
    const val SEARCH = "search"
    const val STATS = "stats"
    const val SETTINGS = "settings"

    // Stack screens (open on top of the tabs)
    const val DETAIL = "detail/{id}"
    const val FORM = "form/{id}"   // id = -1 means "add new site"

    fun detail(id: Int) = "detail/$id"
    fun form(id: Int) = "form/$id"
}
