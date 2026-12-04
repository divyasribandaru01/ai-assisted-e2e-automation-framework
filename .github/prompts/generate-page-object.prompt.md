---
mode: agent
description: Generate a Selenium page object from pasted HTML
---

Create a Java page object class in `src/test/java/com/aiqa/pages` for the HTML below.

Requirements:
- Class name: `${input:pageName}Page`, extends `BasePage`
- All locators as `private final By` fields (prefer `id`, then `data-test`)
- One public method per user action; return the next page object if the action navigates
- Getter methods for any text a test needs to assert
- No `Thread.sleep`, no direct `driver.findElement` for actions
- Add a Javadoc with a `[Copilot]` note

HTML:
```html
${input:html:Paste the page HTML here}
```
