package pl.wmsdev.usos4j.model.progs;

import pl.wmsdev.usos4j.docs.ExcludeField;
import pl.wmsdev.usos4j.model.common.UsosLocalizedString;
import pl.wmsdev.usos4j.model.common.UsosObject;

public record UsosStage(String id, UsosLocalizedString name, @ExcludeField String code,
                        @ExcludeField UsosLocalizedString description) implements UsosObject {

    public UsosStage(String id, UsosLocalizedString name) {
        this(id, name, null, null);
    }
}
