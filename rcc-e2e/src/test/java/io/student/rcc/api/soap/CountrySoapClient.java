package io.student.rcc.api.soap;

import static okhttp3.logging.HttpLoggingInterceptor.Level.BODY;

import io.qameta.allure.Step;
import io.student.rcc.api.BaseRestClient;
import io.student.rcc.api.core.convertor.SoapConverterFactory;
import io.student.rcc.soap.CountriesRequest;
import io.student.rcc.soap.CountriesResponse;
import io.student.rcc.soap.CountryByIdRequest;
import io.student.rcc.soap.CountryByNameRequest;
import io.student.rcc.soap.CountryResponse;
import java.io.IOException;
import javax.annotation.ParametersAreNonnullByDefault;
import org.jspecify.annotations.Nullable;

@ParametersAreNonnullByDefault
public class CountrySoapClient extends BaseRestClient {

  private final CountrySoapApi countrySoapApi;

  public CountrySoapClient() {
    super(CFG.apiUrl(), false, SoapConverterFactory.create("rococo"), BODY);
    this.countrySoapApi = retrofit.create(CountrySoapApi.class);
  }

  @Step("Get countries using SOAP")
  public @Nullable CountriesResponse getAll(CountriesRequest request) throws IOException {
    return countrySoapApi.getAll(request).execute().body();
  }

  @Step("Get country by id using SOAP")
  public @Nullable CountryResponse findCountryById(CountryByIdRequest request) throws IOException {
    return countrySoapApi.findCountryById(request).execute().body();
  }

  @Step("Get country by name using SOAP")
  public @Nullable CountryResponse findCountryByName(CountryByNameRequest request)
      throws IOException {
    return countrySoapApi.findCountryByName(request).execute().body();
  }
}
