package pl.wmsdev.usos4j.model.registrations;

import pl.wmsdev.usos4j.docs.ExcludeField;
import pl.wmsdev.usos4j.model.common.UsosLocalizedString;
import pl.wmsdev.usos4j.model.common.UsosObject;

import java.time.LocalDateTime;

public record UsosRegistrationRound(String id, UsosLocalizedString name, UsosStatus status,
                                    UsosRegistrationMode registrationMode,
                                    LocalDateTime startDate,
                                    LocalDateTime endDate,
                                    Integer selectionLimit,
                                    Boolean isDedicated, Boolean isOverflowAllowed, Boolean isExchange,
                                    Boolean isOnlyEntitled, @ExcludeField String rankCode, UsosRanking ranking,
                                    Boolean isProcessed) implements UsosObject {
}
