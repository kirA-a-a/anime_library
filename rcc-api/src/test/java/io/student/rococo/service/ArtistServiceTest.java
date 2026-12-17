package io.student.rococo.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import io.student.rococo.data.entity.ArtistEntity;
import io.student.rococo.data.repository.ArtistRepository;
import io.student.rococo.exception.ResourceNotFoundException;
import io.student.rococo.model.ArtistJson;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ArtistServiceTest {

  @Mock
  private ArtistRepository artistRepository;

  @Test
  void shouldThrowWhenArtistNotFoundById() {
    final String id = UUID.randomUUID().toString();

    Mockito.when(artistRepository.findById(eq(UUID.fromString(id)))).thenReturn(Optional.empty());

    ArtistService artistService = new ArtistService(artistRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> artistService.getArtistById(id)
    );

    Assertions.assertEquals(String.format("Художник не найден по id: %s", id), ex.getMessage());
  }

  @Test
  void shouldReturnArtistWhenFoundById() {
    final UUID id = UUID.randomUUID();
    final byte[] photo = "photo".getBytes(StandardCharsets.UTF_8);

    ArtistEntity entity = new ArtistEntity();
    entity.setId(id);
    entity.setName("Ван Гог");
    entity.setBiography("Биография");
    entity.setPhoto(photo);

    Mockito.when(artistRepository.findById(eq(id))).thenReturn(Optional.of(entity));

    ArtistService artistService = new ArtistService(artistRepository);

    ArtistJson result = artistService.getArtistById(id.toString());
    Mockito.verify(artistRepository, Mockito.times(1)).findById(eq(id));

    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals("Ван Гог", result.name());
    Assertions.assertEquals("Биография", result.biography());
    Assertions.assertEquals(Arrays.toString(photo), result.photo());
  }

  @Test
  void shouldReturnPagedArtists() {
    Pageable pageable = PageRequest.of(0, 10);
    final UUID id = UUID.randomUUID();

    ArtistEntity entity = new ArtistEntity();
    entity.setId(id);
    entity.setName("Моне");
    entity.setBiography("Биография");
    entity.setPhoto(null);

    Page<ArtistEntity> page = new PageImpl<>(List.of(entity), pageable, 1);
    Mockito.when(artistRepository.findAll(eq(pageable))).thenReturn(page);

    ArtistService artistService = new ArtistService(artistRepository);

    Page<ArtistJson> result = artistService.getArtists(pageable);

    Mockito.verify(artistRepository, Mockito.times(1)).findAll(eq(pageable));
    Assertions.assertEquals(1, result.getTotalElements());
    Assertions.assertEquals(id, result.getContent().getFirst().id());
    Assertions.assertEquals("Моне", result.getContent().getFirst().name());
    Assertions.assertEquals(Arrays.toString((byte[]) null), result.getContent().getFirst().photo());
  }

  @Test
  void shouldReturnPagedArtistsWhenFilteredByName() {
    final String name = "Гог";
    Pageable pageable = PageRequest.of(0, 10);
    final UUID id = UUID.randomUUID();

    ArtistEntity entity = new ArtistEntity();
    entity.setId(id);
    entity.setName("Ван Гог");
    entity.setBiography("Биография");

    Page<ArtistEntity> page = new PageImpl<>(List.of(entity), pageable, 1);
    Mockito.when(artistRepository.findByNameContainsIgnoreCase(eq(name), eq(pageable)))
        .thenReturn(page);

    ArtistService artistService = new ArtistService(artistRepository);

    Page<ArtistJson> result = artistService.getArtistByName(pageable, name);

    Mockito.verify(artistRepository, Mockito.times(1))
        .findByNameContainsIgnoreCase(eq(name), eq(pageable));
    Assertions.assertEquals(1, result.getContent().size());
    Assertions.assertEquals("Ван Гог", result.getContent().getFirst().name());
  }

  @Test
  void shouldSaveArtist() {
    final UUID id = UUID.randomUUID();
    ArtistJson request = new ArtistJson(id, "Ван Гог", "Биография", "photo");

    Mockito.when(artistRepository.save(any(ArtistEntity.class))).thenAnswer(inv -> inv.getArgument(0));

    ArtistService artistService = new ArtistService(artistRepository);

    ArtistJson result = artistService.saveArtist(request);

    ArgumentCaptor<ArtistEntity> captor = ArgumentCaptor.forClass(ArtistEntity.class);
    Mockito.verify(artistRepository, Mockito.times(1)).save(captor.capture());

    ArtistEntity saved = captor.getValue();
    Assertions.assertEquals(id, saved.getId());
    Assertions.assertEquals("Ван Гог", saved.getName());
    Assertions.assertEquals("Биография", saved.getBiography());
    Assertions.assertArrayEquals("photo".getBytes(StandardCharsets.UTF_8), saved.getPhoto());

    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals("Ван Гог", result.name());
    Assertions.assertEquals("photo", result.photo());
  }

  @Test
  void shouldThrowWhenUpdatingMissingArtist() {
    final UUID id = UUID.randomUUID();
    ArtistJson request = new ArtistJson(id, "Ван Гог", "Биография", "photo");

    Mockito.when(artistRepository.findById(eq(id))).thenReturn(Optional.empty());

    ArtistService artistService = new ArtistService(artistRepository);

    ResponseStatusException ex = Assertions.assertThrows(
        ResponseStatusException.class,
        () -> artistService.updateArtist(request)
    );

    Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    Mockito.verify(artistRepository, Mockito.never()).save(any());
  }

  @Test
  void shouldUpdateExistingArtist() {
    final UUID id = UUID.randomUUID();

    ArtistEntity existing = new ArtistEntity();
    existing.setId(id);
    existing.setName("Старое имя");
    existing.setBiography("Старая биография");
    existing.setPhoto("old".getBytes(StandardCharsets.UTF_8));

    ArtistJson request = new ArtistJson(id, "Ван Гог", "Новая биография", "photo");

    Mockito.when(artistRepository.findById(eq(id))).thenReturn(Optional.of(existing));
    Mockito.when(artistRepository.save(any(ArtistEntity.class))).thenAnswer(inv -> inv.getArgument(0));

    ArtistService artistService = new ArtistService(artistRepository);

    ArtistJson result = artistService.updateArtist(request);

    ArgumentCaptor<ArtistEntity> captor = ArgumentCaptor.forClass(ArtistEntity.class);
    Mockito.verify(artistRepository, Mockito.times(1)).save(captor.capture());

    ArtistEntity saved = captor.getValue();
    Assertions.assertEquals("Ван Гог", saved.getName());
    Assertions.assertEquals("Новая биография", saved.getBiography());
    Assertions.assertArrayEquals("photo".getBytes(StandardCharsets.UTF_8), saved.getPhoto());

    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals("Ван Гог", result.name());
    Assertions.assertEquals("Новая биография", result.biography());
    Assertions.assertEquals("photo", result.photo());
  }
}
