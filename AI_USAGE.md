# How GitHub Copilot Was Used in This Project

This framework was built with **GitHub Copilot** (inline completions + Copilot Chat in
IntelliJ / VS Code). This file records *where* AI was used, *how*, and *what a human
changed after review* — AI output was never merged without being checked.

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

## 2. Copilot session log: "Remove item from cart" feature

### Feature file (generate-feature-file prompt)
- First answer was not valid Gherkin: no Feature: keyword, steps merged into one line.
- Did not rescue existing steps ("signed in as a shopper" instead of "logged in as a standard user").
- Background contradicteda scenario; positive scenario tagged @negative again. Fixed by hand.

### CartPage methods (Copilot Chat)
- removeItem(): correct first time (id built from product name, wait-based click).
- isEmpty(): used findAll(), which waits and throws on an empty cart, so it could never return true. Fixed with driver.findElements().

### Step definitions (Copilot Chat)
- Asked for 3 missing steps in CheckoutSteps, reusing the cartPage field.
- Correct first time: exact step text, no duplicate steps, clear assert messages.
- Lesson: a precise prompt (files attached, constraints listed) gave a usable answer with no fixes.

### Running the feature
- Placeholder mismatch: <remaining product> vs <remaining_product> (Example header). Cucumber only substitutes exact matches; fixed to use one name everywhere.

### CI failure: flaky cart test (Copilot "Explain error" + Copilot Chat)
- After pushing, GitHub Actions failed 1 of 21 tests ("Complete purchase of two products"). All 21 passed locally.
- Used GitHub Copilot "Explain error" on the failed Actions job. It found the cause: a StaleElementReferenceException in CartPage.getItemNames(). The cart re-rendered between finding the elements and reading their text, which only showed up on the slower CI runner.
- Asked Copilot Chat to fix getItemNames(). Its fix caught the exception but threw it again. WebDriverWait does not retry on stale errors by default, so the test would still fail. It also returned an empty list straight away instead of waiting.
- Fixed by hand: inside the wait, return null when the elements are stale or the list is empty, so the wait retries until the cart is ready.
- Lesson: Copilot was good at diagnosing the error from the CI log, but its fix needed checking against how Selenium waits actually work.