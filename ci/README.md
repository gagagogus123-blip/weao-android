# CI template

`android.yml` is a ready GitHub Actions workflow that builds the debug APK and uploads
it as an artifact.

It is kept in `ci/` instead of `.github/workflows/` because the current GitHub token used
to prepare this repository does not have the `workflow` OAuth scope. GitHub refuses to
push workflow files without that scope.

## Enable it

Option A — GitHub web UI:

1. Open the repository on GitHub.
2. Create `.github/workflows/android.yml`.
3. Paste the contents of `ci/android.yml`.
4. Commit.

Option B — CLI:

```bash
gh auth refresh -h github.com -s workflow
mkdir -p .github/workflows
git mv ci/android.yml .github/workflows/android.yml
git commit -m "Enable Android CI"
git push
```

After enabling, add this badge to the README:

```markdown
[![Android CI](https://github.com/gagagogus123-blip/weao-android/actions/workflows/android.yml/badge.svg)](https://github.com/gagagogus123-blip/weao-android/actions/workflows/android.yml)
```

The workflow installs JDK 17, Android SDK 35, builds `:app:assembleDebug` and uploads
`app-debug.apk`.
