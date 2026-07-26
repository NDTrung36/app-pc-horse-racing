# Test Template Specification

---

## 1. Test Categories and Skeleton Guidance

Every module must implement 3 test categories:

1. **Fixture-Based Parser Test (`<Domain>ParserTest.java`)**:
   - Reads HTML files from `src/test/resources/com/trung/crawler/<domain>/`.
   - Verifies DOM element selection and exception throwing when tables are missing.

2. **Behavior-Based Mapper Test (`<Domain>MapperTest.java`)**:
   - Tests `<Domain>Mapper.map(node)`.
   - Asserts public `<Domain>Model` output properties across all URL variations and edge cases.

3. **Application Task Test (`<Domain>CrawlTaskTest.java`)**:
   - Tests `<Domain>CrawlTask` orchestration.
   - Uses fakes for `CrawlTaskListener` and reflection dynamic proxy for `WebDriver`.
   - Stubs `<Domain>Crawler` without instantiating DOM parsers or Selenium.

---

## 2. Parser Test Skeleton (`<Domain>ParserTest.java`)

```java
package com.trung.crawler.<domain>;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class <Domain>ParserTest {

    private <Domain>Parser parser;

    @BeforeEach
    void setUp() {
        parser = new <Domain>Parser();
    }

    @Test
    void parse_ValidHtmlFixture_ExtractsNodes() {
        String html = loadFixture("<domain>_valid.html");
        var nodes = parser.parse(html);
        assertFalse(nodes.isEmpty());
    }

    private String loadFixture(String fileName) {
        try (InputStream is = getClass().getResourceAsStream(fileName)) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            fail("Failed to load fixture: " + fileName);
            return null;
        }
    }
}
```
