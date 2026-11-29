Build a high-fidelity mobile UI design system and screen set for a two-option recipe app. Deliver Figma-style frames at 390 × 844 (iPhone 14/15 logical size), plus a token sheet. Do not build a catalogue app — this product shows exactly two recipe variants per search and nothing else.

## Product in one paragraph
The user types a dish or craving ("chicken"), optionally adds what is already in the fridge, and gets exactly two recipe cards side by side: one optimised for fewer calories, one optimised for less time. A delta strip between the cards states the trade-off in one line ("+140 kcal · −10 min"). Tapping a card opens the recipe; a "start cooking" action enters a one-step-per-screen cook mode. The two-option loop is the entire product moat, so every screen must serve the decision, not browsing.

## Visual references to match
Study these three before drawing anything. They define the craft level, not the layout:
1. https://cdn.dribbble.com/userupload/49102227/file/46e90ac90da04773c26ba5d0be9e4b5a.jpg?resize=1024x768&vertical=center
   — "Mindora AI": card-on-black, one large high-radius white container, serif greeting, nested bento tiles, iridescent gradient orb, icon stepper.
2. https://cdn.dribbble.com/userupload/4949091/file/original-774dadd8e5b2d311024c73133d87f769.png?resize=1024x768&vertical=center
   — Recipe detail: deep forest green ground, cream bottom sheet, left-aligned ingredient names with right-aligned quantities, circular ingredient photo thumbnails in a pill.
3. https://cdn.dribbble.com/userupload/37282233/file/original-84b486ebe0a903094d63283f360b3dc9.jpg?resize=752x564&vertical=center
   — Editorial dark: near-black ground, edge-to-edge hero blending into the background, centred high-contrast serif title, pill CTA, generous negative space.

Take structure from 1, the cream sheet and ingredient rows from 2, and the pill CTA and dark editorial calm from 3. Do not copy any single one wholesale.

## Design tokens — use exactly these
:root {
  --surface-decide:         #F6F1E7;
  --surface-decide-card:    #FFFFFF;
  --surface-detail:         #1E3A2F;
  --surface-detail-raised:  #2C4E3E;
  --surface-sheet:          #F3EDE2;
  --surface-cook:           #0D0D0D;
  --surface-cook-raised:    #2B2B2B;
  --text-primary:           #2B2724;
  --text-secondary:         #736B5F;
  --text-on-dark:           #F3EDE2;
  --text-on-dark-muted:     #9DB3A6;
  --text-cook:              #FFFFFF;
  --text-cook-muted:        #B3B3B3;
  --text-on-sheet-muted:    #6B6459;
  --border-hairline:        #E6DFD2;
  --border-on-dark:         rgba(243, 237, 226, 0.14);
  --border-cook:            #3A3A3A;
  --border-width:           0.5px;
  --accent-ochre:           #D9A441;
  --accent-crimson:         #A8324A;
  --accent-blue:            #2F4B8F;
  --accent-pale:            #EFE3B0;
  --accent-gradient:        linear-gradient(100deg, #D9A441 0%, #A8324A 38%, #2F4B8F 72%, #EFE3B0 100%);
  --success:                #3F7D5A;
  --warning:                #C08A2E;
  --danger:                 #A8324A;
  --space-1: 4px;  --space-2: 8px;  --space-3: 12px; --space-4: 16px;
  --space-5: 20px; --space-6: 24px; --space-8: 32px; --space-10: 40px;
  --space-14: 56px; --space-18: 72px;
  --gutter: 20px; --card-gap: 12px;
  --radius-screen: 28px; --radius-card: 20px; --radius-inner: 12px; --radius-chip: 999px;
  --font-serif: "Fraunces", "Playfair Display", Georgia, serif;
  --font-sans:  "Inter", -apple-system, "Segoe UI", sans-serif;
  --fs-display: 28px; --lh-display: 32px;
  --fs-title:   22px; --lh-title:   28px;
  --fs-section: 13px; --lh-section: 18px;
  --fs-body:    15px; --lh-body:    22px;
  --fs-card:    13px; --lh-card:    17px;
  --fs-meta:    11px; --lh-meta:    14px;
  --fs-num:     12px; --lh-num:     16px;
  --ease-out: cubic-bezier(0.22, 1, 0.36, 1);
  --dur-mode: 220ms; --dur-press: 160ms;
  --shadow-sheet: 0 -8px 32px rgba(43, 39, 36, 0.10);
}

Token rules you must respect:
- Radii scale with element size. Never use 40px on a card. Screen 28, card 20, nested 12.
- Serif is scoped to exactly two roles: the pair header and the recipe title. Everything inside a card is sans.
- Section labels are 13px, weight 500, uppercase, letter-spacing 0.06em.
- All calorie and minute figures use font-variant-numeric: tabular-nums so columns align across the two cards.
- Light mode uses 0.5px hairline borders, not shadows. The cream sheet is the only elevated surface in the app.
- The iridescent gradient is reserved for one element only: the "show me two more" button. Nowhere else.

## Mode system
Three modes, each with its own ground. The transition between them is the app's signature.
- Decide — surface-decide, light, flat, equal-weight cards.
- Detail — surface-detail with a surface-sheet bottom sheet.
- Cook — surface-cook, near-black, one step per screen, oversized type.

## Screens to produce

### 1. Onboarding — 6 frames
a. Welcome: serif headline, one line of promise, single pill CTA.
b. Calorie ceiling: horizontal slider, 300–900 kcal, live value in tabular nums.
c. Time ceiling: same pattern, 10–60 min.
d. Diet and allergies: multi-select chips, hairline borders, selected state uses --text-primary fill.
e. Household size: 1–6 segmented control, affects portion scaling.
f. Reveal: a real pair of cards shown as the payoff, before any account is requested.
Also produce the progress indicator used across a–e: 5 dots, 6px, current dot filled --text-primary, rest --border-hairline.

### 2. Decide + results — 3 states, one screen
Query bar pinned at top, cards scroll beneath it. Never navigate away to see results.

> **Implementation amendment.** The build ships two destinations: **Home** (the question plus the
> fridge field, typed or spoken) and **"Here's tonight"** (the two cards, regenerate and paywall).
> Submitting on Home opens Results; back returns to Home for another craving. The pinned query bar
> and suggested pairs are gone, because the question is now its own screen.
- Empty: query bar plus two suggested pairs as compact rows.
- Loading: two skeleton cards at final dimensions. No spinner anywhere in the app.
- Filled: pair header in serif ("lighter or faster"), two equal-width cards at --card-gap, delta strip in the gutter between them, "show me two more" pill with --accent-gradient below.
Card anatomy, top to bottom: 16:10 image well (flat --border-hairline fill, no photo), variant tag (LOW CAL / QUICK, 11px uppercase), dish name at --fs-card weight 500 over two lines max, calorie figure at --fs-num weight 500, time at --fs-meta, hairline divider, one-line differentiator ("grilled, no oil").
Also produce the ingredient chip row directly under the query bar, labelled "anything in the fridge?", chips with --radius-chip, plus an add affordance. This is a field, not a screen — do not draw a pantry.

### 3. Recipe detail — 2 frames
a. Hero-led: 40% height image well, back chevron and save icon in 0.5px hairline circles, serif title, meta row (kcal · min · servings), cream sheet rising from 60% with --shadow-sheet.
b. Sheet expanded: ingredient rows with name left and quantity right, hairline dividers between rows, then a numbered method list, then a full-width pill "Start cooking".
Ingredient rows must use the left/right alignment from reference 2. Include one row in "checked off" state.

### 4. Cook mode — 2 frames
a. Step view: 3-dot stepper at top (current filled --text-cook, rest --border-cook), "Step 2 of 5" at --fs-meta, step instruction at 16px/500 in --text-cook over three lines max, timer pill at --surface-cook-raised with a running state.
b. Timer running: same frame with the pill showing a countdown in tabular nums and a progress ring at 0.5px stroke.
No navigation chrome in cook mode. Exit is a single hairline chevron.

### 5. Settings — 1 frame
Grouped rows on --surface-decide: diet, allergies, household size, units, account, restore purchases. Hairline dividers, no cards.

> **Implementation amendment.** This screen ships as **Profile**, reachable from Home. It edits
> every onboarding answer — diet, household size, calorie ceiling, time ceiling and the dinner
> nudge — so the questionnaire is first-run only.

### 6. Paywall — modal, 1 frame
Overlays the results screen after the third free pair. The two cards must remain visible and dimmed behind it, and it must be dismissible. Do not draw it as a full screen.

## Component inventory to deliver as a separate sheet
Query bar, ingredient chip, variant tag, recipe card, delta strip, gradient pill button, secondary pill button, hairline icon button, ingredient row, method step row, stepper dot, timer pill, slider, segmented control, settings row, skeleton card.

## Hard constraints
- No photography. Every image well is a flat --border-hairline or --surface-detail-raised rectangle with a centred 11px label naming the dish. The app generates recipes on demand and cannot pre-shoot them.
- No pantry screen, no grocery list, no saved-recipes screen, no history screen. Those are post-launch.
- No bottom tab bar. Five destinations do not need one; navigation is forward-only plus a settings leaf.
- No glassmorphism, no drop shadows on cards, no gradients outside the single regeneration button.
- No chatbot UI, no orb. The AI is invisible. Voice is one labelled "Speak" affordance on Home, backed by on-device speech recognition; it is not a conversational surface and appears nowhere else.
- Two cards must be exactly equal in width and visual weight. Neither may read as the recommended one.

## Deliverables
1. Token sheet frame with every colour, spacing step, radius, and type role rendered as swatches and specimens.
2. All 15 frames above, named by screen and state.
3. Component sheet with each component in default, pressed, and disabled states.
4. A short notes frame listing every place you departed from the three references and why.

## Acceptance criteria
Check before you finish: no card uses a radius above 20px; no serif appears inside a card; every numeric column aligns across both cards; the paywall leaves the results visible behind it; the gradient appears on exactly one element in the whole file; and the decide screen reads correctly with all image wells empty.

---

## Implementation tokens (added during the build)

These values were missing from the sheet above and are now part of the token set. They live in
`core/designsystem/src/commonMain/kotlin/app/forkluck/core/designsystem/token/` and
`core/designsystem/src/commonMain/kotlin/app/forkluck/core/designsystem/theme/`. No composable may
use a raw dp, sp or colour for these decisions.

### Component sizing

| Token | Value | Used by |
| --- | --- | --- |
| `minTouchTarget` | 48px | every interactive element |
| `controlHeight` | 52px | buttons in Decide and Detail |
| `controlHeightCook` | 64px | buttons in Cook mode (oversized targets) |
| `chipHeight` | 32px | ingredient-chip visual pill (touch target stays 48px) |
| `borderWidth` | 0.5px | every hairline border |
| `imageWellAspectRatio` | 16:10 | every `ImageWell` |
| disabled container | action fill at 12% | `PrimaryButton` disabled |
| disabled content | foreground at 38% | any disabled control |

### Action and component colours (derived from the palette above)

| Mode | primary fill / ink | secondary ink | chip selected | metric pill |
| --- | --- | --- | --- | --- |
| Decide | `--text-primary` / `--surface-decide` | `--text-primary` | `--text-primary` fill, `--surface-decide` text | `--surface-decide-card`, hairline border |
| Detail | `--surface-sheet` / `--surface-detail` | `--text-on-dark` | `--surface-sheet` fill, `--surface-detail` text | `--surface-detail-raised` |
| Cook | `--text-cook` / `--surface-cook` | `--text-cook` | `--text-cook` fill, `--surface-cook` text | `--surface-cook-raised` |

Image wells are filled flat, never empty white: `--border-hairline` on Decide,
`--surface-detail-raised` on Detail, `--surface-cook-raised` on Cook, each with a 0.5px border and a
centred 11px caption.

### Type additions

| Role | Value |
| --- | --- |
| button label | 15px / 20px, weight 500, Inter |
| serif display | Fraunces 400, 28px / 32px |
| serif title | Fraunces 500, 22px / 28px |
| section label | Inter 500, 13px / 18px, 0.06em; callers uppercase the string |

### Bundled fonts

- Fraunces 400/500 and Inter 400/500/600, SIL Open Font License. Licence files live in
  `core/designsystem/licenses/`; the shipped files are the Google Fonts latin subsets.
- Android: `core/designsystem/src/androidMain/res/font/*.ttf`, loaded by resource id.
- iOS: `iosApp/iosApp/Fonts/*.ttf`, copied into the app bundle and loaded as bytes through Skia, and
  also registered through `UIAppFonts`.
- No other family may be introduced, and serif still never appears inside a card.

### App icon

- Mark: the four-leaf clover line glyph from `logo.jpeg`, inked in `--text-primary` on
  `--surface-decide`. No gradient, no shadow, no photography.
- Android: adaptive icon with the glyph inside the 66/108 safe zone, plus a monochrome layer.
- iOS: one 1024px opaque asset (the App Store rejects alpha in the marketing icon).

### Onboarding additions

| Token | Value | Used by |
| --- | --- | --- |
| `progressDotSize` | 6px | the five progress dots on frames a–e |
| dot gap | `--space-2` | between progress dots |
| slider value | 28px / 32px, weight 500, Inter, tabular numerals | calorie and time ceilings |
| `durationHeroMillis` | 768ms | Welcome illustration reveal |
| `heroStaggerMillis` | 80ms | card → scene → steam |
| `heroTitleDelayMillis` | 360ms | Welcome title reveal |

- **Welcome hero.** Frame (a) carries a recolored unDraw illustration (Katerina Limpitsouni,
  undraw.co) inside one `--radius-screen` card. It is duotone: ink for figures, `--border-hairline`
  and `--surface-sheet` for furniture, `--text-secondary` for skin, and exactly one
  `--accent-ochre` shape. The card fades/scales in over 220ms, the scene rises 24px over 768ms, and
  three hairline steam curls rise and fade; everything then rests. The serif title fades and rises
  12px after 360ms, and a 64px hairline draws under it. Play once, never loop, no gradient, no
  photography. The illustration ships as a Compose `ImageVector`, not an SVG file: Compose
  Multiplatform's Android actual throws on SVG decoding.
- The household segmented control uses `controlHeight`, `--radius-inner` and a 0.5px hairline; the
  selected cell takes the same ink fill as a selected chip.
- **Amendment to frame (f).** After the reveal's primary action, the same frame asks for the
  dinner-time nudge ("We'll only nudge you at dinner time"). No seventh frame is added, no account
  is requested, and declining is a first-class choice.
- The reveal renders the real pair with the same `RecipeVariantCard` used by the Decide results, so
  the payoff and the product are visually identical.
- Onboarding has no skip and no back chrome; it is forward-only and five dots wide, as the sheet
  specifies.

### Home and Results additions

| Token | Value | Used by |
| --- | --- | --- |
| `skeletonBarHeight` | 10px | the two loading skeleton cards |
| gradient rim | `--space-1` (4px) | the gradient is a rim around an ink capsule; the label sits on ink at 12.7:1 |
| `--radius-chip` | 999px | ingredient chips stay pills; the question field uses `--radius-inner` |

- **Home** is the post-onboarding landing: a "FORKLUCK" section label with a Profile text action, the
  serif question "What do you want to eat today?", one supporting line, a bordered question field
  with "Speak" (on-device speech) and "Show me two", then the fridge field.
- The question field is the only place voice appears. "Speak" becomes "Listening…" and a second tap
  stops; partial transcripts replace the field text. Denied or unavailable states explain themselves
  inline instead of failing silently.
- The fridge field keeps the "anything in the fridge?" label, chips and the inline "+ Add".
- **Results** is "Here's tonight": a hairline back chevron, the serif title, the craving in the meta
  type at `--text-secondary`, then the pair: the serif "lighter or faster" header, two equal cards
  at `--card-gap`, the delta strip, and the single gradient "Show me two more" pill.
- The delta strip is centred directly under the pair, in the card-gap column, as tabular text
  ("+140 kcal · −10 min"), read from the faster card relative to the lighter one.
- The regeneration pill is the only gradient in the app and always reads "Show me two more".
  Because cream on the raw gradient fails 4.5:1 on the ochre and pale stops, the gradient is a 4px
  rim around an ink capsule; the 100deg angle is approximated horizontally for a pill this wide.
- Cards stay side by side at `--card-gap` at every width. DESIGN.md fixes equal visual weight, so no
  narrow-width stacking variant is shipped.
- Onboarding answers and the completed flag are persisted as JSON over `SharedPreferences`
  (Android) and `NSUserDefaults` (iOS), so the questionnaire is shown on first launch only; Profile
  edits the same store later.

### Detail additions

| Token | Value | Used by |
| --- | --- | --- |
| `iconButtonSize` | 40px | the hairline circular back button (48dp touch target) |
| `sheetShadowElevation` | 8px | the cream sheet, the only elevated surface |
| `--surface-sheet` text | `--text-primary` (`--text-on-sheet-muted` for secondary) | everything inside the sheet |
| sheet action pill | `--text-primary` fill, `--surface-sheet` label | "Start cooking" on the sheet |
| collapsed sheet | 40% of screen height (rises from 60%) | frame (a) |
| expanded sheet | 86% of screen height, 220ms ease-out | frame (b) |

- The sheet's ink-on-cream text and action colours are separate tokens (`sheetTextPrimary`,
  `sheetTextMuted`, `sheetBorder`, `sheetActionBackground`, `sheetActionForeground`) because the
  Detail ground is dark while the sheet is light.
- The save icon in the mock is **omitted**: favourites are out of scope for this build, and a
  non-functional control would be a placeholder. The back chevron remains.
- The expanded sheet adds a "WHY THIS ONE" block (rationale plus differentiator) so the task's
  explanation frame is covered without a third state.
- The sheet is toggled by a labelled Open/Close action rather than a drag handle; there is no
  invented gesture.
- Ingredient rows keep the reference alignment: name left, quantity right, 0.5px hairline between
  rows. The "checked off" row in the mock is a design state; ticking ingredients off is the cook-mode
  checklist, not a detail interaction.

### Cook additions

| Token | Value | Used by |
| --- | --- | --- |
| `step` type | Inter 500, 16px / 24px | the step instruction, capped at three lines |
| stepper | one 6px dot per step | the current dot fills with `--text-cook` |
| `timerRingSize` | 44px | countdown ring |
| `timerRingStroke` | 0.5px | countdown ring stroke |
| `--scrim` | `#0D0D0D` at 60% | checklist and exit-confirmation overlays |
| checklist panel | 72% of screen height | ingredient checklist |
| control height | 64px | Previous / Next / Keep cooking / Exit |

- **Timers are implemented** for steps that declare a duration: the pill shows a countdown in tabular
  numerals inside a 0.5px ring, and tapping starts, pauses, or restarts it. This follows the sheet's
  frames (a) and (b); the phase brief's static-label rule is overridden by the sheet's precedence.
  Steps without a duration show no pill at all.
- The stepper draws one dot per step. The mock's three dots describe its three-step recipe, not a
  fixed cap.
- The ingredients checklist is the brief's second cook frame: a bottom overlay with tappable rows,
  opened by a single text action in the step header. It is a tool, not navigation chrome; the exit
  chevron remains the only chrome.
- Exiting through the chevron or the system back gesture asks "Leave cook mode?" first. Finishing the
  last step exits directly because it is deliberate. The screen stays awake while cook mode is
  composed ("`KeepScreenOnEffect`").

### Profile additions

- Profile is one leaf frame on `--surface-decide`: the serif title "Profile", the hairline back
  chevron, and four label groups — PREFERENCES, SUBSCRIPTION, ACCOUNT, ABOUT — separated by 0.5px
  hairlines. No cards, no shadows, rows at the 48dp touch minimum.
- Diet and allergies are one editable preference set (the domain model has a single enum), edited as
  chips inside a bottom-sheet modal. Household size uses the same sheet pattern with the segmented
  control. Calorie and time ceilings reuse the onboarding sliders in a sheet (10 kcal and 5 min
  steps). The dinner nudge asks for the notification permission when switched on.
- Every row writes straight to `PreferencesRepository`, so onboarding and Profile share one source
  of truth; that store is persistent, so answers survive process death and the questionnaire is
  first-run only. Sheets are dismissed by Done or the scrim; there is no drag handle.
- The **units** row from the mock is **omitted**: nothing converts units yet, so the control would
  change nothing. It returns with the portion scaler.
- Subscription status, Manage subscription and Restore purchases are rows wired to
  `:core:subscriptions`' `PurchaseService`. This build ships the explicit
  `UnavailablePurchaseService` (status Free, both actions report Unavailable with an inline note);
  Phase 10 swaps the service and this screen does not change.
- Privacy policy opens the external browser; the URL is a build-time placeholder marked TODO in
  `ProfileScreen.kt`.
- Sign out asks once, then clears the local session. There is no account-deletion flow in this build;
  a marked TODO sits above the ACCOUNT group.
- Version comes from the entry points (Android `BuildConfig.VERSION_NAME`, iOS
  `CFBundleShortVersionString`), never from a constant in shared code.

### Paywall and Pro gating

- Both paywalls are the same bottom-sheet modal over Results: scrim over the results, cream card
  rising from the bottom, cards still visible behind the dim. Dismissible by "Not now", the scrim,
  or the system back gesture. Never a full screen, never a new destination.
- Soft paywall: raised once after the third successful explicit search. Hard paywall: raised when a
  fourth re-query is attempted in one UTC day. The core loop is never gated — the first pair for any
  craving is always free, and dismissing the paywall returns to the pair untouched.
- Free tier: three "Show me two more" re-queries per UTC day. Pro: unlimited. The daily counter
  lives in memory with the single app-scoped `SubscriptionViewModel` until persistence lands; it
  resets on process restart.
- The price/period line comes from the RevenueCat offering (`priceString` + package period). When
  no store is configured the line reads "Store pricing unavailable" and the purchase action is
  disabled; restore and dismissal stay available.
- Entitlement identifier is `pro`. Android uses RevenueCat's KMP SDK behind the `expect/actual`
  `createPurchaseService`; iOS currently answers Unavailable until the RevenueCat iOS pod is added
  (the contract and paywall are ready).

### Accessibility pass

- Every interactive element is at least 48dp. The 40px hairline icon button and the 32px ingredient
  chip render smaller visuals inside a 48dp click/select layer (the click layer is outside the
  visual, not merely layout padding). Checklist rows, settings rows, cards, timer pill and
  regeneration pill all meet the minimum.
- Clickable rows and cards merge their descendants so TalkBack announces one label per target
  ("Lemon herb chicken, LOW CAL, 412 kcal…"). The timer announces "Timer, 5:43 remaining". Sheets and
  overlays set a pane title (Ingredients, Leave cook mode, Forkluck Pro, dietary preferences, …);
  the scrim is a semantics-free sibling so no nameless button is focusable. Dismissal always has a
  labelled action.
- Dynamic type: onboarding and cook mode pin their actions and scroll their content; the paywall and
  settings sheets cap their height and scroll; the cook step lifts its three-line cap when the font
  scale passes 1.15. Nothing is clipped at large accessibility sizes.
- Contrast, measured with WCAG 2.1: `--text-secondary` was darkened from `#8A8175` (3.41:1 on bone)
  to `#736B5F` (4.67:1 on bone, 5.25:1 on card, 4.51:1 on sheet). Image-well captions now use
  `--text-primary` (3.97:1 before, 11:1+ after). All body and label pairs clear 4.5:1: Decide ink
  13.15, Detail cream on forest 10.59, Detail muted 5.54, sheet muted 5.02, Cook white 19.44, Cook
  muted 9.27. Non-text hairlines are decorative, not state carriers.
- The regeneration gradient is unchanged as a token; only its label treatment changed (see Decide
  additions), because the raw ramp cannot carry text at 4.5:1 across all four stops.
