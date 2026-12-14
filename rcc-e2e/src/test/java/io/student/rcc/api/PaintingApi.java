package io.student.rcc.api;

import io.student.rcc.model.PaintingJson;
import io.student.rcc.model.page.RestResponsePage;
import javax.annotation.Nullable;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface PaintingApi {

  @GET("/api/painting")
  Call<RestResponsePage<PaintingJson>> getPaintings(
      @Query("title") @Nullable String title,
      @Query("page") @Nullable Integer page,
      @Query("size") @Nullable Integer size
  );

  @GET("/api/painting/{id}")
  Call<PaintingJson> getPaintingById(@Path("id") String id);

  @POST("/api/painting/author/{artistId}")
  Call<RestResponsePage<PaintingJson>> getPaintingsByArtist(
      @Header("Authorization") String bearerToken,
      @Path("artistId") String artistId,
      @Query("page") @Nullable Integer page,
      @Query("size") @Nullable Integer size
  );

  @POST("/api/painting")
  Call<PaintingJson> createPainting(
      @Header("Authorization") String bearerToken,
      @Body PaintingJson painting
  );

  @PUT("/api/painting")
  Call<PaintingJson> updatePainting(
      @Header("Authorization") String bearerToken,
      @Body PaintingJson painting
  );
}
