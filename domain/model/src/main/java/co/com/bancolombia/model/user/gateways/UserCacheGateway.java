package co.com.bancolombia.model.user.gateways;

import co.com.bancolombia.model.user.User;
import reactor.core.publisher.Mono;

public interface UserCacheGateway {
    Mono<User> get(Long id);
    Mono<User> save(User user);
}
