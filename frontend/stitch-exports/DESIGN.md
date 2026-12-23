---
name: "CampusCare Design System"
description: "Enterprise-grade university grievance management SaaS design system combining Linear-grade precision, Stripe-level clarity, and institutional trust."
---

## Overview

CampusCare is an enterprise-grade university grievance management platform designed for students, faculty, and campus administrators. The visual language balances institutional authority with modern SaaS clarity—drawing inspiration from Linear, Stripe Dashboard, Vercel, and Zendesk.

The interface prioritizes scannability, high-contrast legibility, and calm confidence. Clean white surfaces sit on a cool slate-tinted canvas (`#F7F9FC`), anchored by a deep navy (`#101828`) for brand authority and a crisp cobalt primary (`#2455E6`) for primary actions. Every view avoids visual clutter: no excessive gradients, no glassmorphism, no decorative blurs, and no emoji icons.

## Colors

The palette preserves CampusCare's exact institutional and semantic color tokens while providing tonal companions for hover states, subtle containers, and accessible text pairings.

- **Primary (`#2455E6`)**: Used for primary CTAs, active navigation indicators, focus rings, and key interactive states.
- **Deep Navy (`#101828`)**: Anchors the brand split-screen panels, footer, and high-authority structural surfaces.
- **Background (`#F7F9FC`) & Surface (`#FFFFFF`)**: Cool-neutral page canvas paired with crisp white cards and form containers.
- **Text (`#172033` / `#667085`)**: High-contrast primary ink paired with slate secondary text for metadata, helper copy, and labels.
- **Borders (`#E4E7EC`)**: Crisp 1px hairline borders that define structure without heavy shadows.
- **Semantic Status (`#16A34A`, `#D97706`, `#DC2626`)**: Reserved strictly for SLA status badges, password strength indicators, form validation, and resolution states.

```yaml
colors:
  primary: "#2455E6"
  on-primary: "#FFFFFF"
  primary-hover: "#1B4FE1"
  primary-container: "#EFEFFF"
  on-primary-container: "#002682"
  deep-navy: "#101828"
  on-deep-navy: "#FFFFFF"
  deep-navy-muted: "#293041"
  deep-navy-subtle: "#BFC6DC"
  background: "#F7F9FC"
  on-background: "#172033"
  surface: "#FFFFFF"
  on-surface: "#172033"
  surface-subtle: "#F7F9FC"
  primary-text: "#172033"
  secondary-text: "#667085"
  border: "#E4E7EC"
  border-strong: "#BDC7DE"
  success: "#16A34A"
  on-success: "#272727"
  success-container: "#C5FFC8"
  on-success-container: "#003914"
  warning: "#D97706"
  on-warning: "#2A2A2A"
  warning-container: "#FFEDE3"
  on-warning-container: "#4D2600"
  danger: "#DC2626"
  on-danger: "#FFFFFF"
  danger-container: "#FFEDEA"
  on-danger-container: "#690005"
```

## Typography

CampusCare pairs **Plus Jakarta Sans** for display and section headings with **Inter** for UI controls, body copy, and dense metadata. Numeric metrics, SLA timers, and college/recovery codes use `tabular-nums` for clean vertical alignment.

All icons across the system are rendered as **clean inline SVGs** (1.5px–1.75px stroke, uniform sizing). Do not load icon fonts and never use emoji icons.

```yaml
typography:
  display-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 56px
    letterSpacing: -0.96px
  display-lg-mobile:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 40px
    letterSpacing: -0.64px
  headline-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.72px
  headline-lg-mobile:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -0.56px
  headline-md:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 32px
    letterSpacing: -0.48px
  title-lg:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: -0.2px
  title-md:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: -0.16px
  body-lg:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 400
    lineHeight: 28px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0px
  label-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.12px
```

## Layout & Spacing

CampusCare uses a strict **8px spacing system** (with a `4px` half-step for micro-adjustments inside compact controls and badges). Desktop layouts target a `1440px` viewport with a `1280px` max-width content container and generous horizontal padding (`32px` on desktop, `16px` on mobile).

- **Landing Page**: Full-width sections alternating between clean `surface` (`#FFFFFF`) and `background` (`#F7F9FC`) bands, separated by `1px` `border` (`#E4E7EC`) hairlines.
- **Auth Pages (Login, Registration, Password Recovery)**: 50/50 split-screen layout on desktop (`lg:grid-cols-2`), pairing a deep navy (`#101828`) institutional brand panel on the left with a centered, crisp white form card on the right over `#F7F9FC`. On mobile, the brand panel collapses into a compact top header above the form card.

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 32px
  2xl: 48px
  3xl: 64px
  section: 80px
```

## Elevation & Depth

Depth is conveyed primarily through **crisp 1px borders (`#E4E7EC`)** and clean surface contrast (`#F7F9FC` canvas vs. `#FFFFFF` cards) rather than heavy drop shadows.

- **Cards & Form Containers**: `1px` solid `#E4E7EC` border with a restrained, subtle shadow (`0 1px 2px rgba(16, 24, 40, 0.04)` or `0 4px 12px rgba(16, 24, 40, 0.05)` for primary auth cards).
- **Sticky Navigation**: Solid `#FFFFFF` background with a `1px` bottom border (`#E4E7EC`). Do not use `backdrop-blur` or translucent glassmorphism.
- **No Excessive Gradients**: Surfaces remain solid and matte.

## Shapes

Corners are crisp and architectural, signaling enterprise reliability without feeling harsh.

```yaml
rounded:
  sm: 6px
  DEFAULT: 8px
  md: 10px
  lg: 12px
  xl: 16px
  full: 9999px
```

## Motion & Micro-interaction

Motion is immediate, restrained, and functional. Interactive controls respond within `120ms`, while accordions and state transitions settle smoothly within `200ms`. Only `transform`, `opacity`, and color properties animate. Honor `prefers-reduced-motion`.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  panel-toggle:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

- **Tone**: Clear, institutional, empathetic, and action-oriented. Avoid marketing buzzwords ("Reimagine", "Seamlessly", "Elevate").
- **Capitalisation**: Title Case for navigation items, primary CTA buttons, and section headings; Sentence case for form labels, helper text, FAQ answers, and status descriptions.
- **Terminology**: Use consistent domain terms across all screens: *Grievance / Complaint*, *Tracking ID* (e.g., `CC-2026-4819`), *College ID* (e.g., `STU-2026-0842`), *SLA* (Service Level Agreement), and *Admin Recovery Code*.
- **Numbers & Timestamps**: Format metrics, SLA durations (`24h`, `48h`, `72h`), and IDs with `tabular-nums`.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Accordion** → `@components/accordion.html` — `accordion-single`, `accordion-group`
- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
