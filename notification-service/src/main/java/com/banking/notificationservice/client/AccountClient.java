
package com.banking.notificationservice.client;

import com.banking.notificationservice.dto.AccountDetailsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccountClient {

    @Value("${account-service.base-url}")
    private String accountServiceBaseUrl;

    public String getAccountNumber(String email) {

        try {
            AccountDetailsResponse response =
                    RestClient.create(accountServiceBaseUrl)
                            .get()
                            .uri("/api/v1/accounts/me")
                            .header("X-Authenticated-User", email)
                            .retrieve()
                            .body(AccountDetailsResponse.class);

            if (response == null ||
                    response.getAccountNumber() == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Bank account not found"
                );
            }

            return response.getAccountNumber();

        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(
                    HttpStatus.valueOf(e.getStatusCode().value()),
                    "Unable to retrieve bank account",
                    e
            );
        }
    }
}
