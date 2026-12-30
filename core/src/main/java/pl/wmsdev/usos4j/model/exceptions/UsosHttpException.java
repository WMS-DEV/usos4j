package pl.wmsdev.usos4j.model.exceptions;

import lombok.Getter;
import pl.wmsdev.usos4j.model.common.UsosErrorMessage;

@Getter
public class UsosHttpException extends Usos4jException {

    private final int statusCode;
    private final String endpoint;
    private final UsosErrorMessage errorMessage;

    public UsosHttpException(int statusCode, String endpoint, UsosErrorMessage errorMessage) {
        super("USOS request failed with HTTP %d at %s".formatted(statusCode, endpoint), null);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
        this.errorMessage = errorMessage;
    }

}
