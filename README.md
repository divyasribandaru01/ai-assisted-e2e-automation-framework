# AI-Assisted End-to-End Automation Framework

UI + API test automation framework built with **GitHub Copilot** as an AI pair programmer.

| Layer | Tool |
|---|---|
| Language / build | Java 17, Maven |
| UI automation | Selenium 4 (Selenium Manager – no driver downloads) |
| BDD | Cucumber 7 (Gherkin) |
| Runner | TestNG |
| API testing | REST Assured 5 + JSON Schema validation |
| Design pattern | Page Object Model, ThreadLocal driver |
| Reports | Cucumber HTML/JSON, Surefire, screenshots on failure |
| CI | GitHub Actions |
| **Gen AI** | **GitHub Copilot** – repo instructions, reusable prompt files, Chat, code review |

Apps under test: **SauceDemo** (https://www.saucedemo.com) and **JSONPlaceholder** API.

## Project structure
```
.github/
  copilot-instructions.md     <- rules Copilot follows in this repo
  prompts/                    <- reusable Copilot prompt files
  workflows/ci.yml            <- GitHub Actions pipeline
src/test/java/com/aiqa/
  config/ConfigReader.java
  driver/DriverFactory.java
  pages/                      <- BasePage, LoginPage, InventoryPage, CartPage, CheckoutPage
  stepdefinitions/            <- Hooks, LoginSteps, CheckoutSteps
  runners/TestRunner.java     <- Cucumber + TestNG runner
  api/                        <- ApiBaseTest, PostsApiTest, UsersApiTest, Post POJO
src/test/resources/
  features/                   <- login.feature, checkout.feature
  schemas/post-schema.json
  config.properties
testng.xml
AI_USAGE.md                   <- how Copilot was used + AI mistakes caught in review
```

## Run it
Prerequisites: JDK 17+, Maven 3.9+, Chrome.

```bash
mvn clean test                                   # everything (UI + API)
mvn clean test -Dheadless=true                   # no browser window
mvn clean test -Dbrowser=firefox                 # other browser (chrome/firefox/edge)
mvn clean test -Dcucumber.filter.tags="@smoke"   # only smoke UI scenarios
mvn clean test -Dtest=PostsApiTest               # only one API class
```

Reports after a run:
- `target/cucumber-reports/report.html` – open in a browser (screenshots attached on failure)
- `target/surefire-reports/index.html` – TestNG report

## Test coverage
**UI (Cucumber)**
- Login: valid login, locked-out user, empty username/password, wrong credentials
- Cart & checkout: add 2 products → cart → checkout → verify total → order confirmation
- Checkout validation (missing first name), price sorting

**API (TestNG + REST Assured)**
- GET list, GET by id + JSON schema, POST, PUT, DELETE, 404 negative case
- Data-driven user checks with `@DataProvider`, query-parameter filtering

## How Copilot is used
See **[AI_USAGE.md](AI_USAGE.md)** for the full log. In short:
1. `.github/copilot-instructions.md` teaches Copilot the framework rules.
2. Prompt files in `.github/prompts/` generate page objects, feature files and API tests.
3. Copilot Chat is used to root-cause failing tests.
4. Every generated class carries a `[Copilot]` note saying what was generated and what was changed in review.
