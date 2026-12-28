#!/usr/bin/env bash
set -euo pipefail

# BROWSER=chrome|firefox selects the remote browser; extra args are passed to Maven
BROWSER="${BROWSER:-chrome}"

if [[ -n "${SELENIUM_URL:-}" ]]; then
  echo "Waiting for Selenium at $SELENIUM_URL ..."
  for i in $(seq 1 30); do
    if curl -fsS "$SELENIUM_URL/status" 2>/dev/null | grep -Eq '"ready": *true'; then
      break
    fi
    if [[ $i -eq 30 ]]; then
      echo "Selenium did not become ready in time" >&2
      exit 1
    fi
    sleep 2
  done
  exec mvn -B verify "-Dbrowser=remote_${BROWSER}" "$@"
fi

# No Selenium URL: use the browser from configuration.properties / -D args
exec mvn -B verify "$@"
