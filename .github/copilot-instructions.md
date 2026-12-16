# GitHub Copilot – Repository Instructions

Copilot Chat and Copilot code review read this file automatically for every request
in this repository. It keeps AI-generated code consistent with our framework rules.

## Project
End-to-end test automation framework.
- UI: Selenium 4 + Java 17, Page Object Model, Cucumber 7 BDD, run by TestNG
- API: REST Assured 5 + TestNG, JSON schema validation
- App under test: https://www.saucedemo.com (UI), https://jsonplaceholder.typicode.com (API)

## Folder layout
- `src/test/java/com/aiqa/pages` – page objects (one class per page, extend `BasePage`)
- `src/test/java/com/aiqa/stepdefinitions` – Cucumber step definitions (no locators here)
- `src/test/java/com/aiqa/api` – API tests (extend `ApiBaseTest`) and POJOs
- `src/test/resources/features` – Gherkin `.feature` files
- `src/test/resources/config.properties` – shared settings (browser, headless, waits, retry count)
- `src/test/resources/environments/<env>.properties` - URLs and users per environment (qa, uat), selected with '-Denv'

## Rules Copilot must follow
1. **Never** use `Thread.sleep`. Use the wait helpers in `BasePage`.
2. Locator priority: `id` > `data-test` attribute > CSS. No absolute XPath.
3. Locators are `private final By` fields at the top of the page class.
4. Page methods return the next page object (fluent style) when navigation happens.
5. Step definitions only call page methods and assert with TestNG `Assert`. No WebDriver calls.
6. Never hard-code URLs, usernames or passwords. Read them with `ConfigReader.get(...)`.
7. Get the driver only via `DriverFactory.getDriver()`.
8. API tests use the shared `spec` from `ApiBaseTest` and Hamcrest matchers.
9. Every test has a `description` and at least one group (`smoke`, `api`, `negative`, ...).
10. Compare doubles with a delta: `Assert.assertEquals(actual, expected, 0.001)`.
11. Add a short `[Copilot]` note in the Javadoc only for code Copilot actually generated, saying what was generated and what you changed in review.

## Gherkin style
- Business language, no CSS/IDs in steps.
- Use `Background` for repeated setup and `Scenario Outline` for data variations.
- Tag every scenario: `@smoke`, `@negative`, `@e2e`, plus the feature tag.
