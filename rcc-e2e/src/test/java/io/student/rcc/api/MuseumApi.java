package io.student.rcc.api;

import io.student.rcc.model.MuseumJson;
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

public interface MuseumApi {

  @GET("/api/museum")
  Call<RestResponsePage<MuseumJson>> getAll(
      @Query("title") @Nullable String title,
      @Query("page") @Nullable Integer page,
      @Query("size") @Nullable Integer size
  );

  @GET("/api/museum/{id}")
  Call<MuseumJson> findMuseumById(@Path("id") String id);

  @POST("/api/museum")
  Call<MuseumJson> addMuseum(
      @Header("Authorization") String bearerToken,
      @Body MuseumJson museum
  );

  @PATCH("/api/museum")
  Call<MuseumJson> updateMuseum(
      @Header("Authorization") String bearerToken,
      @Body MuseumJson museum
  );
}
