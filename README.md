# AI-Assisted End-to-End Automation Framework

[![E2E Tests](https://github.com/divyasribandaru01/ai-assisted-e2e-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/divyasribandaru01/ai-assisted-e2e-automation-framework/actions/workflows/ci.yml)
[![Cross-browser Tests](https://github.com/divyasribandaru01/ai-assisted-e2e-automation-framework/actions/workflows/cross-browser.yml/badge.svg)](https://github.com/divyasribandaru01/ai-assisted-e2e-automation-framework/actions/workflows/cross-browser.yml)
[![Selenium Grid Tests](https://github.com/divyasribandaru01/ai-assisted-e2e-automation-framework/actions/workflows/grid.yml/badge.svg)](https://github.com/divyasribandaru01/ai-assisted-e2e-automation-framework/actions/workflows/grid.yml)

UI and API test automation in Java: Selenium, Cucumber, TestNG and REST Assured, running in parallel locally, in CI and on a Dockerised Selenium Grid.

**[View the live test report](https://divyasribandaru01.github.io/ai-assisted-e2e-automation-framework/)** (UI scenarios from the latest passing run)

**Highlights**
- **28 tests:** 11 Cucumber UI scenarios, 4 Excel-driven login tests, 13 API tests
- **Cross-browser:** Chrome, Firefox and Edge in GitHub Actions
- **Selenium Grid:** the same tests run on a Docker Compose Grid with Chrome and Firefox nodes
- **Jenkins as code:** one command builds and starts Jenkins with the user, tools, plugins and pipeline ready
- **Parallel execution:** 3 threads with a ThreadLocal driver; local run time dropped from 3m02s to 1m14s
- **Flaky-test handling:** automatic retry with logging, and stale-element-safe clicks and cart reads
- **Environments:** choose `qa` or `uat` with one flag
- **API testing:** token login and a full create, read, update and delete flow
- **Reports:** Extent report published to GitHub Pages; a screenshot is saved when a UI test fails
- **AI-assisted development:** AI suggestions are reviewed, corrected and [logged](AI_USAGE.md)

## Tech stack

| Area | Tool |
|---|---|
| Language / build | Java 17, Maven |
| UI automation | Selenium 4, Page Object Model |
| BDD / runner | Cucumber 7, TestNG |
| API testing | REST Assured 5, JSON Schema validation |
| Test data | Excel (Apache POI), TestNG data providers, Scenario Outlines |
| Logging / reports | Log4j2, Extent Spark, Cucumber HTML/JSON |
| Containers | Docker, Docker Compose, Selenium Grid 4 |
| CI | GitHub Actions, Jenkins (pipeline and configuration as code) |
| AI assistant | GitHub Copilot, with repository instructions and reusable prompts |

Apps under test: [SauceDemo](https://www.saucedemo.com) (UI), [JSONPlaceholder](https://jsonplaceholder.typicode.com) and [Restful Booker](https://restful-booker.herokuapp.com) (API).

## Run it

You need JDK 17+, Maven 3.9+ and Chrome.

```bash
mvn clean test                                     # everything, Chrome, qa
mvn clean test -Dheadless=true                     # no browser window
mvn clean test -Denv=uat                           # another environment
mvn clean test -Dbrowser=firefox                   # chrome, firefox or edge
mvn clean test "-Dcucumber.filter.tags=@smoke"     # smoke UI scenarios (Excel and API tests also run)
mvn clean test -Dretry.count=0                     # switch retries off
```

On Selenium Grid (needs Docker):

```bash
docker compose up -d                                                # start the hub and both nodes
mvn clean test -Dgrid.url=http://localhost:4444                     # Chrome node
mvn clean test -Dgrid.url=http://localhost:4444 -Dbrowser=firefox   # Firefox node
docker compose down                                                 # stop the Grid
```

In Jenkins (needs Docker; also works in GitHub Codespaces):

```bash
bash jenkins/start.sh    # asks for an admin password, then prints the address to open
```

Sign in as `admin` and run the `e2e-tests` job. This Jenkins image has Chrome installed, so choose `chrome`.

After a run:

| Output | Location |
|---|---|
| Extent report | `target/extent-reports/SparkReport.html` |
| Cucumber report | `target/cucumber-reports/report.html` |
| Log file | `logs/automation.log` |

## What is tested

**UI**
- Login: valid user, locked-out user, empty fields, wrong credentials
- Cart: add, remove, badge count, empty cart
- Checkout: full purchase with total check, missing first name
- Sorting by price

**API**
- Booking lifecycle: log in, create, read, update, delete, and check it is gone
- Security: update without a token is rejected, wrong password gets no token
- GET, POST, PUT and DELETE, plus a 404 case
- JSON schema validation, data-driven user checks, query-parameter filtering

## A bug the retry log caught

The first cross-browser run was green, but Edge took 2m05s against 34s for Chrome. The retry log showed three tests had frozen for 30 seconds while maximizing the window and passed only on the second attempt.

1. **A leak, fixed first.** `DriverFactory` stored the driver after maximizing the window, so a failure there left a browser that was never closed. The driver is now stored first.
2. **The freeze came back** in a later run, this time while opening the site. The command was not the cause: each time, it was the first three Edge browsers on a new CI machine.
3. **The fix:** the workflow now starts Edge once before the tests. Edge did not freeze in any of the next five runs.

## How it is organised

```
.github/
  workflows/ci.yml              E2E tests on every push and pull request
  workflows/cross-browser.yml   same suite on Chrome, Firefox and Edge
  workflows/grid.yml            same suite on Selenium Grid
  dependabot.yml                dependency update pull requests
  copilot-instructions.md       framework rules for Copilot
  prompts/                      reusable Copilot prompts
jenkins/
  Dockerfile                    Jenkins with JDK 17, Maven, Chrome and plugins
  casc.yaml                     Jenkins user, tools and job, as code
  start.sh                      builds and starts Jenkins
src/test/java/com/aiqa/
  config/                       reads settings
  driver/                       starts browsers locally or on the Grid (ThreadLocal)
  pages/                        page objects
  stepdefinitions/              Cucumber steps and hooks
  runners/                      Cucumber + TestNG runner
  ui/                           Excel data-driven login test
  api/                          API tests
  listeners/                    retry logic
  utils/                        Excel reader
src/test/resources/
  features/                     Gherkin scenarios
  environments/                 qa and uat settings
  testdata/                     Excel test data
  schemas/                      JSON schemas
docker-compose.yml              Selenium Grid: hub, Chrome node, Firefox node
Jenkinsfile                     Jenkins pipeline
testng.xml                      test suite
```

Settings are read in this order: command-line `-D` value, then the environment file, then `config.properties`.

The apps under test each have only one public site, so `qa` and `uat` currently point to the same URLs. The two files show how the framework switches environments.

## CI

- **GitHub Actions:** Chrome runs on every push and pull request. All three browsers run when test code or dependencies change on the main branch. Reports are attached to each run, and the Extent report is published to GitHub Pages after a passing run on the main branch.
- **Selenium Grid:** a separate workflow starts the Grid with Docker Compose, waits for both nodes, and runs the suite on Chrome and Firefox. It runs when the Grid or driver code changes.
- **Jenkins:** the `Jenkinsfile` has choices for environment, browser and tags, publishes test results and archives the reports. Jenkins itself is set up from the files in `jenkins/`.
- **Dependabot:** opens dependency updates as pull requests, which CI tests before they are merged.

## AI-assisted development

AI speeds up the work, but its output is not trusted as it is. [AI_USAGE.md](AI_USAGE.md) records what Copilot was asked, what it got wrong and how it was fixed. For example, its first fix for a flaky cart test caught the stale-element error and threw it again, so the test would still have failed.
