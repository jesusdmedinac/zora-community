# Zora · Brand Identity Guide (`BRAND.md`)

> **Version:** 1.0  
> **Core Thesis:** *Zora was born to give control back to drivers.*  
> **Manifesto:** [`MANIFESTO.md`](MANIFESTO.md) · [`MANIFESTO.es.md`](MANIFESTO.es.md)  
> **Tokens:** [`tokens.css`](tokens.css) · [`tokens.json`](tokens.json) · [`ZoraTokens.kt`](../../src/commonMain/kotlin/com/jesusdmedinac/zora/ui/theme/ZoraTokens.kt)

---

## 1. Brand Essence & Positioning

**Zora** is an open, local-first automotive intelligence copilot built to stand squarely on the driver's side. Modern car ownership is full of black boxes: cryptic warning lights, opaque repair quotes, scattered maintenance histories, and connected-car platforms that harvest driver telemetry.

Zora restores agency through calm, concrete clarity:
- **Driver-first, never alarmist:** Clear facts, exact specifications, and honest next steps—never fear-mongering or pushy upsells.
- **Local-first & inspectable:** Vehicle records and copilot memory belong to the driver, stored on-device and purgeable at any time.
- **Calm precision:** Like a well-designed instrument cluster, Zora stays quiet when everything is healthy and lights up only when it genuinely helps.

---

## 2. Dual Symbol Architecture: Brand Mark vs. Character

Zora uses two distinct, complementary visual symbols—each with a strict role so the institutional brand and the living in-app copilot never blur together.

| Layer | Symbol | File / Source | Where It Lives | Surface Rule |
| :--- | :--- | :--- | :--- | :--- |
| **Brand Mark** | 4-Triangle Origami Ignition Emblem (Core Spectrum gradient) | [`assets/zora-mark.svg`](assets/zora-mark.svg), [`assets/zora-mark-mono.svg`](assets/zora-mark-mono.svg) | Splash screen, App Icons, Favicons, `/manifesto`, `/about`, decks, social posts | Adapts to both **Dark Titanium** and **Daylight Editorial** surfaces |
| **Living Character** | Two Instrument-Cluster Arcs (`Zora Character`) | [`../design/character/README.md`](../design/character/README.md), `zora-community.pen` (`Zora Character - Component Library`) | Copilot Home hero, Thinking state, Voice Mode, Garage check-ins | **Always on dark stage `#0D0F12`** (wrap in a dark pill/card when displayed on light pages) |

---

## 3. Logo Anatomy, Clearspace & Usage Rules

- **Geometry:** Four right-angled triangles arranged inside a balanced square (`viewBox="0 0 1000 1000"`), separated by crisp negative-space diagonal and horizontal channels that form an abstract **Z** / compass-ignition mark.
- **Gradient:** 5-stop **Core Spectrum** (`#8A4DFF` → `#A732FD` → `#CD00EC` → `#E200C1` → `#ED158A`).
- **Monochrome variant:** [`assets/zora-mark-mono.svg`](assets/zora-mark-mono.svg) uses `fill="currentColor"` for footers, single-ink print, and subtle watermarks.
- **Clearspace:** Maintain at least **25% of the mark's width** free on all four sides.
- **Minimum sizes:** `16px` for favicons/monochrome UI glyphs; `24px` for full-gradient mark.
- **Forbidden uses:**
  - Never stretch, rotate, or skew the 4 triangles independently.
  - Never add drop shadows, outer strokes, or solid boxes behind the negative-space channels.
  - Never replace the Brand Mark with the `Zora Character` arcs on app icons or legal/institutional headers.

---

## 4. Dual Theme System (Automatic OS Detection + WCAG AA)

Zora supports **both Dark Titanium (default) and Daylight Editorial** surfaces, automatically respecting the user's operating system preference (`prefers-color-scheme`) while allowing explicit `[data-theme="dark"]` / `[data-theme="light"]` overrides.

### 4.1 Dark Titanium (Primary App & Night Cabin Mode)

| Role | Token (`tokens.css`) | Hex | Contrast vs. `#0D0E11` | Contrast vs. `#1B1B1F` | WCAG Rule |
| :--- | :--- | :--- | :---: | :---: | :--- |
| Canvas | `--zora-canvas` | `#0D0E11` | — | — | 60% base surface |
| Surface | `--zora-surface` | `#12151C` | — | — | Navigation / sheets |
| Card | `--zora-surface-container` | `#1B1B1F` | — | — | 25% tonal containers |
| Elevated Card | `--zora-surface-container-high` | `#25262B` | — | — | Inputs, chips, bars |
| Primary Text | `--zora-on-surface` | `#E3E2E6` | **14.97:1** | **13.32:1** | AAA — all headlines & body |
| Secondary Text | `--zora-on-surface-variant` | `#A3AAC4` | **8.37:1** | **7.44:1** | AAA — metadata & subtitles |
| Muted / Outline | `--zora-outline` | `#958DA1` | **6.07:1** | **5.40:1** | AA+ — borders & labels |
| Primary Accent Text | `--zora-primary` | `#D1BCFF` | **11.35:1** | **10.10:1** | AAA — links & active text |
| Primary CTA Fill | `--zora-primary-container` | `#894CFF` | 4.17:1 | 3.71:1 | Use `#FFFFFF` label (**4.62:1** AA); never use `#EADDFF` (3.59:1) |
| Character Idle / Cyan | `--zora-accent-cyan` | `#4FE3F2` | **12.50:1** | **11.12:1** | AAA — instrument accents |
| Tertiary Accent Text | `--zora-tertiary` | `#FFB0CB` | **11.33:1** | **10.08:1** | AAA — Pro / radar labels |
| Tertiary Fill | `--zora-tertiary-container` | `#EC168A` | 4.64:1 | 4.13:1 | Large/bold text (`>= 19px bold`) or icon badges only |
| Success | `--zora-status-success` | `#10B981` | **7.61:1** | **6.77:1** | AAA — `DIRECT FIT`, `VAULT OK` |
| Warning | `--zora-status-warning` | `#F59E0B` | **8.99:1** | **7.99:1** | AAA — maintenance reminders |
| Error | `--zora-status-error` | `#EF4444` | **5.13:1** | **4.56:1** | AA — safety-critical faults |

### 4.2 Daylight Editorial (System Light Mode & Long-Form Reading)

| Role | Token (`tokens.css`) | Hex | Contrast vs. `#F6F7FB` | Contrast vs. `#FFFFFF` | WCAG Rule |
| :--- | :--- | :--- | :---: | :---: | :--- |
| Canvas | `--zora-canvas` | `#F6F7FB` | — | — | Cool titanium paper |
| Surface / Card | `--zora-surface` | `#FFFFFF` | — | — | Crisp elevated cards |
| Soft Container | `--zora-surface-container-low` | `#EEF0F6` | — | — | Callouts & subtle bands |
| Primary Text | `--zora-on-surface` | `#12151C` | **17.06:1** | **18.26:1** | AAA — headlines & body |
| Secondary Text | `--zora-on-surface-variant` | `#475066` | **7.52:1** | **8.05:1** | AAA — captions & quotes |
| Primary Link / Accent | `--zora-primary` | `#5B21B6` | **8.39:1** | **8.98:1** | AAA — links & headings |
| Primary CTA Fill | `--zora-primary-container` | `#6D28D9` | **6.64:1** | **7.10:1** | AAA with `#FFFFFF` text |
| Tertiary Accent | `--zora-tertiary` | `#B30D66` | **6.20:1** | **6.63:1** | AA+ with `#FFFFFF` text |
| Technical Cyan Text | `--zora-accent-cyan` | `#0E7490` | **5.00:1** | **5.36:1** | AA — telemetry badges |
| Success / Warning / Error | `--zora-status-*` | `#047857` / `#B45309` / `#B91C1C` | **5.12 / 4.69 / 6.04:1** | **5.48 / 5.02 / 6.47:1** | All AA verified |

### 4.3 Color Proportion Rule (`60 / 25 / 15`)
- **60% Neutral Canvas:** `#0D0E11` (Dark) or `#F6F7FB` (Light).
- **25% Tonal Surfaces:** Stacked containers without harsh 1px gridlines.
- **15% Ignition & Status Accents:** Core Spectrum gradient, electric violet, cyan, and semantic status badges.

---

## 5. Typography Scale

| Role | Font Family | Weight | Size | Line Height | Usage |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Display** | `Manrope` | 800 (ExtraBold) | `clamp(2.25rem, 4.5vw, 3.5rem)` | `1.08` | Manifesto & landing hero titles |
| **Heading 1** | `Manrope` | 700 (Bold) | `clamp(1.75rem, 3vw, 2.5rem)` | `1.15` | Page & section headers |
| **Heading 2** | `Manrope` | 600 (SemiBold) | `clamp(1.375rem, 2.2vw, 1.75rem)` | `1.25` | Principle titles & card groups |
| **Lead** | `Inter` | 400 (Regular) | `18px` | `1.60` | Opening manifesto paragraphs |
| **Body** | `Inter` | 400 (Regular) | `15px` | `1.55` | Chat messages, docs, UI copy |
| **Caption** | `Inter` | 500 (Medium) | `13px` | `1.45` | Metadata, timestamps, hints |
| **Eyebrow / Badge** | `JetBrains Mono` | 600 (SemiBold) | `12px` | `1.20` | Two-word semantic badges (`LOCAL-FIRST`, `DIRECT FIT`, `VAULT OK`), VINs, OEM codes |

---

## 6. Graphic System & Motion

- **Tonal Stacking over Borders:** Prefer subtle surface elevation steps over heavy outlines. When borders are needed, use ghost borders (`--zora-outline-variant` at `25–35%` opacity).
- **Two-Word Semantic Badges:** Always prefer concrete 2-word badges (`DIRECT FIT`, `HIGH PRIORITY`, `LOCAL-FIRST`, `VAULT OK`) over artificial confidence percentages.
- **Zero Technical Jargon in End-User UI:** Never expose internal developer terms (`SQLDelight`, `KMP`, `LiteRT-LM`, `QAT`, `INT4`, `Wasm`) to drivers.
- **Motion Signature:** Fast, damped instrument-cluster curves (`cubic-bezier(0.16, 1, 0.3, 1)`), inspired by tachometer needles settling smoothly on ignition. Never bounce playfully or flash alarmingly.
