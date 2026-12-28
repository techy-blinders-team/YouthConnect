#!/usr/bin/env bash
# Checks that a running staging works: page, logins of all portals, data and email.
set -euo pipefail
site=http://localhost:8081
password='Staging123!'

login() { # path, email
  # With Origin, as a browser sends it
  curl -fsS -X POST "$site$1" -H "Origin: $site" -H 'Content-Type: application/json' \
    -d "{\"email\":\"$2\",\"password\":\"$password\"}" | grep -o '"token":"[^"]*"' | cut -d'"' -f4
}

curl -fsS "$site/youth/events" | grep -q '<app-root'
echo "ok  page"

youth=$(login /api/auth/login youth1@youthconnect.test)
sk=$(login /api/admin/auth/sk-official/login sk1@youthconnect.test)
admin=$(login /api/admin/auth/administrator/login admin@youthconnect.test)
echo "ok  logins"

curl -fsS "$site/api/sk/events" -H "Authorization: Bearer $youth" | grep -q 'Sample Clean-up Drive'
curl -fsS "$site/api/sk/tasks" -H "Authorization: Bearer $sk" | grep -q 'Prepare the clean-up drive'
curl -fsS "$site/api/administrator/backup" -H "Authorization: Bearer $admin" | grep -q 'CREATE TABLE `tbl_user`'
echo "ok  data and backup"

curl -fsS -X POST "$site/api/password-reset/forgot-password" -H 'Content-Type: application/json' \
  -d '{"email":"youth2@youthconnect.test"}' > /dev/null
curl -fsS http://localhost:8025/api/v1/messages | grep -q 'youth2@youthconnect.test'
echo "ok  email caught"
