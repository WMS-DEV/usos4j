package pl.wmsdev.usos4j.unit;

import com.fasterxml.jackson.annotation.JsonAlias;
import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.docs.ExcludeField;
import pl.wmsdev.usos4j.model.common.FieldSelector;
import pl.wmsdev.usos4j.model.common.UsosCommonObject;
import pl.wmsdev.usos4j.model.common.UsosObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FieldSelectorTest {

    record Flat(String id, String firstName, Integer numberOfStudents) implements UsosObject {
    }

    record Empty() implements UsosObject {
    }

    record Aliased(@JsonAlias("alias_name") String name, String other) implements UsosObject {
    }

    record WithExcluded(String id, @ExcludeField String hidden) implements UsosObject {
    }

    record Address(String street, String cityName) implements UsosCommonObject {
    }

    record Person(String id, Address homeAddress) implements UsosObject {
    }

    record Company(String id, List<Address> offices) implements UsosObject {
    }

    record NotCommon(String value) implements UsosObject {
    }

    record WithPlainNested(String id, NotCommon nested) implements UsosObject {
    }

    record WithStrings(String id, List<String> tags) implements UsosObject {
    }

    record Region(String code, Address seat) implements UsosCommonObject {
    }

    record Deep(String id, Region region) implements UsosObject {
    }

    @Test
    void fromJoinsSelectorsWithPipe() {
        assertEquals("id|name|email", FieldSelector.from("id", "name", "email").getSelectedFields());
    }

    @Test
    void fromAcceptsSingleSelector() {
        assertEquals("id", FieldSelector.from("id").getSelectedFields());
    }

    @Test
    void fromKeepsNestedSelectorsUntouched() {
        assertEquals("id|user[first_name|last_name]",
                FieldSelector.from("id", "user[first_name|last_name]").getSelectedFields());
    }

    @Test
    void fromThrowsWhenNoSelectorsGiven() {
        assertThrows(IllegalArgumentException.class, FieldSelector::from);
    }

    @Test
    void fromRequestConvertsFieldNamesToSnakeCase() {
        assertSameSelector("id|first_name|number_of_students", FieldSelector.fromRequest(Flat.class));
    }

    @Test
    void fromRequestReturnsEmptySelectorForObjectWithoutFields() {
        assertEquals("", FieldSelector.fromRequest(Empty.class).getSelectedFields());
    }

    @Test
    void fromRequestUsesJsonAliasInsteadOfFieldName() {
        assertSameSelector("alias_name|other", FieldSelector.fromRequest(Aliased.class));
    }

    @Test
    void fromRequestSkipsExcludedFields() {
        assertEquals("id", FieldSelector.fromRequest(WithExcluded.class).getSelectedFields());
    }

    @Test
    void fromRequestExpandsNestedCommonObject() {
        assertSameSelector("id|home_address[street|city_name]", FieldSelector.fromRequest(Person.class));
    }

    @Test
    void fromRequestExpandsListOfCommonObjectsUsingElementType() {
        assertSameSelector("id|offices[street|city_name]", FieldSelector.fromRequest(Company.class));
    }

    @Test
    void fromRequestDoesNotExpandNestedObjectThatIsNotCommon() {
        assertSameSelector("id|nested", FieldSelector.fromRequest(WithPlainNested.class));
    }

    @Test
    void fromRequestDoesNotExpandListOfStrings() {
        assertSameSelector("id|tags", FieldSelector.fromRequest(WithStrings.class));
    }

    @Test
    void fromRequestExpandsCommonObjectsRecursively() {
        assertSameSelector("id|region[code|seat[street|city_name]]", FieldSelector.fromRequest(Deep.class));
    }

    @Test
    void addFieldsAppendsFieldsSeparatedByPipe() {
        assertEquals("id|name|email|phone",
                FieldSelector.from("id", "name").addFields("email", "phone").getSelectedFields());
    }

    @Test
    void addFieldsToEmptySelectorDoesNotAddLeadingPipe() {
        assertEquals("id", FieldSelector.fromRequest(Empty.class).addFields("id").getSelectedFields());
    }

    @Test
    void addFieldsWithoutArgumentsLeavesSelectorUnchanged() {
        assertEquals("id|name", FieldSelector.from("id", "name").addFields().getSelectedFields());
    }

    @Test
    void removeFieldsRemovesFieldFromTheMiddle() {
        assertEquals("id|email", FieldSelector.from("id", "name", "email").removeFields("name").getSelectedFields());
    }

    @Test
    void removeFieldsRemovesLastField() {
        assertEquals("id|name", FieldSelector.from("id", "name", "email").removeFields("email").getSelectedFields());
    }

    @Test
    void removeFieldsRemovesFirstFieldWithoutLeavingLeadingPipe() {
        assertEquals("name|email", FieldSelector.from("id", "name", "email").removeFields("id").getSelectedFields());
    }

    @Test
    void removeFieldsRemovesOnlyField() {
        assertEquals("", FieldSelector.from("id").removeFields("id").getSelectedFields());
    }

    @Test
    void removeFieldsIgnoresUnknownField() {
        assertEquals("id|name", FieldSelector.from("id", "name").removeFields("email").getSelectedFields());
    }

    @Test
    void removeFieldsRemovesSeveralFields() {
        assertEquals("name", FieldSelector.from("id", "name", "email").removeFields("id", "email").getSelectedFields());
    }

    @Test
    void removeFieldsRemovesNestedSelectorTogetherWithItsSubfields() {
        assertEquals("id|email",
                FieldSelector.from("id", "user[first_name|last_name]", "email").removeFields("user").getSelectedFields());
    }

    @Test
    void removeFieldsDoesNotRemoveFieldThatOnlySharesPrefixWithAnotherOne() {
        assertEquals("id_number|name", FieldSelector.from("id_number", "id", "name").removeFields("id").getSelectedFields());
    }

    @Test
    void removeFieldsDoesNotRemoveFieldThatOnlySharesSuffixWithAnotherOne() {
        assertEquals("user_id|name", FieldSelector.from("user_id", "id", "name").removeFields("id").getSelectedFields());
    }

    private static void assertSameSelector(String expected, FieldSelector actual) {
        assertEquals(normalize(expected), normalize(actual.getSelectedFields()));
    }

    private static String normalize(String selector) {
        List<String> normalizedParts = new ArrayList<>();
        for (String part : splitTopLevel(selector)) {
            int bracket = part.indexOf('[');
            if (bracket == -1) {
                normalizedParts.add(part);
            } else {
                String inner = part.substring(bracket + 1, part.length() - 1);
                normalizedParts.add(part.substring(0, bracket) + "[" + normalize(inner) + "]");
            }
        }
        Collections.sort(normalizedParts);
        return String.join("|", normalizedParts);
    }

    private static List<String> splitTopLevel(String selector) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        StringBuilder current = new StringBuilder();
        for (char character : selector.toCharArray()) {
            if (character == '[') {
                depth++;
            } else if (character == ']') {
                depth--;
            }
            if (character == '|' && depth == 0) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        if (!current.isEmpty()) {
            parts.add(current.toString());
        }
        return parts;
    }
}
