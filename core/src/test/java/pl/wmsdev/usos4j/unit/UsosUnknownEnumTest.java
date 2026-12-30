package pl.wmsdev.usos4j.unit;

import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.model.registrations.UsosRegistrationMode;
import pl.wmsdev.usos4j.model.theses.UsosThesis;
import pl.wmsdev.usos4j.utils.UsosDeserializationUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UsosUnknownEnumTest {

    @Test
    void readsUnknownEnumValueAsNull() {
        var thesis = UsosDeserializationUtils.deserialize("{\"type\": \"habilitation\", \"title\": \"t\"}",
                UsosThesis.class);

        assertNull(thesis.type());
        assertEquals("t", thesis.title());
    }

    @Test
    void readsRegistrationModeWithDoubleUnderscore() {
        assertEquals(UsosRegistrationMode.DIRECT_FOR_COURSES_AND_GROUPS, UsosDeserializationUtils.deserialize(
                "\"direct_for__courses_and_groups\"", UsosRegistrationMode.class));
    }
}
