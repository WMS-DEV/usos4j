package pl.wmsdev.usos4j.unit;

import com.fasterxml.jackson.annotation.JsonAlias;
import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.docs.ExcludeField;
import pl.wmsdev.usos4j.model.common.FieldSelector;
import pl.wmsdev.usos4j.model.common.UsosCommonObject;
import pl.wmsdev.usos4j.model.common.UsosObject;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FieldSelectorTest {

    record Flat(String id, String firstName, Integer numberOfStudents) implements UsosObject {
    }

    record Empty() implements UsosObject {
    }

    record Aliased(@JsonAlias("alias_name") String name) implements UsosObject {
    }

    record WithExcluded(String id, @ExcludeField String hidden) implements UsosObject {
    }

    record Address(String cityName) implements UsosCommonObject {
    }

    record Person(Address homeAddress) implements UsosObject {
    }

    record Company(List<Address> offices) implements UsosObject {
    }

    record NotCommon(String value) implements UsosObject {
    }

    record WithPlainNested(NotCommon nested) implements UsosObject {
    }

    record WithStrings(List<String> tags) implements UsosObject {
    }

    record Region(Address seat) implements UsosCommonObject {
    }

    record Deep(Region region) implements UsosObject {
    }

    @Test
    void fromJoinsSelectorsWithPipe() {
        assertEquals("id|name|email", FieldSelector.from("id", "name", "email").getSelectedFields());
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
        assertEquals(Set.of("id", "first_name", "number_of_students"),
                Set.of(FieldSelector.fromRequest(Flat.class).getSelectedFields().split("\\|")));
    }

    @Test
    void fromRequestReturnsEmptySelectorForObjectWithoutFields() {
        assertEquals("", FieldSelector.fromRequest(Empty.class).getSelectedFields());
    }

    @Test
    void fromRequestUsesJsonAliasInsteadOfFieldName() {
        assertEquals("alias_name", FieldSelector.fromRequest(Aliased.class).getSelectedFields());
    }

    @Test
    void fromRequestSkipsExcludedFields() {
        assertEquals("id", FieldSelector.fromRequest(WithExcluded.class).getSelectedFields());
    }

    @Test
    void fromRequestExpandsNestedCommonObject() {
        assertEquals("home_address[city_name]", FieldSelector.fromRequest(Person.class).getSelectedFields());
    }

    @Test
    void fromRequestExpandsListOfCommonObjectsUsingElementType() {
        assertEquals("offices[city_name]", FieldSelector.fromRequest(Company.class).getSelectedFields());
    }

    @Test
    void fromRequestDoesNotExpandNestedObjectThatIsNotCommon() {
        assertEquals("nested", FieldSelector.fromRequest(WithPlainNested.class).getSelectedFields());
    }

    @Test
    void fromRequestDoesNotExpandListOfStrings() {
        assertEquals("tags", FieldSelector.fromRequest(WithStrings.class).getSelectedFields());
    }

    @Test
    void fromRequestExpandsCommonObjectsRecursively() {
        assertEquals("region[seat[city_name]]", FieldSelector.fromRequest(Deep.class).getSelectedFields());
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
}
