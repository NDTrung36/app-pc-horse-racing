package com.trung.crawler.core;

public interface Mapper<T, R> {
    // Nhận vào 1 node DOM thô(ví dụ CalendarLinkNode) và biến đổi thành 1 Model nghiệp vụ(ví dụ RaceListInfo).
    R map(T source);
}
