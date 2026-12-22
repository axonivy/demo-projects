package ch.ivyteam.ivy.wfdemo.signal;

import tools.jackson.databind.ObjectMapper;

public class SignalSerializer {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  public static String toJson(Object object) {
    try {
      return OBJECT_MAPPER.writeValueAsString(object);
    } catch (Exception e) {
      throw new RuntimeException("Failed to serialize object to JSON", e);
    }
  }

  public static <T> T fromJson(String json, Class<T> clazz) {
    try {
      return OBJECT_MAPPER.readValue(json, clazz);
    } catch (Exception e) {
      throw new RuntimeException("Failed to deserialize JSON to object", e);
    }
  }

}
