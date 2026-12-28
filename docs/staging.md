# Staging and releases

Staging is a full copy of the site with fake data, for testing before a release. It runs on your own computer, because the project has no hosting now.

Who does what, step by step: [staging workflow for the team](staging-workflow.md).

| | Local | Staging | Production |
|---|---|---|---|
| Purpose | Write code | QA before a release | Real users |
| Code | Your branch | `main` | A version tag, such as `v1.0.0` |
| Started with | `mvnw` and `npm start` | Docker | Not hosted yet |
| Data | Your own | Fake | Real |
| Email | Your own Gmail settings | Caught by Mailpit | Real |

## How it works

One command starts four containers:

```mermaid
flowchart LR
    B[Your browser] -->|localhost:8081| F[frontend<br/>nginx + Angular]
    F -->|/api| K[backend<br/>Spring Boot]
    K --> D[(mysql<br/>fake data)]
    K -->|every email| M[mailpit]
    B -->|localhost:8025| M
```

1. **mysql** starts with an empty database. It is separate from the MySQL on your computer.
2. **backend** starts with the `staging` profile. Flyway makes the tables, then loads the fake data.
3. **frontend** starts last. It serves the website and passes every `/api` call to the backend.
4. **mailpit** catches all emails, so nothing reaches real people.

Only your own computer can open these addresses. The data stays when you stop staging, until you use `down -v`.

| File | What it does |
|---|---|
| `staging/compose.yml` | Describes the four containers |
| `staging/data/R__fake_data.sql` | Fake data for every table |
| `staging/check.sh` | Tests the page, logins, data, backup and email |
| `backend/youthconnect_id/Dockerfile` | Builds the backend |
| `backend/youthconnect_id/src/main/resources/application-staging.properties` | Backend settings that differ on staging |
| `frontend/youthconnect-frontend/Dockerfile`, `nginx.conf` | Builds and serves the website |
| `.github/workflows/staging.yml` | Starts and checks staging on every pull request |

## Run staging

First time? Follow the [Docker setup](docker-setup.md). From the project folder:

```bash
git switch main
git pull
docker compose -f staging/compose.yml up -d --build --wait
```

- Website: http://localhost:8081
- Caught emails: http://localhost:8025

To test one pull request, switch to its branch instead of `main`. Run `down -v` first when you change branches, because another branch can have other database changes.

| Task | Command |
|---|---|
| Check that everything works | `bash staging/check.sh` (Git Bash) |
| See the backend log | `docker compose -f staging/compose.yml logs -f backend` |
| Stop, keep the data | `docker compose -f staging/compose.yml down` |
| Start again with fresh fake data | `docker compose -f staging/compose.yml down -v`, then start |

## Accounts

The password of every account is `Staging123!`.

| Email | Account |
|---|---|
| `admin@youthconnect.test`, `admin2` to `admin9` | Administrators. `admin10` is deactivated |
| `sk1@youthconnect.test` to `sk9` | SK officials. `sk10` is deactivated |
| `youth1@youthconnect.test` | Approved youth with the most data: events, concerns and notifications |
| `youth2@youthconnect.test` | Approved youth with a little data |
| `pending@youthconnect.test`, `rejected@youthconnect.test`, `deactivated@youthconnect.test` | Youth who cannot log in |

There are 60 youth, 12 events, 18 concerns and 18 tasks, so most lists have more than one page. Good places to test:

| To test | Use |
|---|---|
| Last free place of an event | Sample Clean-up Drive |
| Approve and reject join requests | Sample Leadership Training |
| Attendance | Sample Basketball League |
| PDF report | Sample Youth Assembly |
| Cancelling a join within 24 hours | Sample Tree Planting, on the day you load the data |

Dates are counted from the day the data is loaded. Add more in `staging/data/R__fake_data.sql`. To see changes to existing rows, run `down -v` and start again. Never use real data: the repository is public.

The login limits work here too: 5 youth logins in 15 minutes. `docker compose -f staging/compose.yml restart backend` clears them.

## From code to release

1. Make a branch from `main`, and open a pull request.
2. CI runs the tests and starts staging. Someone else reviews.
3. Merge into `main`.
4. QA updates staging and tests the change.
5. When everything planned has passed, tag that commit: `git tag -a v1.0.0 -m "v1.0.0"`, then `git push origin v1.0.0`.
6. Production runs the tag. To go back, run the tag before it. Database changes are not undone, so make a backup first.

`main` is the only permanent branch. Separate `staging` and `production` branches would slowly become different from it.

## Before staging or production goes online

- Give each its own database, passwords and `JWT_SECRET`. The ones in `staging/compose.yml` are public.
- Serve the page and `/api` from the same address, as `frontend/youthconnect-frontend/nginx.conf` does. The website needs this.
- Use HTTPS, and set `PROXY_COUNT` to the real number of proxies.
- Do not use the `staging` profile in production.
