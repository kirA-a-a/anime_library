package io.student.rcc.api.soap;

import io.student.rcc.soap.ArtistByIdRequest;
import io.student.rcc.soap.ArtistResponse;
import io.student.rcc.soap.ArtistsRequest;
import io.student.rcc.soap.ArtistsResponse;
import io.student.rcc.soap.CreateArtistRequest;
import io.student.rcc.soap.UpdateArtistRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ArtistSoapApi {

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<ArtistsResponse> getArtists(@Body ArtistsRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<ArtistResponse> getArtistById(@Body ArtistByIdRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<ArtistResponse> createArtist(@Body CreateArtistRequest request);

  @Headers(value = {
      "Content-type: text/xml",
      "Accept-Charset: utf-8"
  })
  @POST("/ws")
  Call<ArtistResponse> updateArtist(@Body UpdateArtistRequest request);
}
