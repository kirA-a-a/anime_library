package io.student.rcc.api;

import io.student.rcc.model.ArtistJson;
import io.student.rcc.model.page.RestResponsePage;
import javax.annotation.Nullable;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ArtistApi {

  @GET("/api/artist")
  Call<RestResponsePage<ArtistJson>> getArtists(
      @Query("name") @Nullable String name,
      @Query("page") @Nullable Integer page,
      @Query("size") @Nullable Integer size
  );

  @GET("/api/artist/{id}")
  Call<ArtistJson> getArtistById(@Path("id") String id);

  @POST("/api/artist")
  Call<ArtistJson> createArtist(
      @Header("Authorization") String bearerToken,
      @Body ArtistJson artist
  );

  @PATCH("/api/artist")
  Call<ArtistJson> updateArtist(
      @Header("Authorization") String bearerToken,
      @Body ArtistJson artist
  );
}
