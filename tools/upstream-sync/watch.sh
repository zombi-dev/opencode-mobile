#!/usr/bin/env bash
set -euo pipefail

state=${STATE_DIRECTORY:?}/last-dispatched
tip=$(git -c credential.helper= ls-remote --exit-code --refs \
  https://github.com/anomalyco/opencode-mobile.git refs/heads/dev | cut -f1)
[[ $tip =~ ^[0-9a-f]{40}$ ]] || exit 1
if [[ -f $state && $(<"$state") == "$tip" ]]; then
  exit 0
fi

# Failed dispatches leave the last successful revision intact for the next tick.
gh workflow run upstream-sync.yml --repo zombi-dev/opencode-mobile --ref dev
printf '%s\n' "$tip" > "$state.tmp"
mv "$state.tmp" "$state"
echo "Requested upstream review for $tip"
