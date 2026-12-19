package edu.itc.shop.service;

import java.util.Map;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "price-api")
class PriceClientPactTest {

    @Pact(consumer = "shop")
    V4Pact priceForKeyboard(PactDslWithProvider builder) {
        return builder
                .uponReceiving("a request for the current price of KB-01")
                .path("/prices/KB-01")
                .method("GET")
                .headers(Map.of("Accept", "application/json"))
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringType("amount", "49.90")
                        .stringType("currency", "EUR"))
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "priceForKeyboard")
    void readsOnlyAmountAndCurrencyFromPriceApi(MockServer mockServer) {
        PriceClient client = new PriceClient(RestClient.create(mockServer.getUrl()));

        Money price = client.currentPrice("KB-01");

        assertThat(price).isEqualTo(Money.of("49.90"));
    }
}
