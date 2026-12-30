package pl.wmsdev.usos4j.model.registrations;

import com.fasterxml.jackson.annotation.JsonAlias;

public enum UsosRegistrationMode {
    DOUBLE_FOR_COURSES,
    DOUBLE_FOR_GROUP_WITH_ASK,
    DOUBLE_GROUP_MANUAL,
    @JsonAlias("direct_for__courses_and_groups")
    DIRECT_FOR_COURSES_AND_GROUPS
}
