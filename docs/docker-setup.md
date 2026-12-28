# Docker setup for team members

Do this once. After it, one command runs the whole YouthConnect site on your computer, with fake data. You do not need to install Java, Node.js or MySQL, or make a `.env` file.

## 1. Install the tools

You need [Git](https://git-scm.com/downloads) and Docker Desktop.

**Windows**

1. Open PowerShell as administrator and run `wsl --install`. Restart the computer. If it says WSL is already installed, run `wsl --update`.
2. Install [Docker Desktop](https://www.docker.com/products/docker-desktop/). Keep "Use WSL 2" selected if it asks.
3. Restart if it asks.

**Mac**

Install [Docker Desktop](https://www.docker.com/products/docker-desktop/). Choose the right one for your Mac: Apple chip or Intel chip.

## 2. Check Docker

Open Docker Desktop and wait until it says the engine is running. Signing in is not needed. Then run in a terminal:

```bash
docker run --rm hello-world
```

You should see "Hello from Docker!".

## 3. Get the project

First time:

```bash
git clone https://github.com/techy-blinders-team/YouthConnect.git
cd YouthConnect
```

If you already have it, open its folder and run:

```bash
git switch main
git pull
```

There must be a `staging` folder. If there is none, the staging branch is not merged yet, so run `git switch feat/staging`.

## 4. Start the site

From the project folder:

```bash
docker compose -f staging/compose.yml up -d --build --wait
```

The first time is slow, because it downloads and builds everything. Later starts are faster. It is ready when the command ends without an error.

| Open | What it is |
|---|---|
| http://localhost:8081 | The website |
| http://localhost:8025 | All emails the site sends |

Log in with `youth1@youthconnect.test` and the password `Staging123!`. More accounts are in [staging.md](staging.md#accounts).

## 5. Check that all works

In Git Bash on Windows, or Terminal on Mac:

```bash
bash staging/check.sh
```

You should see four lines that start with `ok`. Post a screenshot in Discord, so we know your setup is done.

## Daily commands

| Task | Command |
|---|---|
| Start, or update after `git pull` | `docker compose -f staging/compose.yml up -d --build --wait` |
| Stop | `docker compose -f staging/compose.yml down` |
| Delete the test data, before changing branch | `docker compose -f staging/compose.yml down -v` |
| See what is running | `docker compose -f staging/compose.yml ps` |
| See backend errors | `docker compose -f staging/compose.yml logs backend` |

Stop it when you are done, because it uses memory.

## If something goes wrong

| Problem | Fix |
|---|---|
| `failed to connect to the docker API` | Docker Desktop is closed or still starting. Open it, wait, and try again |
| Docker Desktop says virtualization is off | Turn on virtualization in the BIOS (Intel VT-x or AMD SVM), then restart |
| Docker Desktop has a WSL error | Run `wsl --update` in PowerShell, then restart |
| `no such file or directory` for `staging/compose.yml` | Go to the main `YouthConnect` folder, and check step 3 |
| `port is already allocated` for 8081 or 8025 | Another program uses that port. Close it and start again |
| `backend` is unhealthy | Run `down -v`, then start again. If it still fails, read the backend log |
| Too many login attempts | Run `docker compose -f staging/compose.yml restart backend` |
| Disk is almost full | `docker builder prune` deletes old build files. The next build is slower |

Still stuck? Post the command and the full error in Discord.

## Docker or the normal way?

| Use | When |
|---|---|
| Docker, http://localhost:8081 | Testing the whole site, QA, trying a pull request |
| `mvnw` and `npm start`, http://localhost:4200 | Writing code. Changes show faster |

Docker does not show your code changes until you run the start command again. Both can run at the same time.

Next, read the [staging workflow for the team](staging-workflow.md).
