package com.example.parcial_2_am_acn4bv_cappi_gomez_gennari;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;


public interface GoogleBooksApi {
    @GET("search.json")

    Call<JsonObject> buscarLibros(
            @Query("q") String consulta,
            @Query("limit") int limite);



}