#!/usr/bin/env bash
# Guard tests use a fake CLI, never Docker credentials or a real database.
set -eu
repo_root="$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)"
adapter="$repo_root/Docker/Backup/InvokeDesktopBackup.sh"
fixture="$(mktemp -d /tmp/cassy-backup-guard.XXXXXX)"
trap 'rm -rf "$fixture"' EXIT
mkdir -p "$fixture/CassyBackend/scripts/backup" "$fixture/Directory With Spaces"
cat > "$fixture/Directory With Spaces/DockerCli.sh" <<'SH'
#!/usr/bin/env bash
set -eu
case " $* " in
  *" inspect "*) printf '%s\n' "$PROJECT_RESULT" ;;
  *" psql "*) printf '%s\n' "$DATABASE_RESULT" ;;
  *) exit 1 ;;
esac
SH
chmod 700 "$fixture/Directory With Spaces/DockerCli.sh"
printf 'touch "$CONFIG_MARKER"\n' > "$fixture/Backup.env"
printf '#!/usr/bin/env bash\nset -eu\ntouch "$BACKUP_MARKER"\n' > "$fixture/CassyBackend/scripts/backup/BackupToR2.sh"

run_adapter() {
  CASSY_WORKSPACE="$fixture" BACKUP_ENV_FILE="$fixture/Backup.env" \
    CASSY_DESKTOP_DOCKER="$fixture/Directory With Spaces/DockerCli.sh" \
    PROJECT_RESULT="$1" DATABASE_RESULT="$2" CONFIG_MARKER="$fixture/ConfigRead" \
    BACKUP_MARKER="$fixture/BackupInvoked" bash "$adapter" backup > "$fixture/Output.log" 2>&1
}
for pair in 'cassy-prod cassy_demo' 'cassy-demo cassy_prod'; do
  read -r project database <<< "$pair"
  if run_adapter "$project" "$database"; then
    echo 'FAIL: wrong project or database was accepted.' >&2
    exit 1
  fi
  test ! -e "$fixture/ConfigRead"
  test ! -e "$fixture/BackupInvoked"
done
run_adapter cassy-demo cassy_demo
test -e "$fixture/ConfigRead"
test -e "$fixture/BackupInvoked"
echo 'PASS: wrong targets rejected before config read; valid target and CLI path with spaces dispatched.'
