package pl.wmsdev.usos4j.api.news;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.scribejava.core.oauth.OAuth10aService;
import pl.wmsdev.usos4j.client.ScribeOAuthRequestFactory;
import pl.wmsdev.usos4j.client.UsosUserAPIDefinition;
import pl.wmsdev.usos4j.docs.Beta;
import pl.wmsdev.usos4j.docs.NotTested;
import pl.wmsdev.usos4j.docs.NotTestedReason;
import pl.wmsdev.usos4j.model.auth.UsosAccessToken;
import pl.wmsdev.usos4j.model.news.UsosNewsArticle;
import pl.wmsdev.usos4j.model.news.UsosNewsCategoryIndex;
import pl.wmsdev.usos4j.model.news.UsosNewsSearch;
import pl.wmsdev.usos4j.utils.UsosDateUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class UsosNewsAPI extends UsosUserAPIDefinition implements UsosNewsServerAPI {
    private static final List<String> ARTICLE_FIELDS = List.of("id", "author", "publication_date", "title",
            "headline_html", "content_html", "expiry_date", "category", "faculty", "image_urls[original|30x30|40x40|" +
                    "60x60|80x80|120x120|135x135|160x160|180x180|270x270|360x360|540x540|720x720|270x152|360x203|" +
                    "540x304|720x405|1080x608|1440x810]", "image_description", "event");
    private static final List<String> SEARCH_FIELDS = List.of("items[article[" + String.join("|", ARTICLE_FIELDS) + "]]",
            "next_page", "total");

    public UsosNewsAPI(OAuth10aService oAuthService, ScribeOAuthRequestFactory requestFactory, UsosAccessToken accessToken) {
        super(oAuthService, requestFactory, accessToken);
    }

    @NotTested(reason = NotTestedReason.NO_DATA)
    @Beta
    public UsosNewsArticle article(String articleId) {
        return requestWithOptionalAccessToken(requestFactory.get("services/news/article", Map.of("article_id", List.of(articleId),
                "fields", ARTICLE_FIELDS)), UsosNewsArticle.class);
    }

    @NotTested(reason = NotTestedReason.NO_DATA)
    @Beta
    public List<UsosNewsArticle> articles(List<String> articleIds) {
        return requestWithOptionalAccessToken(requestFactory.get("services/news/articles", Map.of("article_ids",
                articleIds, "fields", ARTICLE_FIELDS)), new TypeReference<Map<String, UsosNewsArticle>>() {
                }).values().stream().filter(Objects::nonNull).toList();
    }

    @Beta
    public List<UsosNewsCategoryIndex> categoryIndex() {
        return Arrays.asList(requestWithOptionalAccessToken(requestFactory.get("services/news/category_index", Map.of("fields",
                List.of("id", "name"))), UsosNewsCategoryIndex[].class));
    }

    @NotTested(reason = NotTestedReason.NO_DATA)
    @Beta
    public UsosNewsSearch search() {
        return search(0);
    }

    @NotTested(reason = NotTestedReason.NO_DATA)
    @Beta
    public UsosNewsSearch search(Integer start) {
        return requestWithOptionalAccessToken(requestFactory.get("services/news/search", Map.of("fields", SEARCH_FIELDS,
                "num", List.of("100"), "start", List.of(start.toString()))), UsosNewsSearch.class);
    }

    @NotTested(reason = NotTestedReason.NO_DATA)
    @Beta
    public UsosNewsSearch search(LocalDate fromDate) {
        return search(fromDate, 0);
    }

    @Deprecated
    public UsosNewsSearch search(String fromDate) {
        return search(LocalDate.parse(fromDate));
    }

    @NotTested(reason = NotTestedReason.NO_DATA)
    @Beta
    public UsosNewsSearch search(LocalDate fromDate, Integer start) {
        return requestWithOptionalAccessToken(requestFactory.get("services/news/search", Map.of("fields", SEARCH_FIELDS,
                "num", List.of("100"), "start", List.of(start.toString()), "from_date", List.of(UsosDateUtils.formatAsDate(fromDate)))),
                UsosNewsSearch.class);
    }
}
