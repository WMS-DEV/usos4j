package pl.wmsdev.usos4j.model.apisrv;


import java.time.LocalDateTime;
import java.util.List;

public record UsosApiSrvConsumer(String name, String url, String email,
                                 LocalDateTime dateRegistered,
                                 List<String> administrativeMethods, List<String> tokenScopes) {
}
