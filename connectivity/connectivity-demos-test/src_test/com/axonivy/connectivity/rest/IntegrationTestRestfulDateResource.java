package com.axonivy.connectivity.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;

import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.engine.EngineUrl;
import tools.jackson.databind.JsonNode;
import tools.jackson.jakarta.rs.json.JacksonJsonProvider;

/**
 * Tests the REST interface of the
 * {@link com.axonivy.connectivity.rest.provider.DateResource}.
 */
class IntegrationTestRestfulDateResource {

  public static final String REST_USER = "restUser";

  @Test
  void customizedJsonDates() {
    Response response = getPersonsClient().request().get();
    JsonNode json = response.readEntity(JsonNode.class);
    String localizedDate = json.get("delivery").asString();
    assertThat(localizedDate)
        .as("dates are customized by the @Provider deployed with the project")
        .endsWith("Z");
    assertThat(localizedDate).isEqualTo(Instant.parse(localizedDate).toString());
  }

  @Test
  void customizedJsonIvyDates() {
    Response response = createAuthenticatedClient().target(EngineUrl.createRestUrl("/dates/ivy"))
        .request().get();
    JsonNode json = response.readEntity(JsonNode.class);

    assertThat(json.get("delivery").asString())
        .isEqualTo(LocalDateTime.of(2024, 12, 24, 20, 12).toString());
    assertThat(json.get("deliveryDate").asString())
        .isEqualTo(LocalDate.of(2026, 11, 30).toString());
    assertThat(json.get("delivyTime").asString())
        .isEqualTo(LocalTime.of(20, 12).toString());
    assertThat(json.get("deliveryDuration").asString())
        .isEqualTo(Duration.ofDays(428).plusHours(5).plusMinutes(12).plusSeconds(30).toString());
  }

  @Test
  void javaTimeDatesMatchIvyDateSerialization() {
    JsonNode ivyJson = createAuthenticatedClient().target(EngineUrl.createRestUrl("/dates/ivy"))
        .request().get().readEntity(JsonNode.class);
    JsonNode javaJson = createAuthenticatedClient().target(EngineUrl.createRestUrl("/dates/java"))
        .request().get().readEntity(JsonNode.class);

    assertThat(javaJson).isEqualTo(ivyJson);
  }

  @Test
  void openApiDescribesIvyDatesLikeJavaTime() {
    Response response = createAuthenticatedClient().target(EngineUrl.createRestUrl("/openapi.json"))
        .request().get();
    JsonNode json = response.readEntity(JsonNode.class);
    JsonNode properties = json.get("components").get("schemas").get("IvyCalendar").get("properties");

    assertThat(properties.get("delivery").get("type").asString()).isEqualTo("string");
    assertThat(properties.get("delivery").get("format").asString()).isEqualTo("date-time-local");
    assertThat(properties.get("deliveryDate").get("type").asString()).isEqualTo("string");
    assertThat(properties.get("deliveryDate").get("format").asString()).isEqualTo("date");
    assertThat(properties.get("delivyTime").get("type").asString()).isEqualTo("string");
    assertThat(properties.get("delivyTime").get("format").asString()).isEqualTo("time-local");
    assertThat(properties.get("deliveryDuration").get("type").asString()).isEqualTo("string");
    assertThat(properties.get("deliveryDuration").get("format").asString()).isEqualTo("duration");
  }

  private static WebTarget getPersonsClient() {
    String uri = EngineUrl.createRestUrl("/dates");
    return createAuthenticatedClient().target(uri);
  }

  private static Client createAuthenticatedClient() {
    Client httpClient = ClientBuilder.newClient();
    HttpAuthenticationFeature feature = HttpAuthenticationFeature.basic(REST_USER, REST_USER);
    httpClient.register(JacksonJsonProvider.class);
    httpClient.register(feature);
    return httpClient;
  }
}
