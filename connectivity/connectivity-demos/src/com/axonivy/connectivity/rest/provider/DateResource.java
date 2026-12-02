package com.axonivy.connectivity.rest.provider;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;

import ch.ivyteam.ivy.scripting.objects.DateTime;
import ch.ivyteam.ivy.scripting.objects.Duration;
import ch.ivyteam.ivy.scripting.objects.Time;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Demonstrates how to customize the JSON output for objects with a global
 * jakarta.ws.rs.ext.Provider
 * It's defined in the BackendJsonMapperCustomization.
 */
@Path("dates")
@Tag(name = ApiConstants.DEMO_TAG)
public class DateResource {

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  public Shipping ship() {
    return new Shipping();
  }

  public static class Shipping {
    public String what = "Ferrari";
    public Date delivery = Calendar.getInstance().getTime();
  }

  @GET
  @Path("ivy")
  @Produces(MediaType.APPLICATION_JSON)
  public IvyCalendar ivyDates() {
    return new IvyCalendar();
  }

  public static class IvyCalendar {
    @Schema(type = "string", format = "date-time-local")
    public DateTime delivery = new DateTime(2024, 12, 24, 20, 12, 00);

    @Schema(type = "string", format = "date")
    public ch.ivyteam.ivy.scripting.objects.Date deliveryDate = new ch.ivyteam.ivy.scripting.objects.Date(2026, 11, 30);

    @Schema(type = "string", format = "time-local")
    public Time delivyTime = new Time(20, 12, 00);

    @Schema(type = "string", format = "duration")
    public Duration deliveryDuration = new Duration(1, 2, 3, 5, 12, 30);
  }

  @GET
  @Path("java")
  @Produces(MediaType.APPLICATION_JSON)
  public JavaCalendar javaDates() {
    return new JavaCalendar();
  }

  public static class JavaCalendar {
    public LocalDateTime delivery = LocalDateTime.of(2024, 12, 24, 20, 12);
    public LocalDate deliveryDate = LocalDate.of(2026, 11, 30);
    public LocalTime delivyTime = LocalTime.of(20, 12);
    public java.time.Duration deliveryDuration = java.time.Duration.ofDays(428)
        .plusHours(5).plusMinutes(12).plusSeconds(30);
  }
}
