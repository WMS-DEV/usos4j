package pl.wmsdev.usos4j.api.news;

import pl.wmsdev.usos4j.model.news.UsosNewsArticle;
import pl.wmsdev.usos4j.model.news.UsosNewsCategoryIndex;
import pl.wmsdev.usos4j.model.news.UsosNewsSearch;
import java.time.LocalDate;
import java.util.List;

public interface UsosNewsServerAPI {

    UsosNewsArticle article(String articleId);

    List<UsosNewsArticle> articles(List<String> articleIds);

    List<UsosNewsCategoryIndex> categoryIndex();

    UsosNewsSearch search();

    UsosNewsSearch search(Integer start);

    UsosNewsSearch search(LocalDate fromDate);

    UsosNewsSearch search(LocalDate fromDate, Integer start);
}
