package com.example.data

import retrofit2.http.GET
import retrofit2.http.Path

interface RestCountriesApi {
    @GET("all")
    suspend fun getAllCountries(): List<Country>

    @GET("name/{name}")
    suspend fun getCountriesByName(@Path("name") name: String): List<Country>
}
