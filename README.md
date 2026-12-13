# Playwright Java Test Automation Framework

Web (UI) and API testing with Playwright for Java, TestNG, Allure, and Log4j2.
Runs on Windows, macOS, and Linux. Supports parallel execution and multiple browsers.

## Prerequisites
- JDK 17 or later
- Maven 3.9 or later
- Internet access (the first run downloads browser binaries)

## One-time setup

Install the Playwright browsers (run once per machine):

    mvn exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install"

On Linux, add `--with-deps` to install system libraries:

    mvn exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install --with-deps"

Generate the Excel test data (run once, from your IDE):

Or from your IDE, run `ExcelTestDataGenerator.main()`. It writes `src/test/resources/testdata/login.xlsx`.

## Running tests

### Windows (PowerShell)
    mvn clean test
    mvn clean test "-Dbrowser=firefox"
    mvn clean test "-Dsurefire.suiteXmlFiles=testng-api.xml"

### macOS and Linux
    mvn clean test
    mvn clean test -Dbrowser=firefox
    mvn clean test -Dsurefire.suiteXmlFiles=testng-api.xml

Quote the `-D` options on Windows PowerShell. Other shells work with or without quotes.

## Switching settings

| What | How |
|---|---|
| Browser | `-Dbrowser=chromium\|firefox\|webkit\|chrome\|edge`, or the `BROWSER` environment variable |
| Headed mode | `-Dheadless=false` |
| Slow motion | `-Dslow.mo.ms=300` |
| Test data format | `-Dtestdata.file=testdata/users.json` (also `.xlsx` or `.csv`) |
| UI environment | `-Dbase.url=https://staging.example.com` |
| API environment | `-Dapi.base.url=https://staging-api.example.com` |
| Suite | `-Dsurefire.suiteXmlFiles=testng-api.xml` |

Setting resolution order (first match wins): `-D` system property, then environment variable
(dots become underscores, for example `BASE_URL`), then `src/test/resources/config/config.properties`.

Note: `-Dbrowser` overrides the `<parameter>` in `testng.xml` for every test block. Use it for a single-browser run.

## Reports

    mvn allure:serve      (generates and opens the report)
    mvn allure:report     (generates target/site/allure-maven-plugin only)

Logs: `target/logs/automation.log`.
Failure artifacts: screenshots and Playwright traces (`target/traces/*.zip`).
View a trace with: `npx playwright show-trace target/traces/<file>.zip`

## Project layout

    src/main/java/com/framework/
        config/     ConfigManager (settings resolution)
        browser/    PlaywrightSession, BrowserFactory, PlaywrightManager (ThreadLocal)
        data/       DataReader and Excel/CSV/JSON implementations
        pages/      BasePage and page objects (web)
        api/        ApiClient, ApiResponse, ApiManager, model/, services/ (API)
    src/test/java/com/framework/
        base/       BaseTest (web), BaseApiTest (API)
        tests/      LoginTest (web), tests/api/PostsApiTest (API)
        tools/      ExcelTestDataGenerator
    src/test/resources/
        config/config.properties, log4j2.xml, testdata/

## Adding a test
- New page: create a class extending `BasePage`, keep locators `private static final`.
- New API resource: create a service extending `BaseApiService`, and a model `record`.
- New data: add a CSV, JSON, or XLSX file under `testdata/` and point `testdata.file` or `api.testdata.file` at it.

## CI
`.github/workflows/ui-tests.yml` runs the suite on ubuntu, windows, and macos runners. For Jenkins or TeamCity, use the same Maven commands in a pipeline step.
# playwright-ts-framework
