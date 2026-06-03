package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Country(
    @Json(name = "name") val name: CountryName,
    @Json(name = "capital") val capital: List<String>? = null,
    @Json(name = "population") val population: Long = 0,
    @Json(name = "flags") val flags: CountryFlags,
    @Json(name = "currencies") val currencies: Map<String, Currency>? = null,
    @Json(name = "languages") val languages: Map<String, String>? = null,
    @Json(name = "region") val region: String? = null,
    @Json(name = "subregion") val subregion: String? = null,
    @Json(name = "area") val area: Double = 0.0,
    @Json(name = "maps") val maps: CountryMaps? = null,
    @Json(name = "cca3") val cca3: String? = null,
    @Json(name = "unMember") val unMember: Boolean? = null,
    @Json(name = "borders") val borders: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class CountryName(
    @Json(name = "common") val common: String,
    @Json(name = "official") val official: String? = null
)

@JsonClass(generateAdapter = true)
data class CountryFlags(
    @Json(name = "png") val png: String,
    @Json(name = "svg") val svg: String? = null,
    @Json(name = "alt") val alt: String? = null
)

@JsonClass(generateAdapter = true)
data class Currency(
    @Json(name = "name") val name: String? = null,
    @Json(name = "symbol") val symbol: String? = null
)

@JsonClass(generateAdapter = true)
data class CountryMaps(
    @Json(name = "googleMaps") val googleMaps: String? = null
)
