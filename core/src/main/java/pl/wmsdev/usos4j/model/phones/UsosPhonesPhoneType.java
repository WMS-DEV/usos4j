package pl.wmsdev.usos4j.model.phones;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import pl.wmsdev.usos4j.model.common.UsosLocalizedString;

public record UsosPhonesPhoneType(String id, String description, UsosLocalizedString localizedDescription) {

    public UsosPhonesPhoneType(String id, String description) {
        this(id, description, description == null ? null : new UsosLocalizedString(description));
    }

    @JsonCreator
    static UsosPhonesPhoneType fromResponse(@JsonProperty("id") String id,
                                            @JsonProperty("description") UsosLocalizedString description) {
        return new UsosPhonesPhoneType(id, description == null ? null : description.pl(), description);
    }
}
