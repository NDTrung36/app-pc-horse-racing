package com.trung.crawler.racelist;

import com.trung.crawler.core.BaseListCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.crawler.core.Mapper;
import com.trung.crawler.core.Parser;
import com.trung.model.RaceInfo;

import java.util.List;
import java.util.Objects;

public class RaceListCrawler extends BaseListCrawler<RaceLinkNode, RaceInfo> {
    private final RaceListUrlBuilder urlBuilder;

    public RaceListCrawler(HtmlProvider htmlProvider, RaceListUrlBuilder urlBuilder, Parser<RaceLinkNode> parser) {
        this(htmlProvider, urlBuilder, parser, new RaceListMapper());
    }

    public RaceListCrawler(HtmlProvider htmlProvider, RaceListUrlBuilder urlBuilder,
                           Parser<RaceLinkNode> parser, Mapper<RaceLinkNode, RaceInfo> mapper) {
        super(htmlProvider, parser, mapper);
        this.urlBuilder = Objects.requireNonNull(urlBuilder, "urlBuilder");
    }

    public List<RaceInfo> crawlByKaisaiId(String kaisaiId) {
        String url = urlBuilder.buildUrl(kaisaiId);
        return super.crawl(url);
    }
}
