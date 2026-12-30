package pl.wmsdev.usos4j.api.users;

import pl.wmsdev.usos4j.model.user.*;
import java.util.List;
import java.util.Map;

public interface UsosUsersServerAPI {

    UsosUserEmploymentGroup employmentGroup(String id);

    List<UsosUserEmploymentFunction> employmentFunctions(String userId);

    UsosUserTeacher searchCurrentTeachers();

    UsosUserTeacher searchCurrentTeachers(Integer start);

    UsosUserTeacher searchCurrentTeachers(String name);

    UsosUserTeacher searchCurrentTeachers(String name, Integer start);

    List<UsosUserEmploymentPosition> employmentPositions(String userId);

    UsosUserSearch search2(String language);

    UsosUserSearch search2(String language, Integer start);

    UsosUserSearch search2(String language, String query);

    UsosUserSearch search2(String language, String query, Integer start);

    Map<Integer, UsosUser> users(List<String> userIds);

    UsosUserSearchStudent searchStudents();

    UsosUserSearchStudent searchStudents(Integer start);

    UsosUserSearchStudent searchStudents(String name);

    UsosUserSearchStudent searchStudents(String name, Integer start);

    UsosUser user(String userId);

    UsosUserPosition position(String id);

    UsosUserSearchStudent searchCurrentStudents();

    UsosUserSearchStudent searchCurrentStudents(Integer start);

    UsosUserSearchStudent searchCurrentStudents(String name);

    UsosUserSearchStudent searchCurrentStudents(String name, Integer start);

    UsosUserUsersIndex staffIndex(List<String> facIds);

    UsosUserUsersIndex staffIndex(List<String> facIds, Integer start);

    UsosUserUsersIndex studentIndex(List<String> programmeIds);

    UsosUserUsersIndex studentIndex(List<String> programmeIds, Integer start);

    List<UsosUserEmploymentGroup> employmentGroupsIndex();

    UsosUserSearchStudent search();

    UsosUserSearchStudent search(Integer start);

    UsosUserSearchStudent search(String name);

    UsosUserSearchStudent search(String name, Integer start);

    UsosUserSearchStudent searchStaff();

    UsosUserSearchStudent searchStaff(Integer start);

    UsosUserSearchStudent searchStaff(String name);

    UsosUserSearchStudent searchStaff(String name, Integer start);
}
