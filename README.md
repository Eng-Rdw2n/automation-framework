# Test Automation Framework

## 1. Project Overview

This repository presents a Java-based **test automation framework** for configuring, executing, and reporting UI and API tests. The main deliverable is the framework itself: its execution model, data management, browser lifecycle, API layer, assertions, logging, retry policy, reporting, and test isolation.

The public [Automation Exercise](https://automationexercise.com) e-commerce sandbox was selected as the application under test so the framework could be applied to realistic UI and API scenarios. The framework architecture and core capabilities are reusable, while Page Objects, locators, application overlays, and scenario data remain specific to the demonstrated application.

> **Project goal:** Build a maintainable and extensible test automation framework, then use system analysis, risk-focused coverage, and automated UI/API checks to demonstrate that it works against a real application.

## 2. Automation Framework Capabilities

The framework provides the following capabilities:

- **Data-driven tests:** JSON scenarios use one TestNG provider. Shared data and generated values reduce repetition.
- **Separate UI and API layers:** Page Objects and flows cover the UI; REST Assured clients and typed models cover the API. Tests check HTTP status and body `responseCode` separately.
- **Browser and environment configuration:** Chrome and Firefox are supported. QA is active, with a structure for adding other environments.
- **Controlled parallel execution:** Suites limit concurrency; each UI thread owns its browser and download folder.
- **Isolated test data:** Stateful tests create temporary accounts through the API and attempt cleanup, reporting unconfirmed deletion.
- **Failure handling and evidence:** Selective retries handle temporary failures. Allure shows attempts, screenshots, logs, and failure details.
- **Readable test output:** Log4j2 and shared UI/API assertions make failures easier to diagnose.
- **Containerized execution:** Docker runs headless Chromium suites in a consistent environment.
- **Multiple suite levels:** Smoke, UI regression, API regression, and framework validation have distinct purposes.

## 3. From System Analysis to Automation

The documents below show how the target system, test scope, sample case designs, automated coverage, and framework implementation fit together. They describe the project's reasoning and traceability, not a record of manual test execution.

```text
System analysis and requirements
              ↓
Test strategy and scope
              ↓
Smoke test-case design
              ↓
Requirements and coverage traceability
              ↓
Framework architecture and implementation
              ↓
Automated UI and API coverage
              ↓
Execution evidence and reporting
```

1. [System analysis and requirements](docs/system-analysis.md) documents the website, UI features, supported API operations, and crucial rules.
2. [Test strategy](docs/test-strategy.md) defines the scope, test levels, browsers, environments, risks, and execution approach.
3. [Smoke test-case samples](docs/test-cases.md) show manual test case designs for selected critical journeys; they do not record manual execution results.
4. [Requirements traceability matrix](docs/traceability-matrix.md) connects features, API operations, and crucial rules to automated tests and highlights coverage gaps.
5. [Sandbox issue reports](docs/bug-reports/) separate reproduced behavior from observations that still need evidence.

### Demonstrated Test Coverage

- **UI:** registration, login, logout, account deletion, product discovery, cart management, checkout, invoice download, contact support, product reviews, and newsletter subscription.
- **API:** products, brands, product search, login verification, and account creation, retrieval, update, and deletion.
- **Validation:** positive journeys, selected negative validations, required fields, invalid credentials, duplicate accounts, and unsupported HTTP methods.

## 4. Technology Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Build and test runner | Maven, TestNG |
| UI automation | Selenium WebDriver |
| API automation | REST Assured |
| Test data | Jackson JSON |
| Reporting | Allure |
| Logging | Log4j2 |
| Containerisation | Docker |

## 5. Architecture, Structure, and Framework Design

### Architecture

```text

               JSON test data
                     ↓
          Generic TestNG DataProvider
                     ↓
UI test classes ─────────────── API test classes
      ↓                                ↓
Page Objects and flows          REST Assured clients
      ↓                                ↓
   Web application interface and Public API
                      ↓
Assertions, logs, screenshots, and Allure evidence
```

The framework separates UI and API concerns while sharing configuration, data processing, reporting, logging, and retry behavior.

### Project Structure

<details>
<summary>Expand the source, test, data, suite, and documentation tree</summary>

```text
.
├── .dockerignore
├── .gitignore
├── .github/
│   ├── scripts/send_report.py
│   └── workflows/ci.yml
├── Dockerfile
├── pom.xml
├── README.md
├── docs/
│   ├── bug-reports/
│   │   ├── BUG-002-guest-can-open-checkout-page.md
│   │   ├── OBS-001-guest-sees-account-deleted-message.md
│   │   ├── bug-report-template.md
│   │   └── evidence/
│   │       ├── BUG-002-empty-checkout.png
│   │       └── BUG-002-order-confirmation.png
│   ├── ci-reporting.md
│   ├── evidence/ (selected execution screenshots)
│   ├── images/use-case-diagram.png
│   ├── system-analysis.md
│   ├── test-cases.md
│   ├── test-strategy.md
│   └── traceability-matrix.md
├── src/
│   ├── main/java/com/radwanalbunni/automation/
│   │   ├── api/
│   │   │   ├── clients/
│   │   │   │   ├── AccountClient.java
│   │   │   │   ├── ApiClientBase.java
│   │   │   │   ├── BrandClient.java
│   │   │   │   └── ProductClient.java
│   │   │   ├── endpoints/Endpoints.java
│   │   │   ├── specs/RequestSpecs.java
│   │   │   ├── ResponseParser.java
│   │   │   └── ServiceUnavailableException.java
│   │   ├── assertions/
│   │   │   ├── ApiAssertions.java
│   │   │   └── UiAssertions.java
│   │   ├── core/
│   │   │   ├── base/
│   │   │   │   └── UiBaseTest.java
│   │   │   ├── config/ConfigReader.java
│   │   │   ├── driver/
│   │   │   │   ├── BrowserDriver.java
│   │   │   │   ├── ChromeDriverCreator.java
│   │   │   │   ├── DriverFactory.java
│   │   │   │   └── FirefoxDriverCreator.java
│   │   │   ├── listeners/
│   │   │   │   ├── AnnotationTransformer.java
│   │   │   │   └── TestListener.java
│   │   │   ├── logging/
│   │   │   │   ├── LoggingContext.java
│   │   │   │   ├── SensitiveDataMasker.java
│   │   │   │   └── TestLogger.java
│   │   │   ├── reporting/
│   │   │   │   ├── AllureAttachments.java
│   │   │   │   └── AllureReportSetup.java
│   │   │   ├── retry/
│   │   │   │   ├── FailureClassifier.java
│   │   │   │   ├── FailureType.java
│   │   │   │   └── RetryAnalyzer.java
│   │   │   └── screenshot/ScreenshotService.java
│   │   ├── data/
│   │   │   ├── annotations/
│   │   │   │   ├── TestDataFile.java
│   │   │   │   └── TestDataType.java
│   │   │   ├── models/domain/
│   │   │   │   ├── ApiScenarioDataModel.java
│   │   │   │   ├── CartDataModel.java
│   │   │   │   ├── CheckoutDataModel.java
│   │   │   │   ├── ContactUsDataModel.java
│   │   │   │   ├── LoginDataModel.java
│   │   │   │   ├── PaymentCardDataModel.java
│   │   │   │   ├── ProductDataModel.java
│   │   │   │   ├── RegistrationDataModel.java
│   │   │   │   ├── ReviewDataModel.java
│   │   │   │   ├── SearchDataModel.java
│   │   │   │   ├── SubscriptionDataModel.java
│   │   │   │   ├── TestDataModel.java
│   │   │   │   └── UserDataModel.java
│   │   │   ├── models/response/
│   │   │   │   ├── ApiMessageResponse.java
│   │   │   │   ├── BrandsResponse.java
│   │   │   │   ├── ProductsResponse.java
│   │   │   │   └── UserDetailsResponse.java
│   │   │   ├── DataProcessor.java
│   │   │   ├── factory/
│   │   │   │   ├── TestUserFactory.java
│   │   │   │   └── UniqueDataFactory.java
│   │   │   ├── GenericDataProvider.java
│   │   │   ├── ReferenceDataStore.java
│   │   │   ├── ResolvableTestData.java
│   │   │   └── TestDataLoader.java
│   │   └── ui/
│   │       ├── components/
│   │       │   ├── AutomationExerciseOverlayHandler.java
│   │       │   ├── Footer.java
│   │       │   ├── Header.java
│   │       │   └── OverlayHandler.java
│   │       ├── flows/CheckoutFlow.java
│   │       ├── pages/
│   │       │   ├── AccountPage.java
│   │       │   ├── BasePage.java
│   │       │   ├── CartPage.java
│   │       │   ├── CheckoutPage.java
│   │       │   ├── ContactUsPage.java
│   │       │   └── ProductsPage.java
│   │       └── utils/
│   │           ├── DownloadUtils.java
│   │           └── WaitUtils.java
│   ├── main/resources/
│   │   ├── config/qa.properties
│   │   ├── categories.json
│   │   ├── log4j2.xml
│   │   ├── test-files/img.png
│   │   └── test-data/QA/
│   │       ├── api/
│   │       │   ├── accounts.json
│   │       │   ├── brands.json
│   │       │   ├── login.json
│   │       │   ├── products.json
│   │       │   └── registration.json
│   │       ├── shared/
│   │       │   ├── paymentCards.json
│   │       │   ├── products.json
│   │       │   └── users.json
│   │       └── ui/
│   │           ├── cart.json
│   │           ├── checkout.json
│   │           ├── contact.json
│   │           ├── login.json
│   │           ├── registration.json
│   │           ├── review.json
│   │           ├── search.json
│   │           └── subscription.json
│   └── test/java/com/radwanalbunni/tests/
│       ├── api/
│       │   ├── AccountApiTest.java
│       │   ├── BrandsApiTest.java
│       │   ├── LoginApiTest.java
│       │   ├── ProductsApiTest.java
│       │   ├── RegistrationApiTest.java
│       │   └── SearchApiTest.java
│       ├── ui/
│       │   ├── CartUiTest.java
│       │   ├── CheckoutUiTest.java
│       │   ├── ContactUsUiTest.java
│       │   ├── LoginUiTest.java
│       │   ├── RegistrationUiTest.java
│       │   ├── ReviewUiTest.java
│       │   ├── SearchUiTest.java
│       │   └── SubscriptionUiTest.java
│       └── validation/
│           ├── ConfigurationFailureValidationTest.java
│           └── FrameworkValidationTest.java
└── suites/
    ├── api-regression.xml
    ├── framework-validation.xml
    ├── full-regression.xml
    ├── smoke.xml
    └── ui-regression.xml
```
</details>

### How the Framework Works

### Retry, Failure Classification, and Evidence

Each failed attempt passes through `FailureClassifier`. `RetryAnalyzer` retries only known temporary failures—timeouts, stale elements, intercepted clicks, socket timeouts, and connection failures—up to the configured limit, with the bounded overload exception described below. Assertions, missing elements, invalid selectors or arguments, session failures, generic WebDriver failures, and test-code errors stop without retrying. The Allure TestNG integration records the attempts and displays them in the test's Retries tab. When a test finally fails, `TestListener` attaches the failure type, test log, and—when a browser is active—a screenshot.

```text
                    ┌────────────────────┐
                    │ Test attempt fails │
                    └─────────┬──────────┘
                              ↓
                    ┌────────────────────┐
                    │ Classify failure   │←─────────────────────────────────┐
                    └─────────┬──────────┘                                  │
                     ┌────────┴────────────┐                                │
                     │                     │                                │
       Permanent or test failure       Known temporary failure              │
                     │                     ↓                                │
                     │             ┌──────────────────┐                     │
                     │             │ Retries left?    │                     │
                     │             └────────┬─────────┘                     │
                     │                no    │   yes                         │
                     └──────────┐  ┌────────┘    └──────────┐               │
                                ↓  ↓                        ↓               │
                         ┌─────────────────┐        ┌─────────────┐         │
                         │ Final failure   │        │ Run again ↺ │         │
                         └────────┬────────┘        └──────┬──────┘         │
                                  │                        ├─ Failed ───────┘
                                  │                        └─ Passed → End
                                  ↓
                 Screenshot + log attached; Allure displays retries
```

The browser is closed by `UiBaseTest` after the listener has had a chance to capture the failure state.

#### Challenges Encountered on the Demo Website

During CI runs, the demo website intermittently returned overload pages and HTTP 503 responses, while full-screen ads blocked UI actions. I added bounded recovery for temporary outages and a configurable, site-specific overlay handler. CI logs confirmed successful ad removal and recovery in subsequent runs. Persistent outages remain visible as failures or explicit cleanup warnings.

The reusable framework provides browser isolation, reporting, and retry controls. Website-specific behavior is configured separately. Selected safe API requests retry once after 30 seconds; temporary account operations check account state before retrying. Eligible UI retries wait 30 seconds when an overload page is detected, with one extra recovery attempt after the normal retry limit. Unconfirmed account deletion is reported as a cleanup warning without changing the test result.

### Test Data Flow

The test method's annotations select a JSON file and scenario type. The method parameter tells the generic provider which model to create. Shared JSON stores reusable users, products, and cards. The fixed test user's email and password are provided through environment variables, not JSON. `DataProcessor` creates an isolated scenario copy, replaces dynamic values, and asks reference-aware models to load typed shared data through `ReferenceDataStore`.

```text
┌───────────────┐   ┌──────────┐   ┌─────────────────────┐   ┌──────┐
│ Scenario JSON │ → │ Provider │ → │ Copy + prepare data │ → │ Test │
└───────────────┘   └──────────┘   └──────────↑──────────┘   └──────┘
                                              │
┌─────────────┐   ┌────────────────────┐       │
│ Shared JSON │ → │ ReferenceDataStore │ ──────┘
└─────────────┘   └─────────↑──────────┘
                            │
                 ┌──────────────────────────┐
                 │ User credentials from    │
                 │ environment variables    │
                 └──────────────────────────┘

┌───────────────────────────┐   ┌──────┐   ┌─────────┐
│ New account when needed   │ → │ Test │ → │ Cleanup │
│ created by user factory   │   └──────┘   └─────────┘
└───────────────────────────┘
```

For example, another invalid-login input can usually be added to `ui/login.json` and handled by the existing login test/model/provider. A new model is only needed when a feature needs a different data shape.

### Parallel Execution

Reliable parallel execution requires test isolation: every test should be self-contained, control its own data and state, and not depend on another test's order or result. Shared accounts or carts can make tests interfere with one another and produce unreliable results.

```text
                         Test runner
                 ┌──────────┼──────────┐
                 ↓          ↓          ↓
              Thread 1   Thread 2   Thread 3
                 │          │          │
              Test A     Test B     Test C
                 │          │          │
              Data A     Data B     Data C

UI test:      Thread 1 → Browser 1     Thread 2 → Browser 2
API test:     Thread 1 → Request 1     Thread 2 → Request 2
```

Each active UI thread owns its WebDriver and download location. Stateful cart and checkout scenarios use isolated accounts to avoid sharing state. Cleanup attempts to delete temporary accounts and reports when deletion cannot be confirmed.

The thread count can be increased when the test runner has enough CPU and memory and the target application or API can handle more concurrent traffic. Increase it gradually and monitor run time and failures: more threads do not always mean a faster or more stable run.

### CI and Stakeholder Reporting Flow

```text
┌─────────────────────┐    ┌───────────────────┐    ┌──────────────────────────┐    ┌──────────────────────────────┐
│ Push / manual /     │ →  │ Run tests +       │ →  │ Publish report +         │ →  │ Email stakeholders when      │
│ weekly schedule     │    │ generate report   │    │ save history in parallel │    │ scheduled or requested       │
└─────────────────────┘    └───────────────────┘    └──────────────────────────┘    └──────────────────────────────┘
```

Code pushes and same-repository pull requests run smoke tests; a manual run lets the team choose smoke or full regression. The weekly scheduled smoke run keeps a recent result available for regular team review. When test results exist, Allure generates a report even if tests fail; runs on `main` publish it and retain separate history for each suite. A summary email goes to stakeholders every second scheduled Monday or when requested manually. Pushes do not send email, and fork pull requests are skipped. See [CI reports and notifications](docs/ci-reporting.md) for setup and limits.

For GitHub Actions, set `TEST_STANDARD_USER_EMAIL` and `TEST_STANDARD_USER_PASSWORD` as repository secrets under **Settings → Secrets and variables → Actions**. The framework creates separate temporary accounts for stateful tests.

## 6. Setup, Configuration, and Execution

### Test Suites

| Suite | Purpose | Execution |
|---|---|---|
| `smoke.xml` | Critical UI and API checks | API and UI blocks run in parallel |
| `ui-regression.xml` | Full UI coverage | Parallel by class, up to 2 threads |
| `api-regression.xml` | Full API coverage | Parallel by class, up to 2 threads |
| `full-regression.xml` | Combined API and UI regression in one Allure report | API block then UI block, sequentially |
| `framework-validation.xml` | Checks the framework's retry, failure classification, screenshot, log, and Allure behavior | Run separately on demand |

### Framework Validation

This suite tests the framework itself, rather than the website's behavior. It deliberately triggers selected failures to check retry decisions, failure classification, screenshots, logs, and Allure attachments. These expected failures make Maven report `BUILD FAILURE`; they do not mean the smoke or regression suites failed. Run this suite separately when reviewing framework behavior. It is not part of the default smoke or regression runs or the CI workflow.

Run it with:

```bash
mvn test -DsuiteXmlFile=suites/framework-validation.xml -Dbrowser=firefox -Dheadless=false
```

Check the console and `target/logs` for retry and test logs. In Allure, check the Retries tab for retry attempts and open deliberately failed tests to inspect their failure type, screenshot, and attached test log.

### Run Locally

Prerequisites: Java 21, Maven, and Chrome or Firefox. Docker is optional.

#### Test Account Credentials

Tests that use the fixed `standardUser` account read `TEST_STANDARD_USER_EMAIL` and `TEST_STANDARD_USER_PASSWORD` from the test process environment. Create a local `.env.local` file with these two names and your own values; the file is ignored by Git. In IntelliJ, open **Run → Edit Configurations**, select the TestNG or Maven configuration used to run the suite, and choose `.env.local` in **Environment variables → Browse for .env files and scripts**. Keep that configuration private. For terminal runs in zsh, run `set -a; source .env.local; set +a` before the Maven commands below. Do not put credentials in JSON, Maven arguments, or a committed file.

```bash
# Default: QA smoke suite in Chrome
mvn test

# Smoke suite in headless mode
mvn test -Dheadless=true

# Full UI regression
mvn test -DsuiteXmlFile=suites/ui-regression.xml -Dheadless=true

# Full API regression
mvn test -DsuiteXmlFile=suites/api-regression.xml

# Combined API and UI regression in one report
mvn test -DsuiteXmlFile=suites/full-regression.xml -Dheadless=true

# Firefox smoke suite
mvn test -Dbrowser=firefox -Dheadless=true
```

### Run with Docker

```bash
# Build the image
docker build -t automation-framework:local .

# Default: run the headless smoke suite and keep results on the host
docker run --rm --shm-size=2g \
  --env TEST_STANDARD_USER_EMAIL --env TEST_STANDARD_USER_PASSWORD \
  -v "$PWD/target:/app/target" \
  automation-framework:local

# Run the UI regression suite
docker run --rm --shm-size=2g \
  --env TEST_STANDARD_USER_EMAIL --env TEST_STANDARD_USER_PASSWORD \
  -v "$PWD/target:/app/target" \
  automation-framework:local \
  -DsuiteXmlFile=suites/ui-regression.xml

# Run the API regression suite
docker run --rm --shm-size=2g \
  --env TEST_STANDARD_USER_EMAIL --env TEST_STANDARD_USER_PASSWORD \
  -v "$PWD/target:/app/target" \
  automation-framework:local \
  -DsuiteXmlFile=suites/api-regression.xml
```

The image defaults to Smoke. Change the `suiteXmlFile` value to the suite you want to run; the matching XML file must be included in the image.

The current Docker image contains Chromium only. Firefox runs are supported locally; add a separate Firefox image or Selenium Grid only when containerized cross-browser execution is required.

### Allure Report

After a test run:

```bash
mvn allure:serve
```

Custom failure categories are loaded from `src/main/resources/categories.json` into `target/allure-results` at suite start. They group assertion, locator, temporary infrastructure, permanent browser/automation, and other test-code failures in the Allure Categories view without changing the test result or retry behavior.

### Add an Environment Later

QA is the only active environment today. To add Staging later, add both:

```text
src/main/resources/config/staging.properties
src/main/resources/test-data/STAGING/
```

Then run:

```bash
mvn test -Denv=staging
```


Raw Allure results, TestNG output, logs, screenshots, and downloads are generated under `target/`.

## 7. Framework Verification and Evidence

Selected screenshots demonstrate framework behavior. Generated report folders are not committed to the repository.

### CI Execution and Report Delivery

The captured full-regression run completed with **54 passed, 0 failed, 0 broken, and 0 skipped**. The workflow published the report, saved its history, and delivered an email summary containing the test counts and report links.

- [View the successful GitHub Actions run](https://github.com/Eng-Rdw2n/automation-framework/actions/runs/49038082877).
- [Open the latest published Allure report](https://eng-rdw2n.github.io/automation-framework/). This link updates when a new report is published; it is not a permanent snapshot of the captured run.

Allure's per-test History view links retained results across runs. Smoke and full regression maintain separate histories. Full regression runs the API and UI blocks sequentially; this evidence does not demonstrate parallel execution.

[![Full regression report showing 54 passed tests](docs/evidence/allure-overview.png)](docs/evidence/allure-overview.png)

<details>
<summary>View the successful workflow, test history, and received email</summary>

**GitHub Actions:** The captured workflow completed its test, history, preparation, publication, and notification jobs successfully.

[![Successful GitHub Actions workflow](docs/evidence/ci-full-regression.png)](docs/evidence/ci-full-regression.png)

**Per-test history:** A captured History view shows retained results for account deletion across multiple executions. Screenshots were captured at different times and are not all from a single report snapshot.

[![Account-deletion test history across retained runs](docs/evidence/test-history.png)](docs/evidence/test-history.png)

**Received stakeholder email:** The message confirms delivery of the full-regression summary, test counts, and report and workflow links. Personal mailbox details are hidden in the supplied screenshot.

<a href="docs/evidence/stakeholder-email.jpg"><img src="docs/evidence/stakeholder-email.jpg" alt="Received full-regression result email" width="320"></a>

</details>

### Framework Validation

The [framework-validation suite](suites/framework-validation.xml) deliberately triggers failures to demonstrate retry decisions, failure classification, and evidence capture. Red and yellow results below are intentional; they are not application regression results. These examples cover selected framework checks, not every recovery feature.

The suite view below also shows `testPassAfterTwoRetries` passing after two earlier attempts.

[![Framework validation suite and successful recovery after two retries](docs/evidence/validation-suite-and-retries.png)](docs/evidence/validation-suite-and-retries.png)

<details>
<summary>Inspect failure classification and retry-limit evidence</summary>

**Intentional assertion failure:** The report shows the `ASSERTION_FAILURE` classification, execution log, and screenshot attachment. This case runs once without retrying.

[![Intentional assertion failure with classification and log](docs/evidence/validation-assertion-failure.png)](docs/evidence/validation-assertion-failure.png)

**Retry limit reached:** The final attempt records `RETRYABLE_INFRASTRUCTURE`, the exhausted retry limit, and failure evidence attachments.

[![Final failure after the retry limit with classification and log](docs/evidence/validation-retry-limit.png)](docs/evidence/validation-retry-limit.png)

</details>

### Recovery from Website Issues

<details>
<summary>Inspect advertisement recovery logs</summary>

Lines 28–31 show detection of a blocking advertisement, removal of its full-screen cover, one retry of the intercepted click, and a successful click on Products. This records action-level recovery within the test.

[![Advertisement removal followed by a successful click](docs/evidence/ad-recovery.png)](docs/evidence/ad-recovery.png)

</details>

<details>
<summary>Inspect overload waiting and successful recovery</summary>

**Second attempt — overload detected:** At 12:15:11 the framework detected the overload page. It waited 30 seconds and scheduled retry 2/2 at 12:15:41. This excerpt omits the stack trace for readability; the yellow bracket highlights the recovery decision.

[![Overload detected followed by a 30-second wait and retry scheduling](docs/evidence/overload-wait-and-retry.png)](docs/evidence/overload-wait-and-retry.png)

**Third attempt — passed:** The next attempt started at 12:15:43 and passed at 12:15:44. The green bracket highlights the successful result. These screenshots show separate attempts of the same test, not one continuous attempt.

[![The next search-test attempt completes successfully](docs/evidence/overload-recovery-success.png)](docs/evidence/overload-recovery-success.png)

</details>

The commands in the previous section reproduce the local validation checks.

## 8. Future Work

- Schedule full regression in CI when the public test site can run it reliably.
- Add containerized Firefox execution or Selenium Grid only when Docker-based cross-browser coverage is required.
- Add another environment only when its configuration and environment-specific test data are available.
