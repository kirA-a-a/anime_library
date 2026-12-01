package io.student.rcc.api.soap;

import io.student.rcc.soap.CountriesRequest;
import io.student.rcc.soap.CountriesResponse;
import io.student.rcc.soap.CountryByIdRequest;
import io.student.rcc.soap.CountryByNameRequest;
import io.student.rcc.soap.CountryResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface CountrySoapApi {

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<CountriesResponse> getAll(@Body CountriesRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<CountryResponse> findCountryById(@Body CountryByIdRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<CountryResponse> findCountryByName(@Body CountryByNameRequest request);
}
