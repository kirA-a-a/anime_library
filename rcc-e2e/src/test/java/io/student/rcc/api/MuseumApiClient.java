package io.student.rcc.api;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.qameta.allure.Step;
import io.student.rcc.model.MuseumJson;
import io.student.rcc.model.page.RestResponsePage;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import retrofit2.Response;

@ParametersAreNonnullByDefault
public class MuseumApiClient extends BaseRestClient {

  private final MuseumApi museumApi;

  public MuseumApiClient() {
    super(CFG.apiUrl(), BODY);
    this.museumApi = retrofit.create(MuseumApi.class);
  }

  @Step("GET /api/museum")
  public @Nonnull RestResponsePage<MuseumJson> getAll(
      @Nullable String title,
      @Nullable Integer page,
      @Nullable Integer size
  ) {
    final Response<RestResponsePage<MuseumJson>> response;
    try {
      response = museumApi.getAll(title, page, size).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("GET /api/museum/{id}")
  public @Nonnull MuseumJson findMuseumById(String id) {
    final Response<MuseumJson> response;
    try {
      response = museumApi.findMuseumById(id).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("POST /api/museum")
  public @Nonnull MuseumJson addMuseum(String token, MuseumJson museum) {
    final Response<MuseumJson> response;
    try {
      response = museumApi.addMuseum(token, museum).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("PATCH /api/museum")
  public @Nonnull MuseumJson updateMuseum(String token, MuseumJson museum) {
    final Response<MuseumJson> response;
    try {
      response = museumApi.updateMuseum(token, museum).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }
}
