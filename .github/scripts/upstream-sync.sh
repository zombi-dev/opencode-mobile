#!/usr/bin/env bash
set -euo pipefail

repo=zombi-dev/opencode-mobile
[[ ${GITHUB_REPOSITORY:?} == "$repo" && ${GITHUB_REF:?} == refs/heads/dev ]] || exit 1
branch=sync/upstream
ref=refs/heads/$branch
bot='41898282+github-actions[bot]@users.noreply.github.com'

report() {
  echo "$*" | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
}

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cd "$work"
git init -q
git config user.name 'github-actions[bot]'
git config user.email "$bot"
git remote add origin "https://github.com/$repo.git"
git remote add upstream https://github.com/anomalyco/opencode-mobile.git
git remote set-url --push upstream DISABLED

# A three-way merge needs blobs from both repositories. Neither remote has all of them.
git fetch -q --no-tags origin refs/heads/dev
base=$(git rev-parse FETCH_HEAD)
git fetch -q --no-tags upstream refs/heads/dev
tip=$(git rev-parse FETCH_HEAD)
if git merge-base --is-ancestor "$tip" "$base"; then
  report "Already current. dev ${base:0:10} contains upstream ${tip:0:10}."
  exit 0
fi
git merge-base "$base" "$tip" >/dev/null || { echo '::error::No common history.'; exit 1; }

pr=$(gh api --method GET "repos/$repo/pulls" -f head="${repo%/*}:$branch" -f base=dev \
  -f state=all -f sort=created -f direction=desc -F per_page=1 --jq '.[0] // {}')
state=$(jq -r '.state // empty' <<<"$pr")
number=$(jq -r '.number // empty' <<<"$pr")
if [[ $state == closed ]]; then
  # The pull ref survives deletion of the branch and dismissal of a review.
  git fetch -q --no-tags origin "refs/pull/$number/head"
  if git merge-base --is-ancestor "$tip" FETCH_HEAD; then
    report "Upstream ${tip:0:10} was already reviewed in #$number."
    exit 0
  fi
fi

previous=$(git ls-remote --refs origin "$ref" | cut -f1)
if [[ -n $previous ]]; then
  git fetch -q --no-tags origin "$ref"
  previous=$(git rev-parse FETCH_HEAD)
  if [[ $state == open ]] && git merge-base --is-ancestor "$tip" "$previous"; then
    report "PR #$number already contains upstream ${tip:0:10}."
    exit 0
  fi
  if ! git merge-base --is-ancestor "$previous" "$base" &&
    [[ $(git show -s --format='%ce %s' "$previous") != "$bot Sync OpenCode Mobile upstream "* ]]; then
    echo "::error::Keeping manual work on $branch. Finish the review before refreshing."
    exit 1
  fi
fi

# Retry a failed PR creation without replacing the commit that was already pushed.
if [[ -z $previous ]] || ! git merge-base --is-ancestor "$tip" "$previous"; then
  if tree=$(git merge-tree --write-tree "$base" "$tip"); then
    git read-tree "$tree"
    parents=(-p "$base" -p "$tip")
  else
    status=$?
    [[ $status == 1 ]] || exit "$status"
    # Keep the changes on the upstream side of a conflicted PR. Never commit conflict markers.
    git read-tree "$tip"
    parents=(-p "$tip")
    report "Resolve conflicts against dev on $branch before merging."
  fi
  git restore --staged --source="$base" -- .github/workflows .github/scripts/upstream-sync.sh \
    .github/CODEOWNERS tools/upstream-sync android/scripts/sign-custom.sh
  head=$(git commit-tree "$(git write-tree)" "${parents[@]}" -m "Sync OpenCode Mobile upstream $tip")
  git -c credential.helper='!gh auth git-credential' push --force-with-lease="$ref:$previous" origin "$head:$ref"
  report "Proposed upstream ${tip:0:10} against dev ${base:0:10}."
fi

if [[ $state == open ]]; then
  report "Updated https://github.com/$repo/pull/$number"
else
  url=$(gh api "repos/$repo/pulls" -f base=dev -f head="$branch" \
    -f title='Sync OpenCode Mobile from upstream' --jq .html_url -f body="$(cat <<'BODY'
Review [OpenCode Mobile dev](https://github.com/anomalyco/opencode-mobile/commits/dev/). New upstream commits refresh this branch until you commit manual changes.

- Resolve conflicts on `sync/upstream`. Keep the Android compatibility paths, custom package and signing identity. Review upstream automation changes separately.
- Run `android/scripts/check.sh` and test pairing, permissions and attachments on the oldest supported Android and a current version.
- Choose **Create a merge commit** to retain upstream history. Closing dismisses this revision until upstream advances.

This automation does not approve, merge, publish an APK or update installed apps.
BODY
)")
  report "Created $url"
fi
