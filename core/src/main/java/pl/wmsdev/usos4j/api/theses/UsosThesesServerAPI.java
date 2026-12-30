package pl.wmsdev.usos4j.api.theses;

import pl.wmsdev.usos4j.model.common.UsosThesesUserData;
import pl.wmsdev.usos4j.model.theses.*;
import java.util.Map;

public interface UsosThesesServerAPI {

    UsosThesesSearch search(UsosThesesSearchParams params);

    UsosThesis thesis(UsosThesisParams params);

    Map<String, UsosThesis> theses(UsosThesesParams params);

    UsosThesesUserData user(UsosThesesUserParams params);

    Map<String, UsosThesesUserData> users(UsosThesesUsersParams params);
}
