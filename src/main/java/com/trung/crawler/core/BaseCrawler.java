package com.trung.crawler.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class BaseCrawler<D, M> {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final HtmlProvider htmlProvider;
    private final Parser<D> parser;
    private final Mapper<D, M> mapper;

    public BaseCrawler(HtmlProvider htmlProvider, Parser<D> parser, Mapper<D, M> mapper) {
        this.htmlProvider = Objects.requireNonNull(htmlProvider, "htmlProvider");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    public final List<M> crawl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("url must not be blank");
        }

        logger.info("Starting crawl for URL: {}", url);
        String html = htmlProvider.getHtml(url);

        logger.info("Parsing HTML content...");
        List<D> domNodes = parser.parse(html);
        logger.info("Parsed {} DOM nodes", domNodes.size());

        Set<M> uniqueModels = new LinkedHashSet<>();
        for (D node : domNodes) {
            try {
                M model = mapper.map(node);
                if (model != null) {
                    uniqueModels.add(model);
                }
            }
            catch (Exception e) {
                logger.error("Failed to map DOM node: {}", node, e);
                throw e;
            }
        }

        List<M> result = new ArrayList<>(uniqueModels);
        logger.info("Completed crawl for URL: {}. Unique items count: {}", url, result.size());
        return result;
    }
}
