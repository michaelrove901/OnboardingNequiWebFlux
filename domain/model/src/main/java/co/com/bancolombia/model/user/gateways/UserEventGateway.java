package co.com.bancolombia.model.user.gateways;

import co.com.bancolombia.model.user.User;
import reactor.core.publisher.Mono;

public interface UserEventGateway {
    Mono<Void> sendUserCreatedEvent(User user);
}
