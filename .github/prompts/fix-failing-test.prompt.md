---
mode: ask
description: Root-cause a failing or flaky test
---

This test is failing. Find the root cause before suggesting a fix.

Test name: ${input:test}
Error / stack trace:
```
${input:error:Paste the error and stack trace}
```

Answer in this order:
1. Most likely root cause (locator change, timing, test data, real app bug, environment)
2. How to confirm it (what to check in DevTools / logs)
3. The smallest code fix that follows `.github/copilot-instructions.md`
4. Is this a test bug or an application bug? If app bug, draft a short bug report.
