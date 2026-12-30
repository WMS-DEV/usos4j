package pl.wmsdev.usos4j.model.registrations;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import pl.wmsdev.usos4j.model.common.UsosLocalizedString;
import pl.wmsdev.usos4j.model.common.UsosObject;
import pl.wmsdev.usos4j.model.fac.UsosFacultySimple;

public record UsosRanking(String code, UsosLocalizedString name, UsosLocalizedString description,
                          @JsonDeserialize(using = UsosFlagDeserializer.class) Boolean isSummary, String courseGroupFlag, String rankingCode,
                          UsosFacultySimple faculty, String precision) implements UsosObject {
}
