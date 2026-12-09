# CLAUDE.md — Tiop

Context for Claude Code. Read this file in full before any task, then the reference document relevant to the
current ticket.

## The product in short

Tiop tells its user what to eat today, given what is left, what they already ate this week and how much time they
have. The name is how "tchop" (to eat, in Camfranglais) is written in Cameroonian text messages. It is local-first,
runs on the phone only, and is built first for one user who eats one meal a day in Yaoundé, then for friends.

The code computes quantities and nutrition; the AI only chooses, extracts and phrases.

## Reference documents

The documents kept in Claude are the reference. The specification is in English; the mockups are in French, the app's
default language.

| Document                                              | Local copy        | Reference                                         |
|-------------------------------------------------------|-------------------|---------------------------------------------------|
| Product specification                                 | —                 | https://claude.ai/artifact/S9YZGhhmFBYfGqaeKebgZx |
| Design system (tokens, voice, mascot, statuses)       | —                 | https://claude.ai/artifact/6H2jbzneQPmhSx9BseVsPV |
| Screens (pages « Version actuelle » and « Essai glass ») | —              | https://claude.ai/artifact/9hAVQnihiptkBamtpzxKpA |
| Components (page « Composants » of the screens canvas) | —                | https://claude.ai/artifact/9hAVQnihiptkBamtpzxKpA |
| Logo, app icon and the mascot's moods                 | —                 | https://claude.ai/artifact/6KrZyrx2r2FTHhVEwfky8h |
| Tickets                                               | `docs/tickets.md` | —                                                 |

Mockups are artboards named by their title. Every screen exists twice: on the page « Version actuelle » (the Classic
style) and on the page « Essai glass » (the Glass style); both must be built. Names, prices and dishes in the mockups
are examples.

The page « Composants » is the catalogue of graphic components: each has a code name (`TiopPrimaryButton`,
`TiopNutrientRow`, `TiopSingleSelectSheet`…), its measurements in dp and sp, the tokens it uses, its Classic and Glass
renders, and the rule for when to use it. A screen is built only from these components: when a mockup shows something
the catalogue does not name, add it to the catalogue first instead of inventing it in the screen.

## Decisions taken (do not question them unless asked)

- **Same stack and conventions as Cauri.** Kit convention plugins and version catalog (`../Kit`), Hilt, Room,
  DataStore, type-safe Navigation Compose, Kotlin sources in `src/main/kotlin`, type-safe project accessors.
- **Local-first, no backend.** All data stays on the phone.
- **Two visual styles, chosen by the user.** `Classic` (flat, opaque cards on the white background) and `Glass`
  (coloured backdrop, translucent blurred surfaces from the Kit). The style is a user preference, switchable at any time
  in Réglages, and every screen must work in both. Glass falls back to the Kit's opaque tinted surfaces where blur is
  not supported (`supportsGlassBlur()`), whatever the user chose.
- **Colour follows the mascot's mood.** There is no single accent: the theme's `accent` points at green, amber, red
  or blue depending on the state of the week. Green is also the fixed identity colour (icon, splash, the mascot's body
  when no mood applies, buttons).
- **Material You dynamic colour is off.** The wallpaper never overrides the palette.
- **Nutrition is shown as figures, each with a status.** `NutrientStatus { NotEnough, Good, Excess }` comes from the
  nutrient's good zone (a minimum and a maximum), which depends on the user's profile and `NutritionGoal { LoseFat,
  Maintain, GainMuscle, Custom }`. NotEnough is amber with an arrow down, Good is green with a check, Excess is red
  with an arrow up; the icon always goes with the colour. Statuses are computed when read, never stored, so changing
  the goal recolours the history too.
- **Samsung Health, both ways (decided on 2026-12-08).** Each logged meal is written to Health Connect as a
  `NutritionRecord` with a stable client record ID (TIO-41). Tiop also reads the exercise sessions, active calories,
  steps and weight (TIO-42) to compute the needs and portions from the real activity; everything read is optional, and
  the profile's weight and usual sport days stay the fallback. When the user eats relative to the sport (« Avant » or
  « Après le sport ») and at what time is a preference of each user.
- **Réglages opens from a gear at the top of Aujourd'hui (decided on 2026-12-09).** The floating bar holds four
  tabs, as in the mockups: Aujourd'hui, Recettes, Carte and Historique. Réglages and the pages it opens sit beside the
  tabs, so the bar hides there. It was the fifth tab from 2026-12-08 to 2026-12-09.
- **African dishes only, for now (decided on 2026-12-08).** The catalogue tool keeps the dishes whose area is African
  (`AfricanAreas`), Cameroonian ones included, and leaves out the others; the app itself does not sort by cuisine. A
  new catalogue retires the dishes of its sources it no longer holds, except those a meal or a leftover uses. The
  search on the internet (TIO-16) still reaches every recipe of the sources.
- **User-facing texts** in `strings.xml`, French by default and English in `values-en`. Never hard-coded in a
  composable (the Kit's detekt rule `HardcodedUiText` checks it; previews may hold example text).

## Stack and conventions

- Kotlin, Jetpack Compose, Material 3 under the Tiop theme. minSdk 29, compile 37, target 36, JDK 17. AGP 9.4 (Kotlin
  built in: no `kotlin.android` plugin), Gradle 9.6, Kotlin 2.4.21, Compose 1.12, KSP 2.3. The versions come from the
  Kit's catalog.
- UDF architecture: `@HiltViewModel` + state in `StateFlow`, coroutines. Hilt (KSP), Room, DataStore and type-safe
  Navigation Compose (`@Serializable` routes).
- Navigation: each feature exposes its graph object (`TodayGraph`, `SettingsGraph`…) and a
  `NavGraphBuilder.xxxGraph(...)` extension; `:app` (`TiopApp.kt`) wires them. Features never navigate to each other
  directly: they take callbacks.
- Gradle Kotlin DSL. The version catalog and the convention plugins come from the Kit, checked out next to this
  repository (`../Kit`, see its README): `io.github.krawist.android.application`, `…android.library`,
  `…android.compose`, `…android.feature` (library + compose + Hilt + navigation + `:core:design`), `…android.hilt`,
  `…android.room` (schemas in `schemas/`), `io.github.krawist.jvm.library` (pure Kotlin). There is no
  `gradle/libs.versions.toml` here: a new library goes in the Kit's catalog.
- Kotlin sources in `src/main/kotlin` and `src/test/kotlin`. Type-safe module accessors:
  `implementation(projects.core.design)`.
- Pure business logic (day state, suggestion rules, nutrition) in Kotlin without Android, in `:core:engine`, covered
  by JVM tests.
- Repositories and services: an interface `Xxx` with its KDoc and a `@Singleton` implementation `XxxImpl` ("Default
  implementation for [Xxx]."), bound with Hilt. Fakes of the repositories are test fixtures of `:core:data`.
- Colours, type, radii and spacing come from `TiopTheme` (`palette`, `type`, `accent`, `inkMuted`,
  `statusColors(status)`), `TiopRadius` and `TiopSpacing`, never raw values in screens.
- Tests: JUnit 5 and Kotest assertions. Names start with `should`, one `@Nested inner class` per tested method,
  `// given`, `// when`, `// then`, `@ParameterizedTest` for variations, fakes for repositories.
  `shouldContainExactly` for collections where order matters and `shouldContainExactlyInAnyOrder` otherwise,
  `shouldBeEqualToComparingFields` for objects, `shouldBe` only for primitive types.
- A private method is named after what it does, not after its role in the larger process.
- KDoc says what a method reads and what it creates, linking the types: « Reads the given [X] and creates one or more
  [Y]… ».
- Quality: `./gradlew ktlintCheck detekt testDebugUnitTest assembleDebug` must pass before a ticket is done.
- KSP can keep stale Hilt code after a constructor changes: the build passes, then the app crashes with « Cannot
  create an instance of …ViewModel ». After changing an injected constructor, run `./gradlew :<module>:kspDebugKotlin
  --rerun` alone, then `:app:hiltAggregateDepsDebug --rerun`, and open the screen on the phone.
- Everything in English: code, identifiers, comments, KDoc, commits and documentation. Only user-facing French strings
  stay in French. Commit messages start with the ticket: `TIO-01 · Initialise the project`.

### Modules

| Module                | Content                                                                          |
|-----------------------|----------------------------------------------------------------------------------|
| `:app`                | Application, `TiopApp`, navigation wiring, floating bottom bar (4 tabs), signing |
| `:core:design`        | `TiopTheme`, palette, type, radii, spacing, the two styles, backdrop, components |
| `:core:data`          | DataStore `UserPreferencesRepository`; Room `TiopDatabase` and repositories     |
| `:core:engine`        | Pure Kotlin: shared models (`TiopStyle`, `Mood`, `Nutrient`…) and the rules     |
| `:core:ai`            | Empty (AI providers by capability come later)                                    |
| `:feature:onboarding` | « Bienvenue »                                                                    |
| `:feature:today`      | « Aujourd'hui », « Question du matin » and the reminders                         |
| `:feature:recipes`    | « Recettes »                                                                     |
| `:feature:places`     | « Carte »                                                                        |
| `:feature:history`    | « Historique »                                                                   |
| `:feature:settings`   | « Réglages »: the display style                                                  |

The shared model types live in `:core:engine` so that `:core:data` stores them and `:core:design` colours them without
one depending on the other.

### Design tokens

| Token                   | Value                             | Usage                                              |
|-------------------------|-----------------------------------|----------------------------------------------------|
| surface                 | `#FFFFFF`                         | Background of the screens, plain white             |
| surfaceMuted            | `#F4F4F5`                         | Fills inside a card: inputs, placeholders, chips   |
| surfaceRaised           | `#FFFFFF`                         | Cards in the Classic style, with border and shadow |
| line                    | `#E4E4E7`                         | Dividers and quiet borders                         |
| ink                     | `#18181B`                         | Main text                                          |
| inkMuted                | `#71717A`                         | Secondary text (`#52525B` on the Glass backdrop)   |
| green / strong          | `#16A34A` / `#15803D`             | Tiop's colour: icon, splash, mascot; buttons, links|
| green soft / ink        | `#E8F5EC` / `#15703A`             | Mood « équilibré », status Good                    |
| amber / soft / ink      | `#F59E0B` / `#FEF3DC` / `#8A5800` | Mood « suggestion » (default), status NotEnough    |
| red / soft / ink        | `#EF4444` / `#FDE8E8` / `#B42318` | Mood « alerte », status Excess                     |
| blue / soft / ink       | `#3B82F6` / `#E6F0FE` / `#1D5FC4` | Mood « repos »                                     |

The palette is « Vert sur blanc » (decided on 2026-12-09, TIO-53): green replaced terracotta as Tiop's colour, and
the flour background became plain white. Classic cards are white with a 1 dp `line` border and a light shadow.
Since TIO-65 (decided on 2026-12-09), the Classic style draws a quiet green doodle backdrop behind every screen
(`TiopBackdrop(doodles = true)`), and the shadow of its cards is a hint only (`CLASSIC_SHADOW_ALPHA`).

- Outfit (titles, 600) and Inter (text) embedded as variable font resources (OFL, licences in
  `core/design/licenses/`). The scale is `TiopType`, read through `TiopTheme.type`.
- Radii: 8, 16 (default), 24 (suggestion card), pill (`CircleShape`). Spacing on a 4 dp base (`TiopSpacing.space4` is
  the token `space-4`).
- Glass: surfaces 42 % white with a 75 % white border, 24 dp blur (the Kit's `GlassSurface`); soft status backgrounds
  become tints of their strong colour (amber 26 %, green 20 %, red 18 %). The backdrop (`tiopBackdropShapes()`)
  is amber at the top left, green on the right and at the bottom left, and blue at the bottom right.
- `TiopTheme` calls the Kit's `GlassTheme` in both styles: in Classic with opaque colours (white cards, `line` border)
  and no blur, in Glass with the translucent colours. `TiopBackdrop()` draws the backdrop in Glass only.
- `ThemeCatalog.kt` previews every token in both styles side by side; components preview both styles through
  `@PreviewParameter(TiopStyles::class)`.

## Progress

- [ ] **TIO-01** — project skeleton: settings on the Kit (build logic, catalog, `design` and `detekt-rules`), app
  `com.tiop` with `.debug` suffix, release signing from `keystore.properties`, CI workflow. `:core:engine` holds
  `TiopStyle`, `Mood`, `NutritionGoal`, `NutrientStatus`. `UserPreferencesRepository` (onboarding done, first name,
  meals per day, household size, style, nutrition goal) on DataStore, with its fake as a test fixture; Room plugin
  wired in `:core:data` without a database class. `TiopTheme(style, mood, glassBlur)` with the palette, `LocalAccent`
  from the mood, `statusColors(status)`, Outfit and Inter, `TiopRadius`, `TiopSpacing`, the backdrop and the theme
  catalogue. Components from the catalogue: `TiopBottomBar`, `TiopTopBar`, `TiopIconButton`, `TiopPrimaryButton`,
  `TiopCard`, `TiopListRow`, `TiopBottomSheet`, `TiopSingleSelectSheet`, `TiopSelectOption`, plus a temporary
  `PlaceholderScreen`. « Bienvenue » on first launch, the four tabs behind the floating bar, Réglages from a button on
  Aujourd'hui with « Style d'affichage » (« Classique », « Verre ») applied at once. ktlint, detekt, unit tests and
  the debug build pass locally. Checked on a Galaxy S23: first launch, tabs and back, Réglages,
  style switch and restart. Left: the fallback without blur (the S23 blurs), CI green once the repository is pushed,
  release signing once `keystore.properties` exists.
- [x] **TIO-35** — nutrition components in `:core:design` (`nutrition/`): `TiopStatusPill`, `TiopNutrientBar`,
  `TiopNutrientRow`, `TiopNutritionSummary`, `TiopNutrientInfoSheet`, `TiopHealthSyncRow` (with `TiopSwitch`), built on
  `NutrientFigure`, `NutrientInfo` and `NutrientZone` (in `:core:engine`, ahead of TIO-30). The bar scale ends 20 % past
  the maximum, or at 1.8 times the minimum without a maximum. `TiopBottomSheet` takes a `null` title when the content
  draws its own header. Checked on the S23 through the nutrition pages of TIO-38 and the recipe page.
- [x] **TIO-30** — `Nutrient` (with its `limit` flag), `Sex`, `NutritionProfile` and `NutrientZoneOverride` in
  `:core:engine`. `TiopDatabase` (version 1) in `:core:data` with `nutrition_profiles` and `nutrient_zone_overrides`,
  keyed by `userId` (`LOCAL_USER_ID`); `NutritionProfileRepository` and its fake. The goal preference of TIO-01 was
  removed: no screen could set it yet, so nothing had to be migrated. Room tests run on the JVM with the bundled
  SQLite driver; use `@Insert(onConflict = REPLACE)`, not `@Upsert`, which fails with that driver.
- [x] **TIO-31** — `DailyNeeds` / `DailyNeedsImpl` in `:core:engine` (`nutrition/`): `targetEnergy` and `zones`. The
  reference intakes of iron, calcium, vitamin C and potassium come from the US Dietary Reference Intakes (RDA or AI to
  UL, NIH summary), adults only. Under Custom, overrides apply even to a partial profile. The mockups' fixture is a man
  of 72 kg, 172 cm and 37 years (2 253 to 2 754 kcal on a sport day, shown rounded as 2 250 to 2 750).
- [x] **TIO-34** — `NutrientStatuses` / `NutrientStatusesImpl` in `:core:engine`: no status without an amount or a
  zone; a nutrient to limit ignores any minimum, even one set by hand.
- [x] **TIO-36** — « Santé et nutrition » in `:feature:settings` (`health/`), opened from the rows « Santé et
  nutrition » (« 72 kg · Maintien ») and « Samsung Health » (« Repas envoyés » / « Désactivé ») of Réglages. Weight,
  height and age open a `NumberSheet` (limits in `HealthViewModel`), sex a `TiopSingleSelectSheet`, sport days a
  `TiopMultiSelectSheet`; each need row opens `NeedSheet`, which explains the calculation from `DailyNeeds.basis`. New
  catalogue components: `TiopSecondaryButton`, `TiopTextField`, `TiopMultiSelectSheet` (with the box of
  `TiopSelectOption`), `TiopPrimaryButton(enabled)`; `nutrientName` and `unitOf` in `:core:design`. Engine rules are
  bound in `:core:data` (`EngineModule`) with a `Clock`. Checked on the S23. The « Dernier envoi » row waits for TIO-41.
- [x] **TIO-37** — the goal row opens « Ton objectif » (`TiopSingleSelectSheet` with its new `note`). Choosing « Sur
  mesure » replaces the overrides with today's zones that differ from Maintain (`startingOverrides`); leaving it keeps
  them, unused. Under Custom, `NeedSheet` has min/max fields (`ZoneError`: not a number, empty, min above max) and
  « Revenir à Auto »; the need rows read « Ajusté · range ». Checked on the S23.
- [x] **TIO-41** — meals sent to Samsung Health: `MealRecord`, `MealType` and `MealRecordRules` in `:core:engine`
  (`health/`: the known nutrients only, the meal type from the time, a snack as a snack); in `:core:data`
  (`health/`): `MealRecordWriter` (a `NutritionRecord` of 15 minutes, client record ID `healthRecordId`, version the
  time of the send, sodium from salt × 0.4; sugar is not sent, Tiop knows added sugars only), `MealSendWorker`
  (WorkManager, five tries, none after a refused permission; keeps `healthSentAt`) and `MealSender` (only when « Envoyer
  mes repas » is on). `MealLogger` sends a meal when logged or resized and deletes it when deleted, if it was sent
  (`MealStores` holds its stores). « Santé et nutrition » shows « Envoyé à Samsung Health à HH:MM » for a send of
  today; « Ton bilan du jour » already did. The permission is asked when the switch is turned on (first part).
  Checked on the S23: a meal sent at 20:27.
- [x] **TIO-02** — « Bienvenue » asks the first name, the meals per day and the household (`TiopSegmentedControl`;
  « Plus » opens a `TiopEntrySheet`) and saves them before opening Aujourd'hui. Réglages « Toi »: Prénom, Repas par
  jour, Personnes, Cuisine de base (`Cuisine` in `:core:engine`, a preference) and Santé et nutrition, through
  `SettingsActions`. `TiopEntrySheet` is the one sheet to type a value; the number sheet of « Santé et nutrition »
  uses it. New type `greeting` (Outfit 28). The mascot of the mockup comes with TIO-04. Réglages checked on the S23;
  « Bienvenue » only in previews, to keep the phone's data.
- [x] **TIO-03** — `TiopDatabase` version 2 (auto-migration from 1): `ingredients` (one column per nutrient, `null` =
  unknown), `ingredient_aliases`, `dishes`, `dish_ingredients`, `dish_steps`, `recipe_origins`. Engine models
  `Ingredient`, `IngredientAlias`, `IngredientCategory`, `IngredientSource`, `Preparation`, `Dish`, `DishIngredient`,
  `DishStep`, `RecipeOrigin` and `Recipe` (the normalized recipe of TIO-10). `IngredientRepository` and
  `DishRepository` with their fakes. Saving updates rows in place (insert-ignore then update): a Room replace would
  delete them and unlink their dishes and meals. Migration checked on the S23 with real data.
- [x] **TIO-10** — `RecipeSource` (`crawl` as a `Flow`, `search`, `fetch`, `random`), `RawRecipe` and `RawIngredient` in
  `:core:engine` (`source/`); the normalized shape is `Recipe` (TIO-03), and an unmatched line keeps its text with no
  ingredient. `:core:engine` now exposes kotlinx-coroutines for `Flow`.
- [x] **TIO-04** — `TiopMascot(mood)` in `:core:design` (`mascot/`), drawn on a Canvas with the coordinates of the logo
  artifact (120 units): terracotta without a mood, leaf, plantain (eyes up), tomato (eyebrow raised) and indigo
  (asleep). The eyes blink and drift each on its own, still under reduced motion (`TiopMotion.reduced`). Also
  `TiopGreeting` and `TiopSpeech`. The mascot is on « Bienvenue » and the placeholder screens. Left for TIO-23: the
  mood of the day from the week.
- [x] **TIO-06** — adaptive icon (`mipmap-anydpi-v26/ic_launcher`): terracotta background, the mascot in flour and ink
  from the logo artifact scaled into the safe zone, and a monochrome version for themed icons. Launch screen through
  the SplashScreen API (`Theme.Tiop.Starting`, terracotta), kept while `MainUiState` is `Loading`. minSdk 29, so no
  bitmap mipmaps are needed.
- [x] **TIO-05** — `TiopLoader(kind)` with `LoaderKind` (Thinking, Recognizing, Cooking, Importing, Waiting), shown
  after 300 ms and still under reduced motion. The mascot is drawn from a `MascotPose` (`MascotDrawing.kt`), which
  `TiopMascot` and the loaders both set: face, eyebrow, pupils, blink, lid, stirring handle, steam and breath.
- [x] **TIO-07** — `:core:ai`: `AiKeyRepository` (keys encrypted by `SecretCipher`, Android Keystore, in the
  preferences; a Claude key is checked with `models().retrieve`, a Gemini key only by its `AIza` prefix), `AiRouter`
  (`AiCapability` → `AiRoute`: Claude, Gemini for videos, else none) and `ClaudeClient.ask(instructions, prompt,
  answerType)`, on anthropic-java with structured outputs from a Kotlin class and server-side fallbacks
  (`fallbacksDefault`). The model is a preference, `claude-fable-5-2` by default. Réglages « Intelligence
  artificielle »: three rows, Claude, Gemini and IA du téléphone, each with what it is used for under its name; each
  opens a sheet with its hidden key field (`TiopSaveField`), « Supprimer la clé » once saved, and for Claude the list
  of models (`ClaudeModel`, Fable 5.2 to Haiku 5.5). `TiopEntrySheet` now saves through a
  `suspend (String) -> String?` (the error, or `null` once saved) and can hide a secret. Each capability interface
  (`RecipeNormalizer`, `SuggestionWriter`…) comes with the ticket that uses it. Not yet called with a real key.
- [x] **TIO-08** — `Exclusion` (ingredient, preparation or `null` for every form) in Room (`exclusions`, version 3),
  `ExclusionRepository` and `ExclusionRules.brokenBy(recipe, exclusions)` in `:core:engine`: a line whose preparation
  is unknown is not taken for the excluded one. Réglages « Jamais dans mes plats »: `TiopRemovableChip` per food and
  `TiopAddChip`, which opens a search of the ingredients then « sous toutes ses formes » or « cru seulement ». The
  chips of today are on the page « Composants » (artboard « Compagnon et ajouts récents »). The search finds nothing until TIO-32 imports the
  food table; the recipe page notice and the suggestion filter come with TIO-18 and TIO-24.
- [x] **TIO-32** — the FAO/INFOODS table for Western Africa (2019), converted by `tools/fao/convert_wafct.py` from
  FAO's `WAFCT_2019.xlsx` (sheet « 05 NV_sum_57 », the file is not committed) into the asset
  `core/data/src/main/assets/food/wafct-2019.json`: 1 028 foods per 100 g of edible part, French name shown, English
  name as alias, category from the FAO group (leaves → `LeafyGreen`), salt from sodium, blanks unknown, « tr » as 0.
  The table has no sugars: added sugars (sugar, honey, jam, sweetened condensed milk, sweets) count their available
  carbohydrates as sugars. `FoodTableImporter` imports it in `FoodTableImportWorker` (Hilt WorkManager, started by
  `TiopApplication`) when its version is higher than the one imported; about one second on the S23.
- [x] **TIO-33** — `NutritionFacts` (every nutrient, `null` = unknown) and `DishNutrition` in `:core:engine`:
  `factsOf(lines, ingredients, portions)` and `sum(facts)` for a day. An unmatched line, or one without grams, makes
  every nutrient unknown; a nutrient an ingredient lacks is unknown for the dish only. Added sugars are the sugars of
  the ingredients flagged `addedSugar`. A dish without lines has no facts (`null`).
- [x] **TIO-11** — new pure-Kotlin module `:core:sources` (shared by the app and the catalogue tool): `HttpGetter`
  (`HttpURLConnection`, requests spaced by 300 ms, two retries) and `TheMealDbSource` (API v1, key `1` by default):
  crawl by first letter (a letter that fails is skipped), search, lookup, random. Ingredients and measures become
  `RawIngredient`s, the instructions are split into steps without the « STEP n » headings. Format checked against
  one live answer.
- [x] **TIO-12** — `WikibooksCookbookSource` in `:core:sources` (MediaWiki API): crawls each country category under
  « Category:African recipes » (its name gives the area, such as « Cameroonian »), then « African recipes » and
  « Recipes with metric units », pages by 20 with continuation; search, fetch by title, random (up to five pages until
  one is a recipe). `parseWikitextRecipe` reads the infobox (servings, time, image), the « Ingredients » list or table
  and the numbered « Procedure » (first method only), without wiki markup; a page without both is reported to
  `onSkip`. Origins keep the page, the revision, CC BY-SA 4.0 and « Wikibooks Cookbook contributors ». Checked live.
- [x] **TIO-08 (fix)** — « Jamais dans mes plats » is a page of its own (`exclusions/`), opened from a row of « Toi »
  that names the first two foods kept out. A search lists every variant of the food (up to 50); « Tous les « … » »
  ticks them all, « Toujours » / « Cru seulement » sets the preparation, and « Exclure · n » keeps them out under the
  food searched (`Exclusion.group`, column `groupName`, database version 4). Without a search, the page lists the
  foods kept out by group and preparation, each removed in one touch. The chips of TIO-08 were removed. Checked on the
  S23.
- [x] **TIO-13** — `RecipeNormalizer` in `:core:engine` (`normalize/`): `parseLine` reads quantity (fractions, ranges
  as their middle), unit (English and French, a cup is 240 ml), name, preparation and « optional »; `AliasIndex` finds
  the alias of the longest run of words (1.0 for the whole name, 0.7 for part). Volumes use the density of the alias or
  of the ingredient, water's by default; a can without weight is 400 g; a condiment « to taste » is 1 g per recipe;
  water is `Ignored` (0 g, and `DishNutrition` counts a 0 g line as nothing). No servings means 4, flagged. The alias
  table is `core/sources/src/main/resources/catalogue/aliases.json` (112 foods, from `tools/fao/build_aliases.py`),
  read by `AliasTable`. Unmatched names go to `IngredientCandidates` (up to ten foods sharing words), then to
  `IngredientMatcher` in `:core:ai` (Claude answers a number, 0 for none); its picks come back to `normalize` as
  name → ID, method `Model`, confidence 0.8. Not yet called with a real key.
- [x] **TIO-14** — `RecipeMerger` in `:core:engine` (`merge/`): two recipes are the same dish when their name words
  (no accents, case, order nor words like « easy » or « recipe ») are equal, or at most two letters apart for names of
  six letters or more, and more than half of the smaller list of their five heaviest ingredients is shared. The most
  complete recipe (matched lines, steps, photo, time) is kept, the others' origins follow its own. Pairs refused in the
  build report are never merged, nor recipes whose source is `RecipeMerger.USER_SOURCE`.
- [x] **TIO-15** — catalogue tool in `tools/catalogue` (`:tools:catalogue:run --args="<N> [--cached]"`): crawls
  Wikibooks then TheMealDB (`--cached` reuses `tools/catalogue/build/crawl/`), normalizes, merges, writes
  `core/data/src/main/assets/catalogue/catalogue-v<N>.json` (`Catalogue`, read and written by `CatalogueCodec` in
  `:core:sources`) and `docs/catalogue-report.md`. `picks.json` (name → ingredient ID) and `refused-merges.json` are
  optional inputs. The app imports it after the food tables (`CatalogueImporter`, preference `catalogueVersion`),
  never over a dish the user edited or removed. Decided on 2026-12-08: a second food table, USDA FoodData Central SR
  Legacy (public domain, `tools/usda/convert_sr_legacy.py`, 6 605 foods, English names, `usda-<fdcId>`), for the
  foods FAO lacks; each table keeps its own imported version. The alias table now holds ingredient IDs (274 entries;
  spices, extracts and stocks count as 0 g). The parser reads TheMealDB's habits (a unit without number is one,
  « juice of 1 lemon », oil « for frying » is 30 g per recipe). `HttpGetter` waits on « 429 ». Left: a full crawl with
  the new aliases (run it from `installDist`, so a build does not swap its classes), and the 80 % check; 17 % before
  USDA. The full crawl of 2026-12-08 gives 1 956 recipes (Wikibooks 1 203, TheMealDB 790), 46 % with complete nutrition. Blockers in `docs/blockers.md`. Accepted as done on 2026-12-08; more Cameroonian dishes come with TIO-43.
- [x] **TIO-20** — `MealLog`, `MealOrigin` (Cooked, Leftover, Bought, Snack), `PortionSize` (0.75, 1, 1.5) and
  `Leftover` in `:core:engine` (`meal/`); `PortionRules`: the meal portion is 1 for three meals a day, a quarter more
  per meal less, ×1.25 on a sport day (an assumption, see `docs/blockers.md`); portions to cook = portion × household
  × days; a leftover keeps the portions not eaten, at most the eaten portions × the days the dish keeps; eating takes
  from it; past `goodUntil` it is dropped. `TiopDatabase` version 5: `meal_logs` and `leftovers` (instants as epoch
  milliseconds, days as ISO text); `MealRepository` and `LeftoverRepository` with their fakes.
- [x] **TIO-17** — « Recettes » in `:feature:recipes`: `TiopTabSwitch` « Pour toi » / « Toutes les recettes ».
  « Pour toi »: the dish « Sur un coup de tête » (`TiopButtonPair` « Je cuisine » / « Surprends-moi », the next dish
  of the day's order), then « En moins de 20 minutes » (four `TiopRecipeCard`s); « Avec ce que tu as » waits for the
  pantry (TIO-27). « Toutes »: `TiopSearchField` (no accents nor case), `TiopFilterChip`s Tout / Rapide (20 min or less)
  / Sucré (desserts), sections by category (French names of TheMealDB's), the largest first, in `TiopRecipeRow`s.
  Dishes that break an exclusion or are bought never show. `DishRepository.summaries` gives each dish with its primary
  source and lines; `ExclusionRules.brokenBy` now takes the lines. New components: `TiopTag` (`TagTone`),
  `TiopRecipeMedia` (the photo's place until photos load). Checked on the S23 in Classic with the real catalogue.
  Photos load with Coil 3.6.3 (`tiopImageLoader` in `:core:design`, set by `TiopApplication`), with
  `TIOP_USER_AGENT`: Wikimedia refuses OkHttp's own name. Left: the base cuisine chip, the Glass style on the phone,
  opening a dish (TIO-18, TIO-19).
- [x] **TIO-18** — the recipe page (`detail/`, `RecipeRoute(dishId)`, beside the Recettes graph so the bar hides):
  `TiopMediaGallery` (video first, then the photo, « Photo : source »), name, « time · Sans {group} · Se garde n
  jours », « Pour ta journée · ta portion » (`TiopNutritionSummary` of one portion of the user against today's zones,
  `PortionNutritionRules`), the ingredients for the people chosen (`TiopStepper`, the household at first; each line
  scaled by people × the user's meal portion ÷ the recipe's servings, by `LineScaler` in `:core:engine`: the recipe's
  unit, fractions a cook reads, grams rounded to 5), the steps (`TiopStepList`), « Recette : attribution · licence »
  with « Voir la source » (`TiopTextLink`), then « Commencer la cuisson ». The dish id is read from the
  `SavedStateHandle` by its key: `toRoute` needs Android classes the JVM tests lack. Checked on the S23. Left:
  « Commencer la cuisson » and the cards' play button wait for the cooking mode (TIO-19); « Tout le détail » and the
  mascot's advice come with TIO-38; « Adapter avec l'IA » is phase 2.
- [x] **TIO-19** — « Mode cuisson » (`cooking/`, `CookingRoute(dishId, lineFactor)` opened by « Commencer la cuisson »
  with the factor of the recipe page): one step at a time, `TiopProgressSegments`, the step in Outfit 28, the
  ingredients it names as `TiopInfoChip`s (`StepIngredients` in `:core:engine`; `LineScaler` now puts the unit in the
  number's form, « 1 can », « 4 pinches »), `TiopTimerRing` for a step with a duration (« Lancer le minuteur »,
  « Pause », « Reprendre »), `TiopButtonPair` « Précédent » / « Suivant », « J'ai fini » on the last step (back to the
  recipe until TIO-21). The screen stays on. A running timer rings through `AlarmManager` (exact when allowed) and
  `CookingTimerReceiver` (« C'est prêt ! », alarm sound); out of the screen, an ongoing notification counts down.
  Notifications are asked when a timer first starts. Checked on the S23 up to the permission prompt; the ring outside
  the app waits for « Autoriser » (`docs/blockers.md`).
- [x] **TIO-21** — « Enregistrer un repas » in `:feature:history` (`logmeal/`, `LogMealRoute(dishId?, cookedPortions)`,
  beside the Historique graph; `navigateToLogMeal`), opened by « J'ai fini » of the cooking mode with the dish and the
  people cooked for. `MealLogger` in `:core:data`: `guesses` (the leftovers still good, then the dishes of the last
  four weeks, most eaten first; the accepted suggestion joins with TIO-24), `createDish` (a dish of the user, source
  `user`, without ingredients), `log` (Bought, Leftover when a leftover is eaten, else Cooked; eats from the
  leftover, or keeps what the household did not eat: cooked − (household − 1) − the user's portion). The screen:
  « C'est bien {dish} ? » with why (just cooked, left over, often eaten), `TiopAnswerButton`s for the guess and the
  other dish, « Autre chose… » (a search sheet with « Ajouter « … » »), « Portion » and « D'où ça vient »
  (`TiopSegmentedControl`), the price when bought, « Enregistrer ». `searchKey` (no case, no accents) is in
  `:core:engine` (`text/`). Checked on the S23 without saving. Left: the photo (phase 3), the place (TIO-28),
  « Ton bilan du jour » after saving (TIO-39).
- [x] **TIO-22** — « Historique » in `:feature:history`: « + » opens « Enregistrer un repas »; `TiopSegmentedControl`
  « Semaine » (Monday to Sunday) / « Mois »; a card « Semaine du … » with the count of meals; the meals day by day in
  one card (`TiopListRow` now takes a `leading` text, the day « Dim. 6 »), the line under each saying where it came
  from, with « reste n portion(s) » on the last meal cooked at home of a dish with a leftover. Touching a meal opens
  its sheet: its portion, changed at once (`MealLogger.resize`), and « Supprimer ce repas » (`MealLogger.delete`, which
  gives a leftover meal's portions back). Checked on the S23 (empty). Left: the vegetables line, Tiop's remark and the
  day's coloured dot (TIO-23); opening the dish nutrition page (TIO-38) and the day's summary (TIO-39).
- [x] **TIO-23** — `:core:engine` (`week/`): `BalanceRules` (green from leafy greens and vegetables, protein from
  meat, fish, egg, legumes and dairy, from 30 g a portion, never from the name), `WeekJudge` (`WeekState`: days since
  the last green vegetables, main meals without protein over seven days, dishes of the last three days, the week's
  count with vegetables, the mood: Alert from three days without green, Suggestion for missing protein or a dish twice
  in three days, Balanced, Neutral without meals; `WeekRemark` says why), `RhythmRules` (`RhythmStat` per weekday
  over eight weeks: cooked, leftovers, bought, out). `WeekReview` in `:core:data` judges the logged meals from their
  dishes' ingredients; the rhythm is computed when read, not stored (`docs/blockers.md`). The app's theme takes the
  mood of the week (`MainUiState.Ready.mood`); « Historique » shows « n repas sur m avec des légumes » and the remark.
  Left: the day's coloured dot in « Historique »; « Ta semaine » on Aujourd'hui (TIO-25).
- [x] **TIO-24** — `SuggestionEngine` in `:core:engine` (`suggest/`): a leftover still good first (the first to
  spoil); otherwise the dishes to cook, without those bought, breaking an exclusion, eaten in the last three days or
  longer than the time said, scored: green vegetables due (from two days without) 4, protein 2 and 2 more when it was
  missing, the base cuisine 1, a quick dish (30 min) on a busy day (little time said, or cooked < 30 % on this weekday)
  2, nutrition known 1; ties by a hash of dish and date (the same all day). One suggestion and three alternatives,
  each with a `SuggestionReason` (Leftover, Greens, Protein, Quick, Variety) that picks its sentence.
  `CandidateReader` (each dish's balance and whether its nutrition is complete) and `Suggester` in `:core:data`
  (`MealModule`, `WeekRulesModule`). `IngredientRepository.getAll` queries by chunks of 500 (999 values at most
  before Android 11). Left: the pantry (TIO-27) and the places (TIO-28) in the score; the sentence by a model
  (`SuggestionWriter`) once a key is set.
- [x] **TIO-25** — « Aujourd'hui » in `:feature:today`: `TiopGreeting` with the mascot (52 dp) in the mood of the week
  and Réglages; `TiopSuggestionCard` (soft colour of the mood in Classic, glass in Glass): the dish, « 20 min · À
  cuisiner » or « Il en reste · À réchauffer », the fixed sentence of its `SuggestionReason`, « Ok, je cuisine » (the
  recipe page, `navigateToRecipe`) or « Je mange les restes » (« Enregistrer un repas »), and « Autre chose »; once a
  main meal is logged today, the card says so with « Enregistrer un autre repas » (the summary of the day is TIO-39).
  « Ta semaine »: `TiopWeekStrip` (a day is balanced with a main meal of green and protein; today circled) and the
  rows « Légumes verts » (leaf, plantain from two days, tomato from three), « Protéines », « Restes » (`TiopListRow`
  now takes a `valueColor`). « Autre chose »: the three alternatives with their `TiopTag`, then `TiopAskField`
  (typed or dictated with `RecognizerIntent`): « 25 min » limits the time, each food named raises the dishes using it
  (`SuggestionInput.available`). Checked on the S23. Left: « J'y vais » for a dish to buy (TIO-28), the sentence by a
  model.
- [x] **TIO-38** — « Nutrition du plat » in the new `:feature:nutrition` (`DishNutritionRoute(dishId, portions)`,
  `navigateToDishNutrition`, `nutritionPages`): the dish, « Comparé à tes besoins du jour » with the goal and
  « Changer » (`navigateToHealthSettings`), « Ta portion » (`TiopStepper`, 0.5 to 3 portions, nothing logged changes),
  « L'essentiel », Tiop's sentence (`NutritionAdviser` in `:core:engine`: excess first, then a missing essential, then
  a low detail; a fixed sentence per pattern with a fix per nutrient), « Fibres, vitamines et minéraux » and « À
  limiter » (`NutritionSections`, shared with TIO-39), or « Nutrition inconnue ». `NutritionReader` in `:core:data`
  gives a dish or a day against the needs; `PortionNutritionRules` moved to `:core:engine`. Opened from the summary of
  the recipe page (which now says when one portion is not enough for the day) and « Voir la nutrition » on a meal of
  Historique, with its portion. New shared components: `TiopSection`, `TiopSectionLabel`, `nutrientFigure`,
  `goalName`. Checked on the S23.
- [x] **TIO-39** — « Ton bilan du jour » (`DaySummaryRoute(date)` as an ISO date, `navigateToDaySummary`): the day,
  the goal with « Changer » (`GoalCard`, shared with the dish page), « Envoyé à Samsung Health à HH:MM » once a meal
  of the day was sent (TIO-41), « Tes repas » (each opens its dish page at its portion), then `NutritionSections`, or
  « Nutrition inconnue » when one meal does not tell. Opened by « Enregistrer » of « Enregistrer un repas » (in its
  place), « Voir mon bilan du jour » on the card of Aujourd'hui once a meal is logged, and « Bilan de ce jour » on a
  meal of Historique (`MealRow.date`). Checked on the emulator with a meal logged.
- [x] **TIO-40** — the nutrient sheets: touching a figure of a nutrition page (dish or day) opens
  `TiopNutrientInfoSheet` (`NutrientSheet`, `NutrientSheetHolder` in each view model): the figure « dans ta portion »
  or « ce jour-là », `zoneDetail` (the zone and what is missing or exceeding), « À quoi ça sert » (`purpose_*`, two
  sentences), « Ton besoin » (`needExplanation`, moved from Réglages to `:core:design` with `decimalText`; it now
  explains fibre, salt, sugars and the minerals too) and « Où en trouver » (`NutrientSources` in `:core:engine`: the
  five ingredients of the catalogue richest per usual portion, from `NutrientDetailsReader` in `:core:data`).
  Checked on the S23.
- [x] **TIO-26** — reminders: `MorningAnswer` (Room version 6, `morning_answers`, `MorningAnswerRepository`) feeds the
  rhythm (`RhythmRules.statsOf(meals, answers, …)`: a day without a main meal counts as its answer said).
  `ReminderRules` in `:core:engine`: ask in the morning only when no meal and no answer today, no whole leftover
  still good, and the weekday's rhythm not nearly certain (four days or more, 90 % one way); suggest half an hour
  before the middle time of a week of main meals, 13:30 until then. `ReminderSettingsRepository` (7:45, meal time
  set or learned) and the page « Rappels » in Réglages. In `:feature:today` (`reminder/`): `MorningWorker` and
  `MealWorker` (one-time WorkManager jobs, each scheduling the next by `ReminderScheduler`, started by
  `TiopApplication`), `ReminderNotifications` (« Oui » opens « Question du matin », « Non » is saved by
  `MorningAnswerReceiver`; « Ok » opens the recipe or « Enregistrer un repas »), `ReminderTarget` read by
  `MainActivity`. « Question du matin » (`morning/`). The notification permission is asked at the end of
  « Bienvenue » (`rememberNotificationRequest` in `:core:design`, shared with the cooking timer). Checked on the
  emulator `Tiop_API_36`: the prompt, « Question du matin », both notifications, « Non » and « Ok ».
- [x] **TIO-27** — « Ton frigo » (`pantry/` in `:feature:recipes`, `PantryRoute`): `PantryItem` (an ingredient, the
  user's label, present or not; Room version 7, `pantry_items`, `PantryRepository`), shown by `PantryGroup` (Protéines,
  Féculents, Légumes, Autres) as `TiopFilterChip`s; an empty fridge starts with twelve usual foods unticked
  (`pantry_starter`). « Ouvre le frigo et dis ce que tu vois »: typed or dictated (`rememberDictation`, now in
  `:core:design`), read by `PantryParser` in `:core:engine` with the alias table (`PantryFinder`), which ticks each food
  found. « Avec ce que tu as » in « Pour toi » (`CookableReader`, `PantryRules.cookable`: two main ingredients or more
  and two thirds of them there, spices, oil, sugar and drinks left out), with « Ouvrir mon frigo ». « J'ai fini » of the
  cooking mode unticks what the dish used (`PantryRepository.useUp`). Checked on the emulator.
- [x] **TIO-28** — the places to eat: `Place`, `GeoPoint`, `DishPrice` and `PlaceRules` in `:core:engine` (`place/`:
  walking minutes as the crow flies ×1.3 at 80 m a minute, open now from the hours, the place within 150 m, the last
  price of each dish); Room version 8 (`places`), `PlaceRepository`, `PlaceReader` (each place with its dishes, prices
  and visits), `LocationReader` (fused location, 10 s at most) in `:core:data`. « Enregistrer un repas » asks « Où ? »
  for a bought meal (`MealPlaceForm`: the position only when the user touches « Ajouter le lieu où je suis », the three
  nearest places, or a new one named there). « Carte » (`:feature:places`): MapLibre 13.8.0 on OpenStreetMap tiles
  (added to the Kit's catalog), Tiop's numbered pins drawn over it (`TiopPlacePin`, `TiopMapMe`), the chips « Ouvert »,
  « Moins de 10 min », « À essayer », and `TiopPlaceRow`s. « Fiche d'un lieu » (`PlaceRoute`): small map, open until,
  walk, visits of the month, « Y aller » (the maps app), « Noter un repas » (`navigateToLogMeal(placeId)`), the hours
  (typed), « Plats et prix ». `tiopHttpClient` names Tiop to the tile and photo servers; `parseTime` in
  `:core:engine` is shared with « Rappels ». `PlaceholderScreen` was removed. Not yet checked on the phone
  (`docs/blockers.md`).
- [x] **TIO-42** — the activity and the weight from Samsung Health: `DayActivity` (active calories, session ends,
  steps; each `null` when not read) and `ActivityRules` in `:core:engine` (a past day counts as read; today, after the
  sport once a session has ended, before the sport never; the sport days seen in two of four weeks). `DailyNeeds`
  takes the day's activity: active calories make the maintenance resting × 1.2 plus them; a session makes a sport day;
  steps alone change nothing; nothing read keeps the usual sport days (`DayNeeds`, `needsOf`). `PortionNutritionRules`
  now takes the zones; `NeedsReader` in `:core:data` gives the needs of a day with the activity that counts (used by the
  nutrition reports, the portions, the nutrient sheets, the recipe page and « Santé et nutrition »). Room version 9:
  `day_activities`, and the profile keeps the weight's date and source, the meal window and `SportTiming`.
  `HealthReader` reads 30 days (only what is allowed) and the newest weight; `ActivitySync` keeps them and takes a
  weight newer than the typed one; `ActivitySyncWorker` runs daily and at start, silent on failure. The link asks the
  write and the four reads together (`HealthPermissions`), « Lier à Samsung Health ». « Santé et nutrition »:
  « Jours de sport habituels », « 72 kg · Samsung Health », « Ton rythme » (`HabitsViewModel`: « Heure du repas »,
  « Je mange », the days seen). `parseTimeRange` in `:core:engine` is shared with the place hours. Checked on the S23
  up to the reads, which need the link turned off and on.
- [x] **TIO-09** — packaged foods: « Scanner un emballage » in « Autre chose… » of « Enregistrer un repas » (camera
  permission by `rememberCameraRequest` in `:core:design`; `scan/` in `:feature:history`: `BarcodeCamera` on CameraX
  with ML Kit, EAN and UPC). `OpenFoodFactsSource` in `:core:sources` (API v0, which answers « status 0 » for an
  unknown product; nutrients per 100 g, minerals from grams to milligrams); `PackagedProduct` and `ProductRules` in
  `:core:engine` (`product/`: ingredient `off-<barcode>`, kind and added sugars from the categories, or the label's
  added sugars); `PackagedFoods` in `:core:data` keeps the ingredient and a bought dish of one serving (100 g without a
  serving, or above 500 g), and never fetches a product twice. An unknown product opens a form of the label; Open Food
  Facts unreachable offers « Réessayer » or « Le décrire ». The dish comes back through the saved state of the
  navigation entry (`LogMealLinks`). Checked on the S23 with a real package, back to the meal with 100 g.
- [x] **TIO-16** — recipes from the sources on the phone: `RecipeDiscovery` in `:core:data` (`discover/`: `search`,
  `discover`, `refresh`) asks TheMealDB and the Wikibooks Cookbook (`DiscoverySources`), normalizes with the alias
  table, then `LinePicker` (bound in `:core:ai`: `IngredientMatcher` on the foods sharing words, only with a Claude key)
  for the lines no alias knows, and keeps the recipe aside with the tag `DishTags.DISCOVERED`: out of
  `DishRepository.summaries`, in `discovered`, until `DishRepository.keep` (« Garder la recette » or « Commencer la
  cuisson » on the recipe page). A dish already on the phone is left as it is. « Toutes »: « Découvrir une recette »
  (three tries for one that breaks no exclusion, then it opens) and « Chercher « … » sur internet » under a search,
  with « Sur internet », « Tiop cherche sur internet… » or the offline line. « Pour toi »: « Nouveautés », the recipes
  discovered made in an hour or less. `DiscoveryWorker` fetches six random recipes a week on Wi-Fi while charging.
  Checked on the S23 (`docs/blockers.md`).
- [x] **TIO-43** — twelve Cameroonian dishes written for Tiop in `tools/catalogue/tiop-recipes.json` (`TiopRecipe`,
  French lines and steps): eru, koki, mbongo tchobi, poulet DG, sanga, kondrè, achu et sauce jaune, okok, corn chaff,
  bobolo, sauce d'arachide au poulet, mbanga soup. `TiopKitchenSource` (source `tiop`, area « Cameroonian »,
  attribution « Tiop », no URL: the recipe page hides « Voir la source ») is one more source of the catalogue tool.
  New aliases for the local foods, with the closest food where the tables lack one (`docs/blockers.md`). Catalogue
  version 2: 1 967 recipes, 930 with complete nutrition, every Tiop recipe complete; the report marks the Cameroonian
  dishes whose nutrition is incomplete. To be reviewed by the user.
- [x] **TIO-43 (catalogue)** — the catalogue keeps the African dishes only: `BuildInputs.areas` (`AfricanAreas`), the
  Wikibooks pages of « African recipes » itself get the area « African », the report counts the recipes left out.
  `CatalogueImporter` retires the dishes of the catalogue's sources it no longer holds (`DishRepository.retire`, never
  one a meal or a leftover uses: deleting it would delete them). A chicken counts its edible part (900 g, 85 g a
  piece). Catalogue version 4: 391 recipes, 52 % with complete nutrition; on the S23, 1 578 dishes retired, the meal
  logged kept.
  `tools/catalogue/dropped-recipes.json` (`BuildInputs.dropped`) lists dish IDs to leave out: the Wikibooks copies of
  Eru, Mbongo Tchobi and Sangah. Catalogue version 5: 387 recipes.
- [ ] **TIO-29** — Tiop's side of the link with Cauri, on the contract `docs/cauri-link.md` (permission
  `<package>.permission.LINK` of each build of Cauri, signature; broadcast `com.cauri.action.ADD_PENDING_EXPENSE`; provider
  `<package>.food/expenses`). Dishes to buy: `BuyOption` and `SuggestionKind.Buy` in `:core:engine` (first on a busy day
  or a day the user often buys, after cooking otherwise); `CandidateReader.buyOptions` gives the dishes of the places
  open now, the cheapest first. « Aujourd'hui »: the card shows the place (`TiopPlaceBox`), « J'y vais » sends the
  estimated expense to Cauri (`CauriLink`) and opens the maps app (`openDirections`, shared with the place page), and
  `TiopNote` says so; « C'était quoi ? » asks about the restaurant expenses of the last three days
  (`FoodExpenseRules`), « Le noter » opens « Enregistrer un repas » with the price and the place
  (`navigateToAnswerExpense`, `MealEntry.expenseId`), « Pas un repas » forgets it. Room version 10 (`food_expenses`),
  `CauriExpenses`, `CauriSyncWorker` daily and at start. Réglages « Liens »: « Cauri » (Connecté, Désactivé, Pas
  installé, Non autorisé), touched to turn on or off. `priceText` moved to `:core:design`. Left: Cauri's side (its own
  ticket), then checking both directions on the phone.
- [x] **TIO-44** — YouTube channels as a recipe source: `YouTubeChannel`, `ChannelRole` (Meals, Desserts, Places),
  `YouTubeVideo` and `VideoRules` (words of cooking, none of a vlog or a live in the title) in `:core:engine`
  (`youtube/`); `YouTubeFeed` in `:core:sources` reads the public RSS feed and finds a channel from a link or a handle
  (its page gives the channel ID, its feed the name). `VideoRecipeExtractor` (interface in `:core:data`, Gemini in
  `:core:ai`: `GeminiApi` over HTTP with the key in a header, `GeminiClient` taking the Flash model of the highest
  version the key lists, structured answer). Room version 11 (`youtube_channels`, `youtube_videos`, never read
  twice), `ChannelRepository`, `SourceSettings` (a switch per source, the last check), `DiscoverySources.active()`.
  `YouTubeDiscovery` adds the four default channels (never one the user removed), reads the new videos weekly in
  `DiscoveryWorker` (three at most the first time), keeps aside the recipes (`RecipeDiscovery.setAside`), as
  « Dessert » for a channel of desserts; without a Gemini key, the title, the description and the link. Réglages
  « Recettes », « Sources de recettes » (`sources/`): channels with their role and new recipes, « Ajouter une
  chaîne », a sheet per channel (role, « Retirer la chaîne »), the switches and the last check. Checked on the S23:
  the page, the default channels, adding and removing a channel by its handle.
- [x] **TIO-45** — « Importer une recette » (`importing/` in `:feature:recipes`, `ImportRoute(link, imageUri)`): a link or
  a photo shared from another app (`ACTION_SEND` filters on `MainActivity`, `sharedImportOf`, `AppOpening` in
  `MainViewModel`), or given in « Toutes les recettes » (`ImportLink`: a link, or a photo from the photo picker).
  `RecipeImporter` in `:core:data` (`importing/`): a YouTube link goes to Gemini (`YouTubeFeed.shared` reads its title
  and channel through oEmbed), a page is read from its schema.org JSON-LD (`PageReader` in `:core:sources`) or by
  Claude (`RecipeReader`, `ClaudeRecipeReader` with `RecipeAnswer`), a photo by Claude (`ClaudeClient.askAboutImage`,
  `ClaudeImage`); the recipe is normalized and kept as a recipe of the user (`userEdited`). `ImportOutcome`
  (Imported, NotARecipe, NeedsKey, Unreachable), `ImportStep`. The import runs in `ImportWorker` (WorkManager), so it
  goes on when the user leaves; `ImportNotifications` says when it is ready unless the screen shows it, and opens the
  recipe (`importedDishOf`). Checked on the S23: a shared page imported in two seconds with its nutrition, and a
  video without a Gemini key asking for one.
- [x] **TIO-46** — « Adapter avec l'IA » on the recipe page (`adapt/` in `:feature:recipes`: `AdaptSheet` with
  `AdaptViewModel`): the chips « Sans piment », « En 20 minutes », « Avec ce que j'ai », or a wish typed or said.
  `RecipeAdaptation` in `:core:data` (`adapt/`) gives Claude (`RecipeAdapter`, `ClaudeRecipeAdapter` with
  `AdaptAnswer`) the recipe, the wish, the foods kept out and the fridge; the answer is normalized (nutrition by the
  code) and kept aside as a discovered recipe (source `adapted`, credited to the original), so its page offers
  « Garder la recette » with « Adaptée par l'IA ». The sheet lists « Ce qui change » and « Voir la recette ». The
  Gemini bindings moved to `GeminiModule`. Checked on the S23 up to the missing key.
- [x] **TIO-47** — « Plan de la semaine » (`plan/` in `:feature:today`, `WeekPlanRoute`, a link under « Ta semaine »):
  `WeekPlanner` in `:core:engine` (`plan/`: `PlanInput`, `PlannedDay`, `PlanKind`, `PlanChoice`) runs the daily
  suggestion day after day, Monday to Sunday: what was eaten on a day logged, the user's choice, the leftovers still
  good, else the suggestion of the day without the dishes of the days before; a dish that keeps is cooked for two days
  before a day the user rarely cooks (« Le samedi en double couvre ton dimanche »). Only the user says that someone
  else cooks: the rhythm cannot tell a day eaten out from a day not logged. `WeekPlanReader` in `:core:data` (Room
  version 12, `plan_choices`), on `Suggester.input`. Each day to come opens a sheet: Tiop's proposal, « Quelqu'un
  cuisine », another dish, or buying it. Checked on the S23: the plan, a choice and back.
- [x] **TIO-48** — « Courses » (`shopping/` in `:feature:today`, `ShoppingRoute`, from « Liste de courses » of the plan):
  `ShoppingRules` in `:core:engine` (`shopping/`: `Shop` Market or Supermarket by category, `ShoppingNeed`) sums the
  grams of each food over the dishes to cook from today on, for the user's portion, the household and the days each
  covers, without the fridge; a food counted by the piece is bought whole. `ShoppingReader` in `:core:data` (Room
  version 13, `shopping_marks`: ticked, price, items added by hand, per week; `ShoppingStores`): ticking puts the
  food into « Ton frigo » and keeps it on the list as bought; « Envoyer à Cauri » sends each item ticked with a price
  (`PendingExpense` now takes no position for a shop). The page: « Total prévu », « Déjà acheté », « Reste », an
  item typed as usual (read by the pantry parser), the market then Carrefour with their totals, a sheet per item
  (price, « Acheté », « Retirer »). Checked on the S23: the list of the plan.
- [x] **TIO-49** — collections of recipes: `RecipeCollection` in `:core:engine`; Room version 14 (`collections`,
  `collection_dishes`, deleted with their collection), `CollectionRepository` in `:core:data` (`collection/`).
  `CollectionsViewModel` in `:feature:recipes` (`collections/`) serves both places: `CollectionChips` after the
  filters of « Toutes les recettes » (a collection chosen keeps its dishes; « Renommer », « Supprimer la
  collection ») and `CollectionSheet` from « Ajouter à une collection » on the recipe page (tick the collections, or
  « Nouvelle collection »). `allRecipesContent` now takes `RecipesLinks`. Checked on the S23: create, filter, delete.
- [x] **TIO-50** — a menu to send when someone else cooks: `Menu` in `:core:engine` (`share/`), `MenuReader` in
  `:core:data` (the lines scaled for the household and the days, as on the recipe page), `menuText` and `sendMenu`
  in `:core:design` (`share/`: the dish and the people, the days, « Les courses », « La préparation », the link;
  WhatsApp when installed, else the share sheet). « Envoyer à quelqu'un » on the recipe page (for the people shown)
  and « Envoyer le menu de mercredi » on the plan, for the next day to cook. Checked on the S23 up to the buttons;
  sending was not tried, so as not to open WhatsApp on the user's chats.
- [ ] **TIO-51** — a meal from the photo of its plate: « Prendre une photo du plat » in « Enregistrer un repas »
  (`PlatePhotoLink`: the camera, a JPEG). `MealRecognizer` in `:core:data` (`recognize/`): first the user's own
  photos (`MealPhotos`: the photos kept in the app's files, a 64-bit difference hash; `PhotoRules` in `:core:engine`:
  the same plate within 8 bits, one dish only), then Claude among the likely dishes (`DishPicker`, `ClaudeDishPicker`
  with `DishPickAnswer`: a number of the list, the confidence and a second dish). High shows the dish, medium the dish
  and the second one, none opens the search. The photo is kept with the meal (`MealEntry.photoUri`), which makes it an
  example. `LogMealTools` groups what the screen uses. Left: an on-device image embedding in place of the hash (a new
  library), the reference photos through the Files API, and a check with a real plate and a key.
- [x] **TIO-52** — sharing with friends through a file: `SharedBundle` (recipes with their origins, collections,
  places; nothing personal), `SharedCollection`, `SharedPlace` and `ShareCodec` in `:core:sources` (`share/`);
  `SharedFiles` in `:core:data` (`share/`: `ofRecipe`, `ofCollection`, `ofPlaces`, `read`, `import`; an imported
  place comes as « À essayer », a recipe already on the phone is left as it is). `sendTiopFile` in `:core:design`
  (`share/`, a `FileProvider` on the cache folder `shared/`) sends it through the share sheet. Links: « Partager la
  recette » on the recipe page, « Partager » on a chosen collection, « Partager mes lieux » on « Carte ». A JSON file
  opened or shared to Tiop opens « Un partage » (`ImportFileRoute(uri)`, `sharedFileOf`, `AppOpening.file`): what it
  holds, all ticked, then « Importer ». Checked on the S23: a file of a collection and a place opened, not imported.
- [x] **TIO-53** — the palette « Vert sur blanc »: `TiopPalette` renamed by colour (`green`, `greenStrong`,
  `greenSoft`, `greenInk`, `amber…`, `red…`, `blue…`; terracotta and leaf merged into green) and `surfaceMuted` for
  fills inside a card. Classic cards get a 1 dp shadow; photo placeholders are `surfaceMuted`; the icon and the
  launch screen are green (`tiop_green`); `TagTone` is Amber, Green, Red, Blue. Checks pass; not yet seen on a phone
  (none connected).
- [x] **TIO-54** — the recipe page ends with `TiopActionTiles` (`ActionTile`): Source (the origin's page, hidden for a
  recipe written for Tiop), Collection (named after the collection that holds it, or « Aucune ») and Partager, which
  opens `RecipeShareSheet` (the message of TIO-50, or the Tiop file of TIO-52). « Commencer la cuisson » became
  `TiopCookFab` « Allons-y », floating at the bottom right with the white mascot (`MascotColors.eyeOutline`); the
  list keeps 104 dp free under it. Not yet seen on a phone.
- [x] **TIO-59** — the recipe page: `TiopMediaGallery` is a pager (dots and « 2 / 4 » on the frame, no thumbnails),
  « Glisse pour voir la vidéo et la photo » under it; « Pour ta journée » is left out when the energy is unknown;
  « Adapter avec l'IA » follows the ingredients as chips (`AdaptWishes`: « En 15 min », « Avec ce que j'ai »,
  « Pour deux jours », then « Autre chose… »), a chip opening `AdaptSheet` with its wish already running;
  `TiopCookFab` slides away while scrolling down and back up (`TiopMotion.fabEnter`/`fabExit`); `TiopTextLink` shows
  its touch as a pill. Not yet seen on a phone.
- [x] **TIO-55** — the « + » beside the bottom bar (`TiopAddFab`, the bar's new `action` slot) opens
  `TiopQuickAddSheet` « Ajouter » (`QuickAddSheets` and `AddSheet` in `:app`): « J'ai mangé » (« Enregistrer un
  repas »), « Photo du plat » (`navigateToPlatePhoto`: the camera opens at once, `rememberPlatePhoto`), « Mon frigo »
  (`navigateToPantry`), « Une recette » (`ImportRecipeSheet`, now public) and « Un lieu » (`AddPlaceSheet` in
  `:feature:places`: a name, the position of the phone, kept as « À essayer », then its page). The « + » of
  Historique opens the same sheet. The selected tab is `greenSoft` with `greenInk` in Classic. Not yet seen on a phone.
- [x] **TIO-58** — recipes as rich rows: `TiopRecipeRow` is the « ligne riche » card (88 dp photo, two 24 dp badges) and
  `TiopRecipeCard` the 156 dp card of a row that scrolls sideways (badge on the photo); no recipe has a cook button any
  more (`RecipeDisplay.cookDescription` removed). `TiopTag` is 24 dp with an optional status icon. In `:core:engine`:
  `PantryRules.missingCount` and `RecipeHighlightRules` (`RecipeHighlight`: too much fat, good in protein, good in
  vegetables, quick, few vegetables). `RecipeInsightReader` in `:core:data` gives each recipe's `RecipeInsight`
  (missing ingredients, `null` while the fridge is empty; highlight for the user's portion), off the main thread.
  « Toutes les recettes »: one list of rows with « Tu as tout » / « Il manque n ingrédient(s) » and the highlight;
  chips Tout, Rapide, Camerounais, Sucré. « Pour toi »: the pick, then `RecipeShelf`s (`Shelf`: Avec ce que tu as, En
  moins de 20 minutes, Plats du quotidien, Plats camerounais, Desserts, Nouveautés), each with « Tout voir », which
  opens « Toutes » with its filter. Not yet seen on a phone.
- [x] **TIO-56** — Réglages and « Santé et nutrition » get structure. New catalogue components in `:core:design`:
  `TiopProfileCard` (the balanced mascot on a white badge, the first name and the household in one line; it opens the
  first name), `TiopSettingsSection` (title in Outfit 17, `TiopType.sectionTitle`), `TiopSettingsRow` (a 32 dp tile of
  colour with a white icon, the value plain, as a status with a green dot or as an action, `SettingsValueTone`, a
  chevron, or a `trailing` control), `TiopInlineSegmentedControl` (« Classique · Verre » on its row, no sheet),
  `TiopBanChip` and `TiopAddChip` (« Jamais dans mes plats » is now a card of chips with its line). `TiopHealthSyncRow`
  has its tile and the row « Dernier envoi ». New palette token `inkFaint` (chevrons, footer) and twenty line icons
  from the mockups. « Liens » gains « Sources de recettes » with the count of channels (`SettingsViewModel` reads
  `ChannelRepository`); « Recettes » is gone; « Rappels » keeps its own section. Not yet seen on a phone.
- [x] **TIO-60** — the app answers the touch (`interaction/` in `:core:design`): `tiopClickable` and `tiopSelectable`
  give every touch its ripple and a light haptic tick (`ContextClick`, `SegmentTick`), `pressScale` with
  `rememberPress` makes buttons, chips, cards, tiles and the floating buttons sink to 96 % and spring back, and
  `rememberSuccessFeedback` confirms a meal saved and « J'ai fini ». `TiopTabSwitch`'s capsule slides and follows a
  swipe (`position`); « Recettes » is a `HorizontalPager` of its two pages. Screens open growing from 96 %, tabs rise a
  little, and `Modifier.appear(index)` makes the first rows and cards of a list come one after the other.
  « Surprends-moi » shows Tiop thinking for 0.9 s (`RecipesUiState.thinking`, `TiopLoader(atOnce)`). Everything
  respects reduced motion. « Autre chose » of Aujourd'hui shows Tiop thinking 0.8 s before its dishes. Not yet seen on
  a phone.
- [x] **TIO-61** — needs estimated for a partial profile: `DailyNeedsImpl.needsOf` counts a reference adult of 35 years
  (a woman of 60 kg and 160 cm, or a man of 70 kg and 170 cm) for what the profile lacks, and says so
  (`DayNeeds.estimated`, `PortionNutrition.estimated`); the basis stays the user's own. The recipe page says « Ce sont
  des estimations : complète ton profil » (`RecipePageLinks.onOpenProfile`), the goal card of the nutrition pages « …
  · estimation, complète ton profil »; « Santé et nutrition » still shows no need. « Bienvenue » asks the body since TIO-62.
- [x] **TIO-57** — « Aujourd'hui » becomes a scrolling page: the header with the mascot in a round of the mood's soft
  colour and the gear; `TiopSuggestionCard` with the dish's photo (« Suggestion du jour » and the time on it), Tiop's
  sentence, two `TiopStatusPill`s (`NutrientHighlights` in `:core:engine`: a nutrient it brings well, then an excess
  or a lack, from one portion against today's needs), « Je cuisine » / « Autre chose »; « Tu as déjà mangé ? »
  (`TiopPromptCard`), replaced once a main meal is logged by « Ton bilan du jour » (meals and kcal); « Il te reste »
  (`TiopIconRow`); « Ta semaine » (`TiopSectionHeader`, `TiopWeekStrip` now draws `DayBalance` dots from
  `WeekJudge.balanceOf`, three `TiopStatTile`s, « Voir le bilan » opens Historique, the plan link kept); « Vite fait,
  moins de 20 min » (`TiopRecipeTile`s from `QuickDishReader` in `:core:data`, with `PantryRules.missingOf`; « Tout
  voir » opens Recettes); « À acheter près de toi » (the two nearest places with a dish, « Carte »); « Le savais-tu ? »
  (`TiopTipCard`, `NutritionTip` and `TipRules` in `:core:engine`, never the tip of the preference `lastTip`), which
  opens « Ton bilan du jour » with the nutrient's sheet (`DaySummaryRoute.nutrient`). The new components are on the
  page « Composants », artboard « Compagnon et ajouts récents », with those of TIO-55 to TIO-65. Checked on the S23.
- [x] **TIO-62** — Tiop becomes a companion. `TiopDoodleBackdrop(tone)` (`backdrop/`: the soft gradient, a glow and
  the food doodles and confetti of the mockups) behind « Bienvenue » and « Bien joué ». The mascot gets `MascotFace.Happy`
  and `MascotReaction` (Wave, Cheer, Proud, Think), set on `TiopMascot`; `TiopSpeechBubble` is shared with
  `TiopSpeech`. « Bienvenue » has four steps (`WelcomeStep`: first name, meals and household, the body, then the
  energy of the day computed by `DailyNeeds`), each skippable, sliding one into the other. « Bien joué »
  (`MealDoneRoute` in `:feature:history`, after « Enregistrer ») cheers the meal with its balance and the week's
  vegetables. `TiopCoachTip` shows a tip once (`CoachTip`, `CoachTipRepository` in the preferences): « Adapter avec
  l'IA » on the first recipe page, the « + » on Aujourd'hui. Tiop sleeps on Aujourd'hui from 22:00 to 6:00, and about
  forty sentences now speak as Tiop, to « tu ». Checked on the S23: both tips and Aujourd'hui.
- [x] **TIO-63** — every recipe has a photo: the catalogue tool searches Wikimedia Commons for the recipes without one
  (`CommonsPhotoFinder` in `:core:sources`, `commons/`: JPEG, PNG or WebP, CC0, public domain, CC BY or CC BY-SA,
  800 px wide), by the name without what is in parentheses, the names of `tools/catalogue/photo-names.json` (English
  names of the Tiop recipes), then the name without its area when two words are left. A photo is taken when its title
  or description holds the name's words one after the other (`showsDish`, with `searchKey`); a name of one word also
  needs a word of food. `tools/catalogue/refused-photos.json` lists the pages seen to show something else. The answers
  are cached in `tools/catalogue/build/commons/`. `PhotoCredit` (author, licence, page) in `Dish.photoCredit`; Room
  version 15 (`photoAuthor`, `photoLicence`, `photoPage` on `dishes`). The recipe page shows « Photo : author ·
  licence ». A recipe still without a photo is left out and kept in `tools/catalogue/no-photo-recipes.json` (never
  delete it; a recipe leaves it once it has a photo). Catalogue version 6: 209 recipes, 116 photos from Commons, 178
  left out (Sanga and Corn chaff among them). Checked on the S23 (209 recipes imported, 180 dishes retired) and on the
  emulator (« Photo : author · licence »).
- [x] **TIO-64** — recipes in French and English: `RecipeText` (language, name, lines, steps) in `:core:engine`,
  `Recipe.texts` for the other languages and `Dish.language` for its own (`RawRecipe.language`: « en » for TheMealDB
  and Wikibooks, « fr » for Tiop's and the adapted ones). `Recipe.inLanguage(code)` swaps the texts without losing any,
  so a recipe read in French and saved again keeps both. Room version 16 (`dish_texts`, `dishes.language`);
  `DishRepository` gives every dish in the phone's language (`AppLanguage`: English, else French) and
  `DishSummary.otherNames`, which the searches of « Recettes » and « Enregistrer un repas » also read. The catalogue
  tool adds `tools/catalogue/translations/recipes.json` (written once by agents, never again) and reports the recipes
  without one; catalogue version 7, every recipe translated. `RecipeTranslator` (`ClaudeRecipeTranslator`,
  `TranslationAnswer`) translates what the phone discovers, imports or adapts, in `RecipeDiscoveryImpl.keepAside`, when
  a Claude key is set. The line parser reads « une pincée » and « environ 2 tasses ». Checked on the emulator in French
  (Aujourd'hui and a recipe page) and on the S23: the migration from 15, the dishes in French, « peanut » finding
  the Maffé and the Ndolé.
- [x] **TIO-65** — a soft background for the Classic style: `TiopDoodleBackdrop(quiet = true)` (the soft green fading
  to white by three quarters of the screen, the circles and the foods at 55 % of their strength, no glow nor
  confetti; the first, fainter try went unnoticed), drawn behind the whole
  app by `TiopBackdrop(doodles = true)` in `TiopApp`; component previews keep the white. The Classic cards' shadow is
  the `shadow` colour at 35 % (`CLASSIC_SHADOW_ALPHA` in `glassColors`). Checked on the S23 in Classique, then the
  phone was set back to Verre.
