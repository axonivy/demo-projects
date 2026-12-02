package com.axonivy.connectivity.rest.json;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.function.Function;

import ch.ivyteam.ivy.scripting.objects.DateTime;
import ch.ivyteam.ivy.scripting.objects.Duration;
import ch.ivyteam.ivy.scripting.objects.Time;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

/**
 * Serializes Java and Ivy date/time values as ISO-8601 strings for REST resources.
 */
@Provider
@Produces(MediaType.APPLICATION_JSON)
@Priority(value = Integer.MAX_VALUE)
public class BackendJsonMapperCustomization implements ContextResolver<ObjectMapper> {

  @Override
  public ObjectMapper getContext(Class<?> type) {
    System.out.println("customizing mapper for type " + type);
    final ObjectMapper om = new ObjectMapper();
    final SimpleModule module = new SimpleModule();
    module.addSerializer(Date.class, DateTimeConverterSerializer.ISO_DATE_TIME_UTC);
    module.addSerializer(DateTime.class, new StringSerializer<>(value -> LocalDateTime.of(
        value.getYear(), value.getMonth(), value.getDay(), value.getHours(), value.getMinutes(), value.getSeconds())
        .toString()));
    module.addSerializer(ch.ivyteam.ivy.scripting.objects.Date.class,
        new StringSerializer<>(value -> LocalDate.of(value.getYear(), value.getMonth(), value.getDay()).toString()));
    module.addSerializer(Time.class, new StringSerializer<>(value ->
        LocalTime.of(value.getHours(), value.getMinutes(), value.getSeconds()).toString()));
    // Ivy durations convert calendar units to seconds using 365 days per year and 30 per month.
    module.addSerializer(Duration.class,
        new StringSerializer<>(value -> java.time.Duration.ofSeconds(value.toNumber()).toString()));
    om.registeredModules().add(module);
    System.out.println("mapping is customized " + om + " using " + this);
    return om;
  }

  private static class StringSerializer<T> extends ValueSerializer<T> {

    private final Function<T, String> formatter;

    private StringSerializer(Function<T, String> formatter) {
      this.formatter = formatter;
    }

    @Override
    public void serialize(T value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
      gen.writeString(formatter.apply(value));
    }
  }

  public static class DateTimeConverterSerializer extends ValueSerializer<Date> {

    public static final DateTimeConverterSerializer ISO_DATE_TIME_UTC = new DateTimeConverterSerializer();

    @Override
    public void serialize(Date value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
      System.out.println("customizing time (" + value + ") using " + this + "!");
      gen.writeString(value.toInstant().toString());
    }
  }
}
