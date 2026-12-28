# Contributing to ORYN

Thanks for helping improve ORYN.

## Project principles

- Keep the app focused on a full-screen clock and date.
- Preserve Android 4.0.4 (API 15) as the minimum supported version.
- Avoid unnecessary permissions, network access, analytics, and runtime dependencies.
- Prefer small, reviewable changes.
- Keep the Material 3 Expressive-inspired interface custom-drawn so legacy Android remains supported.

## Before opening a pull request

1. Search existing issues to avoid duplicate reports.
2. Explain the problem and the proposed solution.
3. Build both debug and release variants.
4. Test on an API 15 emulator or physical device when possible.
5. Include device details and screenshots for visual changes.

## Commit messages

Use clear, imperative messages, for example:

- `Fix date alignment on narrow screens`
- `Improve analog clock hand rendering`
- `Document Android 4.0.4 compatibility`

## Pull requests

Keep each pull request focused. Describe the behavior changed and how it was tested. Do not add unrelated features.
