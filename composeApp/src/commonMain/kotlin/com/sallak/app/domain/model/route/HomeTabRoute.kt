package com.sallak.app.domain.model.route

sealed class HomeTabRoute(val route: String) {
    object Library : HomeTabRoute("library")
    object Albums : HomeTabRoute("albums")
    object Files : HomeTabRoute("files")
    object Hidden : HomeTabRoute("hidden")
}