package com.trung.crawler.core;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public abstract class BaseListCrawler<D, M> extends BaseCrawler<D, M, List<M>> {
    protected BaseListCrawler(HtmlProvider htmlProvider, Parser<D> parser, Mapper<D, M> mapper) {
        super(htmlProvider, parser, mapper);
    }

    @Override
    protected List<M> buildResult(List<M> mappedModels) {
        return new ArrayList<>(new LinkedHashSet<>(mappedModels));
    }

    @Override
    protected void logCompletion(String url, List<M> result) {
        logger.info("Completed crawl for URL: {}. Unique items count: {}", url, result.size());
    }
}
