package co.com.bancolombia.consumer.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ReqResSingleUserResponse {
    private ReqResUserData data;
}