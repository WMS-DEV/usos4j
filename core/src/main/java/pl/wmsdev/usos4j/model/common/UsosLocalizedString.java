package pl.wmsdev.usos4j.model.common;

public record UsosLocalizedString(String pl, String en) {

    public UsosLocalizedString(String value) {
        this(value, value);
    }
}
