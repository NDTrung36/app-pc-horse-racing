package com.trung.crawler.core;

import java.util.List;

public interface Parser<T> {
    // Nhận vào html(String) và bóc tách thành danh sách các node DOM List<T>
    List<T> parse(String html);
}
