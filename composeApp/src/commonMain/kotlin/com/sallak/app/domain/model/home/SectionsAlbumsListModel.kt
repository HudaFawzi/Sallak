package com.sallak.app.domain.model.home

data class SectionsAlbumsListModel(
    val sections: List<SectionModel>,
)

data class SectionModel(
    val id: String,
    val name: String,
    val albums: List<AlbumModel>,
)

data class AlbumModel(
    val id: String,
    val name: String,
)