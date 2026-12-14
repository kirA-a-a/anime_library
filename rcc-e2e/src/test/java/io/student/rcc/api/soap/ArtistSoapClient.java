package io.student.rcc.api.soap;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;

import io.qameta.allure.Step;
import io.student.rcc.api.BaseRestClient;
import io.student.rcc.api.core.convertor.SoapConverterFactory;
import io.student.rcc.soap.ArtistByIdRequest;
import io.student.rcc.soap.ArtistResponse;
import io.student.rcc.soap.ArtistsRequest;
import io.student.rcc.soap.ArtistsResponse;
import io.student.rcc.soap.CreateArtistRequest;
import io.student.rcc.soap.UpdateArtistRequest;
import java.io.IOException;
import javax.annotation.ParametersAreNonnullByDefault;
import org.jspecify.annotations.Nullable;

@ParametersAreNonnullByDefault
public class ArtistSoapClient extends BaseRestClient {

  private final ArtistSoapApi artistSoapApi;

  public ArtistSoapClient() {
    super(CFG.apiUrl(), false, SoapConverterFactory.create("rococo"), BODY);
    this.artistSoapApi = retrofit.create(ArtistSoapApi.class);
  }

  @Step("Get artists using SOAP")
  public @Nullable ArtistsResponse getArtists(ArtistsRequest request) throws IOException {
    return artistSoapApi.getArtists(request).execute().body();
  }

  @Step("Get artist by id using SOAP")
  public @Nullable ArtistResponse getArtistById(ArtistByIdRequest request) throws IOException {
    return artistSoapApi.getArtistById(request).execute().body();
  }

  @Step("Create artist using SOAP")
  public @Nullable ArtistResponse createArtist(CreateArtistRequest request) throws IOException {
    return artistSoapApi.createArtist(request).execute().body();
  }

  @Step("Update artist using SOAP")
  public @Nullable ArtistResponse updateArtist(UpdateArtistRequest request) throws IOException {
    return artistSoapApi.updateArtist(request).execute().body();
  }
}
