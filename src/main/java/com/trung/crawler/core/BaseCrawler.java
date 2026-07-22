package com.trung.crawler.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public abstract class BaseCrawler<D, M> {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final HtmlProvider htmlProvider;
    protected final Parser<D> parser;
    protected final Mapper<D, M> mapper;

    public BaseCrawler(HtmlProvider htmlProvider, Parser<D> parser, Mapper<D, M> mapper) {
        this.htmlProvider = htmlProvider;
        this.parser = parser;
        this.mapper = mapper;
    }

    public List<M> crawl(String url) {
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
                logger.warn("Failed to map DOM node: {} due to error: {}", node, e.getMessage());
            }
        }

        List<M> result = new ArrayList<>(uniqueModels);
        logger.info("Completed crawl for URL: {}. Unique items count: {}", url, result.size());
        return result;
    }
}
