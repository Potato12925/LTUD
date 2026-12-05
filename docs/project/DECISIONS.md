# Architecture decisions and unresolved items

## Accepted ADRs (documented baseline, 2026-11)
| ID | Decision | Rationale |
|---|---|---|
| ADR-001 | Java 11, XML Views, Material 3 | Existing stack; no Kotlin/Compose |
| ADR-002 | SQLiteOpenHelper + DAO, no Room | Direct SQLite practice and graph query control |
| ADR-003 | Local-first, cloud account or Guest `guest_local` | Offline use without mandatory account at first launch |
| ADR-004 | Graph adjacency tables concept_nodes/concept_edges | Local queries and Java graph traversal |
| ADR-005 | Multimodal LLM structured JSON + canonical key | Merge slides and avoid duplicate concepts |
| ADR-006 | WebView Markdown/KaTeX; graph WebView or Canvas | Formula rendering and pan/zoom interaction |
| ADR-007 | SQL Server as backend database (historical proposal) | Confirmed in the 2026-11-29 architecture discussion; the current Backend brief does not identify a database, so do not assume SQL Server is used by the current Flask service |
| ADR-008 | Spring Boot as single primary backend (superseded) | Confirmed 2026-11-29, superseded by ADR-009 for current integration; its Auth/OTP/JWT and Gemini proxy assumptions are not current Backend capabilities |
| ADR-009 | Current Android integration targets a Flask REST/JSON Backend | Confirmed by the user-provided Backend brief on 2026-12-05: `/api/v1`, centrally configured emulator/device base URL, no JWT/login/register API, current health and user CRUD routes only. See `API_CONTRACT.md`; database and unlisted endpoint behavior remain unspecified. |
| ADR-010 | ViewBinding bases and RecyclerView as the default dynamic-list widget | User-requested foundation on 2026-12-05: Java/XML remain; new ordinary screens use `BaseActivity`/`BaseFragment`, single-view-type adapters use a `ListAdapter` base, legacy screens are migrated only when needed. Multi-view-type adapters may remain direct AndroidX implementations. No schema or Backend contract change. |

## Conflicts and decisions still needed
| Issue | Agent handling until resolved |
|---|---|
| Earlier concept proposal used Kotlin/Compose/Room | Accepted ADRs specify Java/XML/SQLiteOpenHelper; do not migrate |
| Default guest_local/true in prefs vs explicit guest/login choice | Do not bypass login; agree on representation of unselected guest/session state |
| `users.auth_provider` descriptive table defaults to LOCAL, DDL defaults to GUEST | Preserve reference DDL GUEST; verify before implementation/migration |
| Lesson UI example 5/15/30 minutes vs specification 10/15/20 | Follow project specification 10/15/20, default 15 |
| Graph DAG but PART_OF/RELATED may not be acyclic | Propose enforcing DAG only for PREREQUISITE; confirm before extending |
| GraphMerger: multiple documents per concept but schema only has document_id | Preserve first source; many-to-many mapping needs approved migration |
| Mastery/coverage | Thresholds, coverage rounding, and zero-node policy unspecified; confirm before implementation |
| Spaced repetition/streak | Specific algorithm/schedule unspecified |
| Login/register/OTP, token refresh, logout, account changes, sync | No corresponding current Backend endpoints are supplied. Treat as future unresolved work; do not invent paths or present fake endpoints as real. |
| Current Backend vs. older API docs | Use ADR-009 and `API_CONTRACT.md`: Flask, no JWT/auth endpoints, exact current health/user routes, snake_case user fields, six-key envelope, and epoch-millisecond `created_at`. Do not call former `/auth/*`, `/users/me`, Spring Boot, or Gemini routes as current APIs. |
| Profile year of study is in features but not DB/API | Do not add a column without agreeing on the contract |
| Guest-to-account upgrade | Merge/conflict policy unresolved; do not automatically reassign all data to another user |
| HTTP client and JSON serializer dependencies | Not present in the current Gradle dependency list; inspect and obtain approval before adding a library. Reuse one shared client and serializer. |
| AI endpoints/model and secure token library | No current AI or token-auth API is specified; treat prior Gemini/token notes as proposals and do not implement them as current behavior. |
| Exact palette, typography, shape | Exact values were not specified in the reviewed materials. Use repository resources; fallback spacing is a proposed rule |
| Scan status during unsaved preview; retry PROCESSING after process death | Agree on transitions if needed; COMPLETED only after commit; retain image for retry |
| Future AI request/response serialization and mapping to local models | No current AI endpoints are specified; document exact wire fields and local mapping only after a Backend contract is supplied |

Safety precautions, component registry, document routing, fallback spacing, and testing checklists in this rule set are proposed maintenance conventions, not claims that the team has approved every detail.

## New ADR template
- ID, date, status (Proposed/Accepted/Superseded), approver if available.
- Context, alternatives, decision, trade-offs, migration/API/UI/test impact, documents to update.
- Do not mark an ADR Accepted without confirmation. Split by topic when approaching 300 lines.
