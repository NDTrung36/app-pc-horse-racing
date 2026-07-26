1. Document Purpose
   Mục tiêu của tài liệu
   Phạm vi
   Đối tượng đọc
   Tài liệu liên quan
   Development Plan
   Working Rules
   Architecture Principles
2. System Overview

Giải thích toàn bộ hệ thống từ góc nhìn 10.000 ft.

Ví dụ:

Netkeiba
│
▼
PC App (JavaFX)
│
▼
Backend API
│
▼
MySQL

Sau đó giải thích vai trò của từng phần.

3. High-Level Architecture

Đây là sơ đồ lớn nhất.

┌──────────────────────────────┐
│          JavaFX UI           │
└──────────────┬───────────────┘
│
▼
┌──────────────────────────────┐
│      Crawl Task Manager      │
└──────────────┬───────────────┘
│
▼
┌──────────────────────────────┐
│        CalendarCrawler       │
│         HorseCrawler         │
│        TrainerCrawler        │
│             ...              │
└──────────────┬───────────────┘
│
▼
HtmlProvider
│
▼
Parser
│
▼
Mapper
│
▼
Model
│
▼
Retrofit Client
│
▼
Spring Boot API
│
▼
MySQL Database
4. Layer Architecture

Mỗi layer một chương riêng.

Ví dụ:

UI Layer
Responsibility
Input
Output
Dependency
Forbidden
Task Layer

Giải thích:

ExecutorService
Thread
Progress callback
Cancellation
Crawler Layer

Giải thích:

BaseCrawler

HtmlProvider

Parser

Mapper

Workflow.

Network Layer

Retrofit

Retry

API Key

Error Handling

Backend Layer

Chỉ mô tả interface.

Không mô tả implementation.

5. Package Architecture

Ví dụ

crawler
│
├── calendar
├── horse
├── trainer
├── owner
├── breeder
├── jockey
├── common
└── core

Sau đó giải thích từng package.

6. Dependency Rules

Ví dụ

UI
↓

Task
↓

Crawler
↓

Common
↓

Model

Không được đi ngược.

Ví dụ

Crawler

↓

JavaFX

❌ Forbidden

7. Request Flow

Ví dụ

Calendar

Button

↓

Task

↓

Crawler

↓

HtmlProvider

↓

Parser

↓

Mapper

↓

Retrofit

↓

Backend

↓

Database

Giải thích từng bước.

8. Object Lifecycle

Ví dụ

CalendarCrawler

được tạo khi nào

destroy khi nào

ChromeDriver

sống bao lâu

Parser

Mapper

Model

Retrofit

...

9. Error Flow

Ví dụ

HtmlFetchException

↓

CrawlerException

↓

Task

↓

JavaFX

↓

Dialog
10. Threading Model

Đây là chương cực kỳ quan trọng.

Giải thích

ExecutorService

Worker

Platform.runLater()

ChromeDriver ownership

AtomicBoolean

...

11. Data Flow

Ví dụ

HTML

↓

Document

↓

Node

↓

Model

↓

DTO

↓

JSON

↓

Backend

↓

Entity
12. Extension Guide

Ví dụ

Muốn thêm

OwnerCrawler

phải làm gì.

13. Module Interaction Matrix

Ví dụ

Module	Uses	Used By
HtmlProvider	Selenium	BaseCrawler
Parser	Jsoup	BaseCrawler
Mapper	Parser	BaseCrawler
Retrofit	Mapper	Crawler
14. Design Decisions

Ví dụ

Tại sao

Parser

Mapper

tách riêng.

Tại sao

Model

không phải DTO.

Tại sao

Utility

không inject.

15. Future Architecture

Ví dụ

Phase 2

Headless

Caching

Distributed crawler

...