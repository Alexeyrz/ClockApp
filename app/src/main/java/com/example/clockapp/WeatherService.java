package com.example.clockapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherService {
    @GET("weather?units=metric&appid=f1fdb787fe7d4a2f092ead9fb961eb95")
    Call<WeatherResponse> getCurrentWeather(@Query("q") String city);
}