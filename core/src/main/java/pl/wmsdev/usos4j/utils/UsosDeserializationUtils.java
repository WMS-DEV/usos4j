package pl.wmsdev.usos4j.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import lombok.extern.slf4j.Slf4j;
import pl.wmsdev.usos4j.model.exceptions.Usos4jException;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.joining;

@Slf4j
public final class UsosDeserializationUtils {

    private static final String REPORT_HINT =
            "usos4j could not parse the response, please report it at https://github.com/WMS-DEV/usos4j/issues";

    private static final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules()
            .registerModule(new SimpleModule().addDeserializer(LocalDateTime.class,
                    new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))))
            .setPropertyNamingStrategy(PropertyNamingStrategy.SNAKE_CASE)
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public static <T> T deserialize(String json, Class<T> clazz) {
        try {
            return mapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw sanitizedError(clazz, e);
        }
    }

    public static <T> Optional<T> tryDeserialize(String json, Class<T> clazz) {
        try {
            return Optional.ofNullable(mapper.readValue(json, clazz));
        } catch (JsonProcessingException | IllegalArgumentException e) {
            log.debug("Could not deserialize {}", clazz.getSimpleName(), e);
            return Optional.empty();
        }
    }

    public static <T> T deserialize(String json, TypeReference<T> typeReference) {
        try {
            return mapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw sanitizedError(typeReference.getType(), e);
        }
    }

    private static Usos4jException sanitizedError(Type type, JsonProcessingException e) {
        var path = e instanceof JsonMappingException mappingException
                ? mappingException.getPath().stream().map(UsosDeserializationUtils::pathSegment).collect(joining())
                : "";
        var location = e.getLocation();
        var message = "Error while deserializing JSON to %s at $%s (line %d, column %d), response body sanitized. %s".formatted(
                type.getTypeName(), path, location.getLineNr(), location.getColumnNr(), REPORT_HINT);
        var cause = new Usos4jException(e.getClass().getName(), null);
        cause.setStackTrace(e.getStackTrace());
        return new Usos4jException(message, cause);
    }

    private static String pathSegment(JsonMappingException.Reference reference) {
        var from = reference.getFrom();
        if (from instanceof Map || from instanceof Class<?> clazz && Map.class.isAssignableFrom(clazz)) {
            return "[*]";
        }
        return reference.getFieldName() != null ? "." + reference.getFieldName() : "[%d]".formatted(reference.getIndex());
    }

}
