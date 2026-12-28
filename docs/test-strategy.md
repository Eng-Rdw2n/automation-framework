# Automation Test Strategy

## Project Objective

> **Analyse the system, define its features, document its APIs, and identify crucial rules. Then use automated UI and API tests to verify that features work as expected and crucial rules are not broken.**

## 1. Purpose

This project is a portfolio test automation framework for the public
[`automationexercise.com`](https://automationexercise.com/) sandbox. Its purpose is to demonstrate a practical approach to UI and API quality assurance using Java, Selenium, TestNG, REST Assured, and Allure.

The framework focuses on reliable, readable, data-driven automated tests rather than maximizing the number of tests.
This strategy covers automated UI and API testing. The separate sample manual test cases document test design, not manual execution results.

## 2. Scope

### In scope

- UI journeys: registration, login, delete account, logout, product search, cart, checkout, contact form, product review, and newsletter subscription.
- API endpoints: products, brands, product search, login verification, account creation, account retrieval, account update, and account deletion.
- Positive journeys and selected negative validations.
- Chrome and Firefox local execution.
- QA environment configuration and data.

### Out of scope

- Performance, load, accessibility, security, and mobile-device testing.
- Real payment processing. The target application is a public training sandbox.
- Production test execution, multi-environment execution, or use of real customer data.

## 3. Test Approach

| Test level | Approach | Main tools |
|---|---|---|
| UI | Page Objects, reusable components, explicit waits, and shared UI assertions backed by TestNG | Selenium, TestNG |
| API | REST Assured clients, typed response models, and shared API assertions | REST Assured, TestNG |
| Data | JSON scenario data is supplied to tests through a generic DataProvider | Jackson, TestNG |
| Regression | Dedicated UI and API regression suites | TestNG XML |
| Smoke | Small set of critical UI and API checks for fast feedback | TestNG XML |

## 4. Test Data Strategy

- Scenario data is stored in JSON files under `src/main/resources/test-data/QA`.
- Shared users, products, and payment cards are stored separately from feature scenarios to reduce duplication.
- Dynamic values such as unique emails are processed at runtime.
- Cart and checkout tests create isolated temporary users through the API. This prevents tests from sharing cart or order state and supports safe parallel execution.
- Cleanup attempts to delete test-created accounts after use. Unconfirmed deletion is reported; account removal is not guaranteed during sandbox outages.

## 5. Environments and Browsers

| Item | Current status |
|---|---|
| QA | Active configuration and test data |
| Chrome | Supported locally and in Docker |
| Firefox | Supported and smoke-tested locally |

Future environments require both a configuration file and a matching test-data folder; they are not created until a real target environment exists.

## 6. Execution Strategy

- Smoke tests provide fast feedback after a code change.
- UI and API regression suites provide broader coverage.
- UI tests can run in parallel. Each execution thread owns a separate WebDriver through `ThreadLocal<WebDriver>`.
- API-created temporary accounts protect stateful cart and checkout tests from parallel-test interference.
- Docker provides a repeatable headless Chrome execution environment.

## 7. Failure Handling and Evidence

- Retryable failures include Selenium timeouts, stale elements, intercepted clicks, and temporary connection failures. When the public site shows its `queue full` page, an allowed retry waits 30 seconds; one additional recovery attempt is possible after the normal retry limit. The overload page alone does not make a failure retryable.
- When an advertisement or survey blocks a page action, the site-specific handler tries to close a recognized overlay and repeats that action once before normal test-level retry handling applies.
- Selected replay-safe API requests retry once after a 30-second wait when the server returns HTTP 503; both responses remain available as API evidence. Account creation, update, and deletion requests are excluded from this general retry policy.
- Temporary account creation and cleanup handle HTTP 503 separately: wait 30 seconds and check account existence before retrying the operation, at most once. Unconfirmed creation fails setup. Persistent HTTP 503 during cleanup produces a warning and Allure evidence without changing the test result; other exceptions propagate.
- Assertion failures and missing-element failures (`NoSuchElementException`) are not retried.
- Failed UI tests capture a browser screenshot before the driver is closed.
- Test logs, API evidence, environment details, and retry attempts are available in Allure results.

## 8. Entry and Exit Criteria

### Entry criteria

- The target application is reachable.
- Required browser or Docker runtime is available.
- Valid QA configuration and JSON test data exist.

### Exit criteria

- The selected suite completes.
- Test results and Allure artifacts are generated.
- Any failures are reviewed as product defects, test defects, environment issues, or known public-sandbox instability.

## 9. Key Risks and Mitigation

| Risk | Mitigation |
|---|---|
| Public sandbox instability | Explicit waits, targeted retry for transient infrastructure failures, and readable evidence |
| Shared cart or order state | Isolated API-created user per stateful scenario |
| Parallel browser collisions | `ThreadLocal<WebDriver>` and per-thread browser ownership |
| Unclear failures | Structured logs, Allure attachments, screenshots, and retry attempts in Allure |
| Test-data reuse | Shared reference data and runtime-generated unique values |
