#!/usr/bin/env bash
# Publish the EssentialsReborn suite (core + Chat/Spawn/Protect/AntiBuild) to Hangar.
# Usage: HANGAR_API_TOKEN=... ./scripts/publish-hangar.sh <version> [channel]
set -euo pipefail

VERSION="${1:-}"
CHANNEL="${2:-Release}"
CORE_ID="${HANGAR_CORE_ID:-7907}"
BASE="https://hangar.papermc.io/api/v1"
UA="EssentialsReborn-CI/1.0"
PAPER='["1.21","1.21.1","1.21.2","1.21.3","1.21.4","1.21.5","1.21.6","1.21.7","1.21.8","1.21.9","1.21.10","1.21.11","26.1","26.1.1","26.1.2","26.2","26.3"]'

if [[ -z "$VERSION" ]]; then
  echo "usage: $0 <version> [channel]" >&2
  exit 2
fi

command -v jq >/dev/null || { echo "jq is required" >&2; exit 1; }
command -v curl >/dev/null || { echo "curl is required" >&2; exit 1; }

find_jar() {
  local dir="$1" prefix="$2"
  find "$dir" -maxdepth 1 -type f -name "${prefix}-*.jar" \
    ! -name '*-sources.jar' ! -name '*-javadoc.jar' ! -name '*-unshaded.jar' \
    | sort | head -n 1
}

CORE_JAR="$(find_jar Essentials/build/libs EssentialsX)"
CHAT_JAR="$(find_jar EssentialsChat/build/libs EssentialsXChat)"
SPAWN_JAR="$(find_jar EssentialsSpawn/build/libs EssentialsXSpawn)"
PROTECT_JAR="$(find_jar EssentialsProtect/build/libs EssentialsXProtect)"
ANTIBUILD_JAR="$(find_jar EssentialsAntiBuild/build/libs EssentialsXAntiBuild)"

for jar in "$CORE_JAR" "$CHAT_JAR" "$SPAWN_JAR" "$PROTECT_JAR" "$ANTIBUILD_JAR"; do
  [[ -n "$jar" && -f "$jar" ]] || { echo "missing jar (run the Gradle build first): $jar" >&2; exit 1; }
done

echo "version=$VERSION channel=$CHANNEL core=$CORE_JAR"

if [[ "${DRY_RUN:-0}" == "1" ]]; then
  echo "chat=$CHAT_JAR"
  echo "spawn=$SPAWN_JAR"
  echo "protect=$PROTECT_JAR"
  echo "antibuild=$ANTIBUILD_JAR"
  exit 0
fi

: "${HANGAR_API_TOKEN:?HANGAR_API_TOKEN is required}"

JWT="$(curl -fsS --max-time 30 -X POST \
  "$BASE/authenticate?apiKey=${HANGAR_API_TOKEN}" | jq -r '.token')"
if [[ -z "$JWT" || "$JWT" == "null" ]]; then
  echo "Hangar authentication failed" >&2
  exit 1
fi

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

upload() {
  local project="$1" jar="$2" required="$3" changelog="$4"
  local deps='{}'
  if [[ "$project" != "EssentialsReborn" ]]; then
    deps="$(jq -n --argjson core "$CORE_ID" --argjson required "$required" \
      '{PAPER:[{name:"EssentialsReborn",projectId:$core,required:$required,platform:"PAPER"}]}')"
  fi
  jq -n --arg version "$VERSION" --arg channel "$CHANNEL" \
    --arg description "$changelog" --argjson deps "$deps" --argjson paper "$PAPER" \
    '{version:$version,channel:$channel,description:$description,
      platformDependencies:{PAPER:$paper},pluginDependencies:$deps,
      files:[{platforms:["PAPER"],externalUrl:null}]}' > "$TMP/version.json"

  echo "publishing $project <- $jar"
  curl --fail-with-body -sS --max-time 180 -X POST \
    -H "Authorization: HangarAuth $JWT" \
    -H "User-Agent: $UA" \
    -F "versionUpload=@$TMP/version.json;type=application/json" \
    -F "files=@$jar;type=application/java-archive" \
    "$BASE/projects/XuViGaN/$project/upload"
  echo
}

upload "EssentialsReborn" "$CORE_JAR" true \
  "${HANGAR_CHANGELOG:-Folia port of EssentialsX ${VERSION}. Core jar; Chat/Spawn/Protect/AntiBuild are separate Hangar projects. All nine jars: https://github.com/xuviga/EssentialsX-Folia/releases}"
upload "EssentialsRebornChat" "$CHAT_JAR" true \
  "Folia port of EssentialsXChat ${VERSION}. Requires the EssentialsReborn core."
upload "EssentialsRebornSpawn" "$SPAWN_JAR" true \
  "Folia port of EssentialsXSpawn ${VERSION}. Requires the EssentialsReborn core."
upload "EssentialsRebornProtect" "$PROTECT_JAR" false \
  "Folia port of EssentialsXProtect ${VERSION}. Works with the EssentialsReborn core."
upload "EssentialsRebornAntiBuild" "$ANTIBUILD_JAR" true \
  "Folia port of EssentialsXAntiBuild ${VERSION}. Requires the EssentialsReborn core."
