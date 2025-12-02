package co.com.bancolombia.sqs.sender;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.gateways.UserEventGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Log4j2
@RequiredArgsConstructor
public class UserEventSqsAdapter implements UserEventGateway {

    private final SQSSender sqsSender;

    @Override
    public Mono<Void> sendUserCreatedEvent(User user) {

        String message = buildMessage(user);

        return sqsSender.send(message)
                .doOnNext(messageId ->
                        log.info("Evento de usuario enviado a SQS messageId={}, userId={}",
                                messageId, user.getId()))
                .then();
    }

    private String buildMessage(User user) {
        String email = user.getEmail() != null ? user.getEmail() : "";
        String firstName = user.getFirstName() != null ? user.getFirstName() : "";
        String lastName = user.getLastName() != null ? user.getLastName() : "";
        String avatar = user.getAvatar() != null ? user.getAvatar() : "";

        return """
                {
                  "id": %d,
                  "email": "%s",
                  "first_name": "%s",
                  "last_name": "%s",
                  "avatar": "%s"
                }
                """.formatted(
                user.getId() != null ? user.getId() : 0L,
                escape(email),
                escape(firstName),
                escape(lastName),
                escape(avatar)
        );
    }

    private String escape(String value) {
        return value.replace("\"", "\\\"");
    }
}