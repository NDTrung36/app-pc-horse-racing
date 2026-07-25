package com.trung.crawler.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class BaseCrawler<D, M, R> {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    private final HtmlProvider htmlProvider;
    private final Parser<D> parser;
    private final Mapper<D, M> mapper;

    protected BaseCrawler(HtmlProvider htmlProvider, Parser<D> parser, Mapper<D, M> mapper) {
        this.htmlProvider = Objects.requireNonNull(htmlProvider, "htmlProvider");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    public final R crawl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("url must not be blank");
        }

        logger.info("Starting crawl for URL: {}", url);
        String html = htmlProvider.getHtml(url);

        logger.info("Parsing HTML content...");
        List<D> domNodes = parser.parse(html);
        logger.info("Parsed {} DOM nodes", domNodes.size());

        List<M> mappedModels = mapNodes(domNodes);
        R result = buildResult(mappedModels);
        logCompletion(url, result);
        return result;
    }

    protected final List<M> mapNodes(List<D> domNodes) {
        List<M> mappedModels = new ArrayList<>();
        for (D node : domNodes) {
            try {
                M model = mapper.map(node);
                if (model != null) {
                    mappedModels.add(model);
                }
            }
            catch (Exception e) {
                logger.error("Failed to map DOM node: {}", node, e);
                throw e;
            }
        }
        return mappedModels;
    }

    protected abstract R buildResult(List<M> mappedModels);

    protected void logCompletion(String url, R result) {
        logger.info("Completed crawl for URL: {}", url);
    }
}
