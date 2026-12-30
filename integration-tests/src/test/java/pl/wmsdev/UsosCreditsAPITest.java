package pl.wmsdev;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class UsosCreditsAPITest extends UsosAPIBaseTest {
    @Disabled("test data is specific to PWr, it does not exist on other installations")
    @Test
    void usedSum() {
        log(userApi.credits().usedSum());
        log(userApi.credits().usedSum("6"));
    }
}
