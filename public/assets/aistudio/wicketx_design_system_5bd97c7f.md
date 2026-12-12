---
name: "WicketX — Floodlit Broadcast"
description: "High-contrast dark-mode cricket platform design system built on deep navy grounds, pitch-black cards, and electric neon green live accents."
---

## Overview

WicketX is a modern, high-precision cricket ecosystem built for fans, players, scorers, and tournament organizers. The interface evokes a **Floodlit Stadium Broadcast** aesthetic: deep midnight-navy grounds eliminate glare during long match sessions, pitch-black cards anchor live scoreboards, and electric neon green signals active play, boundaries, and primary actions.

The design system prioritizes scannability under pressure—tabular numerals for runs, overs, and run rates, crisp tonal separation between live and completed fixtures, and restrained, high-contrast typography.

## Colors

The palette preserves WicketX's core brand colors—**Dark Navy** (`#0B1220`) as the canvas ground, **Pitch Black** (`#101827`) for primary card surfaces, **Neon Green** (`#22C55E`) for active states and primary CTAs, **White** (`#FFFFFF`) for primary text, and **Slate Gray** (`#9CA3AF`) for secondary metadata—supported by tonal surface steps and semantic status tokens.

- **Dark Navy & Pitch Black (`surface`, `surface-container-low`):** Deep, cool-toned neutrals that prevent halation while establishing clear card hierarchy without heavy borders.
- **Neon Green (`primary`, `neon-green`):** Reserved for live match indicators, active navigation states, primary CTAs, and key momentum metrics. Paired with deep forest ink (`on-primary: "#002109"`) to exceed WCAG AA contrast.
- **Live & Status Accents (`live`, `warning`, `error`):** Used strictly for live-broadcast badges, match alerts, and error states—never decoratively.

```yaml
colors:
  dark-navy: "#0B1220"
  pitch-black: "#101827"
  neon-green: "#22C55E"
  primary: "#22C55E"
  on-primary: "#002109"
  primary-container: "#003915"
  on-primary-container: "#6BFF8F"
  secondary: "#4AE176"
  on-secondary: "#002109"
  surface: "#0B1220"
  surface-container-low: "#101827"
  surface-container: "#151B2A"
  surface-container-high: "#20283A"
  surface-container-highest: "#293041"
  on-surface: "#FFFFFF"
  on-surface-variant: "#9CA3AF"
  outline: "#404757"
  outline-variant: "#2A3040"
  live: "#B91A24"
  on-live: "#FFFFFF"
  live-dot: "#FF5451"
  warning: "#EE9800"
  on-warning: "#2A1700"
  error: "#BA1A1A"
  on-error: "#FFFFFF"
```

## Typography

WicketX pairs **Afacad Flux** for sharp, athletic headlines and match titles with **Instrument Sans** for clean UI labels and news copy. **Spline Sans Mono** handles all live scores, overs, strike rates, and run rates with strict `tabular-nums` alignment.

Every display and headline token larger than `32px` includes a `-mobile` counterpart for phone viewports (`390px`).

```yaml
typography:
  display-lg:
    fontFamily: "Afacad Flux"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Afacad Flux"
    fontSize: 30px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Afacad Flux"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Afacad Flux"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: -0.1px
  title-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 21px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 17px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 13px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.4px
  score-lg:
    fontFamily: "Spline Sans Mono"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.3px
  score-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: -0.2px
  score-sm:
    fontFamily: "Spline Sans Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile screens (`390px`) use a single-column fluid layout with `16px` horizontal page margins and `12px`–`16px` vertical rhythm between cards. Horizontal carousels (for featured live matches and tournament pills) bleed to the viewport edges with `16px` start/end padding. Desktop views (`1280px`) expand into a `1200px` max-width 12-column grid with `24px` gutters.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 28px
  page-margin: 16px
```

## Elevation & Depth

Hierarchy relies on **tonal surface layering** paired with subtle `1px` ghost borders (`outline-variant` at `#2A3040`) rather than heavy drop shadows.

- **Base Canvas:** `surface` (`#0B1220`)
- **Primary Cards & Bottom Navigation:** `surface-container-low` (`#101827`) with `1px` `outline-variant` border
- **Featured Match & Elevated Interactive Cards:** `surface-container` (`#151B2A`) or `surface-container-high` (`#20283A`)
- **No Blur / No Neon Glow Blobs:** Keep surfaces crisp and solid; reserve `backdrop-blur` strictly for sticky top/bottom navigation bars if needed, and never place decorative neon glow blobs behind cards.

## Shapes

Corners are athletic and structured—rounded enough to feel modern on mobile, tight enough to keep scorecards dense and purposeful. Nested elements step their radius down by `4px` relative to their parent container.

```yaml
rounded:
  sm: 6px
  DEFAULT: 10px
  md: 12px
  lg: 16px
  xl: 20px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp and immediate, matching the pace of live ball-by-ball updates. Interactive taps respond within `100ms`; tab switches and sheet entrances decelerate smoothly. Honour `prefers-reduced-motion` and animate only `transform`, `opacity`, and color.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Sharp, authoritative, and immediate—like a world-class cricket broadcast graphic. Avoid hype buzzwords ("Reimagine", "Elevate", "Seamless").
- **Capitalisation:** Sentence case for section headings, news headlines, and button labels (`View full scorecard`, `Follow`). Uppercase (`label-sm`) only for short status tags (`LIVE`, `UPCOMING`, `FINAL`, `T20I`, `ODI`).
- **Cricket Notation:** Standard international cricket shorthand (`184/4`, `17.3 ov`, `CRR 10.51`, `RRR 11.20`, `IND need 32 runs in 15 balls`). Always apply `tabular-nums` to all scores, overs, and rates.
- **Empty & Error States:** Concise, single-line message with a clear next action (`No live matches right now. Check upcoming fixtures.`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
