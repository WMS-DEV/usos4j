package pl.wmsdev.usos4j.client;

import com.fasterxml.jackson.core.type.TypeReference;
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

    protected final OAuth10aService oAuthService;
    protected final ScribeOAuthRequestFactory requestFactory;

    protected boolean signsWithConsumerKey() {
        return oAuthService instanceof UsosOAuthService;
    }

    @SneakyThrows
    protected String request(OAuthRequest request) {
        try (var response = execute(request)) {
            String result = response.getBody();
            log.debug(result);
            return result;
        }
    }

    @SneakyThrows
    protected byte[] requestBytes(OAuthRequest request) {
        try (var response = execute(request)) {
            return response.getStream().readAllBytes();
        }
    }

    @SneakyThrows
    private Response execute(OAuthRequest request) {
        var response = oAuthService.execute(request);
        if (response.getCode() >= 200 && response.getCode() < 300) {
            return response;
        }
        try (response) {
            String endpoint = request.getUrl().split("[?#]", 2)[0];
            UsosErrorMessage errorMessage = readErrorMessage(response);
            throw new UsosHttpException(response.getCode(), endpoint, errorMessage);
        }
    }

    private UsosErrorMessage readErrorMessage(Response response) {
        try {
            return UsosDeserializationUtils.tryDeserialize(response.getBody(), UsosErrorMessage.class).orElse(null);
        } catch (IOException ignored) {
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
