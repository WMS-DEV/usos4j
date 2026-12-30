package pl.wmsdev.usos4j.api.registrations;

import pl.wmsdev.usos4j.model.registrations.*;
import java.util.List;

public interface UsosRegistrationsServerAPI {

    List<UsosRegistrationRound> courseRegistrationRounds(UsosCourseRegistrationRoundsParams params);

    List<UsosRegistration> facultyRegistrations(UsosFacultyRegistrationsParams params);

    List<UsosTokenRegistration> facultyTokenRegistrations(UsosFacultyTokenRegistrationsParams params);

    UsosRanking ranking(UsosRankingParams params);

    UsosRegistration registration(UsosRegistrationParams params);

    UsosRegistrationCourse registrationCourse(UsosRegistrationCourseParams params);

    UsosRegistrationRound registrationRound(UsosRegistrationRoundParams params);

    List<UsosRegistrationRoundCourse> registrationRoundCourses(UsosRegistrationRoundCoursesParams params);

    List<UsosRegistrationRound> searchRounds(UsosSearchRoundsParams params);

    List<UsosTokenRegistrationRound> searchTokenRounds(UsosSearchTokenRoundsParams params);

    UsosTokenRegistration tokenRegistration(UsosTokenRegistrationParams params);

    UsosTokenRegistrationCourse tokenRegistrationCourse(UsosTokenRegistrationCourseParams params);

    UsosTokenRegistrationRound tokenRegistrationRound(UsosTokenRegistrationRoundParams params);
}
