package com.hiberus.bank.hiberus_banking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.AccountReference;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.InstructedAmount;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrder;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderInitiationRequest;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.PaymentOrderStatus;
import com.hiberus.bank.hiberus_banking.adapter.in.web.api.model.ProblemDetails;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PaymentOrderApiIT {

        @Autowired
        WebTestClient webTestClient;

        @Container
        @ServiceConnection
        static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
                        .withDatabaseName("hiberus_banking_db")
                        .withUsername("postgres")
                        .withPassword("Password1!");

        @DynamicPropertySource
        static void registerProps(DynamicPropertyRegistry registry) {

                registry.add("spring.r2dbc.url",
                                () -> "r2dbc:postgresql://" + postgres.getHost() + ":" + postgres.getFirstMappedPort()
                                                + "/" + postgres.getDatabaseName());
                registry.add("spring.r2dbc.username", postgres::getUsername);
                registry.add("spring.r2dbc.password", postgres::getPassword);
                
                registry.add("spring.flyway.url", postgres::getJdbcUrl);
                registry.add("spring.flyway.user", postgres::getUsername);
                registry.add("spring.flyway.password", postgres::getPassword);

                registry.add("spring.flyway.enabled", () -> "true");
        }

        @Test
        void post_then_get_then_getStatus_should_work_end_to_end() {
                var req = new PaymentOrderInitiationRequest()
                                .externalReference("EXT-123")
                                .debtorAccount(new AccountReference().iban("EC12DEBTOR"))
                                .creditorAccount(new AccountReference().iban("EC98CREDITOR"))
                                .instructedAmount(
                                                new InstructedAmount().amount(new BigDecimal("150.75")).currency("USD"))
                                .remittanceInformation("Factura 001-123")
                                .requestedExecutionDate(LocalDate.parse("2025-10-31"));

                PaymentOrder created = webTestClient.post()
                                .uri("/payment-initiation/payment-orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .bodyValue(req)
                                .exchange()
                                .expectStatus().isCreated()
                                .expectBody(PaymentOrder.class)
                                .returnResult()
                                .getResponseBody();

                assertThat(created).isNotNull();
                assertThat(created.getId()).isNotBlank();
                assertThat(created.getExternalReference()).isEqualTo("EXT-123");
                assertThat(created.getStatus()).isNotNull();
                assertThat(created.getInstructedAmount().getCurrency()).isEqualTo("USD");

                String id = created.getId();

                PaymentOrder fetched = webTestClient.get()
                                .uri("/payment-initiation/payment-orders/{id}", id)
                                .accept(MediaType.APPLICATION_JSON)
                                .exchange()
                                .expectStatus().isOk()
                                .expectBody(PaymentOrder.class)
                                .returnResult()
                                .getResponseBody();

                assertThat(fetched).isNotNull();
                assertThat(fetched.getId()).isEqualTo(id);
                assertThat(fetched.getExternalReference()).isEqualTo("EXT-123");
                assertThat(fetched.getDebtorAccount().getIban()).isEqualTo("EC12DEBTOR");
                assertThat(fetched.getCreditorAccount().getIban()).isEqualTo("EC98CREDITOR");
                assertThat(fetched.getInstructedAmount().getCurrency()).isEqualTo("USD");

                PaymentOrderStatus status = webTestClient.get()
                                .uri("/payment-initiation/payment-orders/{id}/status", id)
                                .accept(MediaType.APPLICATION_JSON)
                                .exchange()
                                .expectStatus().isOk()
                                .expectBody(PaymentOrderStatus.class)
                                .returnResult()
                                .getResponseBody();

                assertThat(status).isNotNull();
                assertThat(status.getId()).isEqualTo(id);
                assertThat(status.getStatus()).isNotNull();
        }

        @Test
        void get_unknown_id_should_return_404_problemDetails() {
                ProblemDetails body = webTestClient.get()
                                .uri("/payment-initiation/payment-orders/{id}", "PO-9999")
                                .accept(MediaType.valueOf("application/problem+json"))
                                .exchange()
                                .expectStatus().isNotFound()
                                .expectBody(ProblemDetails.class)
                                .returnResult()
                                .getResponseBody();

                assertThat(body).isNotNull();
                assertThat(body.getStatus()).isEqualTo(404);
                assertThat(body.getTitle()).containsIgnoringCase("not found");
        }

        @Test
        void post_invalid_amount_should_return_400() {
                var req = new PaymentOrderInitiationRequest()
                                .externalReference("EXT-NEG")
                                .debtorAccount(new AccountReference().iban("EC12DEBTOR"))
                                .creditorAccount(new AccountReference().iban("EC98CREDITOR"))
                                .instructedAmount(new InstructedAmount().amount(new BigDecimal("0.0")).currency("USD"))
                                .requestedExecutionDate(LocalDate.parse("2025-10-31"));

                ProblemDetails body = webTestClient.post()
                                .uri("/payment-initiation/payment-orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.valueOf("application/problem+json"))
                                .bodyValue(req)
                                .exchange()
                                .expectStatus().isBadRequest()
                                .expectBody(ProblemDetails.class)
                                .returnResult()
                                .getResponseBody();

                assertThat(body).isNotNull();
                assertThat(body.getStatus()).isEqualTo(400);
                assertThat(body.getTitle()).containsIgnoringCase("validation");
        }
}
