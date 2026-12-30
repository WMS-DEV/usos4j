package pl.wmsdev.usos4j.model.grades;

import pl.wmsdev.usos4j.model.common.UsosObject;

import java.util.Map;

public record UsosGradesCourseEdition(Map<String, UsosGrade>[] courseGrades,
                                      Map<String, Map<String, UsosGrade>[]> courseUnitsGrades) implements UsosObject {
}
