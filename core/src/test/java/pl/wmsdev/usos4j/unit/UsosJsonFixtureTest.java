package pl.wmsdev.usos4j.unit;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.model.common.FieldSelector;
import pl.wmsdev.usos4j.model.common.UsosLocalizedString;
import pl.wmsdev.usos4j.model.exceptions.Usos4jException;
import pl.wmsdev.usos4j.model.grades.UsosGradesCourseEdition;
import pl.wmsdev.usos4j.model.news.UsosNewsSearch;
import pl.wmsdev.usos4j.model.registrations.UsosRegistrationRound;
import pl.wmsdev.usos4j.model.phones.UsosPhonesPhoneType;
import pl.wmsdev.usos4j.model.progs.UsosStage;
import pl.wmsdev.usos4j.model.terms.UsosTerm;
import pl.wmsdev.usos4j.model.registrations.UsosRanking;
import pl.wmsdev.usos4j.model.theses.UsosThesesSearch;
import pl.wmsdev.usos4j.model.timetable.UsosTimeTableActivity;
import pl.wmsdev.usos4j.model.timetable.UsosTimeTableClassGroupActivity;
import pl.wmsdev.usos4j.model.timetable.UsosTimeTableExamActivity;
import pl.wmsdev.usos4j.model.timetable.UsosTimeTableMeetingActivity;
import pl.wmsdev.usos4j.model.user.UsosUser;
import pl.wmsdev.usos4j.model.user.UsosUserSearchStudent;
import pl.wmsdev.usos4j.utils.UsosDeserializationUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsosJsonFixtureTest {

    @Test
    void readsDatesLocalizedStringsAndUnknownFields() throws IOException {
        var term = UsosDeserializationUtils.deserialize(fixture("term.json"), UsosTerm.class);
        assertEquals("2026Z", term.id());
        assertEquals(LocalDate.of(2026, 10, 1), term.startDate());
        assertEquals(LocalDate.of(2027, 2, 28), term.finishDate());
        assertEquals("Semestr zimowy", term.name().pl());
        assertEquals("Winter semester", term.name().en());
        assertEquals(42, term.orderKey());
        assertTrue(term.isActive());
    }

    @Test
    void readsRegistrationRoundDateTimes() {
        var round = UsosDeserializationUtils.deserialize(
                "{\"start_date\": \"2026-02-27 15:00:00\", \"end_date\": \"2026-09-30 23:59:00\"}",
                UsosRegistrationRound.class);
        assertEquals(LocalDateTime.of(2026, 2, 27, 15, 0), round.startDate());
        assertEquals(LocalDateTime.of(2026, 9, 30, 23, 59), round.endDate());
    }

    @Test
    void readsPhoneTypeDescriptionReturnedAsLangdict() {
        var type = UsosDeserializationUtils.deserialize("""
                {"id": "KOM", "description": {"pl": "Telefon komórkowy", "en": ""}}
                """, UsosPhonesPhoneType.class);
        assertEquals("Telefon komórkowy", type.description());
        assertEquals(new UsosLocalizedString("Telefon komórkowy", ""), type.localizedDescription());
    }

    @Test
    void readsTermDatesOfCourseEdition2() {
        var term = UsosDeserializationUtils.deserialize("""
                {"date_from": "2026-10-01", "date_to": "2027-02-21"}""", UsosTerm.class);
        assertEquals(LocalDate.of(2026, 10, 1), term.startDate());
        assertEquals(LocalDate.of(2027, 2, 21), term.endDate());
    }

    @Test
    void readsUnicodeNullAndNestedRecords() throws IOException {
        var user = UsosDeserializationUtils.deserialize(fixture("user.json"), UsosUser.class);
        assertEquals("Żaneta", user.firstName());
        assertEquals(LocalDate.of(2000, 2, 29), user.birthDate());
        assertNull(user.email());
        assertNull(user.studentStatus());
        assertFalse(user.hasEmail());
        assertEquals(LocalDate.of(2020, 1, 1), user.previousNames()[0].until());
        assertEquals("Środa", user.officeHours().pl());
    }

    @Test
    void readsNewsSearchWithWrappedArticles() {
        var search = UsosDeserializationUtils.deserialize("""
                {"items": [{"article": {"id": "1", "category": {"id": "2"}, "faculty": {"id": "3"}}}],
                 "next_page": false, "total": 1}""", UsosNewsSearch.class);
        var article = search.items().get(0);
        assertEquals("2", article.category().id());
        assertEquals("3", article.faculty().id());
    }

    @Test
    void readsRankingSummaryFlag() {
        assertTrue(UsosDeserializationUtils.deserialize("{\"is_summary\": \"T\"}", UsosRanking.class).isSummary());
        assertFalse(UsosDeserializationUtils.deserialize("{\"is_summary\": \"N\"}", UsosRanking.class).isSummary());
    }

    @Test
    void readsThesesSearchWithSupervisorRoomObjects() throws IOException {
        var search = UsosDeserializationUtils.deserialize(fixture("theses-search.json"), UsosThesesSearch.class);
        var supervisors = search.items().get(0).thesis().supervisors();
        assertEquals("12a", supervisors.get(0).room().number());
        assertEquals("B1", supervisors.get(0).room().buildingId());
        assertEquals("Main building", supervisors.get(0).room().buildingName().en());
        assertNull(supervisors.get(1).room());
        assertFalse(search.nextPage());
    }

    @Test
    void readsLocalizedStringFromObjectOrPlainString() {
        var strings = UsosDeserializationUtils.deserialize("[{\"pl\": \"a\", \"en\": \"b\"}, \"c\"]",
                new TypeReference<List<UsosLocalizedString>>() {
                });
        assertEquals(List.of(new UsosLocalizedString("a", "b"), new UsosLocalizedString("c", "c")), strings);
    }

    @Test
    void readsStudentStagesWithoutAskingStageEndpointForTheirFields() {
        var stage = UsosDeserializationUtils.deserialize("""
                {"id": "1", "code": "S1-1", "description": {"pl": "a", "en": "b"}}""", UsosStage.class);
        assertEquals("S1-1", stage.code());
        assertEquals("b", stage.description().en());
        assertEquals(Set.of("id", "name"),
                Set.of(FieldSelector.fromRequest(UsosStage.class).getSelectedFields().split("\\|")));
    }

    @Test
    void readsGenericListsAndMaps() throws IOException {
        var json = fixture("term.json");
        List<UsosTerm> terms = UsosDeserializationUtils.deserialize("[" + json + "]", new TypeReference<>() {});
        Map<String, UsosTerm> indexed = UsosDeserializationUtils.deserialize(
                "{\"2026Z\":" + json + "}", new TypeReference<>() {});
        assertEquals("2026Z", terms.get(0).id());
        assertEquals(terms.get(0), indexed.get("2026Z"));
    }

    @Test
    void readsPolymorphicTimetableAndDateTimes() throws IOException {
        var activities = UsosDeserializationUtils.deserialize(fixture("timetable.json"), UsosTimeTableActivity[].class);
        assertEquals(1, activities.length);
        var meeting = assertInstanceOf(UsosTimeTableMeetingActivity.class, activities[0]);
        assertEquals(LocalDateTime.of(2026, 10, 28, 10, 15), meeting.getStartTime());
        assertEquals(LocalDateTime.of(2026, 10, 28, 11, 0), meeting.getEndTime());
        assertEquals(List.of("42", "43"), meeting.getRelatedUserIds());
    }

    @Test
    void readsKnownTimetableTypesAsSubclassesAndKeepsType() {
        var activities = UsosDeserializationUtils.deserialize(
                "[{\"type\":\"classgroup\"},{\"type\":\"classgroup2\"},{\"type\":\"meeting\"},{\"type\":\"exam\"}]",
                UsosTimeTableActivity[].class);
        assertInstanceOf(UsosTimeTableClassGroupActivity.class, activities[0]);
        assertInstanceOf(UsosTimeTableClassGroupActivity.class, activities[1]);
        assertInstanceOf(UsosTimeTableMeetingActivity.class, activities[2]);
        assertInstanceOf(UsosTimeTableExamActivity.class, activities[3]);
        assertEquals(List.of("classgroup", "classgroup2", "meeting", "exam"),
                Arrays.stream(activities).map(UsosTimeTableActivity::getType).toList());
    }

    @Test
    void readsUnknownAndMissingTimetableTypesAsPlainActivities() {
        var activities = UsosDeserializationUtils.deserialize(
                "[{\"type\":\"holiday\",\"start_time\":\"2026-10-28 10:15:00\",\"end_time\":\"2026-10-28 11:00:00\","
                        + "\"name\":{\"en\":\"Holiday\"},\"url\":\"https://example.com\",\"room_id\":\"1\"},"
                        + "{\"url\":\"https://example.com\"},{\"type\":null},{\"type\":\"meeting\"}]",
                UsosTimeTableActivity[].class);
        assertEquals(UsosTimeTableActivity.class, activities[0].getClass());
        assertEquals("holiday", activities[0].getType());
        assertEquals(LocalDateTime.of(2026, 10, 28, 10, 15), activities[0].getStartTime());
        assertEquals(LocalDateTime.of(2026, 10, 28, 11, 0), activities[0].getEndTime());
        assertEquals("Holiday", activities[0].getName().en());
        assertEquals("https://example.com", activities[0].getUrl());
        assertEquals(UsosTimeTableActivity.class, activities[1].getClass());
        assertNull(activities[1].getType());
        assertEquals("https://example.com", activities[1].getUrl());
        assertEquals(UsosTimeTableActivity.class, activities[2].getClass());
        assertNull(activities[2].getType());
        assertInstanceOf(UsosTimeTableMeetingActivity.class, activities[3]);
    }

    @Test
    void writesTimetableTypeOnce() throws IOException {
        var mapper = new ObjectMapper().findAndRegisterModules();
        for (var type : List.of("classgroup", "holiday")) {
            var activity = UsosDeserializationUtils.deserialize("{\"type\":\"" + type + "\"}", UsosTimeTableActivity.class);
            var json = mapper.writeValueAsString(activity);
            assertEquals(1, json.split("\"type\"", -1).length - 1, json);
            assertEquals(type, mapper.readTree(json).get("type").asText());
        }
    }

    @Test
    void preservesEmptyGenericContainersAndNullValues() {
        List<UsosTerm> terms = UsosDeserializationUtils.deserialize("[]", new TypeReference<>() {});
        Map<String, UsosTerm> indexed = UsosDeserializationUtils.deserialize("{\"missing\":null}", new TypeReference<>() {});
        assertTrue(terms.isEmpty());
        assertTrue(indexed.containsKey("missing"));
        assertNull(indexed.get("missing"));
    }

    @Test
    void readsStudentProgrammesOfUserSearch() {
        var search = UsosDeserializationUtils.deserialize("""
                {"items": [{"user_id": "1", "active_student_programmes": [
                  {"id": "2", "programme": {"id": "3"}, "status": "active", "is_primary": true}]}]}""",
                UsosUserSearchStudent.class);
        var programme = search.items().get(0).activeStudentProgrammes().get(0);
        assertEquals("2", programme.id());
        assertEquals("3", programme.programme().id());
        assertTrue(programme.isPrimary());
    }

    @Test
    void rejectsInvalidJsonAndInvalidDatesWithCause() {
        var invalidJson = assertThrows(Usos4jException.class,
                () -> UsosDeserializationUtils.deserialize("{", UsosTerm.class));
        var invalidDate = assertThrows(Usos4jException.class,
                () -> UsosDeserializationUtils.deserialize("{\"start_date\":\"not-a-date\"}", UsosTerm.class));
        assertNotNull(invalidJson.getCause());
        assertNotNull(invalidDate.getCause());
    }

    @Test
    void readsCourseUnitGradesByExamSession() {
        var edition = UsosDeserializationUtils.deserialize(
                "{\"course_units_grades\":{\"100\":[{\"1\":{\"value_symbol\":\"4.0\"},\"2\":null}]}}",
                UsosGradesCourseEdition.class);
        var sessions = edition.courseUnitsGrades().get("100")[0];
        assertEquals("4.0", sessions.get("1").valueSymbol());
        assertNull(sessions.get("2"));
    }

    @Test
    void keepsInputOutOfDeserializationErrors() {
        var failure = assertThrows(Usos4jException.class, () -> UsosDeserializationUtils.deserialize(
                "{\"secret-key\":{\"start_date\":\"secret-value\"}}", new TypeReference<Map<String, UsosTerm>>() {}));
        var trace = new StringWriter();
        failure.printStackTrace(new PrintWriter(trace));
        assertTrue(failure.getMessage().contains("at $[*].start_date (line 1, column "));
        assertTrue(failure.getMessage().contains("response body sanitized"));
        assertTrue(failure.getMessage().endsWith("please report it at https://github.com/WMS-DEV/usos4j/issues"));
        assertTrue(trace.toString().contains("InvalidFormatException"));
        assertFalse(trace.toString().contains("secret"));
    }

    static String fixture(String name) throws IOException {
        try (var stream = UsosJsonFixtureTest.class.getResourceAsStream("/fixtures/" + name)) {
            assertNotNull(stream, "Missing fixture: " + name);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
