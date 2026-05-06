package com.sallak.app.utils.pinchZoom

import androidx.compose.foundation.lazy.grid.GridCells

object GridCellsProvider {

    fun provideCells(range: IntRange = 1..20): Pair<List<GridCells>, List<String>> {
        val cellsList = range.map { GridCells.Fixed(it) }
        val cellsNames = range.map { it.toString() }
        return cellsList to cellsNames
    }
}