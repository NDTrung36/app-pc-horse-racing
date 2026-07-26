# Naming Convention

Version: 1.0

---

# Purpose

This document defines the official naming convention used throughout the Horse Racing project.

Naming is not about style.

Naming expresses architecture.

A correct name immediately communicates:

- responsibility
- ownership
- abstraction level
- expected behavior

If a class cannot be named clearly,

its responsibility is probably unclear.

---

# Core Principles

One concept

↓

One name

One responsibility

↓

One abstraction

Never invent new naming styles.

Always reuse existing terminology.

---

# Class Naming

Every class belongs to exactly one category.

Choose the category first.

Choose the name second.

Never the opposite.

---

# Parser

## Responsibility

Convert raw HTML into intermediate parsing objects.

Pipeline

HTML

↓

Node

---

Input

HTML

Output

Node

---

Examples

CalendarParser

HorseParser

TrainerParser

RaceParser

---

Never

Create Model

Call Backend

Resolve URL

Retry

Business Logic

---

Wrong

CalendarHtmlParser

HorseDOMParser

PageParser

GenericParser

---

# Mapper

## Responsibility

Convert parsed nodes into domain models.

Pipeline

Node

↓

Model

---

Input

Node

Output

Model

---

Examples

CalendarMapper

HorseMapper

TrainerMapper

RaceMapper

---

Allowed

Simple mapping

Field conversion

Utility usage

Null skip

---

Never

Parse HTML

Retry

Network

Business Rule

Validation

---

Wrong

CalendarConverter

HorseTransformer

RaceProcessor

ObjectMapper

---

# Crawler

## Responsibility

Coordinate crawling workflow.

Pipeline

HtmlProvider

↓

Parser

↓

Mapper

↓

Model

---

Examples

CalendarCrawler

HorseCrawler

TrainerCrawler

---

Never

Contain UI

Contain Retrofit

Contain Database

---

Wrong

CrawlerManager

CrawlerProcessor

CrawlerHelper

---

# Provider

## Responsibility

Provide external resources.

No business decisions.

---

Examples

HtmlProvider

SeleniumHtmlProvider

---

Allowed

Selenium

Browser

HTTP

HTML

---

Never

Parse

Map

Retry

Business

---

Wrong

HtmlManager

PageLoader

---

# Resolver

## Responsibility

Resolve one relationship.

Nothing more.

---

Examples

UrlResolver

Future examples

RaceResolver

---

Allowed

Resolution only.

---

Never

Normalize

Validate

Retry

Extract

Transform

Business

---

Wrong

UrlUtility

UrlHelper

UrlProcessor

---

# Extractor

## Responsibility

Extract information from an existing source.

No transformation.

---

Examples

UrlPathExtractor

Future

HorseIdExtractor

---

Allowed

Extract Query

Extract Path

Extract Id

---

Never

Resolve

Normalize

Validate

---

Wrong

UrlParser

PathResolver

---

# Builder

## Responsibility

Construct complex immutable objects.

---

Examples

RaceRequestBuilder

Future DTO builders

---

Allowed

Object construction

Default values

Optional fields

---

Never

Business

Validation

Persistence

---

Wrong

ObjectFactory

DataBuilder

---

# Factory

## Responsibility

Create objects.

Selection based on type.

---

Examples

DriverFactory

CrawlerFactory

---

Allowed

Instantiation

Configuration selection

---

Never

Business

Workflow

---

Wrong

DriverBuilder

ManagerFactory

---

# Task

## Responsibility

Own asynchronous execution.

---

Examples

CalendarTask

HorseTask

---

Allowed

ExecutorService

Progress

Cancellation

---

Never

Business

Parsing

Mapping

Retrofit

---

Wrong

TaskManager

WorkerHelper

---

# Service

Reserved.

Frontend currently does NOT use Service layer.

Do not introduce Service without architecture discussion.

---

# Repository

Reserved.

Frontend never contains Repository.

Backend only.

---

# Controller

Reserved.

Frontend JavaFX controllers only.

Backend Spring controllers only.

Never create Controller elsewhere.

---

# Client

Represents communication with external systems.

Examples

BackendApiClient

RetrofitClient

---

Never

Business

Parsing

---

# Exception

Represents one failure type.

Examples

CrawlerException

HtmlFetchException

MappingException

BackendApiException

---

Never

GenericException

ApplicationException

UnknownException

---

# Model

Represents project domain data.

Examples

Horse

Trainer

Race

RaceDetail

RaceListInfo

---

Never

HorseData

HorseObject

HorseEntity

HorseBean

---

# Node

Intermediate parsing result.

Examples

CalendarLinkNode

HorseNode

RaceNode

---

Never

HorseDTO

HorseTemp

HorseModel

---

# DTO

Reserved for Backend.

Current frontend

Model == DTO

Do not introduce separate DTO until architecture changes.

---

# Utility Class

Requirements

Stateless

Pure function

No dependency

Static methods

Private constructor

---

Examples

UrlResolver

UrlPathExtractor

---

Never

UtilityManager

Helper

CommonUtils

GeneralUtils

---

# Manager

Avoid.

Manager does not express responsibility.

Allowed only if officially defined by architecture.

---

# Helper

Forbidden.

Helper hides responsibility.

Rename according to actual behavior.

---

# Processor

Avoid.

Too generic.

Use Parser

Mapper

Resolver

Extractor

instead.

---

# Handler

Use only for event handling.

Examples

MouseEventHandler

RetryHandler

Never use Handler for business logic.

---

# Strategy

Use only when implementing Strategy Pattern.

Do not use as synonym for Service.

---

# Decorator

Use only for Decorator Pattern.

Example

RetryHtmlProviderDecorator

---

# Interface Naming

Interfaces describe capability.

Examples

Parser

Mapper

HtmlProvider

Never

IParser

IMapper

IProvider

---

# Boolean Naming

Use

isRunning

isEnabled

hasNext

canRetry

shouldRetry

Avoid

flag

status

check

value

---

# Collection Naming

List<Horse>

↓

horses

Map<String,Race>

↓

raceMap

Set<String>

↓

horseIds

Never

list

map

set

data

values

---

# Constant Naming

Upper snake case.

Examples

BASE_URL

MAX_RETRY

DEFAULT_TIMEOUT

---

# Package Naming

Lowercase.

Singular.

Examples

crawler

calendar

common

core

exception

model

task

Never

Helpers

Utilities

Managers

Misc

CommonStuff

---

# File Naming Checklist

Before creating a class ask:

1.

What is its single responsibility?

↓

2.

Which category matches?

↓

Parser

Mapper

Crawler

Resolver

Extractor

Provider

Builder

Factory

Task

Model

Node

Exception

↓

3.

Does that category already exist?

↓

Reuse.

↓

4.

If not,

discuss architecture first.

---

# Forbidden Names

Never introduce:

Helper

Utils

UtilityManager

CommonHelper

Processor

HandlerManager

ObjectUtil

DataProcessor

GeneralManager

SuperParser

MegaCrawler

UniversalMapper

MagicFactory

---

# Final Principle

A class name must answer:

"What does this class own?"

If the answer is unclear,

rename the class.

Good naming removes the need for comments.

Architecture begins with names.