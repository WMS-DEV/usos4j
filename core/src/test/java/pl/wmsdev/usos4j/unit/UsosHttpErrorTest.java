package pl.wmsdev.usos4j.unit;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.oauth.OAuth10aService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.wmsdev.usos4j.api.generic.UsosGenericUserAPI;
import pl.wmsdev.usos4j.client.ScribeOAuthRequestFactory;
import pl.wmsdev.usos4j.client.ScribeBasedUsosAPI;
import pl.wmsdev.usos4j.client.UsosServerAPIDefinition;
import pl.wmsdev.usos4j.model.auth.UsosAccessToken;
import pl.wmsdev.usos4j.model.exceptions.Usos4jException;
import pl.wmsdev.usos4j.model.exceptions.UsosHttpException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class UsosHttpErrorTest {

    private final ScribeOAuthRequestFactory factory = new ScribeOAuthRequestFactory("https://example.invalid/");

    @ParameterizedTest
    @ValueSource(ints = {301, 400, 401, 403, 404, 429, 500, 503})
    void exposesStatusAndUsosErrorWithoutChangingExceptionBase(int status) throws IOException {
        try (var service = service(status, "{\"error\":\"access_denied\",\"message\":\"Missing scope\",\"extra\":1}")) {
            var client = new TestClient(service, factory);
            Usos4jException failure = assertThrows(UsosHttpException.class, client::typed);
            var httpFailure = (UsosHttpException) failure;
            assertEquals(status, httpFailure.getStatusCode());
            assertEquals("https://example.invalid/services/test", httpFailure.getEndpoint());
            assertEquals("access_denied", httpFailure.getErrorMessage().error());
            assertEquals("Missing scope", httpFailure.getErrorMessage().message());
            assertFalse(httpFailure.getMessage().contains("private-query"));
            assertFalse(httpFailure.getMessage().contains("Missing scope"));
        }
    }

    @Test
    void exposesDetailsOfTheRefusal() throws IOException {
        var body = """
                {"message": "m", "error": "field_not_found", "reason": "r", "param_name": "p",
                 "field_name": "nope", "method_name": "services/courses/course"}""";
        try (var service = service(400, body)) {
            var failure = assertThrows(UsosHttpException.class, new TestClient(service, factory)::raw);
            var error = failure.getErrorMessage();
            assertEquals("r", error.reason());
            assertEquals("p", error.paramName());
            assertEquals("nope", error.fieldName());
            assertEquals("services/courses/course", error.methodName());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "<html>unavailable</html>", "not json", "[]", "null"})
    void preservesHttpFailureForNonUsosBodies(String body) throws IOException {
        try (var service = service(502, body)) {
            var failure = assertThrows(UsosHttpException.class, new TestClient(service, factory)::raw);
            assertEquals(502, failure.getStatusCode());
            assertNull(failure.getErrorMessage());
        }
    }

    @Test
    void checksRawGenericAndAuthenticatedRequests() throws IOException {
        try (var service = service(401, "{}")) {
            var client = new TestClient(service, factory);
            assertThrows(UsosHttpException.class, client::raw);
            assertThrows(UsosHttpException.class, client::generic);

            var api = new UsosGenericUserAPI(
                    service, factory, new UsosAccessToken("token", "secret"));
            assertThrows(UsosHttpException.class, () -> api.request("services/test", Map.class));

        }
    }

    @Test
    void keepsSuccessfulRawTypedAndGenericResponses() throws IOException {
        try (var service = service(200, "{\"id\":7}")) {
            var client = new TestClient(service, factory);
            assertEquals("{\"id\":7}", client.raw());
            assertEquals(7, client.typed().get("id"));
        }
        try (var service = service(200, "[{\"id\":7}]")) {
            assertEquals(7, new TestClient(service, factory).generic().get(0).get("id"));
        }
        try (var service = service(204, "")) {
            assertEquals("", new TestClient(service, factory).raw());
        }
    }

    @Test
    void keepsSuccessfulInvalidJsonAsDeserializationFailure() throws IOException {
        try (var service = service(200, "invalid")) {
            var failure = assertThrows(Usos4jException.class, new TestClient(service, factory)::typed);
            assertFalse(failure instanceof UsosHttpException);
        }
    }

    @Test
    void closesResponseOnSuccessAndFailure() throws IOException {
        for (int status : new int[]{200, 500}) {
            var closed = new AtomicBoolean();
            var response = new Response(status, "status", Map.of(),
                    new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)), () -> closed.set(true));
            try (var service = service(response)) {
                var client = new TestClient(service, factory);
                if (status == 200) client.raw();
                else assertThrows(UsosHttpException.class, client::raw);
                assertTrue(closed.get());
            }
        }
    }

    private OAuth10aService service(int status, String body) {
        return service(new Response(status, "status", Map.of(), body));
    }

    private OAuth10aService service(Response response) {
        return new OAuth10aService(new ScribeBasedUsosAPI("https://example.invalid/", List.of()),
                "key", "secret", null, null, null, null, null, null) {
            @Override
            public Response execute(OAuthRequest request) {
                return response;
            }
        };
    }

    private static class TestClient extends UsosServerAPIDefinition {

        TestClient(OAuth10aService service, ScribeOAuthRequestFactory factory) {
            super(service, factory);
        }

        String raw() {
            return request(requestFactory.get("services/test?private-query=secret"));
        }

        Map<?, ?> typed() {
            return request(requestFactory.get("services/test?private-query=secret"), Map.class);
        }

        List<Map<String, Integer>> generic() {
            return request(requestFactory.get("services/test"), new TypeReference<>() {});
        }
    }
}

