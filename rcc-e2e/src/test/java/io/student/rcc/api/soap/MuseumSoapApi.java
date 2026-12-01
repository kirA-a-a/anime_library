package io.student.rcc.api.soap;

import io.student.rcc.soap.CreateMuseumRequest;
import io.student.rcc.soap.MuseumByIdRequest;
import io.student.rcc.soap.MuseumResponse;
import io.student.rcc.soap.MuseumsRequest;
import io.student.rcc.soap.MuseumsResponse;
import io.student.rcc.soap.UpdateMuseumRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface MuseumSoapApi {

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<MuseumsResponse> getAll(@Body MuseumsRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<MuseumResponse> findMuseumById(@Body MuseumByIdRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<MuseumResponse> addMuseum(@Body CreateMuseumRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<MuseumResponse> updateMuseum(@Body UpdateMuseumRequest request);
}
