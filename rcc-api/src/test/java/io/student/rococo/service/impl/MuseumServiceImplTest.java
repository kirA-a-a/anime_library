package io.student.rococo.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import io.student.rococo.data.entity.CountryEntity;
import io.student.rococo.data.entity.MuseumEntity;
import io.student.rococo.data.repository.CountryRepository;
import io.student.rococo.data.repository.MuseumRepository;
import io.student.rococo.exception.ResourceNotFoundException;
import io.student.rococo.model.CountryJson;
import io.student.rococo.model.GeoJson;
import io.student.rococo.model.MuseumJson;
import io.student.rococo.service.api.MuseumService;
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

@ExtendWith(MockitoExtension.class)
class MuseumServiceImplTest {

  @Mock
  private MuseumRepository museumRepository;

  @Mock
  private CountryRepository countryRepository;

  @Test
  void shouldThrowWhenMuseumNotFoundById() {
    final String id = UUID.randomUUID().toString();

    Mockito.when(museumRepository.findById(eq(UUID.fromString(id)))).thenReturn(Optional.empty());

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> museumService.findById(id)
    );

    Assertions.assertEquals(String.format("Музей не найден по id: %s", id), ex.getMessage());
  }

  @Test
  void shouldReturnMuseumWhenFoundById() {
    final UUID museumId = UUID.randomUUID();
    final UUID countryId = UUID.randomUUID();

    MuseumEntity museum = museumEntity(museumId, "Эрмитаж", "Санкт-Петербург", countryId, "Россия");

    Mockito.when(museumRepository.findById(eq(museumId))).thenReturn(Optional.of(museum));

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    MuseumJson result = museumService.findById(museumId.toString());
    Mockito.verify(museumRepository, Mockito.times(1)).findById(eq(museumId));

    Assertions.assertEquals(museumId, result.id());
    Assertions.assertEquals("Эрмитаж", result.title());
    Assertions.assertEquals("Санкт-Петербург", result.geo().city());
    Assertions.assertEquals(countryId, result.geo().country().id());
    Assertions.assertEquals("Россия", result.geo().country().name());
  }

  @Test
  void shouldReturnPagedMuseumsWhenFilteredByTitle() {
    final String title = "Эрмитаж";
    final UUID museumId = UUID.randomUUID();
    Pageable pageable = PageRequest.of(0, 10);

    MuseumEntity museum = museumEntity(museumId, title, "Санкт-Петербург", UUID.randomUUID(), "Россия");
    Page<MuseumEntity> page = new PageImpl<>(List.of(museum), pageable, 1);

    Mockito.when(museumRepository.findAllByTitleContainsIgnoreCase(eq(title), eq(pageable)))
        .thenReturn(page);

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    Page<MuseumJson> result = museumService.all(title, pageable);

    Mockito.verify(museumRepository, Mockito.times(1))
        .findAllByTitleContainsIgnoreCase(eq(title), eq(pageable));

    Assertions.assertEquals(1, result.getTotalElements());
    Assertions.assertEquals(museumId, result.getContent().getFirst().id());
    Assertions.assertEquals(title, result.getContent().getFirst().title());
  }

  @Test
  void shouldReturnPagedMuseumsWhenTitleIsNull() {
    Pageable pageable = PageRequest.of(0, 10);
    MuseumEntity museum = museumEntity(
        UUID.randomUUID(), "Лувр", "Париж", UUID.randomUUID(), "Франция"
    );
    Page<MuseumEntity> page = new PageImpl<>(List.of(museum), pageable, 1);

    Mockito.when(museumRepository.findAll(eq(pageable))).thenReturn(page);

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    Page<MuseumJson> result = museumService.all(null, pageable);

    Mockito.verify(museumRepository, Mockito.times(1)).findAll(eq(pageable));
    Mockito.verify(museumRepository, Mockito.never())
        .findAllByTitleContainsIgnoreCase(Mockito.any(), Mockito.any());

    Assertions.assertEquals(1, result.getContent().size());
  }

  @Test
  void shouldCreateMuseumWhenCountryIdPresent() {
    final UUID countryId = UUID.randomUUID();
    final UUID museumId = UUID.randomUUID();

    CountryEntity country = new CountryEntity();
    country.setId(countryId);
    country.setName("Россия");

    MuseumJson request = new MuseumJson(
        null,
        "Эрмитаж",
        "Описание",
        "photo",
        new GeoJson("Санкт-Петербург", new CountryJson(countryId, "Россия"))
    );

    Mockito.when(countryRepository.findById(eq(countryId))).thenReturn(Optional.of(country));
    Mockito.when(museumRepository.save(any(MuseumEntity.class))).thenAnswer(inv -> {
      MuseumEntity entity = inv.getArgument(0);
      entity.setId(museumId);
      return entity;
    });

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    MuseumJson result = museumService.create(request);

    ArgumentCaptor<MuseumEntity> captor = ArgumentCaptor.forClass(MuseumEntity.class);
    Mockito.verify(museumRepository, Mockito.times(1)).save(captor.capture());
    Mockito.verify(countryRepository, Mockito.times(1)).findById(eq(countryId));
    Mockito.verify(countryRepository, Mockito.never()).findByName(Mockito.any());

    MuseumEntity saved = captor.getValue();
    Assertions.assertEquals("Эрмитаж", saved.getTitle());
    Assertions.assertEquals("Санкт-Петербург", saved.getCity());
    Assertions.assertEquals(country, saved.getCountry());

    Assertions.assertEquals(museumId, result.id());
    Assertions.assertEquals("Эрмитаж", result.title());
  }

  @Test
  void shouldCreateMuseumWhenCountryResolvedByName() {
    final String countryName = "Россия";
    final UUID countryId = UUID.randomUUID();
    final UUID museumId = UUID.randomUUID();

    CountryEntity country = new CountryEntity();
    country.setId(countryId);
    country.setName(countryName);

    MuseumJson request = new MuseumJson(
        null,
        "Эрмитаж",
        "Описание",
        "photo",
        new GeoJson("Санкт-Петербург", new CountryJson(null, countryName))
    );

    Mockito.when(countryRepository.findByName(eq(countryName))).thenReturn(Optional.of(country));
    Mockito.when(museumRepository.save(any(MuseumEntity.class))).thenAnswer(inv -> {
      MuseumEntity entity = inv.getArgument(0);
      entity.setId(museumId);
      return entity;
    });

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    MuseumJson result = museumService.create(request);

    Mockito.verify(countryRepository, Mockito.times(1)).findByName(eq(countryName));
    Mockito.verify(countryRepository, Mockito.never()).findById(Mockito.any());
    Assertions.assertEquals(museumId, result.id());
    Assertions.assertEquals(countryName, result.geo().country().name());
  }

  @Test
  void shouldThrowWhenCreatingMuseumWithUnknownCountry() {
    final UUID countryId = UUID.randomUUID();

    MuseumJson request = new MuseumJson(
        null,
        "Эрмитаж",
        "Описание",
        "photo",
        new GeoJson("Санкт-Петербург", new CountryJson(countryId, "Россия"))
    );

    Mockito.when(countryRepository.findById(eq(countryId))).thenReturn(Optional.empty());

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> museumService.create(request)
    );

    Assertions.assertEquals(String.format("Страна не найдена по id: %s", countryId), ex.getMessage());
    Mockito.verify(museumRepository, Mockito.never()).save(any());
  }

  @Test
  void shouldThrowWhenUpdatingMissingMuseum() {
    final UUID museumId = UUID.randomUUID();
    MuseumJson request = new MuseumJson(
        museumId,
        "Эрмитаж",
        "Описание",
        "photo",
        new GeoJson("Санкт-Петербург", new CountryJson(UUID.randomUUID(), "Россия"))
    );

    Mockito.when(museumRepository.findById(eq(museumId))).thenReturn(Optional.empty());

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> museumService.update(request)
    );

    Assertions.assertEquals(String.format("Музей не найден по id: %s", museumId), ex.getMessage());
    Mockito.verify(museumRepository, Mockito.never()).save(any());
  }

  @Test
  void shouldUpdateExistingMuseum() {
    final UUID museumId = UUID.randomUUID();
    final UUID oldCountryId = UUID.randomUUID();
    final UUID newCountryId = UUID.randomUUID();

    MuseumEntity existing = museumEntity(
        museumId, "Старое", "Москва", oldCountryId, "Россия"
    );

    CountryEntity newCountry = new CountryEntity();
    newCountry.setId(newCountryId);
    newCountry.setName("Франция");

    MuseumJson request = new MuseumJson(
        museumId,
        "Лувр",
        "Новое описание",
        "new-photo",
        new GeoJson("Париж", new CountryJson(newCountryId, "Франция"))
    );

    Mockito.when(museumRepository.findById(eq(museumId))).thenReturn(Optional.of(existing));
    Mockito.when(countryRepository.findById(eq(newCountryId))).thenReturn(Optional.of(newCountry));
    Mockito.when(museumRepository.save(any(MuseumEntity.class))).thenAnswer(inv -> inv.getArgument(0));

    MuseumService museumService = new MuseumServiceImpl(museumRepository, countryRepository);

    MuseumJson result = museumService.update(request);

    ArgumentCaptor<MuseumEntity> captor = ArgumentCaptor.forClass(MuseumEntity.class);
    Mockito.verify(museumRepository, Mockito.times(1)).save(captor.capture());

    MuseumEntity saved = captor.getValue();
    Assertions.assertEquals("Лувр", saved.getTitle());
    Assertions.assertEquals("Париж", saved.getCity());
    Assertions.assertEquals("Новое описание", saved.getDescription());
    Assertions.assertArrayEquals("new-photo".getBytes(), saved.getPhoto());
    Assertions.assertEquals(newCountry, saved.getCountry());

    Assertions.assertEquals("Лувр", result.title());
    Assertions.assertEquals("Париж", result.geo().city());
    Assertions.assertEquals(newCountryId, result.geo().country().id());
  }

  private static MuseumEntity museumEntity(
      UUID museumId,
      String title,
      String city,
      UUID countryId,
      String countryName
  ) {
    CountryEntity country = new CountryEntity();
    country.setId(countryId);
    country.setName(countryName);

    MuseumEntity museum = new MuseumEntity();
    museum.setId(museumId);
    museum.setTitle(title);
    museum.setDescription("Описание");
    museum.setCity(city);
    museum.setPhoto("photo".getBytes());
    museum.setCountry(country);
    return museum;
  }
}
