package com.sallak.app.utils

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

fun formatUploadDate(isoDate: String?): String {

    if (isoDate.isNullOrBlank()) return ""

    val instant = Instant.parse(isoDate)
    val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())

    val day = localDateTime.day.toString().padStart(2, '0')
    val month = localDateTime.month.number.toString().padStart(2, '0')
    val year = localDateTime.year

    return "$day / $month / $year"
}

fun formatAlbumDate(isoDate: String?): String {

    if (isoDate.isNullOrBlank()) return ""

    val instant = Instant.parse(isoDate)
    val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())

    val day = localDateTime.day.toString().padStart(2, '0')
    val month = localDateTime.month.name.lowercase()
        .replaceFirstChar { it.uppercase() }
    val year = localDateTime.year

    return "$day $month $year"
}