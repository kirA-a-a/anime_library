package io.student.rcc.api.soap;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;

import io.qameta.allure.Step;
import io.student.rcc.api.BaseRestClient;
import io.student.rcc.api.core.convertor.SoapConverterFactory;
import io.student.rcc.soap.CreateMuseumRequest;
import io.student.rcc.soap.MuseumByIdRequest;
import io.student.rcc.soap.MuseumResponse;
import io.student.rcc.soap.MuseumsRequest;
import io.student.rcc.soap.MuseumsResponse;
import io.student.rcc.soap.UpdateMuseumRequest;
import java.io.IOException;
import javax.annotation.ParametersAreNonnullByDefault;
import org.jspecify.annotations.Nullable;

@ParametersAreNonnullByDefault
public class MuseumSoapClient extends BaseRestClient {

  private final MuseumSoapApi museumSoapApi;

  public MuseumSoapClient() {
    super(CFG.apiUrl(), false, SoapConverterFactory.create("rococo"), BODY);
    this.museumSoapApi = retrofit.create(MuseumSoapApi.class);
  }

  @Step("Get museums using SOAP")
  public @Nullable MuseumsResponse getAll(MuseumsRequest request) throws IOException {
    return museumSoapApi.getAll(request).execute().body();
  }

  @Step("Get museum by id using SOAP")
  public @Nullable MuseumResponse findMuseumById(MuseumByIdRequest request) throws IOException {
    return museumSoapApi.findMuseumById(request).execute().body();
  }

  @Step("Create museum using SOAP")
  public @Nullable MuseumResponse addMuseum(CreateMuseumRequest request) throws IOException {
    return museumSoapApi.addMuseum(request).execute().body();
  }

  @Step("Update museum using SOAP")
  public @Nullable MuseumResponse updateMuseum(UpdateMuseumRequest request) throws IOException {
    return museumSoapApi.updateMuseum(request).execute().body();
  }
}
