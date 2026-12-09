# Tiop — tickets

> Working document for Claude Code. The references are the documents kept in Claude: the product specification
> (https://claude.ai/artifact/S9YZGhhmFBYfGqaeKebgZx), the design system (https://claude.ai/artifact/6H2jbzneQPmhSx9BseVsPV)
> and the screens canvas (https://claude.ai/artifact/9hAVQnihiptkBamtpzxKpA). If this file and the specification
> differ, the specification prevails; update this file when it changes.

Indicative sizes: S for a day at most, M for two or three days, L for about a week.

User-facing texts are quoted in French, the app's default language. Mockups are artboards of the screens canvas, named
here by their title. Every screen exists twice, on the page « Version actuelle » (Classic) and on the page « Essai
glass » (Glass), and both must be built. Graphic components are named by their code name from the page « Composants »;
a screen uses only those components. Names, dishes, prices and figures in the mockups are examples.

## Status

TIO-01 (project skeleton, theme, the two styles, navigation) is written in `../ticket.md`. Numbers are kept in blocks so
tickets can be written in any order: TIO-02 to TIO-09 for the remaining foundations (database, mascot, logo and launch
screen, AI providers), TIO-10 to TIO-19 for the recipe catalogue, TIO-20 to TIO-29 for the daily loop (suggestion
engine, meal logging, leftovers, places) and TIO-30 to TIO-42 for nutrition and Samsung Health. All of them are written; the phase 2 and 3
features are TIO-44 to TIO-52, at the end, and design updates to built screens start at TIO-53. Some tickets still name others by subject (« the database ticket »,
« the recipe page ticket »); each subject is named in the ticket that holds it.

## Order of work

The catalogue comes before nutrition and before the suggestion engine, because both need dishes with ingredients in
grams. Its sources are TheMealDB and the Wikibooks Cookbook, both free: they build the base catalogue, then keep
feeding discovery. YouTube channels, shared links and the user's own logs come later and go through the same
normalization, so every source lands in the same shape.

The base catalogue is built once, on the developer's machine, and ships in the app as a versioned asset. Normalizing a
recipe (units to grams, ingredients matched to the food composition table) costs model calls; doing it once keeps it
consistent and spares every user that cost. On the phone, the same adapters only serve discovery and updates.

Nutrition is built from the inside out. The profile and the needs come first, because every status depends on them,
and they are pure Kotlin with no screen. The composition data and the dish calculation come next; they need the
database ticket. The components follow, then the screens that use them, in the order a user meets them: the settings
that set the goal, the dish page, the daily summary, the nutrient sheet. Sending to Samsung Health comes last, once
meals are logged and their figures are stable.

## Phase 1 · Foundations

### TIO-02 · Complete « Bienvenue » and « Toi »

« Bienvenue » asks the three things Tiop cannot infer: « Ton prénom » (a `TiopTextField`), « Repas par jour » (1, 2
or 3, a `TiopSegmentedControl`) and « Tu cuisines pour » (« 1 personne », « 2 », « Plus »). « C'est parti » saves
them and opens Aujourd'hui; only the first name may stay empty.

- Réglages gets the section « Toi » of the mockup: « Prénom », « Repas par jour », « Personnes » and « Cuisine de
  base » (« Camerounaise » by default, the area the catalogue favours), above the row « Santé et nutrition » (TIO-36).
- « Plus » opens a number entry; the household size is at least 1.
- The base cuisine is a preference stored with the others; it only weighs the suggestion (TIO-24), it never hides a
  recipe.

Size: S. Dependencies: TIO-01. Mockups: « Bienvenue », « Réglages ».

### TIO-03 · Store ingredients and dishes

The database ticket. Room entities for the catalogue, with stable string IDs and a `userId` on every user-owned row
(spec, « Data model »): `Ingredient` (name, category, nutrients per 100 g of edible part, each nullable, the
`addedSugar` flag, density, average weight per piece, source and FAO code), `IngredientAlias` (name, language),
`Dish` (name, prep time in minutes, keeps for N days, tags, area, category, bought or cooked, photo and video URLs,
user-edited and user-removed flags), `DishIngredient` (grams per portion, preparation raw or cooked, or the raw text
of an unmatched line), `DishStep` and `RecipeOrigin` (TIO-10).

- Repositories for ingredients and dishes, with their fakes as test fixtures of `:core:data`.
- Every schema change from now on ships with its migration; the schema JSON is committed.
- A dish whose ingredients are all known has complete nutrition (TIO-33); the repository says so without computing it.

Size: M. Dependencies: TIO-30.

### TIO-04 · Draw the mascot and its moods

`TiopMascot`, the cooking pot with chameleon traits, drawn in Compose from the logo artifact
(https://claude.ai/artifact/6KrZyrx2r2FTHhVEwfky8h): body colour from the mood, eyes that move independently, the
curled tail as a handle. One composable per mood of the logo artifact (pleased, eyebrow raised, asleep, focused,
searching), selected by `Mood`.

- `TiopGreeting` (« Bonjour {prénom} » in Outfit 28 sp, the date above) and `TiopSpeech` (mascot 44 dp and a bubble)
  from the page « Composants ».
- The mood of the day comes from the week (TIO-23): balanced is `Balanced`, a missing vegetable or protein `Alert`,
  Sunday or nothing to do `Rest`, otherwise `Suggestion`. It sets the theme's accent (TIO-01).
- Motion is short and stops when the system asks for reduced motion.

Size: M. Dependencies: TIO-01. Mockups: page « Composants » (« Navigation, champs et mascotte »), « Suggestion du
jour ».

### TIO-05 · Animate the loaders

The five waits of the board « Loaders », all built on `TiopMascot`: the AI thinking (eyes up, steam), photo
recognition (eyes sweeping, colour changing), cooking (the lid lifting with the steam), recipe import (a handle that
stirs) and the default wait (the pot breathes and blinks).

- Each loader has a TalkBack label and stops animating under reduced motion.
- A wait shorter than 300 ms shows no loader.

Size: S. Dependencies: TIO-04. Mockup: « Loaders ».

### TIO-06 · Add the logo, the app icon and the launch screen

The adaptive icon (terracotta, the mascot's silhouette) and the monochrome icon from the logo artifact, and a launch
screen through the SplashScreen API on terracotta, which hands over to « Bienvenue » or Aujourd'hui.

Size: S. Dependencies: TIO-04.

### TIO-07 · Route AI work to the best provider

`:core:ai` holds one interface per capability (`DishRecognizer`, `RecipeNormalizer`, `VideoRecipeExtractor`,
`SuggestionWriter`, `PantryDictation`); each implementation declares what it needs, and a router picks the best one the
phone can run, in the order of the spec: a Claude key, then a Gemini key for YouTube videos only, then the on-device
model, then nothing (structured sources and manual entry).

- The Claude client calls the Messages API with structured outputs (a JSON schema in `output_config.format`); an answer
  that must be one of a known set uses an `enum`.
- Keys are kept in storage encrypted with the Android Keystore; the model ID is a setting, « claude-fable-5-2 » by
  default.
- Réglages gets the section « Intelligence artificielle »: « Claude » (model and « clé enregistrée » or « ajouter une
  clé »), « Gemini » (« Vidéos YouTube ») and « IA du téléphone » (« En secours »). A key is entered once and never
  shown again.
- No call ever blocks a screen: every capability has a fallback without a model.

Size: M. Dependencies: TIO-01. Mockup: « Réglages ».

### TIO-08 · Keep foods out of the dishes

The `Exclusion` table (ingredient and, optionally, preparation) and the section « Jamais dans mes plats » of Réglages:
tomato chips with the excluded foods and a dashed « Ajouter » that opens a search of ingredients, then « Toujours » or
« Seulement cru ».

- An exclusion is a hard filter of the suggestion (TIO-24), of « Pour toi » and of discovery (TIO-16): « no raw
  onion » still allows cooked onion, « no chili » removes it in every form.
- A recipe page that contains an excluded food says so at the top; it is never hidden from « Toutes les recettes ».

Size: S. Dependencies: TIO-03. Mockup: « Réglages ».

### TIO-09 · Scan packaged foods

Open Food Facts by barcode, for the packaged products the composition table lacks (cakes, yogurts, the Sunday snacks).
The camera reads the barcode with ML Kit; the product's nutrients per 100 g become an `Ingredient` with the source
« Open Food Facts ».

- A product already scanned is not fetched again; a product unknown to Open Food Facts opens a manual entry.
- Open Food Facts gives sugars, not added sugars: a scanned sweet product is flagged `addedSugar` when its category
  says so (biscuits, cakes, sweetened drinks, desserts).

Size: M. Dependencies: TIO-03, TIO-32.

## Phase 1 · Recipe catalogue

### TIO-10 · Define the recipe format and the source interface

One shape for every recipe, whatever its source, and one interface for every source, in `:core:engine` (pure Kotlin).
A `RecipeSource` lists, searches and fetches `RawRecipe`s; normalization (TIO-13) turns a `RawRecipe` into a
`NormalizedRecipe`: name, servings, total time, ingredients as `Ingredient` IDs with grams per portion and preparation
(raw or cooked), steps, area, category, tags, photo URL, video URL, and its `RecipeOrigin` (source, external ID, URL,
licence, authors or attribution line, revision).

- A recipe can have several origins after deduplication (TIO-14); the first one found is its primary origin.
- An ingredient line that could not be matched stays in the recipe as text, flagged, so nothing is silently dropped;
  the dish's nutrition then marks the affected nutrients unknown (TIO-33).
- Every recipe keeps a link to its origin, shown as « Voir la source » on the recipe page, with the attribution its
  licence requires.

Size: S. Dependencies: the database ticket.

### TIO-11 · Write the TheMealDB adapter

A `RecipeSource` for TheMealDB, API v1 with the test key `1`. The key is a setting, so a supporter key can replace it
if the app is ever distributed beyond friends, as TheMealDB asks for public store releases.

- The full list comes from the search by first letter (`search.php?f=a` to `z`); areas and categories from
  `list.php?a=list` and `list.php?c=list`; a single meal from `lookup.php?i=`.
- `strIngredient1` to `strIngredient20` and `strMeasure1` to `strMeasure20` become raw ingredient lines; blank pairs
  are skipped.
- `strYoutube` becomes the video URL, `strMealThumb` the photo, `strSource` the origin URL when present (else the
  TheMealDB page), `strArea` and `strCategory` the area and category.
- Requests are throttled and retried; a failure on one meal never stops the crawl.

Size: S. Dependencies: TIO-10.

### TIO-12 · Write the Wikibooks Cookbook adapter

A `RecipeSource` for the Wikibooks Cookbook through the MediaWiki API. It reads the recipe categories of
« Cookbook:African Cuisine » (Cameroonian, Nigerian, Ghanaian, Senegalese and the others listed there) and, for the
rest of the world, the category « Recipes with metric units », whose quantities are easier to convert.

- Category members come from `list=categorymembers`, with continuation; each page's wikitext and revision ID from
  `prop=revisions`.
- The adapter splits the wikitext into the infobox (servings, time), the ingredient list and the procedure; the rest is
  left out. Parsing the lines themselves is TIO-13's job.
- The origin keeps the page URL and revision ID, and the licence CC BY-SA 4.0 with the attribution « Wikibooks
  Cookbook contributors ».
- A page whose sections cannot be found is reported and skipped, never guessed.

Size: M. Dependencies: TIO-10.

### TIO-13 · Normalize ingredients and quantities

Turns raw ingredient lines into `Ingredient` IDs and grams per portion. Deterministic first, the model only for what
is left.

- A unit table converts mass and volume (g, kg, oz, lb, ml, l, cup, tbsp, tsp, pinch); volumes become grams through a
  density per ingredient, with water as the default. Counts (« 2 onions », « 1 clove garlic ») use an average weight
  per piece kept with the ingredient.
- Matching to the food composition table (TIO-32) goes through an alias table first (English, French and local names:
  « bitter leaf », « ndolé », « folong »). Lines still unmatched go to Claude with the line and five to ten candidate
  FAO entries; the structured output restricts the answer to an `enum` of those candidates or « none ».
- Every match keeps how it was made (alias, model, manual) and a confidence; low-confidence matches are listed in the
  build report (TIO-15) for review.
- Grams per portion are the recipe's total divided by its servings; a recipe without servings is assumed to serve 4 and
  flagged.
- Tests cover each unit, a count, a fraction (« 1 ½ cups »), a range (« 2–3 tomatoes », the middle is used), a line
  with a preparation (« 1 onion, chopped ») and an unmatched line.

Size: L. Dependencies: TIO-10, TIO-32, the AI providers ticket.

### TIO-14 · Merge duplicate recipes

The same dish from two sources becomes one recipe with two origins.

- Two recipes are candidates when their normalized names are close (accents, case and words like « recipe » or
  « easy » removed) and they share most of their main ingredients.
- A merge keeps the recipe with the most complete data as primary and lists the other origins.
- A merge can be undone from the build report, and the user's own recipes are never merged automatically.

Size: M. Dependencies: TIO-13.

### TIO-15 · Build and ship the base catalogue

A Kotlin command-line tool in `tools/catalogue`, run on the developer's machine, that crawls TheMealDB and the Wikibooks
Cookbook, normalizes and merges, and writes `catalogue-v<N>.json` into the app's assets with a review report.

- The tool reads the Claude key from the environment, never from the repository, and caches model answers so a rerun
  only pays for new lines.
- The report lists unmatched lines, low-confidence matches, merges and skipped pages, and the share of recipes whose
  nutrition is complete.
- The app imports the asset at first launch and after an update that raises `N`. An update adds and corrects recipes
  but never overwrites a recipe the user edited, and never brings back one the user removed.
- The first version is accepted when the Cameroonian recipes of the Wikibooks Cookbook are all present and at least 80 %
  of the catalogue has complete nutrition.

Size: M. Dependencies: TIO-11, TIO-12, TIO-14.

### TIO-16 · Discover recipes from the sources on the phone

« Toutes les recettes » browses the catalogue by area and category, with search, and reaches beyond it through the
same adapters: a search with no local result asks TheMealDB and the Wikibooks Cookbook, and « Découvrir » shows a
random recipe from them.

- A recipe fetched on the phone is normalized there: deterministic steps always, model matching only when a Claude key
  is set. Without one, unmatched ingredients stay flagged and the recipe shows « Nutrition inconnue » until they are
  fixed.
- A discovered recipe is cached and joins the catalogue only when the user saves it or cooks it.
- The weekly WorkManager job (on Wi-Fi, while charging) checks the sources for new recipes and offers them in
  « Pour toi » only when they fit the user's exclusions and time.
- Discovery works offline on the local catalogue and says so in one line when the sources cannot be reached.

Size: M. Dependencies: TIO-13, TIO-15, the recipes screens ticket. Mockups: « Recettes · Toutes », « Recettes · Pour
toi », « Fiche recette ».

### TIO-17 · Build the recipes screens

The recipes screens ticket. The tab « Recettes » with a `TiopTabSwitch` between « Pour toi » and « Toutes les
recettes ».

- « Pour toi » has three rows: « Sur un coup de tête » (one `TiopRecipeCard` with « Je cuisine » and
  « Surprends-moi »), « En moins de 20 minutes » and « Avec ce que tu as » (from the pantry, TIO-27, with « Tout est
  là » or « Il manque 1 ingrédient »). Recipes that break an exclusion (TIO-08) never appear.
- « Toutes les recettes » has a `TiopSearchField`, a row of `TiopFilterChip`s (« Tout », « Rapide », the base cuisine,
  « Sucré ») and sections by category with their count; the discovery of TIO-16 plugs into this screen.
- Each row shows the time and the source (« Claudy », « Mes recettes », « TheMealDB »).

Size: M. Dependencies: TIO-03, TIO-15. Mockups: « Recettes · Pour toi », « Recettes · Toutes ».

### TIO-18 · Build the recipe page

The recipe page ticket. `RecipeScreen`: a `TiopMediaGallery` (photos and the video, with the credit of each), the
name, the time, the exclusions it respects (« Sans piment ») and how long it keeps, the nutrition summary of TIO-38,
the ingredients with a `TiopStepper` for the number of portions, the steps, « Voir la source » with the attribution,
and « Commencer la cuisson ».

- The stepper starts from the automatic portion (TIO-20) and scales every quantity; quantities stay in the units a
  cook reads (« 1 boîte », « ½ oignon ») when the recipe gave them, grams otherwise.
- « Adapter avec l'IA » (« En 15 min », « Avec ce que j'ai », « Pour deux jours ») is phase 2: hidden until then.
- « Voir la vidéo » opens the origin's video.

Size: M. Dependencies: TIO-17. Mockup: « Fiche recette ».

### TIO-19 · Build the cooking mode

« Mode cuisson », opened by « Commencer la cuisson »: one step at a time, the screen kept on, `TiopProgressSegments`
for the steps, the ingredients of the step, and a `TiopTimerRing` when the step names a duration.

- « Précédent » and « Suivant » form a `TiopButtonPair`; the last step ends on « J'ai fini », which opens « Enregistrer
  un repas » (TIO-21) with the dish and the portions already chosen.
- A running timer keeps going in a notification when the screen is left, and rings at the end.

Size: M. Dependencies: TIO-18. Mockup: « Mode cuisson ».

## Phase 1 · Daily loop

### TIO-20 · Log meals and track leftovers

The meal logging ticket for the data. `MealLog` (dish, time, portion factor, cooked by whom, place and price when
bought, photo, Health Connect client record ID and last send) and `Leftover` (dish and remaining portions), in Room,
with their repository and fake.

- Portions start from the dish's standard portion and scale with the meals per day, the household size and the number
  of days a dish is cooked for; a sport day raises the default portion by a quarter. « Petite », « Normale » and
  « Grosse » are factors 0.75, 1 and 1.5.
- Cooking a dish that keeps for N days creates a leftover of the portions not eaten, at most N days of them; logging
  that dish again eats one portion of the leftover first. A leftover past its keeping time is dropped.
- These rules are pure Kotlin in `:core:engine`, covered by JVM tests.

Size: M. Dependencies: TIO-03.

### TIO-21 · Build « Enregistrer un repas »

The meal logging ticket for the screen. One tap when Tiop can guess: « C'est du ndolé ? » with « Oui, ndolé », the
likely alternative, and « Autre chose… » (a search of the catalogue, or a new dish by name). Then « Portion »
(`TiopSegmentedControl`: « Petite », « Normale », « Grosse »), « D'où ça vient » (« Fait maison », « Acheté ») and
« Enregistrer ».

- The guess comes from the leftovers, today's accepted suggestion and the frequent dishes, in that order. The photo of
  the mockup is phase 3 (photo recognition); until then the screen opens without it.
- « Acheté » asks for the place and the price (TIO-28) on the same screen.
- « Enregistrer » saves the meal, updates the leftovers and opens « Ton bilan du jour » (TIO-39).
- A new dish created here has no ingredients: its nutrition is unknown until they are added.

Size: M. Dependencies: TIO-20. Mockup: « Enregistrer un repas ».

### TIO-22 · Build « Historique »

The tab « Historique »: a `TiopTabSwitch` « Semaine » / « Mois », the week's line (« 4 repas sur 6 avec des
légumes »), Tiop's remark on the week, and one row per day with its meals (« Cuisiné à la maison · reste 1 portion »,
« Acheté · {lieu} », « Grignotage »).

- Each meal row opens its dish nutrition page (TIO-38) with the logged portion; each day opens its daily summary
  (TIO-39).
- A meal can be edited or deleted from its row; deleting it gives its leftover portions back.

Size: M. Dependencies: TIO-21. Mockup: « Historique ».

### TIO-23 · Judge the week and learn the rhythm

Pure Kotlin in `:core:engine`. Reads the meals of the last days and creates the state of the week: days since the last
green vegetable, whether each main meal had protein, the leftovers, and the dishes eaten in the last three days. Reads
the history per weekday and creates `RhythmStat` (probability of cooked, leftovers, bought, out), stored in Room and
refreshed after each log.

- The balance rules of the spec: green vegetables at least every three days, protein in every main meal, no dish twice
  in three days. A dish counts as green or protein from its ingredients' categories, never from its name.
- The week's state gives the mood of the day (TIO-04) and the rows of « Ta semaine » on Aujourd'hui.
- Tests cover a balanced week, five days without vegetables, a Sunday of snacks and an empty history.

Size: M. Dependencies: TIO-20.

### TIO-24 · Suggest today's meal

The suggestion engine, pure Kotlin. Reads the catalogue, the leftovers, the pantry, the places, the week's state, the
rhythm and the time available, and creates one suggestion and three alternatives. Code decides; the AI only writes
the sentence (`SuggestionWriter`, TIO-07), with a fixed sentence per pattern without a model.

- A leftover still good is suggested first, with nothing to ask.
- Exclusions (TIO-08) filter; the balance rules (TIO-23) score; recipes the pantry covers, the base cuisine and the
  weekday's rhythm add to the score; a dish eaten in the last three days is out.
- A suggestion is either a dish to cook (recipe, time, portions) or a dish to buy (place, price, distance), and the
  alternatives keep the week balanced.
- The same inputs always give the same suggestion; tests cover each rule.

Size: L. Dependencies: TIO-23, TIO-15.

### TIO-25 · Build « Aujourd'hui » and « Autre chose »

Aujourd'hui: `TiopGreeting`, the `TiopSuggestionCard` of the day (name, meta, Tiop's sentence, « Ok, je cuisine » or
« J'y vais », and « Autre chose »), then « Ta semaine »: a `TiopWeekStrip` and the rows « Légumes verts », « Protéines »
and « Restes ».

- « Ok, je cuisine » opens the recipe page with the portions; « J'y vais » opens the place and, with the Cauri link
  (TIO-29), sends the estimated expense.
- « Autre chose » opens a sheet with the three alternatives (each a `TiopRecipeRow` with its `TiopTag`) and « Ou
  dis-moi ce que tu as », a `TiopAskField` that sends the text to the suggestion as extra pantry.
- Once a meal is logged, the card becomes the summary of the day (TIO-39).
- The colour of the screen follows the mood (TIO-04).

Size: M. Dependencies: TIO-24. Mockups: « Suggestion du jour », « Suggestion à acheter », « Autre chose ».

### TIO-26 · Ask in the morning, suggest before the meal

Two notifications, scheduled with WorkManager. In the morning (7:45 by default), only when nothing is known for the
day: « Il y a quelque chose à manger aujourd'hui ? » with « Oui » and « Non ». Before the meal break (13:30 by
default, from the meal time learned in the history): the suggestion with « Ok » and « Autre chose ».

- « Oui » opens « Question du matin »: « Des restes », « Quelqu'un cuisine », « Déjà acheté ». The answer is logged and
  feeds the rhythm.
- No morning question when a leftover covers the day or the weekday's rhythm is nearly certain.
- Both times are settings; the notification permission is asked at the end of « Bienvenue ».

Size: M. Dependencies: TIO-25. Mockup: « Question du matin ».

### TIO-27 · Build the pantry

« Ton frigo »: `PantryItem`s (an ingredient and a present flag, no quantity) as `TiopCheckbox` rows grouped by
« Protéines », « Féculents » and « Légumes », and « Voir ce que je peux cuisiner », which opens « Avec ce que tu as »
(TIO-17).

- « Ouvre le frigo et dis ce que tu vois »: a microphone that records, then `PantryDictation` (TIO-07) turns the
  transcript into ingredients of the table and ticks them. Without a model, the transcript is matched by alias only.
- Cooking a recipe unticks what it used up; Tiop never guesses quantities.

Size: M. Dependencies: TIO-03, TIO-07. Mockup: « Garde-manger ».

### TIO-28 · Map the places to eat

`Place` (name, position, hours, last price per dish) built from the meals: logging a bought meal proposes the current
position and asks for the price, and the place's dishes and prices update each time. The tab « Carte » shows the
places on a map of the neighbourhood with numbered pins, filter chips (« Ouvert », « Moins de 10 min »,
« À essayer ») and a `TiopPlaceRow` list; « Fiche d'un lieu » shows the hours, the visits, « Y aller », « Noter un
repas » and « Plats et prix ».

- The position is asked only when the user logs a bought meal, with the foreground location permission.
- Distances are walking times from the current position; « Y aller » opens the maps app.
- The map uses OpenStreetMap tiles through MapLibre, so no API key is needed.

Size: L. Dependencies: TIO-21. Mockups: « Carte », « Fiche d'un lieu ».

### TIO-29 · Link Tiop and Cauri

Both directions, local on the phone. « J'y vais » on a bought suggestion sends Cauri a pending expense (estimated
amount, food category, place) through an explicit intent; Cauri's restaurant or Carrefour expenses reach Tiop through
a content provider Cauri exports, and Tiop then asks « C'était quoi ? » instead of waiting for a log.

- The link is a setting in Réglages, « Liens »: « Cauri · Connecté » when Cauri is installed and allowed.
- Nothing is sent without the user's tap; an expense Cauri already linked to a meal is never asked twice.

Size: M. Dependencies: TIO-25, a Cauri ticket for the provider. Mockup: « Suggestion à acheter », « Réglages ».

## Later phases

The phase 2 and 3 features are TIO-44 to TIO-52, at the end, in the order of the spec.

## Phase 1 · Nutrition rules

### TIO-30 · Model the nutrition profile and goal

The types every nutrition ticket shares, and where the profile lives. In `:core:engine`, pure Kotlin:
`Nutrient` (energy, protein, carbohydrates, fat, fibre, salt, added sugars, iron, calcium, vitamin C, potassium),
`NutritionGoal { LoseFat, Maintain, GainMuscle, Custom }`, `NutrientZone(min, max)` where either bound may be absent,
`NutrientStatus { NotEnough, Good, Excess }` and `NutritionProfile` (weight in kg, height in cm, age, sex, sport days
of the week, goal, send to Health Connect). In `:core:data`, the profile is stored in Room with the
`NutrientZoneOverride` table (nutrient, min, max) for the Custom goal.

- Salt and added sugars are flagged as nutrients to limit: their zone always starts at zero.
- The profile is created empty; until weight, height, age and sex are filled, every status shows as unknown, never as a
  guess.
- The goal defaults to `Maintain`, read from the preference added in TIO-01 and moved into the profile here.
- Sport days default to none; the profile screen (TIO-36) sets them. They are the user's usual sport days: once Tiop
  reads the activity from Health Connect (TIO-42), the real activity of a day comes first and they are the fallback.

Size: S. Dependencies: TIO-01, the database ticket.

### TIO-31 · Compute daily needs and good zones

Pure Kotlin in `:core:engine`, covered by JVM tests. Reads a `NutritionProfile`, a date and the overrides, and creates
one `NutrientZone` per `Nutrient` for that day.

- Maintenance energy is Mifflin–St Jeor times an activity factor: 1.55 on a sport day, 1.4 on a rest day. Energy's
  zone is maintenance ± 10 % for `Maintain`, centred 15 % below for `LoseFat` and 10 % above for `GainMuscle`, keeping
  the ± 10 % width.
- Protein in g per kg of body weight: 1.2 to 2.2 for `Maintain`, 1.8 to 2.4 for `LoseFat`, 1.6 to 2.2 for
  `GainMuscle`.
- Carbohydrates 45 to 60 % and fat 20 to 35 % of the day's target energy, converted to grams (4 and 9 kcal per gram).
- Fibre 25 to 70 g. Salt up to 5 g. Added sugars up to 10 % of target energy, converted to grams.
- Iron, calcium, vitamin C and potassium: from the reference intake for the profile's sex and age to the tolerable
  upper limit, from one table in the code that cites its source.
- Under `Custom`, an override replaces the computed zone of its nutrient only; a nutrient without an override keeps the
  `Maintain` zone.
- Tests cover each goal, a sport day against a rest day, a partial profile and every override case, with the 72 kg
  example of the mockups as one fixture: on a sport day under `Maintain`, energy is 2 250 to 2 750 kcal and protein
  86 to 158 g.

Size: M. Dependencies: TIO-30.

### TIO-32 · Import the food composition table

The FAO/INFOODS food composition table for Western Africa (2019) ships as an asset and fills the `Ingredient` table
once, at first launch or after an app update that changes the asset version. Nutrients are stored per 100 g of edible
part.

- Each row keeps its FAO code, so a later version of the table updates rows instead of duplicating them.
- Salt is stored as computed from sodium (salt in g = sodium in mg × 2.5 / 1 000).
- The table has no added sugars. An ingredient carries an `addedSugar` flag instead (sugar, honey, syrups, sweetened
  condensed milk); a dish's added sugars are the sugars of its flagged ingredients.
- A nutrient the table leaves blank is stored as unknown, never as zero.
- Ingredients from Open Food Facts and manual entries use the same columns and record their source.
- The import runs in a WorkManager job and takes under ten seconds on a Galaxy S25.

Size: M. Dependencies: the database ticket. Needed by TIO-13 for ingredient matching.

### TIO-33 · Compute a dish's and a day's nutrition

Pure Kotlin in `:core:engine`. Reads a dish's `DishIngredient` rows (grams per portion) and a portion factor, and
creates its `NutritionFacts` (a value per nutrient). A day's facts are the sum of the meals logged that day.

- Values are computed on read, never stored, so correcting an ingredient corrects every past meal.
- A nutrient unknown for an ingredient makes that nutrient unknown for the dish, shown as « — », while the others stay
  computed.
- A dish with no ingredient data has no facts: its screens show the « Nutrition inconnue » row (TIO-38) instead of a
  summary.
- Tests cover portion factors 0.5, 1 and 2, an unknown nutrient and a dish without ingredients.

Size: M. Dependencies: TIO-32.

### TIO-34 · Compute nutrient statuses

Pure Kotlin. Reads a value and a `NutrientZone`, and creates a `NutrientStatus`: below the minimum is `NotEnough`,
above the maximum is `Excess`, anything else is `Good`.

- A nutrient to limit is never `NotEnough`.
- A meal is always compared with the needs of the whole day, because the primary user eats once a day. A user with
  several meals per day sees the same comparison; the daily summary (TIO-39) is where meals add up.
- Statuses are computed on read and never stored, so a new goal recolours the history too.
- An unknown value, or a zone that cannot be computed from a partial profile, gives no status.

Size: S. Dependencies: TIO-31, TIO-33.

## Phase 1 · Nutrition components and screens

### TIO-35 · Build the nutrition components

The components of the board « Nutrition » on the page « Composants », in `:core:design`, each with previews in both
styles: `TiopStatusPill`, `TiopNutrientBar`, `TiopNutrientRow` (with its `limit` variant), `TiopNutritionSummary`,
`TiopNutrientInfoSheet` and `TiopHealthSyncRow`.

- Status colours come from the theme's `statusColors(status)` (TIO-01), never from the mood accent.
- The icon always goes with the colour (arrow down, check, arrow up); the pill also shows the word.
- The bar draws the good zone as a leaf band at 22 % opacity and fills the value in the status's strong colour, on a
  scale of max × 1.2, or min × 1.8 when there is no useful maximum.
- `TiopNutritionSummary` is a 2 × 2 grid (energy, protein, carbohydrates, fat), and the whole grid is one click target.
- TalkBack reads a row as « Protéines, 78 grammes, pas assez, bon entre 86 et 158 ».

Size: M. Dependencies: TIO-01. Mockups: board « Nutrition » on the page « Composants ».

### TIO-36 · Build the « Santé et nutrition » screen

Opened from the row « Santé et nutrition » in Réglages. Three sections: « Ton profil » (weight, height, age, goal,
sport days), « Tes besoins par jour » (energy, protein, carbohydrates, fat, from TIO-31) and « Samsung Health » (the
switch « Envoyer mes repas », the last send, « Ouvrir Health Connect »).

- Each profile row opens a `TiopSingleSelectSheet` or a numeric field; the goal row opens TIO-37.
- Each need row shows how it is computed; under `Custom` it can be edited and then reads « Ajusté », with a way back to
  « Auto ».
- The Réglages row shows the weight and the goal (« 72 kg · Maintien »); its old « Samsung Health » link now reads
  « Repas envoyés » or « Désactivé ».

Size: M. Dependencies: TIO-31, TIO-35. Mockups: « Santé et nutrition », « Réglages ».

### TIO-37 · Build the goal sheet and custom zones

A `TiopSingleSelectSheet` titled « Ton objectif », with four options and the effect of each: « Perdre du gras »,
« Maintien », « Prendre du muscle », « Sur mesure ». Choosing one closes the sheet and applies everywhere at once.

- The line under the options warns that the history is recoloured with the new goal.
- « Sur mesure » keeps the current zones as a starting point, then lets the user edit the minimum and maximum of any
  nutrient from TIO-36.
- A minimum above its maximum is refused in the field, with the reason in words.

Size: S. Dependencies: TIO-36. Mockup: « Choisir son objectif ».

### TIO-38 · Build the dish nutrition page

`DishNutritionScreen` shows the facts of one dish at one portion: the dish, the goal it is compared against with
« Changer », a `TiopStepper` for the portion, the summary, Tiop's sentence, « Fibres, vitamines et minéraux » and
« À limiter ».

- Every dish or recipe with facts opens this page from its summary: recipe page, daily suggestion, a dish at a place.
  Each history row opens it for the logged meal, with the logged portion.
- The stepper recomputes every figure and status live; on a logged meal it does not change what was logged.
- Tiop's sentence is written by `SuggestionWriter` from the statuses, naming the nutrient and a fix, never a list of
  numbers. Without a model it falls back to a fixed sentence per pattern.
- A dish without facts shows the row « Nutrition inconnue · Ajoute les ingrédients pour la calculer », which opens
  ingredient editing.
- The recipe page shows the summary for one portion with the hint when one portion is not enough for the day.

Size: M. Dependencies: TIO-34, TIO-35, the recipe page ticket. Mockups: « Nutrition d'un plat », « Fiche recette »,
« Historique ».

### TIO-39 · Build the daily summary

« Ton bilan du jour » adds up the meals logged on a day and compares them with the day's needs. It opens after « Enregistrer » on « Enregistrer un repas », from the summary card on Aujourd'hui once a meal is logged, and from a day in Historique.

- Same sections as the dish page, without the stepper, plus the confirmation « Envoyé à Samsung Health à HH:MM » when
  sending is on and succeeded.
- A day with several meals lists them above the summary; each opens its dish page.

Size: M. Dependencies: TIO-38, the meal logging ticket. Mockups: « Bilan du jour », « Enregistrer un repas ».

### TIO-40 · Write the nutrient sheets

`TiopNutrientInfoSheet` for each of the eleven nutrients, opened by touching its row: the value and status, what is
missing or exceeding, « À quoi ça sert », « Ton besoin » (with the calculation for this user), « Où en trouver, par
portion » and the estimation margin.

- « À quoi ça sert » is a fixed text per nutrient in `strings.xml`, French and English, two sentences at most, checked
  against the reference used in TIO-31.
- « Ton besoin » is built from the numbers TIO-31 used (« 1,6 g par kilo les jours de sport : 115 g pour 72 kg »).
- « Où en trouver » lists the five ingredients of the user's catalogue with the most of that nutrient per standard
  portion, with the amount.
- The margin line is the same for every nutrient: « Estimation tirée des ingrédients et de ta portion. Compte une marge
  d'environ 20 %. »

Size: M. Dependencies: TIO-35, TIO-38. Mockup: « Fiche d'un nutriment ».

## Phase 2 · Samsung Health

### TIO-41 · Send meals to Samsung Health

Each logged meal is written to Health Connect as one `NutritionRecord`, which Samsung Health shows in its food tracker
once the user has linked it to Health Connect. Reading the activity and the weight is TIO-42.

- The write permission for nutrition (`WRITE_NUTRITION`) is requested when the user turns on « Envoyer mes repas »,
  with the rationale screen Health Connect requires.
- The record carries the dish name, the meal time, the meal type, energy, protein, total carbohydrates, total fat,
  fibre, sugar, sodium, iron, calcium, vitamin C and potassium. A nutrient unknown for the dish is left out, never sent
  as zero.
- The client record ID is the meal's ID and the client record version increases on each edit, so editing a meal updates
  its record instead of creating a duplicate. Deleting a meal deletes its record.
- Sending runs in a WorkManager job with retries; the meal keeps the time of its last successful send.
- Turning the switch off stops sending and leaves already-sent records in place, saying so in one line.
- Changing the goal changes nothing in Health Connect: the records hold figures, not statuses.

Size: M. Dependencies: TIO-36, TIO-39. Mockups: « Santé et nutrition », « Bilan du jour ».

### TIO-42 · Read the activity and the weight from Samsung Health

Tiop reads what Samsung Health knows about the user's body and effort through Health Connect, to compute the needs and
the portions from what really happened instead of what was declared. Everything Tiop reads is optional: it works with
any part of it, and without Health Connect at all the profile and the sport days of TIO-36 stay the only source.

- Permissions: exercise sessions, active calories burned, steps and weight (`READ_EXERCISE`,
  `READ_ACTIVE_CALORIES_BURNED`, `READ_STEPS`, `READ_WEIGHT`), asked together with `WRITE_NUTRITION` when the user
  turns on the link, each one refusable. Tiop reads the last 30 days only and never asks for the history permission.
- The meal and the sport are preferences of each user, in « Ton profil »: « Heure du repas », a time window (from the
  history once there is one, 12:00 to 14:00 by default), and « Je mange », « Avant le sport » or « Après le sport ».
  For the primary user: 14:00 to 17:00, after the sport.
- A day's energy: when the day's active calories are known, the maintenance energy is the resting energy times 1.2
  (daily life and digestion) plus those active calories, instead of the factor of the sport days (TIO-31). Without
  active calories, a day with an exercise session counts as a sport day and steps alone change nothing. Without
  anything read, the declared sport days apply.
- Which activity counts depends on « Je mange »: after the sport, the suggestion and the portions use the day's activity
  once its session has ended, the usual sport days before that; before the sport, they use the usual sport days, and
  the daily summary (TIO-39) is judged again with the real activity at the end of the day.
- Weight: a weight recorded in Samsung Health that is newer than the profile's replaces it, and the row reads « 72 kg ·
  Samsung Health ». A weight typed in Tiop stays until a newer one is read.
- « Jours de sport » becomes « Jours de sport habituels »; when four weeks of sessions disagree with them, Tiop offers
  the days it saw, in one line, without changing them on its own.
- Reading runs when the app opens and in a daily WorkManager job; a failure keeps the last values and is never shown
  as an error on a screen.
- Texts: the switch becomes « Lier à Samsung Health » with « Tiop envoie tes repas et lit ton activité et ton poids. »,
  and the rationale screen lists what is read, why, and that nothing leaves the phone.
- `DailyNeeds` takes the day's activity as an input; tests cover active calories known, a session without calories,
  steps only, nothing read, and both « Je mange » choices.

Size: L. Dependencies: TIO-41, TIO-31, TIO-36. Mockup: « Santé et nutrition », whose « Tiop envoie, il ne lit rien »
is replaced by the text above.

### TIO-43 · Add more Cameroonian dishes to the catalogue

Follow-up of TIO-15, whose sources hold few Cameroonian dishes (10 from the Wikibooks Cookbook, none from TheMealDB).
The catalogue gains the dishes eaten every day in Cameroon, such as eru, koki, mbongo tchobi, poulet DG, sanga,
kondrè, achu, okok, sauce jaune, corn chaff, bobolo, sauce d'arachide or mbanga soup.

- Recipes come from sources whose licence allows them in the app, or are written for Tiop (by hand, or drafted by the
  model and reviewed by the user), with their origin and attribution like every catalogue recipe.
- They go through the same normalization (TIO-13): every line matched to a food of the tables, quantities in grams per
  portion, so their nutrition is complete.
- The catalogue tool takes them as one more source, so a new version of the catalogue brings them to the app (TIO-15
  rules: a dish the user edited or removed is kept as it is).
- The build report lists them with whether their nutrition is complete.

Size: M. Dependencies: TIO-15.

## Phase 2 · More sources

### TIO-44 · Follow YouTube channels as a recipe source

A `RecipeSource` for YouTube channels and the page « Sources de recettes ». New videos come from each channel's public
RSS feed (`feeds/videos.xml?channel_id=`), which costs no API quota. A channel is stored by its channel ID, read once
from its page when the user adds it by link or handle.

- A cheap pass on the title and the description keeps the recipe videos and drops vlogs and lives before any video is
  sent to a model.
- With a Gemini key, `VideoRecipeExtractor` reads the video from its public URL and gives a `RawRecipe` (ingredients,
  steps, servings, time) through a structured answer; without one, Tiop keeps only the title, the description and the
  link, and the recipe stays without nutrition until it is completed.
- The recipes go through the same normalization (TIO-13) and land as discovered recipes (TIO-16): they join the
  catalogue when the user keeps or cooks them, and « Pour toi » offers them under « Nouveautés ».
- Each channel has a role: « Repas », « Desserts uniquement », or « Carte » (food tours: places to try, not recipes).
  A « Carte » channel adds the places named in its videos to « Carte » as « À essayer », only with a key.
- The default channels ship as a starting list the user can edit: Cooking With Claudy, Noelia's Cooking, Il était une
  fois la pâtisserie (desserts, from its companion blog), Melo Aleau (« Carte »). A default channel the user removed
  is never added back by an update.
- « Sources de recettes » lists the channels with their role and the count of new videos, « Ajouter une chaîne », then
  TheMealDB and the Wikibooks Cookbook, each with a switch, and the date of the last check. The weekly job of TIO-16
  checks them on Wi-Fi while charging.
- Every recipe keeps its video as its origin, with the channel as its author and « Regarder » on the recipe page.

Size: L. Dependencies: TIO-07, TIO-13, TIO-16. Mockup: « Sources de recettes ».

### TIO-45 · Import a recipe from a link or a photo

« Importer une recette » takes a recipe the user shares to Tiop from another app (a web page or a video), or a photo
of a printed recipe.

- A web page is read from its JSON-LD `schema.org/Recipe` first, with no model; a page without it is read by Claude
  when a key is set.
- A YouTube link goes to `VideoRecipeExtractor` (TIO-44) when a Gemini key is set.
- A photo of a printed recipe, taken or chosen, goes to Claude with a structured answer (`RecipeScanner`).
- The screen shows the steps as they pass: the video or page found, « C'est bien une recette », ingredients and steps,
  quantities for one person, nutrition. The import goes on in the background when the user leaves, and a notification
  says when it is ready.
- The recipe goes through the normalization (TIO-13) and opens on its page, kept in the catalogue as a recipe of the
  user (it never merges with another), with its link as its origin.
- Without the key a source needs, the screen says which key to add in Réglages instead of failing.

Size: L. Dependencies: TIO-07, TIO-13, TIO-18, TIO-44. Mockup: « Importer une recette ».

### TIO-46 · Adapt a recipe with the AI

« Adapter avec l'IA » on the recipe page rewrites a recipe for a wish: « sans piment », « en 20 minutes », « avec ce
que j'ai ». Claude gets the recipe, the wish, the user's exclusions and, for the last one, the fridge (TIO-27), and
answers a recipe in a structured form.

- The adapted recipe goes through the normalization (TIO-13), so its nutrition is computed by the code, never given by
  the model.
- It is shown beside the original, the changes marked, and kept only when the user keeps it: a new dish of the user,
  linked to the original as its origin.
- The quick wishes are chips; the user can also type or dictate one.
- Without a Claude key, the button says a key is needed.

Size: M. Dependencies: TIO-07, TIO-13, TIO-18. Mockup: « Fiche recette ».

## Phase 2 · Planning

### TIO-47 · Propose a plan for the week

« Plan de la semaine »: a proposal, not a program, re-planned every day from what the user logged. Each day shows a
dish and what it asks: cooking (with the days it covers), the leftovers, someone else cooking, or buying.

- The plan comes from the suggestion engine (TIO-24) run day after day: a dish cooked for two days fills the next day
  with its leftovers, and the rhythm of each weekday (TIO-23) says when the user buys or someone cooks.
- Each day can be changed: another dish, « quelqu'un cuisine », « j'achète ». A change stays until that day passes.
- Saturday cooked for two covers Sunday when the user's rhythm says so (« Le samedi en double couvre ton dimanche »).
- What is logged replaces the plan: a past day shows what was eaten.
- « Liste de courses » opens TIO-48 for the dishes to cook; « Envoyer le menu de … » opens TIO-50.

Size: M. Dependencies: TIO-24, TIO-23. Mockup: « Plan de la semaine ».

### TIO-48 · Make the shopping list

« Courses » lists what to buy for the dishes to cook in the plan, minus what « Ton frigo » has (TIO-27), grouped by
where it is bought: the market and Carrefour, by aisle.

- Quantities come from the lines of the dishes for the people and the days (TIO-18), summed per ingredient and rounded
  to what a shop sells (a tomato, a piece of fish).
- Each item has an estimated price, from what the user paid before or typed; « Total prévu », « Déjà acheté » and
  « Reste » follow the ticked items.
- The user adds an item as they write it (« 2 tas de tomates »), read by the parser of the pantry (TIO-27).
- A ticked item goes into « Ton frigo ».
- « Envoyer à Cauri » sends each ticked item as a pending expense to Cauri (TIO-29), only on that tap.

Size: M. Dependencies: TIO-47, TIO-27, TIO-29. Mockup: « Courses ».

### TIO-49 · Keep recipes in collections

The user groups recipes in collections they name, such as « Rapide », « Pour ma copine », « Desserts du dimanche ».

- A recipe can be in several collections; « Ajouter à une collection » is on the recipe page and on a long press on a
  recipe card.
- « Recettes » shows the collections as chips in « Toutes les recettes », after the filters.
- A collection can be renamed and deleted; deleting it keeps its recipes.

Size: S. Dependencies: TIO-17, TIO-18. Mockup: none, built from « Toutes les recettes » and the catalogue components.

### TIO-50 · Send a menu to WhatsApp

When someone else cooks, Tiop writes a ready-to-send message: the dish, the shopping list with its quantities for the
people and the days, and the steps in short. It opens the Android share sheet, WhatsApp first when it is installed.

- From the recipe page (« Envoyer à quelqu'un ») and from a day of the plan (« Envoyer le menu de lundi »).
- The message is plain text in French, short enough to read on a phone, with the link of the recipe when it has one.

Size: S. Dependencies: TIO-18, TIO-47, TIO-48. Mockup: « Plan de la semaine ».

## Design updates

These tickets change screens that are already built. They come from decisions taken on the mockups after the first
version; the canvas and the design system already show the new state.

### TIO-53 · Switch to the green-on-white palette

The flour background and the brown inks made the app look dull. The palette becomes green on plain white: white
background with no tint, white cards set apart by a border and a light shadow, neutral near-black and grey text, and
green as Tiop's colour. The chameleon rule and the three nutrient statuses keep their meaning; only their colours
change. The design system (https://claude.ai/artifact/6H2jbzneQPmhSx9BseVsPV) holds the new tokens, and every artboard
of the canvas, Classic and Glass, already uses them.

`TiopPalette` changes as follows. Fields are renamed so the names say the colour; `terracotta` and `leaf` merge into
`green`, because the identity colour and the balanced mood are now the same green.

| Before                                | After                                   | Light value                       |
|---------------------------------------|-----------------------------------------|-----------------------------------|
| `surface` (flour)                     | `surface`                               | `#FFFFFF`                         |
| —                                     | `surfaceMuted` (new)                    | `#F4F4F5`                         |
| `surfaceRaised`                       | `surfaceRaised`                         | `#FFFFFF`                         |
| `line`                                | `line`                                  | `#E4E4E7`                         |
| `ink` / `inkMuted` / `inkMutedOnGlass`| unchanged names                         | `#18181B` / `#71717A` / `#52525B` |
| `tabInk`                              | `tabInk`                                | `#3F3F46`                         |
| `terracotta`, `leaf`                  | `green`                                 | `#16A34A`                         |
| `terracottaStrong`                    | `greenStrong`                           | `#15803D`                         |
| `onTerracottaStrong`                  | `onGreenStrong`                         | `#FFFFFF`                         |
| `leafSoft` / `leafInk`                | `greenSoft` / `greenInk`                | `#E8F5EC` / `#15703A`             |
| `plantain` / `Soft` / `Ink`           | `amber` / `amberSoft` / `amberInk`      | `#F59E0B` / `#FEF3DC` / `#8A5800` |
| `tomato` / `Soft` / `Ink`             | `red` / `redSoft` / `redInk`            | `#EF4444` / `#FDE8E8` / `#B42318` |
| `indigo` / `Soft` / `Ink`             | `blue` / `blueSoft` / `blueInk`         | `#3B82F6` / `#E6F0FE` / `#1D5FC4` |
| `shadow`                              | `shadow`                                | `#18181B`                         |
| `track`                               | `track`                                 | `#EEEEF0`                         |

- Classic cards (`TiopCard`, list containers, sheets' contents) are `surfaceRaised` with a 1 dp `line` border and a
  light shadow: 1 dp down, 3 dp blur, `shadow` at 5 %. Anything that used `surface` as a fill inside a card (secondary
  fills, inputs, photo placeholders, chips that are not selected) now uses `surfaceMuted`, or it would vanish on white.
- The mascot without a mood, the app icon background and the launch screen are `green`; the rim of the mascot is
  `greenStrong`. The adaptive icon of TIO-06 changes colour only; the logo artifact will be redrawn in green separately.
- The Glass backdrop shapes become amber at the top left, green on the right and at the bottom left, and blue at the
  bottom right, on white. Glass tints of the soft colours keep their opacities (amber 26 %, green 20 %, red 18 %).
- `StatusColors` and `AccentColors` map to the new fields: NotEnough amber, Good green, Excess red; moods Balanced
  green, Suggestion amber, Alert red, Rest blue.
- Contrast stays at 4.5:1 or more for every text pair; the existing contrast test is updated to the new values.
- `CLAUDE.md` gets the new token table, and its mentions of flour, terracotta, leaf, plantain, tomato and indigo are
  updated.

Size: M. Dependencies: none. Mockups: every artboard, and the page « Couleurs » (board « Vert sur blanc », variant D2).

### TIO-54 · Float the cook button and add the recipe actions

Two changes to the recipe page (TIO-18), from the mockup « Fiche recette ».

- « Commencer la cuisson » at the end of the page becomes `TiopCookFab`: a pill floating at the bottom right (20 dp from
  the right, 28 dp from the bottom), 56 dp high, « Allons-y » in white (17 sp), with the mascot (58 dp, upright) sitting
  on its left and peeking above the pill, without any badge around it. The mascot is white with an `ink` rim and the
  big smile of the balanced mood, with a soft shadow. It stays visible while the page
  scrolls, and the page keeps 72 dp free at the bottom so nothing hides under it. It opens the cooking mode.
- After the steps, `TiopActionTiles`: three equal tiles, Source (opens the recipe's origin, the detail line names it),
  Collection (opens the collections sheet of TIO-49, the detail line names the current collection) and Partager (the
  Android share sheet with the text of TIO-50). Each tile is 96 dp high, radius 18, with a 44 dp badge holding the icon
  in `greenStrong`, a 13 sp label and an 11 sp detail on one line. These actions are never text buttons.

Size: S. Dependencies: TIO-18, TIO-49, TIO-50. Mockups: « Fiche recette », boards « Actions et sélection » on the page
« Composants » (`TiopCookFab`, `TiopActionTiles`).

### TIO-55 · Add a meal from any tab

Logging a meal is the action Tiop needs most, and it was only reachable from « Historique ». A round « + » button now
sits beside the bottom bar on the four tabs and opens a sheet of the main things to add.

- `TiopAddFab`: 56 dp, `greenStrong` with a soft green shadow (Classic) or the tinted glass (Glass), a 26 dp « + » in
  white, 10 dp to the right of the bottom bar. In Glass the bar ends 86 dp from the right edge to leave it room. Shown
  wherever the bottom bar is shown.
- It opens `TiopQuickAddSheet`, titled « Ajouter ». First, full width, « J'ai mangé » (84 dp, `greenStrong`, the
  balanced mascot on a white badge, « Enregistrer ton repas : un plat, des restes ou un achat »), which opens
  « Enregistrer un repas ». Below, a 2 × 2 grid of 92 dp tiles: « Photo du plat » (the photo flow of TIO-51 when it
  exists, otherwise the camera of « Enregistrer un repas »), « Mon frigo » (TIO-27), « Une recette » (the import of
  TIO-45) and « Un lieu » (adding a place, TIO-28). Each tile opens its screen and closes the sheet.
- « Historique » keeps its own « + »; it opens the same sheet.
- The selected tab of the bottom bar is `greenSoft` with `greenInk` text in Classic, no longer the mood's amber.

Size: S. Dependencies: TIO-53. Mockups: « Ajouter (bouton +) » on both pages, every tab screen, boards « Navigation,
champs et mascotte » on the page « Composants » (`TiopAddFab`, `TiopQuickAddSheet`).

### TIO-56 · Give Réglages some structure

On white, the settings looked flat: sections ran into each other. Réglages and « Santé et nutrition » are redrawn.

- At the top of Réglages, `TiopProfileCard`: a `greenSoft` card with the balanced mascot on a white badge, the first
  name in Outfit 22 sp and a one-line summary of the household (« 1 repas par jour · 1 personne · cuisine
  camerounaise »). It opens the household settings of TIO-02.
- Each section has a real title (Outfit 17 sp, `ink`) and its rows in one bordered card; 24 dp between sections.
- Every row is a `TiopSettingsRow`: a 32 dp coloured icon tile (radius 9, white icon), the label, the value or a status
  with a 7 dp dot, and a chevron. The colours used: red for health, amber for meals, blue for people, green for the
  cuisine, and so on as in the mockups.
- « Jamais dans mes plats » becomes a card: red chips with a « ban » icon, a dashed « Ajouter », and the line « Tiop ne
  te proposera jamais un plat qui en contient. »
- « Style d'affichage » becomes an inline segmented control « Classique · Verre » on its row, no extra screen.
- « Liens » gains « Sources de recettes » (« 4 chaînes »), which opens the sources screen.
- « Santé et nutrition » uses the same rows and section titles.

Size: S. Dependencies: TIO-53. Mockups: « Réglages », « Santé et nutrition » on both pages, boards « Surfaces et
listes » (`TiopSettingsRow`, `TiopProfileCard`).

### TIO-57 · Fill « Aujourd'hui »

The home screen only held the suggestion and the week, so there was nothing to do there once the suggestion was read.
It becomes a scrolling page that gives a reason to come back during the day, built only from data Tiop already has.

- The header keeps the date and « Bonjour {prénom} », with the mascot in its current mood on the right.
- The suggestion becomes a large card: the dish photo (or the video thumbnail) with « Suggestion du jour » and the
  time, the dish name, Tiop's sentence, two `TiopStatusPill` for the main nutrients it fixes or misses, then « Je
  cuisine » and « Autre chose ».
- « Tu as déjà mangé ? » (`greenSoft` card, balanced mascot, « J'ai mangé » button) shows until today's meal is
  logged, and opens « Enregistrer un repas ». Once the meal is logged it is replaced by a compact day summary that
  opens « Ton bilan du jour ».
- « Il te reste » lists leftovers (dish, portions, « À finir avant … »); hidden when there are none.
- « Ta semaine »: the seven days as dots coloured by the day's balance, today ringed in `greenStrong`, empty days
  dashed, and three figures (meals with vegetables, days since green vegetables, meals logged). « Voir le bilan »
  opens the week view.
- « Vite fait, moins de 20 min »: a horizontal row of recipe cards that fit the pantry and exclusions; « Tout voir »
  opens « Recettes » filtered.
- « À acheter près de toi »: the two closest places of the user's map with a dish and its last price; hidden without
  places; « Carte » opens the map.
- « Le savais-tu ? »: one short nutrition tip tied to the user's week, which opens the matching nutrient sheet
  (TIO-40). A tip is not shown twice in a row.

Size: M. Dependencies: TIO-25, TIO-27, TIO-28, TIO-40, TIO-53. Mockups: « Suggestion du jour » on both pages.

### TIO-58 · Show recipes as rich rows

« Toutes les recettes » lists recipes as `TiopRecipeRow` in its « ligne riche » style, and no recipe anywhere has its
own cook button any more: the whole card opens the recipe page, and cooking starts only from there (`TiopCookFab`).

- Each row is a card (radius 20, padding 10 dp): an 88 dp photo with radius 14, the name in 16 sp 600, the time and
  the source on one line in 13 sp, then two 24 dp badges.
- The first badge says what the user has, from the pantry: « Tu as tout » (`greenSoft`), « Il manque 1 ingrédient »
  (`amberSoft`), « Il manque N ingrédients » for two or more (`redSoft`).
- The second badge says what the recipe brings for one portion, from the nutrient that stands out most against the
  user's zones: « Bon en protéines », « Peu de légumes », « Beaucoup de gras », with the status icon; « Rapide » when
  nothing stands out and the recipe takes 20 minutes or less.
- « Toutes les recettes » is one flat list of these rows, with no sections: the filters and the search still apply.
- « Pour toi » carries the sections instead, below its hero: « Avec ce que tu as », « En moins de 20 minutes »,
  « Plats du quotidien », « Plats camerounais », « Desserts ». Each section has an Outfit 17 sp title with « Tout voir »
  on the right, then a horizontal row of 156 dp cards (photo, name, time, and the « −N » missing-ingredient badge on the
  photo). « Tout voir » opens « Toutes les recettes » with that section's filter applied. A section with no recipe is
  hidden.
- The play badges on the cards of « Pour toi » and of « Aujourd'hui » are removed too.

Size: S. Dependencies: TIO-17, TIO-27, TIO-34, TIO-53. Mockups: « Recettes · Pour toi » and « Recettes · Toutes » on both pages, board « Cartes
de recette · propositions » (style B), board « Recettes, cuisine et suivi » on the page « Composants »
(`TiopRecipeRow`).

### TIO-59 · Polish the recipe page

What the first use of the recipe page (TIO-18) showed, beside the cook button of TIO-54.

- The photos and the video are swiped from left to right in the frame itself (`TiopMediaGallery` as a pager): dots at
  the bottom of the frame, the active one longer, and « 2 / 4 » at the top right. The line under the frame says « Glisse
  pour voir la vidéo et les photos » and names the video's channel. There is no other place to touch to open them.
- « Pour ta journée » is hidden when the recipe's nutrition is unknown, instead of showing dashes.
- « Adapter avec l'IA » comes right after the ingredients, as a title and its chips (« En 15 min », « Avec ce que
  j'ai », « Pour deux jours », then the free wish): it was too far down for a feature this useful.
- `TiopCookFab` slides away when the page scrolls down, so the steps can be read, and comes back as soon as it scrolls
  up.
- A text button (`TiopTextLink`) shows its touch as a pill around its text, not as a square.

Size: S. Dependencies: TIO-46, TIO-54. Mockup: « Fiche recette ».

### TIO-60 · Make the app feel alive

The app felt flat: nothing answered the touch.

- Haptics: a light tick on buttons, chips, switches, steppers and tabs; a stronger, happy one when a meal is logged or
  a recipe is finished. Nothing when the phone's touch feedback is off.
- Every button, card and tile sinks a little when pressed (scale 0.96) and springs back.
- `TiopTabSwitch` pages (« Pour toi » / « Toutes les recettes », « Semaine » / « Mois ») slide into each other and can be
  swiped; the selected capsule slides from one tab to the other.
- Screens open with a short motion (fade and a slight rise or slide), lists show their items with a small stagger the
  first time, and sheets spring up.
- « Surprends-moi » and « Autre chose »: the mascot thinks for about 0.8 s (`LoaderKind.Thinking`, its eyes going from
  side to side) before the new dish appears, even when the answer is already there.
- Everything respects « Supprimer les animations » (`TiopMotion.reduced`).

Size: M. Dependencies: TIO-04, TIO-05. Mockups: none; the motion follows `TiopMotion`.

### TIO-61 · Ask the profile when welcoming

Without a weight, a height, an age and a sex, Tiop knows no needs, so no figure gets a status and nothing is coloured
(seen on a new phone).

- « Bienvenue » asks them after the household, one question at a time, with Tiop saying why (« Pour savoir combien tu
  dois manger »). Each can be skipped.
- Until the profile is complete, the needs are those of a reference adult of the sex given (or a man of 70 kg, 170 cm,
  35 years without one), and every place that shows a status says « Estimation » once, with a link to « Santé et
  nutrition ».

Size: S. Dependencies: TIO-02, TIO-31, TIO-36. Mockup: « Bienvenue » (to be drawn with TIO-62).

### TIO-62 · Make Tiop a companion

The mascot is there to talk to the user, like the owl of a language app: Tiop must be present, react and speak in the
second person, with the user's first name.

- The designs come first, on a page « Mascotte » of the canvas: a welcome in several steps where Tiop reacts to each
  answer, a bubble the first time each tab opens that shows the one thing to try there (such as « Adapter avec
  l'IA »), Tiop's reactions (a jump when a meal is logged, thinking, proud at the end of a recipe, asleep at night),
  and the voice of the texts.
- Then the code: `TiopSpeech` bubbles with these moments, new mascot poses for the reactions, a store of the tips
  already shown, and the user-facing texts rewritten to speak to the user (« tu », the first name, short sentences).

Size: L. Dependencies: TIO-04, TIO-60, TIO-61. Mockups: page « Mascotte » (to be drawn).

### TIO-63 · Give every recipe a photo

294 of the 387 recipes of catalogue 5 have no photo, the twelve Cameroonian ones included, and grey squares spoil the
lists.

- The catalogue tool looks for a photo of each recipe without one on Wikimedia Commons (search by the dish's name and
  its English name, files with a free licence only), and keeps the file's author and licence with the recipe; the
  recipe page credits them under the photo.
- A recipe still without a photo is left out of the catalogue and listed in `tools/catalogue/no-photo-recipes.json`
  with its name and source, to come back to later.

Size: M. Dependencies: TIO-15, TIO-43. Mockups: none.

### TIO-64 · Translate the recipes

Most recipes are in English, while the app is in French first.

- A recipe holds its name, its lines and its steps in French and in English (`RecipeText` per language); the catalogue
  carries both, and the app shows the language of the phone, French when it is neither.
- The catalogue's recipes are translated once when the catalogue is built, and the translations kept in
  `tools/catalogue/translations/`, so a new build does not translate them again.
- A recipe discovered, imported or adapted on the phone is translated by Claude when a key is set; otherwise it keeps
  its own language.
- The search finds a recipe by its name in either language.

Size: M. Dependencies: TIO-15, TIO-16, TIO-45. Mockups: none.

### TIO-65 · A soft background for the Classic style

The white screens of the Classic style look flat, and the shadows of the cards weigh too much.

- Behind every screen of the Classic style, a quiet version of the doodle backdrop of « Bienvenue »: a pale green at
  the top that is gone by the middle of the screen, and the food doodles in very faint lines. No circles, no glow, no
  confetti. The Glass style keeps its own backdrop.
- The cards of the Classic style keep their border and get a much lighter shadow.

Size: S. Dependencies: TIO-53, TIO-62. Mockups: the backdrops of the page « Mascotte ».

## Phase 3

### TIO-51 · Recognise a meal from a photo

« Enregistrer un repas » takes a photo of the plate. Tiop never asks a model « what is this dish? », only « which of
these candidates is it? ».

- First a local match: an on-device image embedding is compared with the user's own validated photos.
- Then Claude with context, when a key is set: the photo, five to ten candidates (catalogue dishes, likely leftovers,
  frequent dishes), the recent history and one reference photo per top candidate (uploaded once through the Files API).
  The structured answer is one of the candidates, with a confidence and an alternative.
- High confidence shows one confirm tap, medium two buttons, no match asks for the name.
- Every confirmed photo becomes a labelled example. The portion is not estimated from the photo: the user's small,
  normal or large applies.

Size: L. Dependencies: TIO-07, TIO-21. Mockup: « Enregistrer un repas ».

### TIO-52 · Share with friends

Once the app holds up for one user, a friend with Tiop can receive what the user shares, with no server: a file sent
through any app.

- The user exports a recipe, a collection or places of « Carte » as a Tiop file; opening it in a friend's Tiop shows
  what it holds and imports what they choose.
- Imported recipes keep their origins; imported places come as « À essayer ».
- Nothing personal is in the file: no meals, no nutrition profile, no expenses.

Size: M. Dependencies: TIO-28, TIO-49. Mockup: none. Open question of the spec: whether friends' maps are ever shared,
and how; this ticket answers it with a file.
