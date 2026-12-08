# Blockers and decisions to review

Points that need a decision, a key or a phone. Each says what is blocked and what was done meanwhile.

## Decisions

- **Claude key for the catalogue tool (TIO-13, TIO-15).** The tool matches ingredients through aliases only. The
  model step exists in the app (`IngredientMatcher` in `:core:ai`), but the tool cannot use it: the Claude client
  lives in an Android module. Proposal: move `ClaudeApi` and `AnthropicClaudeApi` to a pure JVM module (logging
  through a function instead of `android.util.Log`), then let the tool ask Claude for the unmatched names with
  `ANTHROPIC_API_KEY` and cache the answers in `tools/catalogue/picks.json`. Until then, `picks.json` can be written by
  hand: it maps an ingredient name, as the report lists it, to an ingredient ID such as `fao-04_018`.
- **English names of the USDA foods (TIO-15).** The USDA table, added on 2026-12-08 for the foods the FAO table lacks,
  has no French names. They show in English where the user searches foods, such as « Jamais dans mes plats ». A
  translation of the names most used (by the model once a key is set, then kept in the asset) would fix it.
- **Structured output restricted to an enum (TIO-13).** The ticket asks for an `enum` of the candidates. The answer
  class gives a fixed schema, so Claude answers a number instead, and a number outside the list counts as « none ».
- **Portion of one meal a day (TIO-20).** The ticket says the portion grows when the user eats fewer meals, without a
  figure. It is 1 standard portion for three meals a day or more, a quarter more for each meal less (1.5 for one meal
  a day), then a quarter more on a sport day. Computing it from the day's energy target would be closer, but needs the
  dish's nutrition, which is often unknown.
- **The rhythm is computed, not stored (TIO-23).** The ticket stores `RhythmStat` in Room and refreshes it after each
  log. It is computed from the meals when read instead, as the nutrient statuses are: no copy to keep in step after
  an edit or a deletion, and eight weeks of meals read in a few milliseconds. A table can come back if it ever gets
  slow.
- **`TiopMotion` in the Kit.** It was copied from Griot. Moving it to the Kit would share it; it changes the Kit.
- **FAO licence.** The WAFCT 2019 table is for non-commercial use, share-alike. To check before any public release.
- **Page « Composants ».** New components are not in the catalogue artifact yet: `TiopSaveField`, `TiopEntrySheet`
  (async save), `TiopSegmentedControl`, `TiopListRow(subtitle)`, `TiopRecipeMedia` (TIO-17), `TiopInfoChip` (TIO-19),
  `TiopAnswerButton` (TIO-21). `TiopSuggestionCard`, `TiopWeekStrip` and `TiopAskField` (TIO-25) follow the page.
  `TiopSection` and `TiopSectionLabel` (TIO-38) are the small titles of a page, shared since then.
- **« C'est bien {plat} ? » (TIO-21).** The mockup writes « C'est du ndolé ? », but French needs the right article
  (du, de la, des) for each dish, which Tiop does not know. The question reads « C'est bien Ndolé ? » for now.
- **Size of the Wikibooks photos (TIO-17).** Coil 3.6.3 loads the photos since 2026-12-08 (3.7 needs compileSdk 37.1
  in the Kit). The Wikibooks photos are the original files, sometimes several megabytes for a 52 dp thumbnail. Asking
  Wikimedia for a thumbnail (`Special:FilePath/{file}?width=600`) in the crawl would save data.
- **Chip of the base cuisine (TIO-17).** The ticket lists a chip for the base cuisine (« Camerounais »). It is left
  out for now: the app does not sort dishes by cuisine, and the catalogue gives an area to few of them. It can come
  back later: TIO-43 gave twelve dishes the area « Cameroonian », but the app still does not sort by cuisine.
- **Lint and a « % » in a text (TIO-37).** `lintDebug` reports `goal_gain_muscle_effect` (« 10 % ») as a bad format
  string. The text is never formatted, so it shows well; `formatted="false"` on it would silence lint. Lint is not
  in the required checks.
- **Other lint errors.** `lintDebug` also reports locales read in a non-observable way in composables (Aujourd'hui,
  Historique: `Locale.getDefault()` instead of `LocalConfiguration`) and four settings texts without English (units
  and « Samsung Health »). None breaks the app. The calls that needed Android 14 (`LocalDate.ofInstant`) were fixed.
- **Dish nutrition page (TIO-38).** Tiop's sentence is a fixed one per pattern; `SuggestionWriter` writes it once a
  model is set. « Nutrition inconnue » opens nothing yet: there is no ingredient editing. The suggestion card of
  Aujourd'hui has no summary to open the page from, so the page opens from the recipe page and from a meal of
  Historique. The nutrient sheets come with TIO-40.
- **Nutrient sheets (TIO-40).** « Où en trouver » gives each ingredient the grams the catalogue's dishes usually put
  in one portion (the middle of their lines), not a fixed portion per kind of food: a fixed portion made dried thyme
  the first source of iron. USDA foods show their English names there (see above). The texts « À quoi ça sert »
  follow the NIH Office of Dietary Supplements fact sheets and the WHO for salt and sugars; they were not reviewed by
  a dietitian.
- **Reminders (TIO-26).** « Autre chose » in the suggestion's notification opens Aujourd'hui, where the button of
  the same name is, rather than the sheet itself. The card of Aujourd'hui does not change with the morning answer
  yet; only the notifications and the rhythm use it. WorkManager may run a reminder a little late when the phone
  sleeps (Doze): on the emulator a job ready at its time waited minutes while the app was frozen in the background. The meal time is learned from a week of main meals, half an hour before their middle time.
- **Pantry (TIO-27).** The ticket names `TiopCheckbox` rows; the mockup « Garde-manger » shows chips, which the page
  follows (`TiopFilterChip`). The dictation is the phone's own recognizer, not the « J'écoute… » card of the mockup.
  What is heard is matched by the alias table only (`PantryParser`); `PantryDictation` with a model comes once a key
  is set. The suggestion of the day does not count the pantry yet: `Suggester` would need one more dependency.
- **Places (TIO-28).** A place is created only from a bought meal, so « À essayer » (a place not tried yet) has
  nothing to show until something adds such places (TIO-16 discovery, or a « + » on the map). The hours are typed
  on the place page (« 7:00 - 22:00 »), one range for every day. The map uses OpenStreetMap's own tile server, fine
  for one user; many users would need a tile provider.
- **Activity and weight (TIO-42).** « Heure du repas » shows 12:00 – 14:00 until the user sets it: it is not learned
  from the history yet, and no rule uses it so far (the activity of today counts once a session has ended, for a user
  who eats after the sport). The sport days seen in four weeks are offered under « Ton rythme », not under the sport
  row. The rationale screen of Health Connect keeps its layout, with the new texts.
- **Packaged foods (TIO-09).** A scanned product is one serving (the label's, 100 g without one or above 500 g, which
  is the package), but the meal's portion still follows the user's meal size: with one meal a day, a yogurt counts 1.5
  servings. The scan has no mockup; it follows the page « Composants ».
- **Pages that are not dishes (TIO-15).** The Wikibooks crawl brings a few pages that are not dishes, such as « Cake
  Pan Goop » (a pan grease). A list of titles to leave out, or a check on the category, would remove them.

## Phone checks waiting

- TIO-19: the cooking timer outside the app. It needs « Autoriser » on the notification prompt, shown the first time a
  timer starts. Then start a timer, leave the app: a notification counts down, and « C'est prêt ! » rings at the end.
  On Android 14 exact alarms are off by default, so the ring may come a little late unless « Alarmes et rappels » is
  allowed for Tiop in the system settings; a link to that setting could be added if it matters.

- TIO-15: the first launch after the update imports the catalogue (about 700 recipes) after the food table. Check
  the time it takes on the S23 and that the user's data stays.

- TIO-28: checked on the S23 up to « Nouveau lieu » (empty « Carte », the position allowed and read). Left: log a
  real bought meal there, name the place and save; then « Carte » shows it on the map, and its page shows the price and « Y aller ». This saves a
  real meal and a real place: do it with a real bought meal. On the emulator the position request never answered
  until a 10-second limit was added.

- TIO-42: the four reads are allowed on the S23, but Health Connect holds nothing of the last 30 days (no step,
  no session, no calorie): Samsung Health does not share its data with Health Connect yet. In Samsung Health,
  Paramètres, Health Connect, let it write the steps, the exercise, the active calories and the weight; the next read
  (at start or daily) then brings them.

- TIO-16: the catalogue of the phone already holds nearly every recipe of TheMealDB and of the Wikibooks Cookbook,
  so « Découvrir » and the weekly job mostly find dishes already there; they are opened from the catalogue. A search
  of the sources finds what the names of the catalogue miss (« kimchi » found three Wikibooks recipes on the S23).
  Most Wikibooks recipes have no time, and « Nouveautés » keeps only those made in an hour or less: it stays empty
  until the sources give recipes with a time. « Garder la recette » was not touched on the phone, to keep its
  catalogue as it is; the tests cover it. The offline line was not checked on the phone (no airplane mode).

- TIO-43: the twelve Cameroonian recipes of `tools/catalogue/tiop-recipes.json` were written by Claude for Tiop and
  wait for the user's review (quantities, steps, names). The tables lack three Cameroonian foods, so their nutrition
  uses the closest food: eru and okok (Gnetum leaves) count as cassava leaves, morelle as amaranth leaves, njansang
  as egusi; mbongo spices, pèbè and kanwa count as 0 g, like other spices. Catalogue version 2 imported on the S23 in
  about 35 seconds, with the twelve dishes. « Poulet DG » opens on the phone (« Recette : Tiop », no « Voir la source »). A chicken now
  counts its edible part only (900 g for a whole one, 85 g for a piece), so its portion went from 1 559 to 1 327 kcal
  (catalogue version 3). Dishes with piment stay hidden for a user who keeps it out, as they should.

- Catalogue of African dishes (2026-12-08): 391 recipes, 206 with complete nutrition. 332 of them had no servings, so
  4 were assumed. The Wikibooks copies of Eru, Mbongo Tchobi (two pages) and Sangah are left
  out through `tools/catalogue/dropped-recipes.json`: version 5 holds 387 recipes. Most Wikibooks dishes have no kind, so « Autres plats » is the largest group of « Toutes les recettes ».

- TIO-29: Tiop's side is done, and Cauri's is merged (CAU-59). On the S23 both apps are installed, Tiop holds
  `com.cauri.debug.permission.LINK`, and « Cauri » reads « Connecté »: the read runs without error. It found no
  expense: the latest food expense in Cauri (« Alimentation », a category Cauri counts as food by its name) is from
  2026-11-16, older than the week read. The next food expense in Cauri reaches Tiop at the next read (daily or at
  start). The dish to buy, « J'y vais » and « C'était quoi ? » are covered by the tests only: the phone has no place
  with a price yet. `TiopPlaceBox` and `TiopNote` are not on the page « Composants » yet: add them there. Walking
  minutes are not on the buy card yet (the mockup shows « 8 min à pied »): they need the position, which the card
  does not wait for.

- TIO-44: the weekly check was not run on the phone (WorkManager does not run a periodic job before its time); it
  comes with the next weekly run. No Gemini key is saved, so the videos are kept with their title, description and
  link only; the reading by Gemini is covered by the tests only. The model is the Flash model of the highest version
  the key lists, « gemini-2.5-flash » when the list cannot be read. A channel of places (« Carte ») is not read yet:
  the places named in a video would need their position, which a video does not give.

- TIO-45: without keys on the phone, only pages with schema.org data were imported for real; Claude for the other
  pages and the photos, and Gemini for the videos, are covered by the tests only. The ticket names a photo « taken or
  chosen »: only choosing one is built (the photo picker); taking one needs the camera through a file provider.
  « Recettes » has no way to delete an imported recipe yet.

- TIO-46: without a Claude key, the adaptation itself is covered by the tests only. The changes are listed in the
  sheet, not marked line by line on the recipe page, which would need the original beside it.

- TIO-48: the items carry the names of the food tables (« Ail, chair, cru », and English names for the USDA foods),
  not the shop names; the aisles of Carrefour are not known, so the supermarket items are not sorted by aisle. The
  prices are typed by the user: Tiop has no prices of the market. The weight of a piece comes from the food table,
  which few foods have, so most items are in grams.

- TIO-49: « Ajouter à une collection » is on the recipe page only; the long press on a recipe card is not built.

- TIO-51: the local match uses a difference hash of the photo, which finds the same plate shot again but not the same
  dish on another plate. The spec asks for an on-device image embedding: it needs a new library in the Kit (MediaPipe
  Image Embedder and its model), so it waits for the user's go-ahead. Claude gets the photo and the names of the
  candidates, without a reference photo per candidate (the Files API is not wired yet). No photo was taken on the
  phone: the camera and a Claude key are the user's.
