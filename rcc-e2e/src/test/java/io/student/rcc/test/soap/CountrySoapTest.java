package io.student.rcc.test.soap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.student.rcc.api.soap.CountrySoapClient;
import io.student.rcc.jupiter.annotation.Country;
import io.student.rcc.jupiter.annotation.User;
import io.student.rcc.jupiter.annotation.meta.SoapTest;
import io.student.rcc.model.CountryJson;
import io.student.rcc.soap.CountriesRequest;
import io.student.rcc.soap.CountriesResponse;
import io.student.rcc.soap.CountryByIdRequest;
import io.student.rcc.soap.CountryByNameRequest;
import io.student.rcc.soap.CountryResponse;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@SoapTest
public class CountrySoapTest {

  private final CountrySoapClient countrySoapClient = new CountrySoapClient();

  @User
  @Test
  void getAll() throws IOException {
    CountriesRequest request = new CountriesRequest();
    request.setPage(0);
    request.setSize(10);

    CountriesResponse response = countrySoapClient.getAll(request);

    assertNotNull(response);
    assertEquals(10, response.getCountries().size());
  }

  @User(countries = @Country(name = "soap_country_by_id"))
  @Test
  void findCountryById(CountryJson country) throws IOException {
    CountryByIdRequest request = new CountryByIdRequest();
    request.setId(country.id().toString());

    CountryResponse response = countrySoapClient.findCountryById(request);

    assertNotNull(response);
    assertEquals(country.id().toString(), response.getCountry().getId());
    assertEquals(country.name(), response.getCountry().getName());
  }

  @User(countries = @Country(name = "soap_country_by_name"))
  @Test
  void findCountryByName(CountryJson country) throws IOException {
    CountryByNameRequest request = new CountryByNameRequest();
    request.setName(country.name());

    CountryResponse response = countrySoapClient.findCountryByName(request);

    assertNotNull(response);
    assertEquals(country.id().toString(), response.getCountry().getId());
    assertEquals(country.name(), response.getCountry().getName());
  }
}
