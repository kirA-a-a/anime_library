package io.student.rcc.api;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.qameta.allure.Step;
import io.student.rcc.model.CountryJson;
import io.student.rcc.model.page.RestResponsePage;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import retrofit2.Response;

@ParametersAreNonnullByDefault
public class CountryApiClient extends BaseRestClient {

  private final CountryApi countryApi;

  public CountryApiClient() {
    super(CFG.apiUrl(), BODY);
    this.countryApi = retrofit.create(CountryApi.class);
  }

  @Step("GET /api/country")
  public @Nonnull RestResponsePage<CountryJson> getAll(
      @Nullable String title,
      @Nullable Integer page,
      @Nullable Integer size
  ) {
    final Response<RestResponsePage<CountryJson>> response;
    try {
      response = countryApi.getAll(title, page, size).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("GET /api/country/{id}")
  public @Nonnull CountryJson findCountryById(String id) {
    final Response<CountryJson> response;
    try {
      response = countryApi.findCountryById(id).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("GET /api/country/name/{name}")
  public @Nonnull CountryJson findCountryByName(String name) {
    final Response<CountryJson> response;
    try {
      response = countryApi.findCountryByName(name).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }
}
