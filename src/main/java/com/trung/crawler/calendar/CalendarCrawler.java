package com.trung.crawler.calendar;

import com.trung.crawler.core.BaseListCrawler;
import com.trung.crawler.core.HtmlProvider;
import com.trung.crawler.core.Mapper;
import com.trung.crawler.core.Parser;
import com.trung.model.RaceListInfo;
import java.util.Objects;

import java.util.List;

public final class CalendarCrawler extends BaseListCrawler<CalendarLinkNode, RaceListInfo> {
    private final CalendarUrlBuilder urlBuilder;

    public CalendarCrawler(HtmlProvider htmlProvider, CalendarUrlBuilder urlBuilder, Parser<CalendarLinkNode> parser) {
        this(htmlProvider, urlBuilder, parser, new CalendarMapper());
    }

    public CalendarCrawler(HtmlProvider htmlProvider, CalendarUrlBuilder urlBuilder,
                           Parser<CalendarLinkNode> parser, Mapper<CalendarLinkNode, RaceListInfo> mapper) {
        super(htmlProvider, parser, mapper);
        this.urlBuilder = Objects.requireNonNull(urlBuilder, "urlBuilder");
    }

    public List<RaceListInfo> crawl(int year, int month) {
        String url = urlBuilder.buildUrl(year, month);
        return super.crawl(url);
    }
}
