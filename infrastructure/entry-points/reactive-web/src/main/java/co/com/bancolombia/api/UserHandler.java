package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.UserDto;
import co.com.bancolombia.api.mapper.UserMapper;
import co.com.bancolombia.usecase.user.UserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;
@Slf4j
@Component
@RequiredArgsConstructor
public class UserHandler {

    private final UserUseCase userUseCase;
    private final UserMapper userMapper;

    public Mono<ServerResponse> getUserById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        log.info("Metodo GET /api/users/{} - Buscar usuario", id);

        return userUseCase.findUserById(id)
                .map(userMapper::toDto)
                .doOnNext(dto -> log.info("Usuario encontrado: {}", dto))
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(e -> {
                    log.error("Error buscando usuario {}: {}", id, e.getMessage());
                    return ServerResponse.badRequest().bodyValue(e.getMessage());
                });
    }

    public Mono<ServerResponse> getAllUsers(ServerRequest request) {
        log.info("Metodo GET /api/users - Obtener todos los usuarios");

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(userUseCase.findAllUsers().map(userMapper::toDto), UserDto.class)
                .doOnTerminate(() -> log.info("Listado de usuarios devuelto"));
    }

    public Mono<ServerResponse> createUser(ServerRequest request) {
        log.info("Metodo POST /api/users - Crear usuario");

        return request.bodyToMono(UserDto.class)
                .doOnNext(dto -> log.info("Payload recibido: {}", dto))
                .map(userMapper::toDomain)
                .flatMap(userUseCase::createUser)
                .map(userMapper::toDto)
                .doOnNext(dto -> log.info("Usuario creado: {}", dto))
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(e -> {
                    log.error("Error creando usuario: {}", e.getMessage());
                    return ServerResponse.badRequest().bodyValue(e.getMessage());
                });
    }
    public Mono<ServerResponse> searchUsersByFirstName(ServerRequest request) {
        String firstName = request.queryParam("first_name").orElse("");
        log.info("Metodo GET /api/users/search?first_name={} - Buscar usuarios por nombre", firstName);

        if (firstName.isBlank()) {
            log.warn("Parámetro first_name vacío");
            return ServerResponse.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("error", "El parámetro 'first_name' es obligatorio"));
        }

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(userUseCase.findUsersByFirstName(firstName).map(userMapper::toDto), UserDto.class)
                .doOnTerminate(() -> log.info("Búsqueda de usuarios por nombre '{}' finalizada", firstName));
    }
    public Mono<ServerResponse> createUserFromExternal(ServerRequest request) {
        Long externalId = Long.valueOf(request.pathVariable("externalId"));
        log.info("Metodo POST /api/users/{} - Crear usuario desde ReqRes", externalId);

        return userUseCase.createUserFromExternal(externalId)
                .map(userMapper::toDto)
                .doOnNext(dto -> log.info("Usuario creado desde ReqRes: {}", dto))
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(e -> {
                    log.error("Error creando usuario desde ReqRes {}: {}", externalId, e.getMessage());
                    return ServerResponse.badRequest().bodyValue(e.getMessage());
                });
    }

}

