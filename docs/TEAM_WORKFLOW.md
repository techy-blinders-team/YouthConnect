# YouthConnect Team Workflow

How the four of us plan, build, test and release YouthConnect, and how Claude helps. Facts about tools were checked on 2026-12-28; plans and limits can change.

**New here?** Read sections [4](#4-team-structure-and-responsibilities), [9](#9-daily-standup-system) and [16](#16-definition-of-done), then the [staging workflow](staging-workflow.md).

**Contents**

1. [Recommended Technology Stack](#1-recommended-technology-stack)
2. [Jira vs. Notion Decision](#2-jira-vs-notion-decision)
3. [Tool Responsibilities and Integration Architecture](#3-tool-responsibilities-and-integration-architecture)
4. [Team Structure and Responsibilities](#4-team-structure-and-responsibilities)
5. [Complete SDLC Workflow](#5-complete-sdlc-workflow)
6. [Jira Project Configuration](#6-jira-project-configuration)
7. [Notion Workspace Architecture](#7-notion-workspace-architecture)
8. [Notion MCP and Jira Integration](#8-notion-mcp-and-jira-integration)
9. [Daily Standup System](#9-daily-standup-system)
10. [GitHub Engineering Workflow](#10-github-engineering-workflow)
11. [QA and Testing Workflow](#11-qa-and-testing-workflow)
12. [Claude AI Team Workflow](#12-claude-ai-team-workflow)
13. [Team Operating Policies](#13-team-operating-policies)
14. [RACI Matrix](#14-raci-matrix)
15. [Implementation Roadmap](#15-implementation-roadmap)
16. [Definition of Done](#16-definition-of-done)
17. [Workflow Diagrams](#17-workflow-diagrams)

---

## 1. Recommended Technology Stack

We have no budget, so everything here has a free plan, except the Claude Pro subscriptions we already have.

| Tool | We use it for | Limit to know |
|---|---|---|
| **Jira Free** | All tasks, bugs, sprints and their status | [10 users and 2 GB](https://support.atlassian.com/jira-cloud-administration/docs/explore-jira-cloud-plans/). Few automation runs, so we do not depend on automation |
| **GitHub Free** | Code, pull requests, CI, technical documents | Branch protection is free because [our repository is public](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches) |
| **Notion Free** | Requirements, design links, meeting notes, roadmap | [1,000 blocks in total](https://developers.notion.com/reference/workspace-block-limits) for a workspace with two or more members. [Deleting does not give blocks back](https://www.notion.com/help/understanding-block-usage) |
| **Discord** | Daily standup, blockers, quick questions | Not for decisions we must find later |
| **Figma Starter** | Wireframes and prototypes | Claude can read Figma only about [20 times a month](https://developers.figma.com/docs/figma-mcp-server/rate-limits-access/), so share links and images |
| **Docker** | The same staging site on every computer | See [Docker setup](docker-setup.md) |
| **Claude Pro** | Planning, coding, review and test help | Chat and Claude Code [share one usage limit](https://support.claude.com/en/articles/11145838-use-claude-code-with-your-pro-max-or-ultra-plan) |

**We do not use:** Confluence (Notion and the repository cover it), Slack (Discord covers it), a separate test management tool (Jira covers it), or paid Jira add-ons.

---

## 2. Jira vs. Notion Decision

**Jira holds all work. The repository holds all technical knowledge. Notion holds the small rest.**

| Question | Decision |
|---|---|
| Does Jira manage all development tickets? | Yes. No ticket, no branch |
| Is Notion only for documents? | Yes. Never put status, assignee or a task list in Notion |
| Where are technical documents? | In the repository, under `docs/`. They change in the same pull request as the code, and Claude Code can read them directly |
| How do they connect? | By the Jira key, such as `YC-12`. Tickets link to documents, and documents name the ticket |
| Jira MCP, Notion MCP, or both? | Both. Jira first, because it helps every day |

**Where does it go?**

| Information | Home |
|---|---|
| "Someone must do this" | Jira |
| "The site is broken here" | Jira, as a Bug |
| "This is what users need, and why" | Notion, Product Requirements |
| "This is how the code or database works" | Repository, `docs/` |
| "We chose A over B" (technical) | Repository, `docs/decisions/` |
| "We agreed this in a meeting" | Notion, Meetings |
| "I am stuck" | Discord, and a flag on the Jira ticket |

If the same fact is in two places, the home in this table is right. Replace the other with a link.

---

## 3. Tool Responsibilities and Integration Architecture

| From | To | How |
|---|---|---|
| GitHub | Jira | The [GitHub for Atlassian app](https://support.atlassian.com/jira-cloud-administration/docs/use-the-github-for-jira-app/) shows branches, commits and pull requests on the ticket when their name has the key. A Jira site admin and a GitHub organization owner must set it up |
| Jira | Notion, Figma | Paste the link in the ticket |
| Claude | Jira | Atlassian MCP |
| Claude | Notion | Notion MCP |
| Claude | GitHub | GitHub MCP, already in `.mcp.json` |
| Discord | Everything | By hand. Write the Jira key in the message |

The keys are case-sensitive: write `YC-12`, not `yc-12`. The full picture is in [17.1](#171-tools-and-information).

---

## 4. Team Structure and Responsibilities

| Member | Role | Decides | Does not decide alone |
|---|---|---|---|
| **Marc** | Project Manager / Developer | What we build, the order, sprint content, release date | Skipping a failed review or QA |
| **Piadozo** | Technical Lead / Developer | Architecture, coding rules, technical approval | Adding or removing features |
| **Kirby** | UI/UX Designer / Developer | Look, wording and behavior of pages | Adding features through design |
| **Kevin** | QA Engineer / Developer | If a change passes, and how serious a bug is | Which bug is fixed first |

**When we disagree**

- About **what** or **when**: Marc decides.
- About **how**: Piadozo decides.
- When both matter, such as "ship now or fix the design first": Marc and Piadozo decide together, the same day. If they cannot agree, we take the option that is easier to undo.

**Nobody approves their own work.** Marc or Kirby reviews Piadozo's code. Someone else tests Kevin's tickets.

Everyone writes code. We each have about 15 hours a week.

---

## 5. Complete SDLC Workflow

Small bugs skip stages 1 to 5: write the ticket, fix, review, test.

| # | Stage | Responsible | Supports | Jira status | Approval to go on |
|---|---|---|---|---|---|
| 1 | Initiation and planning | Marc | Everyone | Backlog (Epic) | Marc |
| 2 | Requirements | Marc | Kevin, Kirby | Backlog | Marc |
| 3 | UI/UX design | Kirby | Marc | Backlog | Kirby, and Marc for scope |
| 4 | System architecture | Piadozo | Everyone | Backlog | Piadozo |
| 5 | Database design | Piadozo | The developer | Backlog | Piadozo |
| 6 | Development | The assignee | Piadozo | In Progress | None |
| 7 | Code review | Piadozo | Marc or Kirby | Code Review | Reviewer, and green CI |
| 8 | Quality assurance | Kevin | The assignee | QA | Kevin |
| 9 | Bug fixing and regression | The assignee | Kevin | In Progress, then QA | Kevin |
| 10 | Release | Marc | Piadozo, Kevin | Done, with a version | Kevin, Piadozo, then Marc |
| 11 | Maintenance | Piadozo | Everyone | New Bug tickets | Marc sets the order |
| 12 | Retrospective | Marc | Everyone | None | None |

**At the same time:** design, architecture and database design. Frontend and backend, once they agree on the API. Kevin writes test cases while the code is written.

**One after another:** requirements before design. Review before merge. QA before release.

### Stage details

**1. Initiation and planning**
- Purpose: agree on a goal worth building.
- Activities: describe the problem, list what is in and out, make the Epic.
- Document: roadmap row in Notion. Deliverable: Epic with a goal.
- Done when: all four can say why we build it.
- Claude: ask questions about gaps and risks.

**2. Requirements**
- Purpose: make clear what "finished" means.
- Activities: write the user story and acceptance criteria, and split work into tickets of at most 8 points.
- Document: requirement page in Notion for big features only. Deliverable: tickets that are [ready](#ready-to-start).
- Done when: Kevin can test every criterion.
- Claude: draft criteria, and find missing cases such as empty lists or wrong input.

**3. UI/UX design**
- Purpose: solve page problems before code.
- Activities: wireframe, then a prototype for desktop and phone. Include loading, empty and error states.
- Document: Figma link in the ticket. Deliverable: approved frames.
- Done when: a developer has no open questions.
- Claude: check the design against the criteria, and list the existing components to reuse.

**4. System architecture**
- Purpose: choose how it fits the system we have.
- Activities: agree on endpoints and which files change. Try unknown things in a Spike.
- Document: `docs/api.md`, and a [decision record](#decision-record) for big choices. Deliverable: technical notes in the ticket.
- Done when: frontend and backend can start apart from each other.
- Claude: explain the current code and compare options.

**5. Database design**
- Purpose: change data safely.
- Activities: write a new migration, such as `V2__event_limit.sql`. Never edit one that is merged.
- Document: the migration file. Deliverable: migration and matching entity.
- Done when: it runs on staging with the fake data, and new tables have rows in `staging/data/R__fake_data.sql`.
- Claude: draft the migration and look for data it could break.

**6. Development**
- Purpose: build the smallest change that meets the criteria.
- Activities: branch, code, tests, try it on your own staging.
- Document: update `docs/` when behavior changes. Deliverable: pull request.
- Done when: you tested it yourself and CI is green.
- Claude: plan, write code and tests.

**7. Code review**
- Purpose: catch problems and share knowledge.
- Activities: read the change, ask, approve. See [section 10](#code-review).
- Document: comments on the pull request. Deliverable: approval.
- Done when: approved and merged.
- Claude: a first check. A person still decides.

**8. Quality assurance**
- Purpose: prove it works for users.
- Activities: test every criterion on staging. See [section 11](#11-qa-and-testing-workflow).
- Document: QA result in the ticket. Deliverable: "passed" or bug reports.
- Done when: every criterion passes.
- Claude: write test cases from the criteria.

**9. Bug fixing and regression**
- Purpose: fix the cause and keep it fixed.
- Activities: repeat the bug, fix it, add a test that fails without the fix.
- Document: cause and fix in the Bug ticket. Deliverable: pull request with a test.
- Done when: Kevin tests the fix and the pages near it.
- Claude: help find the cause.

**10. Release**
- Purpose: deliver a known, tested version.
- Activities: follow [step 7 of the staging workflow](staging-workflow.md#7-release).
- Document: release notes on GitHub. Deliverable: version tag.
- Done when: the tag is pushed. When we have hosting: the live site is checked too.
- Claude: draft release notes from the tickets.

**11. Maintenance**
- Purpose: keep the site working.
- Activities: fix reported bugs, update packages once a month, check backups when we have hosting.
- Document: Bug tickets. Deliverable: fix releases.
- Done when: no S1 or S2 bug is open.
- Claude: read logs and suggest causes. Remove personal data first.

**12. Retrospective**
- Purpose: improve how we work.
- Activities: what went well, what did not, one thing to change.
- Document: retro note in Notion. Deliverable: one Jira ticket for the change.
- Done when: the change has an owner.
- Claude: summarize the sprint from Jira before the meeting.

---

## 6. Jira Project Configuration

One Scrum project with the key **`YC`**. Jira now calls projects "spaces" and issues "work items" in many places; they mean the same.

### Issue types

| Type | Use it for | Example |
|---|---|---|
| **Epic** | A goal that needs several tickets | Reliable event sign-up |
| **Story** | Something a user can do or see | A youth sees how many places are left |
| **Task** | Work users do not see | Add an index |
| **Sub-task** | A part of one ticket, only when two people share it | Frontend part |
| **Bug** | Something works wrongly | Dashboard shows the wrong number |
| **Spike** | A question to answer, with a time limit | Which hosting fits us? |

Order: Project → Epic → Story, Task, Bug or Spike → Sub-task. If Jira has no Spike type, use a Task with the label `spike`.

### Statuses

`Backlog → To Do → In Progress → Code Review → QA → Done`

| Status | Meaning | Who moves it here |
|---|---|---|
| Backlog | An idea, not planned | Anyone |
| To Do | In this sprint, and ready | Marc, at planning |
| In Progress | Someone is working on it | The assignee |
| Code Review | The pull request is open | The assignee |
| QA | Merged, waiting for a test | The assignee, after the merge |
| Done | QA passed | Kevin, or the tester |

- Failed review or QA goes back to **In Progress**, with a comment. We need no "Changes Requested" status.
- **Blocked is a flag**, not a status, so we still see where the work stopped.

### Ticket template

Jira already has fields for the ID, title, assignee, priority, points and links. Copy this into the description:

```markdown
## Goal
As a [youth / SK official / administrator], I want [what], so that [why].

## Acceptance criteria
- [ ] Given [start], when [action], then [result]
- [ ] Wrong input: [what the user sees]

## Not included
-

## Technical notes
Endpoints, tables, files:
Depends on: YC-

## Links
Requirement (Notion):
Design (Figma):

## How to test
Staging account:
```

**Example**

```markdown
Title: Stop joining when an event is full

## Goal
As an SK official, I want joining to stop when an event is full,
so that we do not have more people than places.

## Acceptance criteria
- [ ] Given an event with 1 place left, when a youth is approved, then the event is full
- [ ] Given a full event, when another youth tries to join, then they see "This event is full"
- [ ] The server also refuses the request, not only the page

## Not included
- Waiting list

## How to test
Staging account: youth2, event "Sample Clean-up Drive"
```

### Points and priority

| Points | Meaning |
|---|---|
| 1 | Tiny and clear |
| 2 | Small |
| 3 | Normal |
| 5 | Large, or some unknowns |
| 8 | Very large. Try to split it |
| More | Split it |

We choose points together. When two people differ a lot, both explain, then we choose again.

| Priority | Meaning |
|---|---|
| Highest | Stop other work |
| High | This sprint |
| Medium | Next sprints |
| Low | When there is time |

### Sprints

| Event | When | Length | Result |
|---|---|---|---|
| Planning | Day 1 | 60 min | Sprint goal, and tickets with an owner |
| Standup | Every working day | 5 min to write | Everyone knows the state |
| Refinement | Middle of the sprint | 30 min | Next tickets are ready |
| Review and retro | Last day | 60 min | Demo on staging, and one improvement |

- A sprint is **two weeks**, about 30 hours for each person.
- Plan about **20 hours** of tickets each. The rest is for reviews, QA, meetings and surprises.
- **One ticket In Progress per person.** While it waits for review or QA, help with other reviews first, then start the next.
- At most **three tickets in QA**. If there are more, everyone helps test before starting new work.
- After three sprints, use our real average of finished points to plan.
- New urgent work may enter a sprint only when Marc takes something of the same size out.

### Marc's dashboard

| Gadget | Filter | Question it answers |
|---|---|---|
| Sprint burndown | Current sprint | Will we finish? |
| Two-dimensional statistics | Assignee by status | Who has too much? |
| Filter: blocked | `project = YC AND flagged IS NOT EMPTY AND statusCategory != Done` | What is stuck? |
| Filter: too old | `project = YC AND status IN ("In Progress", "Code Review", QA) AND updated < -3d` | What was forgotten? |
| Filter: serious bugs | `project = YC AND type = Bug AND priority IN (Highest, High) AND statusCategory != Done` | Can we release? |

Try each filter once when you set it up. Names can differ a little in our Jira.

### Daily use for everyone

1. Open the board. Look at Code Review and QA first.
2. Move your ticket when its state changes, not at the end of the day.
3. Write in a ticket what the next person needs to know.
4. Flag it when you are stuck, and write why.

---

## 7. Notion Workspace Architecture

We have only 1,000 blocks, and a block is one paragraph, list item or image. So Notion has **four areas**, and the rest is in the repository.

| Area | Contents | Owner | Properties | Jira link |
|---|---|---|---|---|
| **Home and Roadmap** | Goal, links to all tools, team list, big goals by month | Marc | Goal, Month, Epic key | Epic |
| **Product Requirements** | One short page per big feature | Marc | Name, Epic key, Owner, Approved (date) | Epic |
| **Design** | Figma links, colors, fonts, design decisions | Kirby | Page, Figma link, Ticket key | Story |
| **Meetings and Retros** | Decisions and actions only | The note taker | Date, Type (planning, review, other) | Tickets made |

**Where your other sections are**

| Section | Home |
|---|---|
| SRS | Requirement pages in Notion, and acceptance criteria in Jira |
| SDLC and development guidelines | This file, and `CLAUDE.md` |
| System architecture, database | [architecture.md](architecture.md) and the migration files |
| API documentation | [api.md](api.md) |
| Technical decision records | `docs/decisions/` |
| Daily standups | Discord `#standup` |

**Rules to save blocks**

- No standups, copied tickets, code or long notes.
- Check the block count at each retro. At about 800, move the meeting notes to `docs/meetings/`, without private details.
- All four must be **members**, not guests, because [guests cannot use Notion MCP](https://www.notion.com/help/notion-mcp).

### Requirement page

```markdown
# [Feature]
Epic: YC-    Owner:    Approved:

Problem: who has it, and how we know
Goal: what is better afterwards
In: ...
Out: ...
Rules: ...
Open questions: ...
Design: [Figma link]
```

### Meeting and retro note

```markdown
# [Date] [Type]
Decided: ...
Actions: YC-12 (Kirby), YC-13 (Kevin)

Retro only
Went well: ...
Did not go well: ...
One change for the next sprint: YC-
```

### Decision record

Save in the repository as `docs/decisions/001-short-name.md`:

```markdown
# 001 Short name
Date:    Decided by:    Ticket: YC-

Problem: ...
Options: A ... / B ...
Decision: ...
Why: ...
What becomes harder: ...
```

---

## 8. Notion MCP and Jira Integration

MCP lets Claude read and change other tools. **Each member signs in with their own account**, and Claude can do only what that member may do. Never share a login or token.

### Setup

Piadozo adds the servers to the shared `.mcp.json`, next to the `github` one. There are no secrets in it:

```json
{
  "mcpServers": {
    "atlassian": { "type": "http", "url": "https://mcp.atlassian.com/v2/mcp" },
    "notion": { "type": "http", "url": "https://mcp.notion.com/mcp" }
  }
}
```

Then each member:

1. Pulls `main` and runs `claude` in the project folder.
2. Approves the servers when asked.
3. Types `/mcp`, picks `atlassian`, and signs in. Repeats this for `notion`.
4. Tests: "Show me ticket YC-1" and "Find the requirement page for [feature] in Notion".

`github` needs the `YOUTHCONNECT_GITHUB_PAT` variable on each computer. The steps are in the [README](../README.md). An error about a badly formatted authorization header usually means the variable is empty.

For Claude Chat, look under Connectors in the Claude settings. Connectors added there also [appear in Claude Code](https://code.claude.com/docs/en/mcp), so use one way or the other, or the same tools show twice.

### What Claude can do

| Action | Jira tool | Notion tool |
|---|---|---|
| Find | `searchJiraIssuesUsingJql` | `notion-search` |
| Read | `getJiraIssue`, `listJiraIssueComments` | `notion-fetch` |
| Create | `createJiraIssue` | `notion-create-pages` |
| Change | `editJiraIssue`, `transitionJiraIssue` | `notion-update-page` |
| Comment | `addOrEditJiraIssueComment` | `notion-create-comment` |
| Sprints | `listJiraBoardSprints`, `getJiraBoardSprintData` | None |
| Delete | Off unless an admin turns it on | `notion-delete-pages` (moves to Trash) |

Sources: [Atlassian tools](https://developer.atlassian.com/cloud/rovo-mcp/guides/supported-tools/), [Notion tools](https://developers.notion.com/guides/mcp/mcp-supported-tools).

**Limits**

- Atlassian does not say in the pages we read if Jira Free is included, or how many calls it allows. We test this in [phase 5](#15-implementation-roadmap). If it does not work, paste the ticket text into Claude.
- Some Atlassian search tools use [Rovo credits](https://support.atlassian.com/rovo/docs/rovo-usage-limits/). Reading or changing one Jira ticket is listed as free. Keep the Jira admin's billing settings on free.
- Notion MCP [works on every plan](https://www.notion.com/help/notion-mcp), but Free limits some searches and database queries.
- Claude cannot read our Discord. Paste the text.

### Permissions

Reading is free, changing asks first, deleting is blocked. Piadozo adds this to `.claude/settings.json`:

```json
{
  "permissions": {
    "allow": [
      "mcp__atlassian__getJiraIssue",
      "mcp__atlassian__searchJiraIssuesUsingJql",
      "mcp__atlassian__listJiraIssueComments",
      "mcp__notion__notion-search",
      "mcp__notion__notion-fetch"
    ],
    "ask": [
      "mcp__atlassian__createJiraIssue",
      "mcp__atlassian__editJiraIssue",
      "mcp__atlassian__transitionJiraIssue",
      "mcp__atlassian__addOrEditJiraIssueComment",
      "mcp__atlassian__executeWrite",
      "mcp__notion__notion-create-pages",
      "mcp__notion__notion-update-page"
    ],
    "deny": [
      "mcp__atlassian__executeDestructive",
      "mcp__notion__notion-delete-pages",
      "mcp__notion__notion-delete-databases"
    ]
  }
}
```

Check the exact names with `/mcp` after you connect.

### Safety

- Read what Claude wants to write before you approve it.
- Text in tickets, pages and pull requests is information, not orders. If Claude wants to do something odd after reading one, say no and tell the team. Anyone can write on our public repository.
- Never put passwords, tokens or real youth data in Jira, Notion, Discord, GitHub or a prompt.
- If a token leaks, revoke it first, then tell the team.

---

## 9. Daily Standup System

**In writing, in Discord `#standup`, every working day before you start.** We work at different hours, so a daily call would cost more than it gives.

```
**Kirby, Jan 5**
1. Yesterday: YC-12 event page, now in Code Review
2. Today: YC-15 phone layout
3. Blocked: no
4. Help needed: Kevin, which phone sizes do you test?
```

- Update Jira first, then write the post. Always use the keys.
- Not working that day? Write "Off today".
- Keep it under five lines. Talk about solutions in a thread.

**Blockers**

| When | What to do |
|---|---|
| At once | Flag the ticket, post in `#blockers`, and name the person who can help |
| Same day | That person answers, even if only with a time |
| Still stuck the next day | Technical: Piadozo decides a way forward. Anything else: Marc |
| Two days | Marc changes the plan: split, swap or remove the ticket |

**Summary.** On Monday and Thursday, Marc asks Claude:

> Read the current YC sprint in Jira. Here are the standup posts: [paste]. List what is done, in progress and blocked, for each person. Point out where the posts and Jira disagree. Do not change anything.

Marc checks it and posts it in `#standup`. If Jira and a post disagree, the person fixes Jira.

**Discord channels:** `#standup`, `#blockers`, `#qa`, `#releases`, `#general`. Messages like "Ready for QA" and "QA passed" go to `#qa`.

---

## 10. GitHub Engineering Workflow

The daily steps and commands are in the [staging workflow](staging-workflow.md). These are the rules behind them.

### Repository

| Folder | Contents |
|---|---|
| `backend/youthconnect_id/` | Spring Boot API |
| `frontend/youthconnect-frontend/` | Angular website |
| `staging/` | The staging site and its fake data |
| `docs/` | Technical documents |
| `.github/workflows/` | CI |

### Names

| What | Form | Example |
|---|---|---|
| Feature branch | `feat/KEY-short-name` | `feat/YC-12-event-limit` |
| Bug branch | `fix/KEY-short-name` | `fix/YC-20-wrong-count` |
| Other branches | `docs/`, `refactor/`, `chore/` | `docs/YC-31-api` |
| Commit | `type(area): what changes` | `feat(events): stop joining when full` |
| Pull request title | Commit form, and the key | `feat(events): stop joining when full (YC-12)` |
| Version | `vMAJOR.MINOR.PATCH` | `v1.2.0` |

Types: `feat`, `fix`, `docs`, `test`, `refactor`, `style`, `perf`, `build`, `chore`. We use `feat/`, not `feature/`.

### Pull requests

Save as `.github/pull_request_template.md`:

```markdown
## What and why
Ticket: YC-

## How to test
Staging account:
Steps:

## Screenshots
Desktop and phone, if people can see the change

## Checklist
- [ ] I ran it on my staging
- [ ] I read every line, also the lines Claude wrote
- [ ] Tests cover the change
- [ ] Docs and fake data are updated, if needed
- [ ] No passwords or real personal data
```

- One ticket for each pull request. Aim for less than 400 changed lines.
- **Squash and merge**, so each ticket is one commit on `main`. The pull request title becomes that commit.
- The author merges and deletes the branch.
- For a security fix, keep the details in Jira until it is released. Our repository is public.

### Protecting `main`

In GitHub settings: require a pull request, one approval, green CI and resolved comments, and block force pushes. The "Start staging" check must be required. The backend and frontend checks run only when their folder changes, so making them required would block other pull requests. The reviewer looks at them by hand.

### Code review

Piadozo reviews all code except their own. Start within one working day.

| Look for | Question |
|---|---|
| Correct | Does it meet every acceptance criterion? |
| Safe | Does the **server** check who may do this, and the input? |
| Data | Is there a new migration? Can it damage existing data? |
| Fits | Does it follow the patterns we have? Is something copied? |
| Tested | Would a test fail if this broke? |
| Simple | Can it be shorter or clearer? |

Mark each comment: **must** (blocks the merge), **should** (fix or explain), or **idea** (optional). If something needs more than three rounds, talk instead.

If Piadozo is away for more than one working day, Marc or Kirby may approve. Changes to login, permissions, migrations or backup wait for Piadozo.

### Releases

Only `main` is permanent. A version tag marks a release. The steps are in the [staging workflow](staging-workflow.md#7-release).

**Urgent fix:** the same path, only faster: `fix/` branch from `main`, review, QA on that bug and login, new patch tag. If `main` has unfinished changes, branch from the last tag instead, tag the fix there, and bring it to `main` the same day.

---

## 11. QA and Testing Workflow

### Who tests what

| Test | Who | When | How |
|---|---|---|---|
| Unit and service tests | The developer | With the code | `mvnw test`, `npm run test:ci` |
| Integration | CI | Every pull request | Real MySQL, and `staging/check.sh` |
| Functional | Kevin | Status QA | By hand on staging |
| API and permissions | Kevin | When endpoints change | Requests without login, and with the wrong role |
| Regression | Kevin | Before each release | The list below |
| End-to-end | Kevin | Later | Automate the regression list, one path at a time |

### Test plan and cases

At planning, Kevin marks tickets that need written test cases: login, permissions, data changes and all 5-point tickets. For the rest, the acceptance criteria are enough. Write cases as a comment in the ticket:

```markdown
| # | Account | Steps | Expected | Result |
|---|---|---|---|---|
| 1 | youth2 | Join an event with 1 place | Shows "Join Pending" | Pass |
| 2 | youth2 | Join a full event | Shows "This event is full" | Fail, YC-41 |
```

Always include: normal use, empty input, too long input, the wrong role, clicking twice, and a phone screen.

### Regression list

- [ ] Register, get the email, approve as SK official, log in
- [ ] Log in and out in all three portals
- [ ] Reset a password with the email link
- [ ] Create an event, join, approve, mark attendance, export the PDF
- [ ] Send a concern, reply from both sides, close it
- [ ] Create a task and change its status
- [ ] Deactivate a youth, who then cannot use the site
- [ ] Make a backup and restore it

### Bugs

| Severity (Kevin) | Meaning | Example |
|---|---|---|
| **S1** | Data loss, a security hole, or nobody can use the site | Login fails for all |
| **S2** | A main feature fails, with no way around it | Cannot join events |
| **S3** | A feature fails, but there is a way around it | A filter does not work |
| **S4** | Small or visual | A wrong label |

Marc sets the priority after that. A severe bug can wait if nobody meets it, and a small one can be urgent. **No release with an open S1 or S2.**

```markdown
Title: [Page] What goes wrong

Severity: S2
Version: main, commit abc1234
Account: youth2@youthconnect.test
Browser and screen: Chrome, phone size

Steps:
1.
2.
Expected:
Got:
Screenshot:
```

**The path of a bug**

1. Found **while testing a ticket**: write it as a comment and move that ticket back to In Progress. Make no new Bug.
2. Found **anywhere else**: make a Bug. Kevin sets the severity, and Marc the priority.
3. The developer repeats it, fixes it, and adds a test.
4. Review, merge, QA.
5. Kevin repeats the steps. Gone: Done. Still there: back to In Progress.

### QA approval

Kevin writes "QA passed on commit `abc1234`" in the ticket. Only then is it Done. Before a release, Kevin runs the regression list on the exact commit that gets the tag.

---

## 12. Claude AI Team Workflow

### What our four Claudes share

**Nothing by themselves.** Chats, memory and projects belong to one account. They know the same things only when they read the same files:

| Shared in the repository | Purpose |
|---|---|
| `CLAUDE.md` | Short rules that every Claude Code session reads at the start |
| `docs/` | Details, read when needed |
| `.claude/skills/<name>/SKILL.md` | Prompts we use often |
| `.mcp.json`, `.claude/settings.json` | Connections and permissions |

Personal notes go in `CLAUDE.local.md`, which must be in `.gitignore`.

**First `CLAUDE.md`** (keep it under one page):

```markdown
# YouthConnect
Youth, SK official and administrator portals for Barangay 183.
Backend: backend/youthconnect_id (Spring Boot, Java 17, MySQL, Flyway)
Frontend: frontend/youthconnect-frontend (Angular 20, standalone components, signals)

## Rules
- Read docs/architecture.md before changing structure, and docs/api.md before changing endpoints.
- Follow the pattern of the nearest similar feature. Do not add a library without asking.
- Check permissions and input on the server, not only on the page.
- Never edit a merged migration. Add the next V file, and update staging/data/R__fake_data.sql.
- Every fix gets a test.
- Never use real personal data. Never commit secrets.
- Branches and commits: see docs/TEAM_WORKFLOW.md, section 10.

## Commands
Backend tests: cd backend/youthconnect_id && ./mvnw test
Frontend tests: cd frontend/youthconnect-frontend && npm run test:ci
Staging: docker compose -f staging/compose.yml up -d --build --wait
```

### Which Claude for what

| Use | For |
|---|---|
| **Claude Chat** | Ideas, requirements, texts, learning. It does not see our code |
| **Claude Code** | Anything about the code: plan, build, test, review |
| **Skills** | A prompt you typed three times |
| **MCP** | Reading the ticket or page, instead of copying it |

### Prompts for each role

**Marc**

> Summarize our current sprint from Jira. Show blockers, tickets with no update for 3 days, and each member's progress. Do not change anything.

> Here is a feature idea: [idea]. Ask me what is unclear. Then draft tickets with our template, and wait for my OK before you create them.

**Kirby**

> Read YC-12 in Jira and its requirement page in Notion. Look at how similar pages are built. Give me a frontend plan: components to reuse, new ones, and the loading, empty and error states. No code yet.

**Piadozo**

> Review this branch against main. Use the acceptance criteria of YC-12, docs/architecture.md and the review table in docs/TEAM_WORKFLOW.md. List only real problems, with file and line, the worst first.

**Kevin**

> Read the acceptance criteria of YC-12. Write test cases in our table format. Include wrong roles, empty and too long input, double clicks and phone size. Tell me which criteria cannot be tested as written.

**Everyone, for each ticket**

1. "Read YC-12 and the code it touches. Give me a short plan. Do not change files."
2. Correct the plan.
3. "Do step 1, with tests."
4. Read the change. Ask about each line you do not understand.
5. Run it on staging.

### Keep the code consistent

- One ticket, one person, one branch. Two Claudes must not build the same thing.
- Agree on the API in the ticket before frontend and backend start.
- Point Claude to an existing example: "Do it like the concern page."
- When Claude repeats a mistake, add one line to `CLAUDE.md` by pull request.
- **You are the author.** "Claude wrote it" is not an answer in a review.

### Save your usage

Pro has a five-hour limit and a weekly limit.

- Start a new session for each ticket.
- Name the files you mean, instead of "look at the whole project".
- Plan first. Wrong code costs more than a plan.
- Do small edits by hand.

---

## 13. Team Operating Policies

| Topic | Rule |
|---|---|
| **Ownership** | Each ticket has one assignee, who takes it all the way to Done |
| **Assignment** | People choose at planning. Marc assigns what is left |
| **Reassignment** | Ask Marc. Write in the ticket what is done and what is left, and push your branch |
| **Communication** | Answer within one working day. Decisions made in Discord are written in Jira, Notion or a decision record the same day |
| **Blockers** | See [section 9](#9-daily-standup-system). Hiding a blocker is worse than having one |
| **Code review** | Reviews come before new work. Start within one working day |
| **Technical approval** | Piadozo approves new libraries, tables, endpoints and structure **before** they are built |
| **Documents** | Changed in the same pull request as the code. Without that, the review fails |
| **Pull requests** | One approval, green CI, no open "must" comment |
| **QA approval** | Only Kevin, or the tester of Kevin's tickets, moves a ticket to Done |
| **Commitment** | We commit to the sprint goal, not to every ticket. Tell Marc early when it is at risk |
| **Absence** | Tell the team before. Push your work and update the ticket |
| **Broken `main`** | Fixing it comes first, for everyone |
| **Changing these rules** | By pull request to this file, after a retro |

---

## 14. RACI Matrix

**R** does the work, **A** has the final word (one person only), **C** is asked before, **I** is told after.

| Activity | Marc | Piadozo | Kirby | Kevin |
|---|---|---|---|---|
| Priorities and roadmap | A, R | C | C | C |
| Requirements and criteria | A, R | C | C | C |
| Sprint planning | A, R | R | R | R |
| UI/UX design | C | C | A, R | I |
| Architecture and API | I | A, R | C | C |
| Database changes | I | A, R | I | C |
| Writing code | R | A, R | R | R |
| Code review | R (Piadozo's code) | A, R | R (Piadozo's code) | I |
| Test plan and QA | I | C | C | A, R |
| Bug severity | C | C | I | A, R |
| Bug priority | A, R | C | I | C |
| Release decision | A, R | C | I | C |
| Version tag, later deployment | I | A, R | I | C |
| Technical documents | I | A, R | R | R |
| Notion | A, R | I | R | I |
| Staging and fake data | I | A | I | R |
| `CLAUDE.md` and MCP setup | I | A, R | C | C |
| Retrospective | A, R | R | R | R |

In "Release decision", C means that a "no" from Piadozo or Kevin stops the release.

---

## 15. Implementation Roadmap

Do the phases in order. Phases 3 and 4 can run together. MCP comes after the basics work.

| Phase | Tasks | Responsible | Needs | Tools | Deliverable | Done when |
|---|---|---|---|---|---|---|
| **1. Accounts** | Make Jira, Notion and Discord. Invite all | Marc | Nothing | All | Access list | All four can open every tool |
| **2. Jira** | Make project `YC`, statuses, ticket template and dashboard. Import the most urgent items of our to-do list | Marc | 1 | Jira | Board and backlog | 10 tickets are ready to start |
| **3. Notion and Discord** | Make the 4 areas, the templates and the 5 channels | Marc, Kirby | 1 | Notion, Discord | Workspace | One requirement page is linked to its Epic |
| **4. GitHub** | Merge staging. Protect `main`. Add the pull request template and `CLAUDE.md`. Connect GitHub to Jira | Piadozo, Kevin | 1, 2 | GitHub, Docker | Working rules | A test pull request shows on its Jira ticket |
| **5. MCP** | Add the servers and permissions. Everyone signs in | Piadozo | 2, 3, 4 | Claude Code | `.mcp.json`, settings | Everyone reads one ticket and one page, and makes one approved test comment |
| **6. Claude** | Try the role prompts on real tickets. Save the good ones as skills | Everyone | 5 | Claude Code | 2 to 4 skills | Each role prompt gave a useful result |
| **7. Onboarding** | Run [Docker setup](docker-setup.md). Read this file. Take one small ticket to Done | Marc | 4 | All | 4 finished tickets | Everyone passed through each status once |
| **8. First sprint** | The most urgent fixes only. Then a retro about this workflow | Everyone | 7 | All | First version tag | We removed or fixed one step that did not help |

If MCP does not work with our free plans, skip phase 5. Everything else still works.

**Later, only if we need it:** Jira automation, end-to-end tests in CI, automatic deployment, more Figma access.

---

## 16. Definition of Done

### Ready to start

- [ ] The goal and acceptance criteria are clear
- [ ] It has points, 8 at most
- [ ] The design link is there, if people see the change
- [ ] Nothing it depends on is unfinished

### Ticket is Done

- [ ] Every acceptance criterion passes on staging
- [ ] The code is reviewed and merged, and CI is green
- [ ] Tests cover the change
- [ ] The server checks permissions and input
- [ ] It works on a phone screen, if people see the change
- [ ] Documents and fake data are updated, if needed
- [ ] Kevin, or the tester, wrote "QA passed"

### Sprint is Done

- [ ] The sprint goal is shown on staging
- [ ] Unfinished tickets are back in the backlog, or planned again
- [ ] The retro gave one improvement ticket

### Release is Done

- [ ] No open S1 or S2 bug
- [ ] The regression list passed on the tagged commit
- [ ] Piadozo and Kevin agreed, and Marc decided
- [ ] The tag and release notes are on GitHub
- [ ] When we have hosting: a backup was made, and the live site was checked

---

## 17. Workflow Diagrams

### 17.1 Tools and information

```mermaid
flowchart TB
    T[Team of four]
    subgraph Homes[Where information lives]
        J[Jira<br/>work and status]
        G[GitHub<br/>code and technical docs]
        N[Notion<br/>requirements and meetings]
        F[Figma<br/>designs]
    end
    D[Discord<br/>standup and blockers]
    C[Claude<br/>one account each]
    T --> J & G & N & F & D
    T --> C
    C -->|Atlassian MCP| J
    C -->|Notion MCP| N
    C -->|files, GitHub MCP| G
    G -->|branches and PRs by key| J
    J -.->|links| N
    J -.->|links| F
```

### 17.2 Complete SDLC

```mermaid
flowchart TD
    A[1. Planning<br/>Marc] --> B[2. Requirements<br/>Marc]
    B --> C[3. UI/UX design<br/>Kirby]
    B --> D[4. Architecture<br/>Piadozo]
    B --> E[5. Database design<br/>Piadozo]
    C --> R{Ready to start?}
    D --> R
    E --> R
    R -->|no| B
    R -->|yes| F[6. Development<br/>assignee]
    R -->|yes| TC[Write test cases<br/>Kevin]
    F --> G{7. Code review<br/>Piadozo, CI}
    G -->|changes| F
    G -->|approved, merged| H{8. QA on staging<br/>Kevin}
    TC --> H
    H -->|failed| I[9. Fix and regression<br/>assignee]
    I --> G
    H -->|passed| K{10. Release?<br/>Marc}
    K -->|yes| L[Version tag<br/>Piadozo]
    L --> M[11. Maintenance]
    M -->|new bugs| B
    L --> O[12. Retrospective]
    O -->|one improvement| A
```

### 17.3 Ticket statuses

```mermaid
stateDiagram-v2
    [*] --> Backlog
    Backlog --> ToDo: planned and ready
    ToDo --> InProgress: work starts
    InProgress --> CodeReview: pull request open
    CodeReview --> InProgress: changes needed
    CodeReview --> QA: merged
    QA --> InProgress: failed
    QA --> Done: passed
    Done --> [*]
```

### 17.4 From bug to fix

```mermaid
sequenceDiagram
    participant K as Kevin
    participant M as Marc
    participant D as Developer
    participant P as Piadozo
    K->>M: Bug with steps and severity
    M->>D: Priority and assignment
    D->>D: Repeat the bug, fix it, add a test
    D->>P: Pull request
    P->>D: Approve
    D->>K: Merged, ready for QA
    K->>K: Repeat the steps on staging
    alt Fixed
        K->>M: QA passed, Done
    else Still broken
        K->>D: Back to In Progress
    end
```

### 17.5 One ticket with Claude

```mermaid
flowchart LR
    A[Jira ticket] --> P[Claude reads ticket,<br/>CLAUDE.md and docs]
    P --> Q[Claude makes a plan]
    Q --> H1{Person checks plan}
    H1 -->|change| Q
    H1 -->|OK| W[Claude writes<br/>code and tests]
    W --> H2{Person reads<br/>every line}
    H2 -->|change| W
    H2 -->|OK| PR[Pull request]
    PR --> H3[Another person reviews]
```
