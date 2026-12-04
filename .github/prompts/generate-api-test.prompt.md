---
mode: agent
description: Generate REST Assured TestNG tests for an endpoint
---

Create a TestNG test class in `src/test/java/com/aiqa/api` that extends `ApiBaseTest`
for this endpoint:

- Method + path: ${input:endpoint:e.g. GET /comments?postId=1}
- Sample response:
```json
${input:sample:Paste a sample JSON response}
```

Cover:
1. Status code and response time (< 5 s)
2. Body field checks with Hamcrest matchers
3. A JSON schema check (create the schema in `src/test/resources/schemas`)
4. At least one negative case (invalid id, missing field)
5. A POJO if a request body is needed

Do NOT assume the API stores data between calls unless I say so.
