package pl.wmsdev.usos4j.model.news;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.util.StdConverter;

import java.util.List;

public record UsosNewsSearch(@JsonDeserialize(contentConverter = UsosNewsSearch.ArticleUnwrapper.class)
                             List<UsosNewsArticle> items, Boolean nextPage, Integer total) {

    private record UsosNewsSearchItem(UsosNewsArticle article) {}

    private static class ArticleUnwrapper extends StdConverter<UsosNewsSearchItem, UsosNewsArticle> {
        @Override
        public UsosNewsArticle convert(UsosNewsSearchItem item) {
            return item.article();
        }
    }
}
