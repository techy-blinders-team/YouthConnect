# Staging workflow for the team

How a change goes from an idea to a release. For setup, accounts and problems with staging itself, see [staging.md](staging.md).

```mermaid
flowchart TD
    A[1. Take a task] --> B[2. Branch from main and code]
    B --> C[3. Pull request]
    C --> D{4. CI and review}
    D -->|changes needed| B
    D -->|approved| E[5. Merge into main]
    E --> F{6. QA on staging}
    F -->|bug found| G[New fix branch]
    G --> C
    F -->|passed| H[7. Release: version tag]
```

## Who does what

| Person | In this workflow |
|---|---|
| **Marc** | Picks the tasks and their order. Decides when to release |
| **Kirby** | Checks the design of every change people can see |
| **Piadozo** | Reviews the code. Makes the version tag |
| **Kevin** | Tests on staging. Says "passed" or "failed" |
| **Everyone** | Writes code, and tests their own work first |

Nobody approves their own work:

- Marc or Kirby reviews Piadozo's code.
- Someone else tests Kevin's changes.

## Step by step

### 1. Take a task

Take one task at a time and put your name on it. Finish it before you take the next.

### 2. Make a branch and code

```bash
git switch main
git pull
git switch -c feat/event-limit
```

Start the name with `feat/`, `fix/` or `docs/`. When we have Jira, add the ticket: `feat/YC-12-event-limit`.

Write and try your code locally, with `mvnw` and `npm start`.

### 3. Open a pull request

Before you open it, run your branch on staging and try the change yourself:

```bash
docker compose -f staging/compose.yml down -v
docker compose -f staging/compose.yml up -d --build --wait
bash staging/check.sh
```

Then push, and open a pull request into `main`. Write in it:

- What changed, and which task it is for
- How to test it, and with which staging account
- A screenshot, if people can see the change

### 4. Review

- CI must be green.
- Piadozo reviews the code. Kirby also looks when the design changed.
- The author fixes the comments on the same branch.

### 5. Merge

The author merges after approval, deletes the branch, and posts in Discord: **"Ready for QA: event limit"**.

### 6. QA on staging

Kevin gets the newest `main` with fresh data:

```bash
git switch main
git pull
docker compose -f staging/compose.yml down -v
docker compose -f staging/compose.yml up -d --build --wait
```

Then Kevin tests:

- [ ] The change does what the task says
- [ ] Wrong input shows a clear message
- [ ] It works for each account type that uses it: youth, SK official, administrator
- [ ] It works on a phone-size screen
- [ ] Emails are right at http://localhost:8025
- [ ] Login and the pages near the change still work

**Passed:** post "QA passed: event limit". The task is done.

**Failed:** post the bug like this. The author fixes it in a new `fix/` branch, starting again at step 2.

```
QA failed: event limit
Account: youth2@youthconnect.test
Steps: 1. Open Events  2. Join "Sample Clean-up Drive"
Expected: a message that the event is full
Got: the join was accepted
Screenshot: ...
```

### 7. Release

Release only when everything merged into `main` has passed QA.

1. Marc says which changes go out.
2. Kevin tests the main paths once more: register, approve, log in, join an event, send a concern.
3. Piadozo makes the tag:

   ```bash
   git switch main
   git pull
   git tag -a v1.0.0 -m "v1.0.0"
   git push origin v1.0.0
   ```

4. Marc posts what is new in Discord.

We have no hosting now, so a release is only the tag. Once the site is online, production runs that tag.

| Change | Example |
|---|---|
| Bug fixes only | `v1.0.0` → `v1.0.1` |
| New feature | `v1.0.1` → `v1.1.0` |

## Rules

1. Never push straight to `main`.
2. Never use real names, emails or data on staging.
3. Never put passwords in the code or in Discord. The staging password is the only exception.
4. Use `down -v` when you change to another branch. It deletes the test data, and stops errors from another branch's database changes.
5. If `main` is broken, fixing it comes before all other work.
6. If you are stuck, post in Discord the same day. Ask Piadozo about code and Marc about priorities.

## Everyone has their own staging

Staging runs on your own computer. What you add there, the others cannot see, and `localhost:8081` opens only your copy. Two people see the same thing only when both run the same branch with fresh data.
