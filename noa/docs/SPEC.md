# "נועה" — a relationship organizer (spec shared by every lane)

## 0. What and for whom
The user (a young Israeli man, Hebrew speaker, Android phone + Chrome, uses the LIGHT theme) asked:
"Build me a whole app for my girlfriend, Noa — the app is called נועה. In it I can organise everything that matters
about a partner: what I need to know, what I need to do, places I love, places she loves, places, important dates,
everything you can think of: foods she loves, what she likes less, dates important to her, birthdays, gifts, things
I thought of doing — an app all about the relationship, so I can manage it well. Add whatever you think."

So: a private, single-user app for HIM, about HER and about THEM. Warm, playful, never cheesy-cringe, never
creepy. Hebrew, RTL, addressed to him in masculine ("הוסף", "שלך"), talking about her in feminine ("היא אוהבת").
Her name is configurable (default "נועה"); the app title/brand is "נועה" (if he renames her, the brand follows).

Everything stays on the device (localStorage + IndexedDB for photos). No accounts, no servers, no network calls at
runtime (links to Google Maps / Waze / websites are plain links the user taps). Works offline as an installable PWA.

## 1. Repository layout
Repo: /home/user/claude-rc (branch ccr-5afcbd01-znkh12). The repo root is a different app ("אופק", a finance app) —
DO NOT touch anything outside `noa/`. The app lives in `noa/` (see noa/API.md for the build and file order):
`package.json` (build, test, palette, qa), `scripts/build.mjs` (one shared scope bundle → noa/dist/index.html and
noa/index.html, public/* copied next to both, `NOA_OUT=<file>` for private builds), `scripts/palette-check.mjs`,
`src/*.js`, `src/*.test.js`, `src/ui/*.css`, `public/` (manifest, sw.js, icons), `README.md`, `API.md`, `docs/`.
Served on GitHub Pages at /noa/ (the root is Ofek): relative URLs only, every storage key prefixed `noa-` (never
read/write/clear an `ofek-` key).

Tech: vanilla JS (ES2022), no runtime dependencies. Icons: Lucide (ISC) paths in src/icons.js (dev-time you may
`npm pack lucide-static` into the scratchpad and copy the paths you need). Font: embedded Hebrew font.

## 2. Design
Same family as Ofek 4.2, which the user approved: GLASSMORPHISM with rounded squares; tokens are the only place with
raw colours; blur only on cards, bars, dialogs and sheets; opaque fallbacks; palette via html[data-palette]; light +
dark; contrast-checked. Default theme LIGHT, default palette ורד (rose). Heart brand mark. Small delightful touches
(heart pop on favourite, light confetti on a milestone, gentle micro-motion), all respecting prefers-reduced-motion.
Never childish. Phone first (390×844 and 360×800), then desktop (sidebar) — bottom nav on phone with a central "+".
No horizontal scroll ever. Touch targets ≥ 44px. Text contrast AA on glass in every palette/theme.

## 3. Navigation
Phone tabs: בית · עליה · מקומות · תאריכים · עוד (sheet → מתנות, תוכניות ורעיונות, זיכרונות, שאלות לשיחה, הגדרות,
search, palette). The central "+" opens quick-add: [משהו עליה · מקום · תאריך · רעיון למתנה · משימה / רעיון ·
זיכרון]. Global search across every section.

## 4. Data model (localStorage `noa-data-v1`; `version: 1`) — authoritative definitions in src/model.js
All ids strings, dates ISO `YYYY-MM-DD`. Every list item has `id, created, updated` and optional `starred`, `tags`,
`notes`.
```
profile: { her, me, together|null, herBirthday|null, loveLanguages[], sizes{top,bottom,dress,shoes,ring,bra,notes}, photo }
facts:   [{ id, category (FACT_CATEGORIES), title, details, sentiment love|like|neutral|dislike|never, starred, tags }]
people:  [{ id, name, relation, birthday|null, phone|null, notes, starred }]
places:  [{ id, name, kind (PLACE_KINDS), lovedBy her|me|us|want, area, address, link, rating 0..5, priceLevel 0..3,
            visits[], notes, tags, starred }]
dates:   [{ id, title, kind (DATE_KINDS), date, recurring yearly|none, remindDays[], personId|null, notes }]
gifts:   [{ id, title, status idea|bought|given, occasion, price|null, link, whereToBuy, heardOn|null, givenOn|null,
            reaction 0..5|null, notes, starred }]
plans:   [{ id, title, type task|date|surprise|bucket, due|null, done, doneOn|null, placeId|null, budget|null, notes,
            starred }]
memories:[{ id, date, title, text, placeId|null, photos[photoId], mood|null, starred }]
gestures:{ done: { gestureId: date } },  asked: { questionId: date },  prefs: { notifyHour, holidays, homeHidden }
```
Photos: IndexedDB `noa-photos` via src/photos.js (resize to 1600px + 400px thumb).

## 5. Screens
### בית (foundation — done)
Together-for, next date with big countdown + next few, milestones, reminders, gesture of the day, a starred fact,
gift nudge, on-this-day, counts, setup wizard, demo data.

### עליה (lane A)
Header card (name, photo, age + next-birthday countdown, love-language chips); category grid with icons and counts →
fact lists with sentiment chips and filters (הכול / אוהבת / לא אוהבת / מסומנים); inline quick add per category with
FACT_PLACEHOLDERS; edit/delete with undo; star. "המידות שלה" card. "אנשים שחשובים לה" (relation suggestions,
birthday, tap-to-call / WhatsApp, notes). "שפות אהבה" picker with ordering, explanations, 3 ideas each.

### מתנות (lane A)
Tabs רעיונות · נקנו · ניתנו; form (title, occasion, price ₪, link, where to buy, "היא אמרה ב־", notes); one-tap status
transitions (קניתי → נתתי + reaction hearts); upcoming occasions with linked ideas and a nudge when none is bought;
"never repeat" warning for a similar title already given; history showing what she loved; personalised suggestions
(giftSuggestions) savable as ideas. Quick capture "היא אמרה שהיא רוצה…".

### תוכניות ורעיונות (lane A)
Tabs משימות (due dates, overdue, check off with a micro-animation) · דייטים · הפתעות · רשימת חלומות; "מחולל דייטים"
over DATE_IDEAS with filters (budget, בבית/בחוץ, יום/ערב, עונה, זמן) and "הגרל" (shuffle animation, reduced-motion
safe), "שמירה לתוכניות"; done plans offer "להפוך לזיכרון".

### שאלות לשיחה (lane A)
One big card at a time, level chips (QUESTION_LEVELS + "36 השאלות"), "שאלה אחרת", "שאלנו ✓", progress per level,
"שמירה כעובדה" (fact form prefilled with question.category).

### מקומות (lane B)
Filters היא אוהבת · אני אוהב · שנינו · רוצים לנסות · הכול; kind filter; sort (rating / last visit / name); cards (kind
icon, who loves it, area, stars, ₪–₪₪₪, last visit, tags); place sheet with Google Maps
(https://www.google.com/maps/search/?api=1&query=…) / Waze (https://waze.com/ul?q=…&navigate=yes) / website,
"היינו פה היום" (visit + offer a memory), visits history; "הגרלה: לאן נלך?".

### תאריכים (lane B)
Upcoming (dates.js upcoming with holidays/milestones/people/tasks) grouped השבוע · החודש · בהמשך with countdown chips
and Hebrew date; month calendar (Sunday-first, dots, tap a day); add/edit date (kind, yearly/once, remind days
[0,1,3,7,14,30], linked person); profile dates editable; holidays toggle; "ייצוא ליומן (.ics)" →
buildICS(data,{includeHolidays, alarmHour: prefs.notifyHour ?? 9}) with a short how-to for Google Calendar on
Android — the real reminder mechanism; due reminders shown.

### זיכרונות (lane B)
Timeline newest first grouped by month/year, cards with thumbnails, place, mood, date; memory page with a full-screen
photo viewer (swipe / arrows, back closes); edit with photos; delete with undo; quick-add "זיכרון" with
`<input type=file accept="image/*" multiple>`; on-this-day only if home.js does not already show it.

### Everywhere
Undo after delete/edit; star anything; search deep links via openItem(kind,id); warm empty states with one action;
inline Hebrew validation; natural Hebrew dates ("2 ביוני", "בעוד 3 ימים").

## 6. Built-in content — src/content.js (done): DATE_IDEAS, GESTURES, QUESTIONS, THIRTY_SIX, GIFT_PROMPTS,
LOVE_LANGUAGES, OCCASIONS, RELATIONS, MOODS, FACT_PLACEHOLDERS… See docs/LOGIC-NOTES.md.

## 7. Pure logic — src/dates.js, ics.js, search.js, content.js (done). See docs/LOGIC-NOTES.md.

## 8. Rules for every lane
- Write ONLY the files your lane owns. Commit only your own files with explicit paths (`git add <paths>`; never
  `-A`, `-u` or `.`). Do NOT push (the lead pushes). Commit at stable points so an interruption loses little.
- Commit trailer (exactly):
  Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
  Claude-Session: https://claude.ai/code/session_01Ev18KNoaaKfs9pcvoCEHZw
- Never put a model name in commits or code. Hebrew copy natural (masculine to him, feminine about her). Raw colours
  only in tokens.css. Logical CSS properties. Escape every user string.
- Private builds: `NOA_OUT=<file> node noa/scripts/build.mjs`. Screenshots with Playwright
  (/opt/node22/lib/node_modules/playwright, chromium preinstalled, `--no-sandbox`): phone 390×844 and 360×800,
  desktop 1280×900, light and dark, at least 3 palettes, empty and demo data. LOOK at every screenshot and fix.
- Scratch space: /tmp/claude-0/-home-user-claude-rc/ecb76277-aea0-5b30-9e75-89a1b61da261/scratchpad/noa/<lane>/
  (may be wiped between sessions — keep nothing important only there).

## 9. QA
`cd noa && npm test` runs every *.test.js. `node noa/scripts/qa.mjs` (to be written in the QA pass): setup flow,
add/edit/delete+undo in every section, search, countdowns, .ics download content, backup round trip, PIN lock,
palette + theme switch, no horizontal overflow at 390px on every screen, no console errors.
