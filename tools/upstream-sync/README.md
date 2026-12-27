# Upstream reviews

The maintainer’s [Linux timer](opencode-mobile-upstream.timer) checks
[`anomalyco/opencode-mobile:dev`](https://github.com/anomalyco/opencode-mobile/commits/dev/)
every minute while the computer is awake and online. The [watcher](watch.sh) uses the existing
GitHub CLI login to dispatch [the workflow](https://github.com/zombi-dev/opencode-mobile/actions/workflows/upstream-sync.yml)
when the commit ID changes. Failed dispatches retry on the next check. GitHub also runs it at
37 minutes past each hour, even if the PC is off. Scheduled runs can be delayed.

The [sync script](../../.github/scripts/upstream-sync.sh) maintains
[one PR](https://github.com/zombi-dev/opencode-mobile/pulls?q=is%3Apr+is%3Aopen+head%3Async%2Fupstream)
from `sync/upstream` to `dev`. It reads Git objects without checking out or running upstream code.
It keeps this repository’s workflows, watcher, code owners and signing script. The six inherited
workflows stay disabled. GitHub allows local actions only, with a read-only token by default.
This job needs contents and pull request writes and GitHub’s shared PR creation/approval setting.
It never approves or merges PRs, builds releases or changes installed apps.

- A new commit on the upstream branch refreshes the proposal. Closing a PR dismisses that revision.
- Resolve conflicts on the review branch. Manual commits pause replacement of the branch until
  integrated or removed. Review changes to Android compatibility and run `android/scripts/check.sh`.
- Use **Create a merge commit** for these PRs to preserve ancestry. Run **Run workflow** on `dev`
  for an extra check.

## Maintainer setup

The APK does not install this service. On Linux with Git, systemd and an authenticated `gh`,
run from the repository root:

```sh
install -Dm755 tools/upstream-sync/watch.sh ~/.local/libexec/opencode-mobile-upstream
install -Dm644 -t ~/.config/systemd/user tools/upstream-sync/opencode-mobile-upstream.{service,timer}
systemctl --user daemon-reload
systemctl --user enable --now opencode-mobile-upstream.timer
```

Use `systemctl --user status opencode-mobile-upstream.timer` to see the next check and
`journalctl --user -u opencode-mobile-upstream.service -n 30` to inspect dispatches.
`systemctl --user disable --now opencode-mobile-upstream.timer` stops local checks and keeps the hourly check.
