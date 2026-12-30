package pl.wmsdev.usos4j.unit;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.client.Usos;
import pl.wmsdev.usos4j.client.UsosServerAPI;
import pl.wmsdev.usos4j.docs.ModifiesData;
import pl.wmsdev.usos4j.model.auth.UsosAccessToken;
import pl.wmsdev.usos4j.model.courses.UsosCourseEditionParam;
import pl.wmsdev.usos4j.model.geo.UsosGeoRoomParams;
import pl.wmsdev.usos4j.model.groups.UsosGroupParams;
import pl.wmsdev.usos4j.model.groups.UsosGroupsLecturerParams;
import pl.wmsdev.usos4j.model.groups.UsosGroupsParams;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UsosServerApiTest {

    private HttpServer server;
    private String baseUrl;
    private final AtomicReference<String> authorization = new AtomicReference<>();
    private final AtomicReference<String> query = new AtomicReference<>();
    private final AtomicInteger requests = new AtomicInteger();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            requests.incrementAndGet();
            query.set(exchange.getRequestURI().getRawQuery());
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            var body = "[]".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void exposesNoStateChangingMethods() {
        var api = Usos.anonymous(baseUrl);

        for (var module : modules()) {
            var implementation = invoke(module, api).getClass();
            for (var method : methods(module)) {
                var implemented = assertDoesNotThrow(() ->
                        implementation.getMethod(method.getName(), method.getParameterTypes()));
                assertFalse(implemented.isAnnotationPresent(ModifiesData.class), implemented::toString);
            }
        }
    }

    @Test
    void everyMethodSendsARequestWithoutAnAccessToken() {
        var api = Usos.anonymous(baseUrl);

        for (var module : modules()) {
            if (module.getName().equals("generic")) continue;
            var target = invoke(module, api);
            for (var method : methods(module)) {
                var name = module.getName() + "." + signature(method);
                if (name.equals("groups.user(UsosGroupsUserParams)")) continue;
                var before = requests.get();
                Throwable failure = null;
                try {
                    method.invoke(target, Arrays.stream(method.getParameterTypes()).map(this::argument).toArray());
                } catch (ReflectiveOperationException e) {
                    failure = e.getCause();
                }
                assertFalse(failure instanceof IllegalStateException, name);
                assertEquals(before + 1, requests.get(), name);
            }
        }
    }

    @Test
    void userApiStillSignsWithTheAccessToken() {
        var api = Usos.serverOnly(baseUrl, "fixture-key", "fixture-secret")
                .getUserApi(new UsosAccessToken("fixture-token", "fixture-token-secret"));

        assertThrows(Exception.class, () -> api.phones().phoneNumber("1"));
        assertTrue(authorization.get().contains("oauth_token=\"fixture-token\""));

        authorization.set(null);
        assertThrows(Exception.class, () -> api.calendar().calendarEvent("1"));
        assertTrue(authorization.get().contains("oauth_token=\"fixture-token\""));

        authorization.set(null);
        assertThrows(Exception.class, () -> api.groups().groups(UsosGroupsParams.builder("(1,1)").build()));
        assertTrue(authorization.get().contains("oauth_token=\"fixture-token\""));
        assertTrue(query.get().contains("participants"));
    }

    @Test
    void doesNotAskForTokenOnlyFieldsWithoutAnAccessToken() {
        var api = Usos.anonymous(baseUrl);

        assertThrows(Exception.class, () -> api.courses().courseEdition(UsosCourseEditionParam.builder("1", "1").build()));
        assertFalse(query.get().contains("user_groups"));

        assertThrows(Exception.class, () -> api.groups().group(UsosGroupParams.builder(1, 1).build()));
        assertFalse(query.get().contains("participants"));

        assertThrows(Exception.class, () -> api.groups().groups(UsosGroupsParams.builder("(1,1)").build()));
        assertFalse(query.get().contains("participants"));

        assertThrows(Exception.class, () -> api.groups().lecturer(UsosGroupsLecturerParams.builder("1").build()));
        assertFalse(query.get().contains("participants"));
    }

    @Test
    void asksForRoomStaffOnlyWithAConsumerKey() {
        var params = UsosGeoRoomParams.builder("1").build();

        assertThrows(Exception.class, () -> Usos.anonymous(baseUrl).geo().room(params));
        assertFalse(query.get().contains("staff"));

        var serverApi = Usos.serverOnly(baseUrl, "fixture-key", "fixture-secret").getServerApi();
        assertThrows(Exception.class, () -> serverApi.geo().room(params));
        assertTrue(query.get().contains("staff"));
    }

    private static List<Method> modules() {
        return Arrays.stream(UsosServerAPI.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .sorted(Comparator.comparing(Method::getName))
                .toList();
    }

    private static List<Method> methods(Method module) {
        return Arrays.stream(module.getReturnType().getMethods())
                .filter(method -> method.getDeclaringClass() != Object.class)
                .sorted(Comparator.comparing(UsosServerApiTest::signature))
                .toList();
    }

    private static String signature(Method method) {
        return method.getName() + Arrays.stream(method.getParameterTypes())
                .map(Class::getSimpleName)
                .collect(Collectors.joining(",", "(", ")"));
    }

    private static Object invoke(Method method, Object target) {
        return assertDoesNotThrow(() -> method.invoke(target));
    }

    private Object argument(Class<?> type) {
        if (type == String.class) return "1";
        if (type == Integer.class || type == int.class) return 1;
        if (type == Boolean.class || type == boolean.class) return true;
        if (type == List.class) return List.of("1");
        if (type == String[].class) return new String[]{"1"};
        if (type == LocalDate.class) return LocalDate.of(2026, 10, 1);
        if (type == LocalDateTime.class) return LocalDateTime.of(2026, 10, 1, 0, 0);
        if (type.isEnum()) return type.getEnumConstants()[0];
        var constructor = Arrays.stream(type.getDeclaredConstructors())
                .max(Comparator.comparingInt(Constructor::getParameterCount))
                .orElseThrow();
        constructor.setAccessible(true);
        var arguments = new ArrayList<>();
        for (var parameter : constructor.getParameterTypes()) {
            arguments.add(argument(parameter));
        }
        return assertDoesNotThrow(() -> constructor.newInstance(arguments.toArray()));
    }
}
