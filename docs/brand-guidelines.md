# Lockleaf — Brand Guidelines

## Name

**Lockleaf** — *lock* + *leaf* (a leaf is a single sheet of paper, the oldest word for a page).
One word, title case in prose, all lowercase allowed in the wordmark only.

**Tagline:** Seal or free any PDF. On your phone, never in the cloud.

## Idea

A PDF password is a modern **wax seal**: whoever breaks it needs the right key.
Lockleaf borrows that ritual. A document is a sheet of paper. Locking it presses a
red wax seal onto it; unlocking breaks the seal and the sheet turns back to plain paper.
The seal is the only strong color in the app, so the state of a file is readable at a glance.

## Voice

| We are | We are not |
|---|---|
| Calm, plain, exact | Alarmist ("Your data is at risk!") |
| Short sentences, verbs first | Jargon ("AES-256 R6 handler") in the main flow |
| Honest about what happens to files | Vague ("magic", "secure-ish") |

- Buttons are verbs: **Seal PDF**, **Break seal**, **Save copy**, **Share**.
- Errors say what happened and what to do: *"That password didn't open it. Check caps lock and try again."*
- Privacy is a fact, not a slogan: *"Files never leave this phone."*

## Color

| Token | Light | Dark | Role |
|---|---|---|---|
| `paper` | `#F3EDE2` | `#16140F` | App background |
| `sheet` | `#FBF8F2` | `#221F18` | Document card / surfaces |
| `ink` | `#1C1A16` | `#EDE6D8` | Primary text |
| `ink-soft` | `#5E584D` | `#A69E8E` | Secondary text, metadata |
| `rule` | `#DDD4C3` | `#38332A` | Hairlines, outlines |
| `wax` | `#B8392A` | `#E0644F` | Sealed state, primary action when sealing |
| `wax-deep` | `#8E2A1F` | `#B8392A` | Pressed / seal shadow |
| `verdigris` | `#2D6E61` | `#6FB3A2` | Open state, success, breaking a seal |

Rules: wax red appears **only** where something is or becomes sealed. Verdigris appears only for
open/unsealed/success. Everything else is paper and ink. Contrast of ink on paper ≥ 12:1;
wax and verdigris text on paper/sheet ≥ 4.5:1 in both themes.

## Typography

- **Display — Fraunces** (variable, SIL OFL 1.1). Soft, slightly wonky old-style serif; used for
  the wordmark, state headlines ("Sealed.", "Open."), and the filename. Weight 600, optical size high.
- **Body — system sans (Roboto / device default).** Buttons, fields, help text.
- **Metadata — system monospace.** File size, page count, encryption details. Small, `ink-soft`.

Scale (sp): 44 display · 28 headline · 20 title · 16 body · 13 label · 12 mono.

## Shape & space

- The **sheet**: a document card with 4dp corners (paper is nearly square-cornered) and a folded
  top-right corner. Everything else uses 16–28dp radii for touch targets.
- The **seal**: a 96dp circle with a slightly irregular rim, wax red, holding a keyhole.
- 8dp spacing grid; generous 24dp page gutters.

## Signature interaction

**Press and hold to seal / break.** Applying or removing a password is a deliberate act, so the
main action is a hold button: a ring fills around it for ~0.8 s like pressing wax, with haptic ticks,
then the seal stamps onto (or cracks off) the sheet. Tapping shows a hint instead of acting.
Accessibility: TalkBack users get a standard double-tap action; the hold is not required.

## Logo

The app icon is the seal: a wax-red disc with an irregular rim and a paper-colored keyhole, on a
paper background. Monochrome variant for themed icons. Never recolor the seal green — green means open.
