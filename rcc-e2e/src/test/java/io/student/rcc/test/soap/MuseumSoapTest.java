package io.student.rcc.test.soap;

import static io.student.rcc.utils.RandomUserDataUtils.randomCity;
import static io.student.rcc.utils.RandomUserDataUtils.randomMuseumTitle;
import static io.student.rcc.utils.RandomUserDataUtils.randomSentence;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.student.rcc.api.soap.MuseumSoapClient;
import io.student.rcc.jupiter.annotation.Country;
import io.student.rcc.jupiter.annotation.Museum;
import io.student.rcc.jupiter.annotation.User;
import io.student.rcc.jupiter.annotation.meta.SoapTest;
import io.student.rcc.model.CountryJson;
import io.student.rcc.model.MuseumJson;
import io.student.rcc.soap.CreateMuseumRequest;
import io.student.rcc.soap.Geo;
import io.student.rcc.soap.MuseumByIdRequest;
import io.student.rcc.soap.MuseumResponse;
import io.student.rcc.soap.MuseumsRequest;
import io.student.rcc.soap.MuseumsResponse;
import io.student.rcc.soap.UpdateMuseumRequest;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@SoapTest
public class MuseumSoapTest {

  private final MuseumSoapClient museumSoapClient = new MuseumSoapClient();

  @User
  @Test
  void getAll() throws IOException {
    MuseumsRequest request = new MuseumsRequest();
    request.setPage(0);
    request.setSize(10);

    MuseumsResponse response = museumSoapClient.getAll(request);

    assertNotNull(response);
    assertEquals(10, response.getMuseums().size());
  }

  @User(
      countries = @Country(name = "soap_country_for_museum_get"),
      museums = @Museum(
          title = "soap_museum_by_id",
          description = "Museum for getById",
          city = "Paris"
      )
  )
  @Test
  void findMuseumById(MuseumJson museum) throws IOException {
    MuseumByIdRequest request = new MuseumByIdRequest();
    request.setId(museum.id().toString());

    MuseumResponse response = museumSoapClient.findMuseumById(request);

    assertNotNull(response);
    assertEquals(museum.id().toString(), response.getMuseum().getId());
    assertEquals(museum.title(), response.getMuseum().getTitle());
    assertEquals(museum.description(), response.getMuseum().getDescription());
    assertEquals(museum.city(), response.getMuseum().getGeo().getCity());
  }

  @User(countries = @Country(name = "soap_country_for_museum_create"))
  @Test
  void addMuseum(CountryJson country) throws IOException {
    String title = randomMuseumTitle();
    String description = randomSentence(8);
    String city = randomCity();

    io.student.rcc.soap.Country soapCountry = new io.student.rcc.soap.Country();
    soapCountry.setId(country.id().toString());
    soapCountry.setName(country.name());

    Geo geo = new Geo();
    geo.setCity(city);
    geo.setCountry(soapCountry);

    io.student.rcc.soap.Museum museum = new io.student.rcc.soap.Museum();
    museum.setTitle(title);
    museum.setDescription(description);
    museum.setPhoto("");
    museum.setGeo(geo);

    CreateMuseumRequest request = new CreateMuseumRequest();
    request.setMuseum(museum);

    MuseumResponse response = museumSoapClient.addMuseum(request);

    assertNotNull(response);
    assertFalse(response.getMuseum().getId().isBlank());
    assertEquals(title, response.getMuseum().getTitle());
    assertEquals(description, response.getMuseum().getDescription());
    assertEquals(city, response.getMuseum().getGeo().getCity());
    assertEquals(country.id().toString(), response.getMuseum().getGeo().getCountry().getId());
  }

  @User(
      countries = @Country(name = "soap_country_for_museum_update"),
      museums = @Museum(
          title = "Old Soap Museum",
          description = "Will be updated",
          city = "Rome"
      )
  )
  @Test
  void updateMuseum(CountryJson country, MuseumJson museum) throws IOException {
    String newTitle = randomMuseumTitle() + " Soap";
    String newDescription = randomSentence(8);
    String newCity = randomCity();

    io.student.rcc.soap.Country soapCountry = new io.student.rcc.soap.Country();
    soapCountry.setId(country.id().toString());
    soapCountry.setName(country.name());

    Geo geo = new Geo();
    geo.setCity(newCity);
    geo.setCountry(soapCountry);

    io.student.rcc.soap.Museum soapMuseum = new io.student.rcc.soap.Museum();
    soapMuseum.setId(museum.id().toString());
    soapMuseum.setTitle(newTitle);
    soapMuseum.setDescription(newDescription);
    soapMuseum.setPhoto(museum.photo() == null ? "" : museum.photo());
    soapMuseum.setGeo(geo);

    UpdateMuseumRequest request = new UpdateMuseumRequest();
    request.setMuseum(soapMuseum);

    MuseumResponse response = museumSoapClient.updateMuseum(request);

    assertNotNull(response);
    assertEquals(museum.id().toString(), response.getMuseum().getId());
    assertEquals(newTitle, response.getMuseum().getTitle());
    assertEquals(newDescription, response.getMuseum().getDescription());
    assertEquals(newCity, response.getMuseum().getGeo().getCity());
  }
}
