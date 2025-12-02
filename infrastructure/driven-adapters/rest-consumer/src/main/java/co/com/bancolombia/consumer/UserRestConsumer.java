package co.com.bancolombia.consumer;

import co.com.bancolombia.consumer.dto.ReqResSingleUserResponse;
import co.com.bancolombia.consumer.mapper.UserMapperExternal;
import co.com.bancolombia.model.user.gateways.ExternalUserGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import co.com.bancolombia.model.user.User;
@Slf4j
@Service
@RequiredArgsConstructor
public class UserRestConsumer implements ExternalUserGateway {
    private final WebClient client;
    private final UserMapperExternal userMapper;

    @Override
    public Mono<User> fetchUserByExternalId(Long externalId) {

        log.info("Llamando ReqRes GET /api/users/{} para buscar usuario", externalId);

        return client
                .get()
                .uri("/api/users/{id}", externalId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class)
                                .map(body -> {
                                    log.error(
                                            "Error HTTP desde ReqRes. Status: {}, body: {}",
                                            response.statusCode(), body
                                    );
                                    return new RuntimeException(
                                            "Error al consumir ReqRes: " + response.statusCode()
                                    );
                                })
                )
                .bodyToMono(ReqResSingleUserResponse.class)
                .map(ReqResSingleUserResponse::getData)
                .switchIfEmpty(Mono.error(
                        new RuntimeException("Usuario " + externalId + " no encontrado en ReqRes")
                ))
                .map(userMapper::toDomain)
                .doOnNext(u -> log.info("Usuario obtenido desde ReqRes: {}", u));
    }
}