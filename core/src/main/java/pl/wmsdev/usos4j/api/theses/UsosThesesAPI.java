package pl.wmsdev.usos4j.api.theses;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.scribejava.core.oauth.OAuth10aService;
import pl.wmsdev.usos4j.client.ScribeOAuthRequestFactory;
import pl.wmsdev.usos4j.client.UsosUserAPIDefinition;
import pl.wmsdev.usos4j.docs.ModifiesData;
import pl.wmsdev.usos4j.model.auth.UsosAccessToken;
import pl.wmsdev.usos4j.model.common.FieldSelector;
import pl.wmsdev.usos4j.model.common.UsosThesesUserData;
import pl.wmsdev.usos4j.model.theses.*;

import java.util.Map;

public class UsosThesesAPI extends UsosUserAPIDefinition implements UsosThesesServerAPI {

    public UsosThesesAPI(OAuth10aService oAuthService, ScribeOAuthRequestFactory requestFactory, UsosAccessToken accessToken) {
        super(oAuthService, requestFactory, accessToken);
    }

    public UsosThesesSearch search(UsosThesesSearchParams params) {
        return requestWithOptionalAccessToken(requestFactory.get(
                "services/theses/search", params, FieldSelector.fromRequest(UsosThesesSearch.class)
        ), UsosThesesSearch.class);
    }

    @ModifiesData
    public UsosThesesSearchHistoryAffect searchHistoryAffect(UsosThesesSearchHistoryAffectParams params) {
        return requestWithAccessToken(requestFactory.get(
                "services/theses/search_history_affect", params
        ), UsosThesesSearchHistoryAffect.class);
    }

    public UsosThesis thesis(UsosThesisParams params) {
        return requestWithOptionalAccessToken(requestFactory.get(
                "services/theses/thesis", params, FieldSelector.fromRequest(UsosThesis.class)
        ), UsosThesis.class);
    }

    public Map<String, UsosThesis> theses(UsosThesesParams params) {
        return requestWithOptionalAccessToken(requestFactory.get(
                "services/theses/theses", params, FieldSelector.fromRequest(UsosThesis.class)
        ), new TypeReference<>() {});
    }

    public UsosThesesUserData user(UsosThesesUserParams params) {
        return requestWithOptionalAccessToken(requestFactory.get(
                "services/theses/user", params, FieldSelector.fromRequest(UsosThesesUserData.class)
        ), UsosThesesUserData.class);
    }

    public Map<String, UsosThesesUserData> users(UsosThesesUsersParams params) {
        return requestWithOptionalAccessToken(requestFactory.get(
                "services/theses/users", params, FieldSelector.fromRequest(UsosThesesUserData.class)
        ), new TypeReference<>() {});
    }

}
