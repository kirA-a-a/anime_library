package io.student.rcc.api;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.qameta.allure.Step;
import io.student.rcc.model.ArtistJson;
import io.student.rcc.model.page.RestResponsePage;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import retrofit2.Response;

@ParametersAreNonnullByDefault
public class ArtistApiClient extends BaseRestClient {

  private final ArtistApi artistApi;

  public ArtistApiClient() {
    super(CFG.apiUrl(), BODY);
    this.artistApi = retrofit.create(ArtistApi.class);
  }

  @Step("GET /api/artist")
  public @Nonnull RestResponsePage<ArtistJson> getArtists(
      @Nullable String name,
      @Nullable Integer page,
      @Nullable Integer size
  ) {
    final Response<RestResponsePage<ArtistJson>> response;
    try {
      response = artistApi.getArtists(name, page, size).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("GET /api/artist/{id}")
  public @Nonnull ArtistJson getArtistById(String id) {
    final Response<ArtistJson> response;
    try {
      response = artistApi.getArtistById(id).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("POST /api/artist")
  public @Nonnull ArtistJson createArtist(String token, ArtistJson artist) {
    final Response<ArtistJson> response;
    try {
      response = artistApi.createArtist(token, artist).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("PATCH /api/artist")
  public @Nonnull ArtistJson updateArtist(String token, ArtistJson artist) {
    final Response<ArtistJson> response;
    try {
      response = artistApi.updateArtist(token, artist).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }
}
