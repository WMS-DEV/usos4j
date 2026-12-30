package pl.wmsdev.usos4j.model.user;

import pl.wmsdev.usos4j.model.common.UsosLocalizedString;
import pl.wmsdev.usos4j.model.progs.UsosProgramme;
import pl.wmsdev.usos4j.model.progs.UsosProgrammeStatus;
import pl.wmsdev.usos4j.model.progs.UsosStage;

import java.time.LocalDate;
import java.util.List;

public record UsosUserSearchStudent(List<UsosMatchUserData> items, Boolean nextPage) {
    public record UsosMatchUserData(Integer userId, String match,
                                    List<UsosUserActiveStudentProgrammesData> activeStudentProgrammes,
                                    List<UsosUserActiveEmploymentProgrammesData> activeEmploymentFunctions) {
        public record UsosUserActiveStudentProgrammesData(UsosLocalizedString function,
                                                          UsosUserProgrammsSimple faculty,
                                                          String id, UsosUser user, UsosProgramme programme,
                                                          UsosProgrammeStatus status, LocalDate admissionDate,
                                                          List<UsosStage> stages, Boolean isPrimary) {

            public UsosUserActiveStudentProgrammesData(UsosLocalizedString function, UsosUserProgrammsSimple faculty) {
                this(function, faculty, null, null, null, null, null, null, null);
            }
        }

        public record UsosUserActiveEmploymentProgrammesData(UsosLocalizedString function,
                                                             UsosUserProgrammsSimple faculty) {

        }
    }
}
