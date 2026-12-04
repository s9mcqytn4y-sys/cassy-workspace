#!/usr/bin/env bash
# Build backend and infrastructure from the same monorepo checkout as the tested client.
set -eu

ROOT="$(git rev-parse --show-toplevel)"
WORK="${RUNNER_TEMP:-/tmp}/cassy-stack"
test -f "$ROOT/CassyBackend/go.mod"
test -f "$ROOT/Docker/Core/DockerComposeTest.yml"
test -z "$(git -C "$ROOT" status --porcelain --untracked-files=no)" || {
  echo 'Candidate checkout has tracked changes; commit before running the release gate.' >&2
  exit 1
}
mkdir -p "$WORK"
for component in Docker CassyBackend; do
  if [ -e "$WORK/$component" ] || [ -L "$WORK/$component" ]; then
    test "$(readlink "$WORK/$component")" = "$ROOT/$component" || {
      echo "Existing test workspace has another $component source." >&2
      exit 1
    }
  else
    ln -s "$ROOT/$component" "$WORK/$component"
  fi
done

revision="$(git -C "$ROOT" rev-parse HEAD)"
docker build --quiet --label "org.opencontainers.image.revision=$revision" \
  -f "$ROOT/CassyBackend/deploy/docker/Dockerfile" -t cassy-api:candidate "$ROOT/CassyBackend"
export CASSY_API_IMAGE=cassy-api:candidate
python3 - "$ROOT" "$WORK/Candidate.json" "$(docker image inspect --format '{{.Id}}' "$CASSY_API_IMAGE")" <<'PY'
import json, subprocess, sys
root, output, image = sys.argv[1:]
def rev(ref):
    return subprocess.check_output(['git', '-C', root, 'rev-parse', ref], text=True).strip()
candidate = dict(monorepo_sha=rev('HEAD'), api_image_id=image)
candidate['component_trees'] = {name: rev('HEAD:' + name) for name in ('CassyBackend', 'CassyClient', 'Docker')}
with open(output, 'w') as file:
    json.dump(candidate, file, indent=2)
print(json.dumps(candidate))
PY

CASSY_BACKEND_DIR="$ROOT/CassyBackend" docker compose -f "$ROOT/Docker/Core/DockerComposeTest.yml" up -d --wait --wait-timeout 300
docker compose -f "$ROOT/Docker/Core/DockerComposeTest.yml" ps
curl -fsS http://127.0.0.1:18080/api/v1/health
printf '\n'
curl -fsS http://127.0.0.1:9101/health
printf '\n'
