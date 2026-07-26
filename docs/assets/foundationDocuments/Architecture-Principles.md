0.
Purpose
This document is NOT a coding standard.

Working_Rules_V2.md tells you HOW to code.

Development_Plan_V2.md tells you WHAT to build.

This document tells you HOW TO THINK before writing code.

Ngay câu đầu.

Agent sẽ hiểu.

Principle 1
Simplicity First

Đây là cái M0 vừa vướng.

The simplest solution that satisfies today's requirements wins.

Do not optimize.

Do not generalize.

Do not abstract.

until there is a second proven use case.

Sau đó

Ví dụ

GOOD

URI.resolve()

BAD

URI.resolve()

↓

normalizePath()

↓

rebuild URI

Không cần.

Principle 2
Standard Library First

Đây là cái agent vừa fail.

Always trust the Java Standard Library first.

If Java already provides

URI

Path

Collections

Objects

Optional

...

use it.

Do not rewrite it.

Sau đó

Before writing code ask:

Can java.* already solve this?
Principle 3
Build Framework by Extraction

Đây là cực kỳ quan trọng.

Framework

không phải

design

↓

implement

Mà là

Code

↓

Second use case

↓

Extract

↓

Framework

Ví dụ

Calendar

↓

Horse

↓

cùng resolve URL

↓

mới sinh UrlResolver.

Không phải

ngồi nghĩ trước.

Principle 4
YAGNI

Không chỉ ghi

YAGNI.

Mà giải thích.

Ví dụ

Never implement

because it might be useful.

Implement

because the second real caller exists.
Principle 5
Prefer Composition

Ví dụ

Agent rất thích

extends

extends

extends

Trong khi project này

muốn

Parser

Mapper

HtmlProvider


ghép lại.

Principle 6
Thin Layer

Đây là CalendarMapper.

Mapper

↓

Map only.


Không parse URL.

Không validate.

Không retry.

Principle 7
Stable Core

Đây là thứ agent cần hiểu.

crawler.core

=

Operating System Kernel.

Không được động.

Nếu cần

↓

compose.

Không modify.

Principle 8
Behaviour over Implementation

Đây là review vừa rồi.

Agent test

mapper.resolveUrl()

Sai.

Đúng phải test

input

↓

output

Không test implementation.

Principle 9
One Source of Truth

Ví dụ

URL parsing

↓

UrlResolver.

Không được

CalendarMapper

HorseMapper

TrainerMapper


mỗi nơi parse.

Principle 10
Refactor Philosophy

Rất nhiều AI hiểu sai.

Refactor

KHÔNG phải

code đẹp hơn

Mà

public behaviour

=

unchanged.
Principle 11
Review Philosophy

Đây là cái mình rất muốn thêm.

Review

không hỏi

Compile?


Review hỏi

Có đúng Philosophy không?

Có over-engineer không?

Có Standard Library không?

Có duplicate không?

Có thêm abstraction không?

Principle 12
Performance Philosophy

Đây là extractLastPathSegment.

Readable

>

Fast

until benchmark proves otherwise.
Principle 13
API Philosophy

Public API

là Contract.

Private

muốn refactor thế nào cũng được.

Principle 14
Dependency Direction
UI

↓

Task

↓

Crawler

↓

Model

↓

Retrofit

↓

Backend

Không được

Crawler

↓

UI
Principle 15
Decision Checklist

Đây là phần mình thấy giá trị nhất.

Trước khi commit.

Agent phải tự hỏi.

1.

Java đã có API chưa?

2.

Có đang duplicate không?

3.

Có thêm abstraction không?

4.

Có second use case chưa?

5.

Có làm public API phức tạp hơn không?

6.

Có đúng pipeline không?

7.

Có đúng SRP không?

8.

Có làm test khó hơn không?

9.

Có đúng Development Plan không?

10.

Nếu bỏ đoạn code này đi

project có mất chức năng không?

Nếu KHÔNG

↓

đừng viết.
Đây mới là phần mình thấy quan trọng nhất

Mình sẽ thêm cuối file.

Architecture is protected by principles,
not by prompts.

và

When a prompt conflicts with this document,
stop and ask.
Do not guess.