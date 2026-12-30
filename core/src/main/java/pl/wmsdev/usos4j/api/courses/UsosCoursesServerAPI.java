package pl.wmsdev.usos4j.api.courses;

import pl.wmsdev.usos4j.model.courses.*;

import java.util.Map;

public interface UsosCoursesServerAPI {

    Map<String, UsosClassType> classTypesIndex();

    UsosCourse course(UsosCourseParam params);

    UsosCourse2 course2(UsosCourseParam params);

    Map<String, UsosCourse> courses(UsosCoursesParam params);

    UsosCourseSearch search(UsosCourseSearchParam params);

    default UsosCourseEdition courseEdition(UsosCourseEditionParam params) {
        throw new UnsupportedOperationException();
    }

    default UsosCourseEdition2 courseEdition2(UsosCourseEditionParam params) {
        throw new UnsupportedOperationException();
    }

    default UsosCourseUnit courseUnit(UsosCourseUnitParam params) {
        throw new UnsupportedOperationException();
    }

    default UsosUnit unit(UsosUnitParam params) {
        throw new UnsupportedOperationException();
    }

    default Map<String, UsosUnit> units(UsosUnitsParam params) {
        throw new UnsupportedOperationException();
    }
}
