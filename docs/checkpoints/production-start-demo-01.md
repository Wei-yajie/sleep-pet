# Sleep Pet production start point

## Archive boundary

- Frozen demo tag: `demo.01`
- Demo commit: `a752e0622fb590ed2f523394142f80c77b3b1cf8`
- Production branch: `codex/production`
- The production branch was created from the frozen demo commit.
- Do not move, delete, or rewrite the `demo.01` tag.

The tag is the reproducible submission-demo snapshot. Production work may
replace platform adapters and add production-only infrastructure, but it must
not rewrite the archived demo history.

## Verified demo baseline

The archived commit was verified with:

```powershell
.\gradlew.ps1 :app:assembleDebug
.\gradlew.ps1 :app:testDebugUnitTest
```

Both commands passed. The verified Debug APK SHA-256 was:

```text
348DC0522247B223AED80B95A20C26EEA9F2C5182D352832C7CB1DBF31008DAE
```

## Phase B starting point

The next functional issue is `P00 — 读取真实可见的可启动 App`.

Before or alongside P00, keep the implementation boundary explicit:

- Shared UI, Domain, Repository, and persistence models remain reusable.
- Demo adapters remain under `demo/`.
- Android production adapters belong under `platform/`.
- Adapter selection stays in `AppContainer` or the application dependency
  configuration.
- UI and Domain must not branch repeatedly on `DEMO` or `PRODUCTION`.
- Production Release must not use invisible demo acceleration.

The later production hardening issue must retain a separate Demo build flavor
so the complete demo flow remains buildable and reviewable.

## P00 implementation note

`AndroidInstalledAppReader` queries activities matching
`ACTION_MAIN` + `CATEGORY_LAUNCHER`. Android package visibility rules allow
this launcher query without a default `QUERY_ALL_PACKAGES` permission. The
reader treats an empty or restricted result as an empty selectable-app list,
filters out Sleep Pet itself, deduplicates by package name, and keeps the
package name as the stable icon key. It does not persist icon URIs.
