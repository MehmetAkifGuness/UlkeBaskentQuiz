#!/usr/bin/env bash
set -euo pipefail
umask 077

repo=/home/ubuntu/dunya-ulkeleri-release
deploy_dir="$repo/deploy"
backup_dir=/home/ubuntu/dunya-ulkeleri/backups
requested_sha=${SSH_ORIGINAL_COMMAND:-}

if [[ ! "$requested_sha" =~ ^[0-9a-f]{40}$ ]]; then
  echo "A full commit SHA is required." >&2
  exit 2
fi

exec 9>/home/ubuntu/.dunya-ulkeleri-deploy.lock
flock 9

if [[ ! -f "$deploy_dir/.env" ]]; then
  echo "Server deployment configuration is missing." >&2
  exit 1
fi

if [[ -n "$(git -C "$repo" status --porcelain --untracked-files=no)" ]]; then
  echo "Deployment checkout has local changes." >&2
  exit 1
fi

git -C "$repo" fetch --quiet origin main
latest_sha=$(git -C "$repo" rev-parse FETCH_HEAD)
if [[ "$requested_sha" != "$latest_sha" ]]; then
  echo "Skipping an outdated commit: $requested_sha"
  exit 0
fi

previous_sha=$(git -C "$repo" rev-parse HEAD)
previous_image=$(docker inspect --format '{{.Image}}' dunya-ulkeleri-backend-1)
docker image tag "$previous_image" dunya-ulkeleri-backend:rollback

mkdir -p "$backup_dir"
backup_file=$(mktemp "$backup_dir/pg-before-deploy-XXXXXXXX.sql.gz")
if ! docker exec dunya-ulkeleri-postgres-1 sh -c 'pg_dump -U "$POSTGRES_USER" "$POSTGRES_DB"' | gzip -c > "$backup_file"; then
  rm -f "$backup_file"
  echo "Database backup failed; deployment stopped." >&2
  exit 1
fi

git -C "$repo" checkout --quiet --detach "$requested_sha"
cd "$deploy_dir"
compose=(docker compose -p dunya-ulkeleri --env-file .env -f compose.yaml -f compose.override.yaml)
"${compose[@]}" config --quiet
"${compose[@]}" build backend

health_ok() {
  local status web_status
  local require_web=${1:-true}
  for _ in {1..30}; do
    status=$(curl --silent --output /dev/null --write-out '%{http_code}' \
      --max-time 5 https://89.168.24.228/api/user/session || true)
    web_status=$(curl --silent --output /dev/null --write-out '%{http_code}' \
      --max-time 5 https://89.168.24.228/web/index.html || true)
    if [[ "$status" == 401 && ( "$require_web" == false || "$web_status" == 200 ) ]]; then
      return 0
    fi
    sleep 2
  done
  return 1
}

if ! "${compose[@]}" up -d --no-deps --no-build backend || ! health_ok; then
  echo "Deployment health check failed; restoring the previous backend image." >&2
  docker image tag "$previous_image" dunya-ulkeleri-backend:latest
  "${compose[@]}" up -d --no-deps --no-build --force-recreate backend
  git -C "$repo" checkout --quiet --detach "$previous_sha"
  health_ok false || echo "Rollback health check failed." >&2
  exit 1
fi

echo "Deployed $requested_sha; database backup: $backup_file"
