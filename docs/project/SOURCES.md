# Documentation scope and authority

Use this local documentation to guide implementation. Read only the files routed by `AGENTS.md`; verify repository state before coding.

## Local documentation map
| Topic | Authoritative file |
|---|---|
| Agent workflow and routing | `AGENTS.md` |
| Product and stack | `docs/project/OVERVIEW.md` |
| Functional requirements | `docs/project/FEATURES.md` |
| SQLite schema and storage keys | `docs/project/DATABASE_CONTRACT.md` |
| Current Backend REST contract and unresolved feature APIs | `docs/project/API_CONTRACT.md` |
| Android API client integration sequence | `docs/patterns/API_CLIENT_PATTERN.md` |
| Accepted and unresolved decisions | `docs/project/DECISIONS.md` |
| Implementation evidence | `docs/project/STATUS.md` |
| Implemented reusable components | `docs/project/COMPONENT_CATALOG.md` |
| Implementation rules | `docs/rules/` (see AGENTS.md routing table) |

## Limits
- The baseline is based on project documentation reviewed on 26 November 2026, not a direct audit of the Android repository or backend.
- Exact palette values, missing API endpoints, mastery thresholds, and other unresolved details must not be invented. Use existing resources and the decisions document.
- Source code, Gradle configuration, and Android resource files are implementation evidence, not external rule dependencies.
- Keep this documentation self-contained when adding features. If new requirements are confirmed, incorporate them into the relevant local document rather than requiring a separate external file.
