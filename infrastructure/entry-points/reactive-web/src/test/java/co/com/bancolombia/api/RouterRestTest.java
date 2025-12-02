package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.UserDto;
import co.com.bancolombia.api.mapper.UserMapper;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserHandlerTest {

    @Mock
    private UserUseCase userUseCase;

    private UserMapper userMapper;

    private UserHandler userHandler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userMapper = new UserMapper(); // usamos el mapper real
        userHandler = new UserHandler(userUseCase, userMapper);
    }

    @Test
    @DisplayName("Test get user by id handler")
    void testGetUserByIdHandler() {
        User user = User.builder()
                .id(1L)
                .email("john.doe@example.com")
                .firstName("John")
                .lastName("Doe")
                .avatar("avatar.png")
                .build();

        ServerRequest request = mock(ServerRequest.class);
        when(request.pathVariable("id")).thenReturn("1");
        when(userUseCase.findUserById(1L)).thenReturn(Mono.just(user));

        Mono<ServerResponse> result = userHandler.getUserById(request);

        StepVerifier.create(result)
                .expectSubscription()
                .assertNext(res -> {
                    assert res != null;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test get all users handler")
    void testGetAllUsersHandler() {
        User user = User.builder()
                .id(2L)
                .email("jane.doe@example.com")
                .firstName("Jane")
                .lastName("Doe")
                .avatar("avatar2.png")
                .build();

        ServerRequest request = mock(ServerRequest.class);
        when(userUseCase.findAllUsers()).thenReturn(Flux.just(user));

        Mono<ServerResponse> result = userHandler.getAllUsers(request);

        StepVerifier.create(result)
                .expectSubscription()
                .assertNext(res -> {
                    assert res != null;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test create user handler")
    void testCreateUserHandler() {
        UserDto dto = UserDto.builder()
                .email("new.user@example.com")
                .firstName("New")
                .lastName("User")
                .avatar("avatar-new.png")
                .build();

        User createdUser = User.builder()
                .id(10L)
                .email("new.user@example.com")
                .firstName("New")
                .lastName("User")
                .avatar("avatar-new.png")
                .build();

        ServerRequest request = mock(ServerRequest.class);
        when(request.bodyToMono(UserDto.class)).thenReturn(Mono.just(dto));
        when(userUseCase.createUser(any(User.class))).thenReturn(Mono.just(createdUser));

        Mono<ServerResponse> result = userHandler.createUser(request);

        StepVerifier.create(result)
                .expectSubscription()
                .assertNext(res -> {
                    assert res != null;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test search users by first name handler - OK")
    void testSearchUsersByFirstNameHandlerOk() {
        User user = User.builder()
                .id(3L)
                .email("johnny@example.com")
                .firstName("John")
                .lastName("Smith")
                .avatar("avatar3.png")
                .build();

        ServerRequest request = mock(ServerRequest.class);
        when(request.queryParam("first_name")).thenReturn(Optional.of("John"));
        when(userUseCase.findUsersByFirstName("John")).thenReturn(Flux.just(user));

        Mono<ServerResponse> result = userHandler.searchUsersByFirstName(request);

        StepVerifier.create(result)
                .expectSubscription()
                .assertNext(res -> {
                    assert res != null;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test search users by first name handler - parámetro vacío -> BadRequest")
    void testSearchUsersByFirstNameHandlerBadRequest() {
        ServerRequest request = mock(ServerRequest.class);
        when(request.queryParam("first_name")).thenReturn(Optional.empty());

        Mono<ServerResponse> result = userHandler.searchUsersByFirstName(request);

        StepVerifier.create(result)
                .expectSubscription()
                .assertNext(res -> {
                    assert res != null;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Test create user from external handler")
    void testCreateUserFromExternalHandler() {
        User user = User.builder()
                .id(5L)
                .email("external.user@example.com")
                .firstName("External")
                .lastName("User")
                .avatar("avatar-ext.png")
                .build();

        ServerRequest request = mock(ServerRequest.class);
        when(request.pathVariable("externalId")).thenReturn("5");
        when(userUseCase.createUserFromExternal(5L)).thenReturn(Mono.just(user));

        Mono<ServerResponse> result = userHandler.createUserFromExternal(request);

        StepVerifier.create(result)
                .expectSubscription()
                .assertNext(res -> {
                    assert res != null;
                })
                .verifyComplete();
    }
}
