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

## 2. Where Copilot was used

| Area | Copilot feature | What it produced | Human review change |
|---|---|---|---|
| `ConfigReader` | Chat | Singleton properties reader | Added clear error for missing keys |
| `DriverFactory` | Chat | ThreadLocal multi-browser factory | Replaced old `--headless` with `--headless=new`; added fix for Chrome password pop-up |
| `LoginPage`, `CheckoutPage` | Prompt file | Page objects from pasted HTML | Verified every locator in DevTools |
| `InventoryPage` | Prompt file | Page object | Replaced index-based add-to-cart locator with name-based `data-test` |
| `login.feature`, `checkout.feature` | Prompt file | Scenarios from user story | Removed a duplicate; added Scenario Outline |
| Step definitions | Chat `/tests` | Step skeletons | Added delta to double comparisons |
| `Hooks` | Inline completion | Screenshot-on-failure block | Wrapped quit in `finally` |
| `Post` POJO | Chat | POJO from sample JSON | None |
| `PostsApiTest` | Prompt file | CRUD tests | **Removed a hallucinated check** (see below) |
| `UsersApiTest` | Inline completion | DataProvider rows | Verified each row against the live API |
| `ci.yml` | Chat | GitHub Actions workflow | Added tag input and report upload |

## 3. AI mistakes caught in review

1. **Hallucinated API behaviour** – Copilot wrote a test that POSTs a post and then GETs it
   back. JSONPlaceholder is a fake API that never stores writes, so that test would always
   fail. Removed, and the prompt file now says "Do NOT assume the API stores data".
2. **Outdated Selenium flag** – Copilot suggested `--headless`, which is the old Chrome
   headless mode. Changed to `--headless=new`.
3. **Fragile locator** – Copilot used the product's position in the grid. Changed to a
   stable `data-test` id built from the product name.
4. **Float comparison** – `assertEquals(39.98, total)` without a delta. Fixed.

## 4. Copilot for debugging and review
- `fix-failing-test.prompt.md` is used when a run fails: paste the stack trace, get a
  root cause and a decision on *test bug vs app bug*.
- Copilot code review is enabled on pull requests; it reviews against
  `copilot-instructions.md` (e.g. flags any new `Thread.sleep`).

## 5. Takeaways
- AI made the boring parts (page objects, POJOs, step skeletons, CI YAML) much faster.
- Repository instructions + prompt files gave far more consistent output than ad-hoc prompts.
- Every AI suggestion still needs review: about 1 in 4 needed a change.

## Real session log: "Remove item from cart" feature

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