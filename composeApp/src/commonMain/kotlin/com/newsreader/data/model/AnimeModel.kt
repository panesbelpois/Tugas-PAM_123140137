package com.newsreader.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AnimeResponse(
    val data: List<AnimeItem>
)

@Serializable
data class AnimeItem(
    val mal_id: Int,
    val title: String,
    val images: AnimeImages,
    val score: Double? = null,
    val genres: List<Genre> = emptyList(),
    val year: Int? = null
)

@Serializable
data class AnimeDetailResponse(
    val data: AnimeDetail
)

@Serializable
data class AnimeDetail(
    val mal_id: Int,
    val title: String,
    val images: AnimeImages,
    val score: Double? = null,
    val genres: List<Genre> = emptyList(),
    val synopsis: String? = null,
    val year: Int? = null,
    val episodes: Int? = null,
    val status: String? = null,
    val studios: List<Studio> = emptyList()
)

@Serializable
data class Studio(
    val mal_id: Int,
    val name: String
)

@Serializable
data class AnimeImages(
    val jpg: ImageUrls
)

@Serializable
data class ImageUrls(
    val image_url: String,
    val small_image_url: String? = null,
    val large_image_url: String? = null
)

@Serializable
data class Genre(
    val mal_id: Int,
    val type: String,
    val name: String,
    val url: String
)
