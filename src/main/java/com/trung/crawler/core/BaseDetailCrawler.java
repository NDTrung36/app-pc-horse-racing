package com.trung.crawler.core;

import java.util.List;
public abstract class BaseDetailCrawler<D, M> extends BaseCrawler<D, M, M> {
    protected BaseDetailCrawler(HtmlProvider htmlProvider, Parser<D> parser, Mapper<D, M> mapper) {
        super(htmlProvider, parser, mapper);
    }

    @Override
    protected abstract M buildResult(List<M> mappedModels);
}
