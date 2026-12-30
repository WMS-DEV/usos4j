package pl.wmsdev.usos4j.model.news;

import pl.wmsdev.usos4j.model.common.UsosCommonObject;

import java.util.List;

public record UsosNewsSearch(List<UsosNewsSearchItem> items, Boolean nextPage, Integer total) {

    public record UsosNewsSearchItem(UsosNewsArticle article) implements UsosCommonObject {}
}
