# SoloChef

Weekly meal planner → consolidated shopping list, as a native Android app.

Pick the dishes for the week, say how many people eat each one, and get **one shopping list
grouped by supermarket aisle**. Later versions add days, reminders and the rest; see
[Roadmap](#roadmap).

> **v0.1.0** — 15 recipes, servings selector, aggregated shopping list. English only.
> No days, no reminders.

---

## What v0.1 does

Three tabs, matching the first two steps and the main output of the flow:

| Tab | What it is |
|---|---|
| **Browse** | 15 seeded recipes with active minutes, approximate cost per serving and a heat badge. Tap a card for the full recipe; tap **Add** to drop it into the week at one serving. |
| **This week** | The dishes you picked, each with a `− N +` servings stepper. |
| **Shopping list** | Every ingredient across the week, aggregated, scaled, rounded, and grouped into aisles in the order you walk a shop. Ticks persist. "Share the list" hands it to WhatsApp or anything else. |

The two things worth knowing about the numbers:

- **Servings do not scale linearly.** Every ingredient declares a class — `linear` (rice, meat),
  `sublinear` (garlic, onion: `ceil(qty × N^0.75)`), or `fixed` (spices, base oil: unchanged
  until 4 servings, then doubled). Four servings need six cloves of garlic, not eight.
- **Rounding happens once, on the total.** Three dishes wanting 10 g of parsley each buy 25 g,
  not 75 g. Countable things round up, weighed things round to the nearest 25 g and never to
  zero.

Both rules are covered by unit tests in `app/src/test/`.

## Content is data, not code

Recipes and ingredients ship as `app/src/main/assets/*.json` and are seeded into Room on first
run. Adding a recipe is a JSON edit and a reinstall.

Every text field is a localised map (`{"en": "...", "es": "..."}`). English is the only required
locale; a missing translation silently falls back to it, never to a blank or a raw key. v0.1
ships English only — the plumbing is there so v0.4 is content work rather than a refactor.

France appears **only** as `packages` on an ingredient: a size, a price and a shop. No names, no
UI strings. Moving country means swapping that data.

## Build and run

Requires Android Studio (or a standalone Android SDK with API 34) and JDK 17+.

```bash
git clone https://github.com/DavidRodriguez-create/SoloChef-private.git
```

Open the folder in Android Studio and press Run. Android Studio generates the Gradle wrapper on
first sync.

From the command line, once a wrapper exists:

```bash
./gradlew testDebugUnitTest assembleDebug
```

- **minSdk** 26, **targetSdk** 34, Java 17, XML + Views, Room, no Kotlin.
- The APK lands in `app/build/outputs/apk/debug/`.

## Roadmap

Full reasoning lives in the private spec. Short version:

| Version | Adds |
|---|---|
| **v0.1** ✅ | 15 recipes, servings, aggregated list by aisle |
| v0.2 | Package rounding, pantry subtraction, € total — where the list becomes *correct* |
| v0.3 | Day/slot assignment, approve flow, `.ics` export |
| v0.4 | i18n plumbing and the Spanish locale |
| v0.5 | Batch cooking and leftover linking, repeat last week, heat and cuisine filters |
| Later | `AlarmManager` reminders, home-screen widget, barcode pantry |

Prices are approximate and labelled as such. The ranking matters more than the cent.

## Repositories

This project uses two repositories:

- **`SoloChef-private`** — the working repo. Full history, all branches, internal notes.
- **`SoloChef`** — a public mirror. It gains one commit per publish, each a sanitized snapshot
  of the private tree, with a matching `vX.Y.Z` release. The private history is never replayed.

Publishing is manual: run the **Sync to public mirror** workflow from the private repo's Actions
tab. See [`.github/workflows/sync-to-public.yml`](.github/workflows/sync-to-public.yml).
