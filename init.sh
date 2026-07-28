#!/usr/bin/env bash

# Detect if the script is being sourced or executed directly
if (return 0 2>/dev/null); then
  IS_SOURCED=true
else
  IS_SOURCED=false
fi

# Only set strict flags when executed as a standalone script to avoid altering parent shell settings
if [[ "$IS_SOURCED" == "false" ]]; then
  set -euo pipefail
fi

# Change directory to the script location reliably in both sourced and executed contexts
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]:-$0}")" && pwd)"
cd "$SCRIPT_DIR"

./gradlew assembleDebug

if [[ ! -f .env ]]; then
  cp .env.example .env
  echo "Created .env from .env.example. Add your credentials before running the agent."
else
  echo "Kept the existing .env file."
fi

# If sourced, load environment variables into the current shell session
if [[ "$IS_SOURCED" == "true" ]] && [[ -f set_env.sh ]]; then
  # shellcheck disable=SC1091
  source ./set_env.sh
fi

echo "Setup complete. Build Android app with: ./gradlew assembleDebug or make build"
