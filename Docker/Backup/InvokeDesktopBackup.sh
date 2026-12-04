#!/usr/bin/env bash
# Adapter for the existing WSL demo cron. Never select a database from the Docker CLI's default context.
set -eu
umask 077

action="${1:-backup}"
case "$action" in
  backup) script_name=BackupToR2.sh ;;
  restore-drill) script_name=InvokeRestoreDrill.sh ;;
  *) echo 'Expected backup or restore-drill.' >&2; exit 2 ;;
esac

workspace="${CASSY_WORKSPACE:-$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)}"
config="${BACKUP_ENV_FILE:-/etc/mycaffe/backup.env}"
desktop_docker="${CASSY_DESKTOP_DOCKER:-/mnt/c/Program Files/Docker/Docker/resources/bin/docker.exe}"
script="$workspace/CassyBackend/scripts/backup/$script_name"
test -r "$script" || { echo 'Cassy backup source is not available.' >&2; exit 1; }
test -r "$config" || { echo 'Host backup configuration is not readable.' >&2; exit 1; }
test -x "$desktop_docker" || { echo 'Docker Desktop CLI is not available.' >&2; exit 1; }

project="$("$desktop_docker" --host npipe:////./pipe/dockerDesktopLinuxEngine inspect --format '{{index .Config.Labels "com.docker.compose.project"}}' cassy-demo-postgres-1)"
test "$project" = cassy-demo || { echo 'Backup refused: expected the local Cassy demo project.' >&2; exit 1; }
database="$("$desktop_docker" --host npipe:////./pipe/dockerDesktopLinuxEngine exec cassy-demo-postgres-1 psql -U cassy_backup -d cassy_demo -Atc 'select current_database()' | tr -d '\r')"
test "$database" = cassy_demo || { echo 'Backup refused: expected the local Cassy demo database.' >&2; exit 1; }

set -a
# The existing host-managed file contains credentials. Do not log or copy its contents.
. "$config"
set +a
export DB_CONTAINER=cassy-demo-postgres-1 DB_NAME=cassy_demo DB_USER=cassy_backup
export SOURCE_CONTAINER=cassy-demo-postgres-1 SOURCE_DB=cassy_demo
export CASSY_DESKTOP_DOCKER="$desktop_docker"

shim_dir="$(mktemp -d /tmp/cassy-desktop-backup.XXXXXX)"
cleanup() { rm -f "$shim_dir/docker"; rmdir "$shim_dir"; }
trap cleanup EXIT
cat > "$shim_dir/docker" <<'SH'
#!/usr/bin/env bash
set -eu
if [ "${1:-}" = cp ]; then
  shift
  args=()
  for value in "$@"; do
    case "$value" in /*) value="$(wslpath -w "$value")" ;; esac
    args+=("$value")
  done
  exec "$CASSY_DESKTOP_DOCKER" --host npipe:////./pipe/dockerDesktopLinuxEngine cp "${args[@]}"
fi
exec "$CASSY_DESKTOP_DOCKER" --host npipe:////./pipe/dockerDesktopLinuxEngine "$@"
SH
chmod 700 "$shim_dir/docker"
export PATH="$shim_dir:$PATH"
bash "$script"
