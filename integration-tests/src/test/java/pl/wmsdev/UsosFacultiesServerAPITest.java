package pl.wmsdev;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import pl.wmsdev.usos4j.model.common.UsosLanguage;
import pl.wmsdev.usos4j.model.fac.UsosFacultiesResolveFacpatternParams;
import pl.wmsdev.usos4j.model.fac.UsosFacultiesSearchParams;
import pl.wmsdev.usos4j.model.fac.UsosFacultiesSubfacultyDeepParams;
import pl.wmsdev.usos4j.model.fac.UsosFacultyParams;

import static pl.wmsdev.usos4j.model.fac.UsosFacultiesParams.builder;

public class UsosFacultiesServerAPITest extends UsosAPIBaseTest {

    @Test
    void faculties() {
        log(serverApi.fac().faculties(builder("W4N", "W5", "W11").build()));
    }

    @Disabled("test data is specific to PWr, it does not exist on other installations")
    @Test
    void faculty() {
        log(serverApi.fac().faculty(UsosFacultyParams.builder("W4N").build()));
    }

    @Test
    void search() {
        log(serverApi.fac().search(UsosFacultiesSearchParams.builder(UsosLanguage.PL, "").build()));
    }

    @Test
    void resolveFacpattern() {
        var found = serverApi.fac().search(UsosFacultiesSearchParams.builder(UsosLanguage.PL, "").build()).items();
        Assumptions.assumeFalse(found == null || found.isEmpty(), "no faculty to resolve");
        log(serverApi.fac().resolveFacpattern(UsosFacultiesResolveFacpatternParams.builder().addAllAncestors(found.get(0).id()).build()));
    }

    @Test
    void subfacultiesDeep() {
        log(serverApi.fac().subfacultiesDeep(UsosFacultiesSubfacultyDeepParams.builder("W4N").build()));
    }

}