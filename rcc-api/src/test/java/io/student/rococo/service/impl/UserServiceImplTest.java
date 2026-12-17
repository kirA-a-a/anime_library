package io.student.rococo.service.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import io.student.rococo.data.entity.UserEntity;
import io.student.rococo.data.repository.UserRepository;
import io.student.rococo.exception.ResourceNotFoundException;
import io.student.rococo.model.UserJson;
import io.student.rococo.service.api.UserService;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

  @Mock
  private UserRepository userRepository;

  @Test
  void shouldThrowWhenUserNotFoundByUsername() {
    final String username = "duck_123";

    Mockito.when(userRepository.findByUsername(eq(username))).thenReturn(Optional.empty());

    UserService userService = new UserServiceImpl(userRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> userService.getCurrentUser(username)
    );

    Assertions.assertEquals(String.format("Пользователь не найден: %s", username), ex.getMessage());
  }

  @Test
  void shouldReturnUserWhenFoundByUsername() {
    final String username = "duck_123";
    final UUID id = UUID.randomUUID();

    UserEntity entity = new UserEntity();
    entity.setId(id);
    entity.setUsername(username);
    entity.setFirstname("Иван");
    entity.setLastname("Иванов");
    entity.setAvatar("avatar".getBytes());

    Mockito.when(userRepository.findByUsername(eq(username))).thenReturn(Optional.of(entity));

    UserService userService = new UserServiceImpl(userRepository);

    UserJson result = userService.getCurrentUser(username);
    Mockito.verify(userRepository, Mockito.times(1)).findByUsername(eq(username));

    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals(username, result.username());
    Assertions.assertEquals("Иван", result.firstname());
    Assertions.assertEquals("Иванов", result.lastname());
    Assertions.assertEquals("avatar", result.avatar());
  }

  @Test
  void shouldThrowWhenUpdatingMissingUser() {
    final String username = "duck_123";
    UserJson user = new UserJson(null, username, "Иван", "Иванов", "avatar");

    Mockito.when(userRepository.findByUsername(eq(username))).thenReturn(Optional.empty());

    UserService userService = new UserServiceImpl(userRepository);

    ResourceNotFoundException ex = Assertions.assertThrows(
        ResourceNotFoundException.class,
        () -> userService.update(user)
    );

    Assertions.assertEquals(String.format("Пользователь не найден: %s", username), ex.getMessage());
    Mockito.verify(userRepository, Mockito.never()).save(any());
  }

  @Test
  void shouldUpdateExistingUser() {
    final String username = "duck_123";
    final UUID id = UUID.randomUUID();

    UserEntity existing = new UserEntity();
    existing.setId(id);
    existing.setUsername(username);
    existing.setFirstname("Старое");
    existing.setLastname("Имя");

    UserJson update = new UserJson(id, username, "Иван", "Иванов", "new-avatar");

    Mockito.when(userRepository.findByUsername(eq(username))).thenReturn(Optional.of(existing));
    Mockito.when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

    UserService userService = new UserServiceImpl(userRepository);

    UserJson result = userService.update(update);

    ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
    Mockito.verify(userRepository, Mockito.times(1)).save(captor.capture());

    UserEntity saved = captor.getValue();
    Assertions.assertEquals("Иван", saved.getFirstname());
    Assertions.assertEquals("Иванов", saved.getLastname());
    Assertions.assertArrayEquals("new-avatar".getBytes(), saved.getAvatar());

    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals(username, result.username());
    Assertions.assertEquals("Иван", result.firstname());
    Assertions.assertEquals("Иванов", result.lastname());
    Assertions.assertEquals("new-avatar", result.avatar());
  }

  @Test
  void shouldReturnExistingUserWhenCreateIfNotPresent() {
    final String username = "duck_123";
    final UUID id = UUID.randomUUID();

    UserEntity existing = new UserEntity();
    existing.setId(id);
    existing.setUsername(username);

    Mockito.when(userRepository.findByUsername(eq(username))).thenReturn(Optional.of(existing));

    UserService userService = new UserServiceImpl(userRepository);

    UserJson result = userService.createNewUserIfNotPresent(username);

    Mockito.verify(userRepository, Mockito.never()).save(any());
    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals(username, result.username());
  }

  @Test
  void shouldCreateUserWhenNotPresent() {
    final String username = "duck_123";
    final UUID id = UUID.randomUUID();

    Mockito.when(userRepository.findByUsername(eq(username))).thenReturn(Optional.empty());
    Mockito.when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> {
      UserEntity entity = inv.getArgument(0);
      entity.setId(id);
      return entity;
    });

    UserService userService = new UserServiceImpl(userRepository);

    UserJson result = userService.createNewUserIfNotPresent(username);

    ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
    Mockito.verify(userRepository, Mockito.times(1)).save(captor.capture());

    Assertions.assertEquals(username, captor.getValue().getUsername());
    Assertions.assertEquals(id, result.id());
    Assertions.assertEquals(username, result.username());
  }
}
