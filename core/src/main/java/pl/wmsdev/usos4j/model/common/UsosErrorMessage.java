package pl.wmsdev.usos4j.model.common;

public record UsosErrorMessage(String error,
                               String message,
                               String reason,
                               String paramName,
                               String fieldName,
                               String methodName) {

    public UsosErrorMessage(String error, String message) {
        this(error, message, null, null, null, null);
    }
}
