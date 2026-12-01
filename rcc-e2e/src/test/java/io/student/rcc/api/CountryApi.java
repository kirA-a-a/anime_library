package io.student.rcc.api;

import io.student.rcc.model.CountryJson;
import io.student.rcc.model.page.RestResponsePage;
import javax.annotation.Nullable;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CountryApi {

  @GET("/api/country")
  Call<RestResponsePage<CountryJson>> getAll(
      @Query("title") @Nullable String title,
      @Query("page") @Nullable Integer page,
      @Query("size") @Nullable Integer size
  );

  @GET("/api/country/{id}")
  Call<CountryJson> findCountryById(@Path("id") String id);

  @GET("/api/country/name/{name}")
  Call<CountryJson> findCountryByName(@Path("name") String name);
}
