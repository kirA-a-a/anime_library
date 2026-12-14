package io.student.rcc.test.soap;

import static io.student.rcc.utils.RandomUserDataUtils.randomBiographyArtist;
import static io.student.rcc.utils.RandomUserDataUtils.randomName;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.student.rcc.api.soap.ArtistSoapClient;
import io.student.rcc.jupiter.annotation.Artist;
import io.student.rcc.jupiter.annotation.User;
import io.student.rcc.jupiter.annotation.meta.SoapTest;
import io.student.rcc.model.ArtistJson;
import io.student.rcc.soap.ArtistByIdRequest;
import io.student.rcc.soap.ArtistResponse;
import io.student.rcc.soap.ArtistsRequest;
import io.student.rcc.soap.ArtistsResponse;
import io.student.rcc.soap.CreateArtistRequest;
import io.student.rcc.soap.UpdateArtistRequest;
import java.io.IOException;
import org.junit.jupiter.api.Test;

@SoapTest
public class ArtistSoapTest {

  private final ArtistSoapClient artistSoapClient = new ArtistSoapClient();

  @User
  @Test
  void getArtists() throws IOException {
    ArtistsRequest request = new ArtistsRequest();
    request.setPage(0);
    request.setSize(10);

    ArtistsResponse response = artistSoapClient.getArtists(request);

    assertNotNull(response);
    assertEquals(10, response.getArtists().size());
  }

  @User(artists = @Artist(
      name = "Vincent van Soap",
      biography = "Dutch post-impressionist painter"
  ))
  @Test
  void getArtistById(ArtistJson artist) throws IOException {
    ArtistByIdRequest request = new ArtistByIdRequest();
    request.setId(artist.id().toString());

    ArtistResponse response = artistSoapClient.getArtistById(request);

    assertNotNull(response);
    assertEquals(artist.id().toString(), response.getArtist().getId());
    assertEquals(artist.name(), response.getArtist().getName());
    assertEquals(artist.biography(), response.getArtist().getBiography());
  }

  @User
  @Test
  void createArtist() throws IOException {
    String name = randomName();
    String biography = randomBiographyArtist();

    io.student.rcc.soap.Artist artist = new io.student.rcc.soap.Artist();
    artist.setName(name);
    artist.setBiography(biography);
    artist.setPhoto("");

    CreateArtistRequest request = new CreateArtistRequest();
    request.setArtist(artist);

    ArtistResponse response = artistSoapClient.createArtist(request);

    assertNotNull(response);
    assertFalse(response.getArtist().getId().isBlank());
    assertEquals(name, response.getArtist().getName());
    assertEquals(biography, response.getArtist().getBiography());
  }

  @User(artists = @Artist(
      name = "Old Soap Artist",
      biography = "Will be updated"
  ))
  @Test
  void updateArtist(ArtistJson artist) throws IOException {
    String newName = randomName() + " Soap";
    String newBiography = randomBiographyArtist();

    io.student.rcc.soap.Artist soapArtist = new io.student.rcc.soap.Artist();
    soapArtist.setId(artist.id().toString());
    soapArtist.setName(newName);
    soapArtist.setBiography(newBiography);
    soapArtist.setPhoto(artist.photo() == null ? "" : artist.photo());

    UpdateArtistRequest request = new UpdateArtistRequest();
    request.setArtist(soapArtist);

    ArtistResponse response = artistSoapClient.updateArtist(request);

    assertNotNull(response);
    assertEquals(artist.id().toString(), response.getArtist().getId());
    assertEquals(newName, response.getArtist().getName());
    assertEquals(newBiography, response.getArtist().getBiography());
  }
}
