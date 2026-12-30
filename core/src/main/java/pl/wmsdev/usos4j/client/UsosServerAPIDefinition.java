package pl.wmsdev.usos4j.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.oauth.OAuth10aService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import pl.wmsdev.usos4j.model.common.UsosErrorMessage;
import pl.wmsdev.usos4j.model.exceptions.UsosHttpException;
import pl.wmsdev.usos4j.utils.UsosDeserializationUtils;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public abstract class UsosServerAPIDefinition {

    private static final ObjectMapper errorMapper = new ObjectMapper()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    protected final OAuth10aService oAuthService;
    protected final ScribeOAuthRequestFactory requestFactory;

    @SneakyThrows
    protected String request(OAuthRequest request) {
        try (var response = oAuthService.execute(request)) {
            if (response.getCode() < 200 || response.getCode() >= 300) {
                String endpoint = request.getUrl().split("[?#]", 2)[0];
                UsosErrorMessage errorMessage = readErrorMessage(response);
                throw new UsosHttpException(response.getCode(), endpoint, errorMessage);
            }
            String result = response.getBody();
            log.debug(result);
            return result;
        }
    }

    private UsosErrorMessage readErrorMessage(Response response) {
        try {
            return errorMapper.readValue(response.getBody(), UsosErrorMessage.class);
        } catch (IOException | IllegalArgumentException ignored) {
            return null;
        }
    }

    @SneakyThrows
    protected <T> T request(OAuthRequest request, Class<T> responseClazz) {
        log.debug("Request to " + request.getCompleteUrl());
        return UsosDeserializationUtils.deserialize(request(request), responseClazz);
    }

    @SneakyThrows
    protected <T> T request(OAuthRequest request, TypeReference<T> typeReference) {
        log.debug("Request to " + request.getCompleteUrl());
        return UsosDeserializationUtils.deserialize(request(request), typeReference);
    }

}
