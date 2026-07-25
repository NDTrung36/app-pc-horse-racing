package com.trung.crawler.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BaseDetailCrawlerTest {

    @Test
    void crawl_UsesSubclassBuildResult() {
        HtmlProvider htmlProvider = requestedUrl -> "<html></html>";
        Parser<SampleNode> parser = html -> List.of(new SampleNode("node1"), new SampleNode("node2"));
        Mapper<SampleNode, SampleInfo> mapper = node -> new SampleInfo(node.value());

        SampleDetailCrawler crawler = new SampleDetailCrawler(htmlProvider, parser, mapper);

        SampleInfo result = crawler.crawl("https://example.com/detail");

        assertEquals(new SampleInfo("node1-node2"), result);
    }

    private static final class SampleDetailCrawler extends BaseDetailCrawler<SampleNode, SampleInfo> {
        private SampleDetailCrawler(HtmlProvider htmlProvider,
                                    Parser<SampleNode> parser,
                                    Mapper<SampleNode, SampleInfo> mapper) {
            super(htmlProvider, parser, mapper);
        }

        @Override
        protected SampleInfo buildResult(List<SampleInfo> mappedModels) {
            // Subclass decides how to build the result
            return new SampleInfo(mappedModels.get(0).value() + "-" + mappedModels.get(1).value());
        }
    }

    private record SampleNode(String value) {
    }

    private record SampleInfo(String value) {
    }
}
