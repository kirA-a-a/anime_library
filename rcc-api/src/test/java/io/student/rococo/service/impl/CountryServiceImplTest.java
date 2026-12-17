package io.student.rococo.service.impl;

import static org.mockito.ArgumentMatchers.eq;

import io.student.rococo.data.entity.CountryEntity;
import io.student.rococo.data.repository.CountryRepository;
import io.student.rococo.exception.ResourceNotFoundException;
import io.student.rococo.model.CountryJson;
import io.student.rococo.service.api.CountryService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class CountryServiceImplTest {

  @Mock
  private CountryRepository countryRepository;

  @Test
  void shouldThrowWhenCountryNotFoundById() {
    final String correctId = UUID.randomUUID().toString();

    Mockito.when(countryRepository.findByIdSwapped(eq(correctId))).thenReturn(Optional.empty());

    CountryService countryService = new CountryServiceImpl(countryRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> countryService.findCountryById(correctId)
    );

    Assertions.assertEquals(String.format("Страна не найдена по id: %s", correctId),
        ex.getMessage());
  }

  @Test
  void shouldReturnCountryWhenFoundById() {
    final String correctId = UUID.randomUUID().toString();
    final String countryName = "Россия";

    final CountryEntity country = new CountryEntity();
    country.setId(UUID.fromString(correctId));
    country.setName(countryName);

    Mockito.when(countryRepository.findByIdSwapped(eq(correctId))).thenReturn(Optional.of(country));

    CountryService countryService = new CountryServiceImpl(countryRepository);

    CountryJson result = countryService.findCountryById(correctId);
    Mockito.verify(countryRepository, Mockito.times(1)).findByIdSwapped(eq(correctId));

    Assertions.assertEquals(correctId, result.id().toString());
    Assertions.assertEquals(countryName, result.name());
  }

  @Test
  void shouldThrowWhenCountryNotFoundByName() {
    final String name = "Россия";

    Mockito.when(countryRepository.findByName(eq(name))).thenReturn(Optional.empty());

    CountryService countryService = new CountryServiceImpl(countryRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> countryService.findCountryByName(name)
    );

    Assertions.assertEquals(String.format("Страна не найдена по имени: %s", name), ex.getMessage());
  }

  @Test
  void shouldReturnCountryWhenFoundByName() {
    final String name = "Россия";
    final UUID id = UUID.randomUUID();

    CountryEntity country = new CountryEntity();
    country.setId(id);
    country.setName(name);

    Mockito.when(countryRepository.findByName(eq(name))).thenReturn(Optional.of(country));

    CountryService countryService = new CountryServiceImpl(countryRepository);

    CountryJson result = countryService.findCountryByName(name);
    Mockito.verify(countryRepository, Mockito.times(1)).findByName(eq(name));

    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals(name, result.name());
  }

  @Test
  void shouldReturnPagedCountriesWhenFilteredByName() {
    final String name = "Россия";
    final UUID id = UUID.randomUUID();
    Pageable pageable = PageRequest.of(0, 10);

    CountryEntity country = new CountryEntity();
    country.setId(id);
    country.setName(name);

    Page<CountryEntity> page = new PageImpl<>(List.of(country), pageable, 1);

    Mockito.when(countryRepository.findAllByNameContainsIgnoreCase(eq(name), eq(pageable)))
        .thenReturn(page);

    CountryService countryService = new CountryServiceImpl(countryRepository);

    Page<CountryJson> result = countryService.all(name, pageable);

    Mockito.verify(countryRepository, Mockito.times(1))
        .findAllByNameContainsIgnoreCase(eq(name), eq(pageable));

    Assertions.assertEquals(1, result.getTotalElements());
    Assertions.assertEquals(id, result.getContent().getFirst().id());
    Assertions.assertEquals("Россия", result.getContent().getFirst().name());
  }

  @Test
  void shouldReturnPagedCountriesWhenNameIsNull() {
    Pageable pageable = PageRequest.of(0, 10);

    CountryEntity country = new CountryEntity();
    country.setId(UUID.randomUUID());
    country.setName("Франция");

    Page<CountryEntity> page = new PageImpl<>(List.of(country), pageable, 1);

    Mockito.when(countryRepository.findAll(eq(pageable))).thenReturn(page);

    CountryService countryService = new CountryServiceImpl(countryRepository);

    Page<CountryJson> result = countryService.all(null, pageable);

    Mockito.verify(countryRepository, Mockito.times(1)).findAll(eq(pageable));
    Mockito.verify(countryRepository, Mockito.never())
        .findAllByNameContainsIgnoreCase(Mockito.any(), Mockito.any());

    Assertions.assertEquals(1, result.getContent().size());
  }
}
