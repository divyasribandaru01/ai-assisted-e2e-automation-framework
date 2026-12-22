# AI Initiative: GitHub Copilot in Test Automation

GitHub Copilot is integrated into this framework and used in day-to-day test development: adding tests, reviewing code and debugging CI failures. Every suggestion is reviewed and tested before it is kept.

This log covers the GitHub Copilot sessions only. Other parts of the project were also built with AI assistance.

## 1. Setup that guides Copilot

| File | Purpose |
|---|---|
| `.github/copilot-instructions.md` | Repository rules Copilot reads on every request (no `Thread.sleep`, locator priority, POM rules, config usage) |
| `.github/prompts/generate-page-object.prompt.md` | Reusable prompt: HTML → page object |
| `.github/prompts/generate-feature-file.prompt.md` | Reusable prompt: user story → Gherkin scenarios |
| `.github/prompts/generate-api-test.prompt.md` | Reusable prompt: endpoint + sample JSON → REST Assured tests |
| `.github/prompts/fix-failing-test.prompt.md` | Reusable prompt: stack trace → root cause + fix |

In VS Code, run a prompt file from Copilot Chat by typing `/` and its name
(e.g. `/generate-page-object`). In IntelliJ, open the file and paste it into Copilot Chat.

## 2. How I use Copilot
1. Attach the relevant classes and copilot-instructions.md to the chat.
2. Give a precise prompt: What to build, what to reuse, what not to change.
3. Review the answer against the project rules and Selenium behaviour.
4. Run the tests locally.
5. Log what Copilot produced and what I changed (below).
6. Push; GitHub Actions re-runs all tests.

## 3. Copilot session log: "Remove item from cart" feature

### Feature file (generate-feature-file prompt)
- First answer was not valid Gherkin: no Feature: keyword, steps merged into one line.
- Did not reuse existing steps ("signed in as a shopper" instead of "logged in as a standard user").
- Background contradicted a scenario; positive scenario tagged @negative again. Fixed by hand.

### CartPage methods (Copilot Chat)
- removeItem(): correct first time (id built from product name, wait-based click).
- isEmpty(): used findAll(), which waits and throws on an empty cart, so it could never return true. Fixed with driver.findElements().

### Step definitions (Copilot Chat)
- Asked for 3 missing steps in CheckoutSteps, reusing the cartPage field.
- Correct first time: exact step text, no duplicate steps, clear assert messages.
- Lesson: a precise prompt (files attached, constraints listed) gave a usable answer with no fixes.

### Running the feature
- Placeholder mismatch: `<remaining product>` vs `<remaining_product>` (Example header). Cucumber only substitutes exact matches; fixed to use one name everywhere.

### CI failure: flaky cart test (Copilot "Explain error" + Copilot Chat)
- After pushing, GitHub Actions failed 1 of 21 tests ("Complete purchase of two products"). All 21 passed locally.
- Used GitHub Copilot "Explain error" on the failed Actions job. It found the cause: a StaleElementReferenceException in CartPage.getItemNames(). The cart re-rendered between finding the elements and reading their text, which only showed up on the slower CI runner.
- Asked Copilot Chat to fix getItemNames(). Its fix caught the exception but threw it again. WebDriverWait does not retry on stale errors by default, so the test would still fail. It also returned an empty list straight away instead of waiting.
- Fixed by hand: inside the wait, return null when the elements are stale or the list is empty, so the wait retries until the cart is ready.
- Lesson: Copilot was good at diagnosing the error from the CI log, but its fix needed checking against how Selenium waits actually work.

### Extent Reports (Copilot Chat)
- **Asked:** Add an Extent Spark report to the Cucumber runner, with failure screenshots, and upload it in CI.
- **Copilot gave:** the extentreports-cucumber7-adapter dependency, the adapter plugin in TestRunner, extent.properties, and the extra upload path in ci.yml.
- **Review:** correct first time. Checked the plugin's trailing colon, kept the existing reports, and confirmed Hooks needed no change.
- **Verified:** 21/21 passed; the Spark report shows 3 features, 11 scenarios, 53 steps; a deliberately failed scenario showed its screenshot in the report.

### Log4j2 logging (Copilot Chat)
- **Asked:** Add Log4j2 with console + rolling file logs, INFO logs in DriverFactory, BasePage and Hooks, no password values in logs.
- **Copilot gave:** log4j-api/core/slf4j2-impl dependencies, log4j2.xml (console + rolling file), logger lines, .gitignore and CI upload changes.
- **Review fixes:**
  - Copilot's code samples for DriverFactory, BasePage and Hooks were simplified skeletons ("existing code unchanged"); pasting them would have overwritten working code, so I added only the log lines into the existing methods.
  - Removing slf4j-simple also removed slf4j-api 2.x, so Maven picked an older 1.x version and SLF4J fell back to no-op ("StaticLoggerBinder" warning). Fixed by adding slf4j-api explicitly.
  - Changed the BasePage logger from BasePage.class to getClass() so each log line shows the real page (LoginPage, CartPage).
- **Verified:** 21/21 passed; INFO logs in console and logs/automation.log; searched the log for the password - not present.

### Excel data-driven login tests (Copilot Chat)
- **Asked:** Read login test data from Excel (Apache POI) into a TestNG @DataProvider; one test that checks either the product page or the exact error message; handle empty cells.
- **Copilot gave:** the poi-ooxml dependency, an ExcelReader utility (DataFormatter, try-with-resources, blank cells as ""), and LoginDataDrivenTest with @BeforeMethod/@AfterMethod(alwaysRun = true).
- **Review fixes:**
  - ExcelReader took the column count from each row, so a row with an empty last cell or an empty formatted row would return fewer values and TestNG would fail with a data provider mismatch. Changed it to use the header row's column count and skip fully blank rows.
  - Removed groups = {"smoke", "negative"}, which labelled every row as both, and an unused ConfigReader import.
- **Verified:** 25/25 passed; 4 rows from LoginData.xlsx ran as 4 separate tests (1 valid login, 3 error messages).

### Retry analyzer for flaky tests (Copilot Chat)
- **Asked:** Retry failed tests automatically: max retries from config (retry.count, default 1), a per-test counter (not static), a Log4j2 log line for every retry, applied to all tests through a listener without changing test classes.
- **Copilot gave:** RetryAnalyzer (IRetryAnalyzer, instance counter, WARN log with attempt and failure reason), RetryListener (IAnnotationTransformer), retry.count=1, and the `<listeners>` block for testng.xml.
- **Review:**
  - The counter is per test (Copilot avoided the static-counter mistake).
  - The requested default of 1 was not implemented: retry.count must exist in config.properties. It can be overridden with -Dretry.count=0 to switch retries off.
  - Kept the retry log to the method name and failure only. Logging the test parameters would have written passwords from the Excel rows into the log; the Hooks line just above shows the scenario name.
- **Verified:** Made the locked-out scenario fail on purpose. TestNG ran it twice: the first attempt was reported as skipped/ignored, the second as failed, and the log showed [Retry] ... attempt=1/1 with the assertion message. Reverted the change and the suite was green again.

### Parallel execution (Copilot Chat)
- **Asked:** Run Cucumber scenarios and Excel rows in parallel (max 3 threads), keep the `<test>` blocks sequential, and review the code for thread-safety problems.
- **Copilot gave:** @DataProvider(parallel = true) for the Cucumber scenarios() and the Excel loginData, data-provider-thread-count="3" on the suite, and a thread-safety review (no static WebDriver, page objects or shared mutable state).
- **Review:**
  - Copilot suggested adding a scenarios() override, but TestRunner already had one with parallel = false, so the fix was flipping it to true instead of adding a duplicate method.
  - Copilot's thread-safety review only covered the 5 attached files. I checked the rest myself: BasePage gets the driver from the ThreadLocal DriverFactory per page object, Cucumber creates new Hooks and step instances per scenario, and ConfigReader is read-only.
- **Verified:** 25/25 passed on two runs; logs show TestNG-PoolService-1/2/3 starting scenarios and browsers at the same time. Suite time dropped from 3m02s to 1m14s (about 60% faster).
- **CI:** tests 35.98s -> 31.54s (about 12%). The smaller gain is because headless scenarios are already short (2-3 s), so JVM, Cucumber and browser start-up costs dominate.

### Multiple environments (qa/uat)
- **Copilot generated:** ConfigReader that loads shared settings from config.properties and environment settings from `environments/<env>.properties` (selected with -Denv, default qa). Lookup order: system property -> environment file -> shared file. Clear error if a properties file is missing. Also the -Denv Surefire setting and the env choice input in ci.yml, with a fallback to qa for push runs (handled correctly).
- **My review fixes:**
  - Start-up log now prints env.name from the loaded file, so it shows which file was actually used.
  - CI inputs passed through env: variables instead of directly in run: (prevents script injection).
  - Removed the unused getActiveEnvironment() method.
- **Verified:** default (qa) 25/25 passed; -Denv=uat with @smoke BUILD SUCCESS; -Denv=prod fails with "Environment properties file not found: environments/prod.properties (active env=prod)".

### Parallel flake: StaleElementReferenceException
- **Found by:** retry log showed StaleElementReferenceException in a parallel run (Retries: 1).
- **Root cause (stack trace):** CheckoutSteps.iRemoveFromTheCart -> CartPage.removeItem -> BasePage.click. The page re-rendered between the wait and the click.
- **Copilot's answers:** version 1 kept .click() outside the wait, so it would not fix the bug (rejected). Version 2 did find + click inside the wait (correct).
- **My review fixes:** try/catch instead of wait.ignoring() (which changes the shared wait for the whole page); added a WARN log; imports instead of full class names.
- **Verified:** 2 parallel runs, 25/25, no retries
