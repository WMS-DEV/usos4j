package pl.wmsdev.usos4j.model.terms;

import com.fasterxml.jackson.annotation.JsonAlias;
import pl.wmsdev.usos4j.model.common.UsosLocalizedString;
import pl.wmsdev.usos4j.model.common.UsosObject;

import java.time.LocalDate;

public record UsosTerm(String id, UsosLocalizedString name, @JsonAlias({"start_date", "date_from"}) LocalDate startDate,
                       @JsonAlias({"end_date", "date_to"}) LocalDate endDate, Integer orderKey,
                       LocalDate finishDate, Boolean isActive) implements UsosObject {}
