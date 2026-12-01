# LangKraft documentation index

Current as of 2026-12-01. Historical records are kept, not deleted; their claims must not be read as
live state. The shared KB tracker (`data/shared-kb/langkraft/improvement-plan-2026-11-29.md`) is the
authoritative progress record.

| Document | Status | Use it for |
|---|---|---|
| `ARCHITECTURE.md` | **Current** | Layers, state, content pipeline, verification, documented exceptions |
| `CONTRIBUTING.md` | **Current** | Gates, code rules, device-deploy rule, commit boundaries |
| `SCORE-2026-11-30.md` | **Current** | Evidence-based scores and the raw verification results behind them |
| `YOU_SAY_STYLE_GUIDE.md` | **Locked rule** | How the romanization and "you say" fields are written |
| `archive/ONLINE-RESEARCH-2026-11-28.md` | Historical research | What was looked up during the improvement pass |
| `archive/BRIEF.md` | Historical / superseded in practice | Original locked brief; approved deviations are in the shared KB |
| `archive/APPLE-REDESIGN-PROPOSAL.md` | Historical | Earlier redesign proposal |
| `archive/DESIGN-AUDIT.md` | Historical | 2026-11-23 visual audit of an earlier revision |
| `archive/FULL-AUDIT-2026-11-28.md` | Historical | Baseline audit and the rubric's origin |
| `archive/OPTIONS-RESEARCH-2026-11-28.md` | Historical | Options-screen research |
| `archive/UX-AUDIT-ROUND2.md` | Historical | 2026-11-23 UX/content audit |
| `archive/VISUAL-V3.md` | Historical | Superseded "signal cards" visual spec |
| `archive/VISUAL-V4-NAVY.md` | Historical | Superseded "dark navy" visual spec |

If a historical document contradicts source code, the source wins. If it contradicts a locked rule,
the shared knowledge base wins.

## Architecture decision records

| ADR | Decision |
|---|---|
| `adr/0001-glass-bar-exception.md` | Floating glass bar is an owner override of the locked no-glass rule |
| `adr/0002-update-check-exception.md` | One `INTERNET` permission for a manual GitHub Releases check |
| `adr/0003-pure-domain-rules.md` | Testable rules live in `domain`; Android state lives in ViewModels |
| `adr/0004-bottom-reserve.md` | Every scrollable screen reserves space for the floating bar |
