package io.student.rcc.api;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.qameta.allure.Step;
import io.student.rcc.model.PaintingJson;
import io.student.rcc.model.page.RestResponsePage;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import retrofit2.Response;

@ParametersAreNonnullByDefault
public class PaintingApiClient extends BaseRestClient {

  private final PaintingApi paintingApi;

  public PaintingApiClient() {
    super(CFG.apiUrl(), BODY);
    this.paintingApi = retrofit.create(PaintingApi.class);
  }

  @Step("GET /api/painting")
  public @Nonnull RestResponsePage<PaintingJson> getPaintings(
      @Nullable String title,
      @Nullable Integer page,
      @Nullable Integer size
  ) {
    final Response<RestResponsePage<PaintingJson>> response;
    try {
      response = paintingApi.getPaintings(title, page, size).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("GET /api/painting/{id}")
  public @Nonnull PaintingJson getPaintingById(String id) {
    final Response<PaintingJson> response;
    try {
      response = paintingApi.getPaintingById(id).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("POST /api/painting/author/{artistId}")
  public @Nonnull RestResponsePage<PaintingJson> getPaintingsByArtist(
      String token,
      String artistId,
      @Nullable Integer page,
      @Nullable Integer size
  ) {
    final Response<RestResponsePage<PaintingJson>> response;
    try {
      response = paintingApi.getPaintingsByArtist(token, artistId, page, size).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("POST /api/painting")
  public @Nonnull PaintingJson createPainting(String token, PaintingJson painting) {
    final Response<PaintingJson> response;
    try {
      response = paintingApi.createPainting(token, painting).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }

  @Step("PUT /api/painting")
  public @Nonnull PaintingJson updatePainting(String token, PaintingJson painting) {
    final Response<PaintingJson> response;
    try {
      response = paintingApi.updatePainting(token, painting).execute();
    } catch (IOException e) {
      throw new AssertionError(e);
    }
    assertEquals(200, response.code());
    return Objects.requireNonNull(response.body());
  }
}
