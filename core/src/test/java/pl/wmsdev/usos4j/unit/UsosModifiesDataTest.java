package pl.wmsdev.usos4j.unit;

import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.client.Usos;
import pl.wmsdev.usos4j.client.UsosUserAPI;
import pl.wmsdev.usos4j.docs.ModifiesData;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsosModifiesDataTest {

    @Test
    void stateChangingMethodsAreVisibleThroughReflection() {
        var apis = Stream.concat(Stream.of(Usos.class),
                Arrays.stream(UsosUserAPI.class.getDeclaredMethods()).map(Method::getReturnType));

        var annotated = apis.distinct()
                .flatMap(api -> Arrays.stream(api.getMethods()))
                .filter(method -> method.isAnnotationPresent(ModifiesData.class))
                .map(method -> method.getDeclaringClass().getSimpleName() + "." + method.getName())
                .collect(Collectors.toSet());

        assertEquals(Set.of(
                "Usos.getRequestToken",
                "Usos.getAccessToken",
                "Usos.revokeToken",
                "UsosCardsAPI.makeMcardOrder",
                "UsosCardsAPI.revokeMcard",
                "UsosFeedbackAPI.reportDb",
                "UsosPaymentsAPI.chooseInstallmentPlan",
                "UsosRegistrationsAPI.register",
                "UsosRegistrationsAPI.unregister",
                "UsosSurveysAPI.fillOut2",
                "UsosThesesAPI.searchHistoryAffect",
                "UsosTimeTableAPI.upcomingShare",
                "UsosUsersAPI.change",
                "UsosUsersAPI.searchHistoryAffect"
        ), annotated);
    }
}
