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

TIO-01 (project skeleton, theme, the two styles, navigation) is written in `../ticket.md`. The tickets for the daily
loop (database, catalogue and recipe sources, mascot, suggestion engine, meal logging, places) are kept as TIO-02 to
TIO-29 and will be written next. This document starts with nutrition, TIO-30 to TIO-41, because its rules are settled.
Where a nutrition ticket needs a daily-loop ticket that does not exist yet, it names it by subject (« the database
ticket ») so the dependency is clear when the number is assigned.

## Order of work

Nutrition is built from the inside out. The profile and the needs come first, because every status depends on them,
and they are pure Kotlin with no screen. The composition data and the dish calculation come next; they need the
database ticket. The components follow, then the screens that use them, in the order a user meets them: the settings
that set the goal, the dish page, the daily summary, the nutrient sheet. Sending to Samsung Health comes last, once
meals are logged and their figures are stable.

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
- Sport days default to none; the profile screen (TIO-36) sets them. Tiop never reads them from Health Connect.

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

Size: M. Dependencies: the database ticket.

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
once the user has linked it to Health Connect. Tiop only writes.

- Only the write permission for nutrition is requested (`WRITE_NUTRITION`), when the user turns on « Envoyer mes
  repas », with the rationale screen Health Connect requires. No read permission is ever requested.
- The record carries the dish name, the meal time, the meal type, energy, protein, total carbohydrates, total fat,
  fibre, sugar, sodium, iron, calcium, vitamin C and potassium. A nutrient unknown for the dish is left out, never sent
  as zero.
- The client record ID is the meal's ID and the client record version increases on each edit, so editing a meal updates
  its record instead of creating a duplicate. Deleting a meal deletes its record.
- Sending runs in a WorkManager job with retries; the meal keeps the time of its last successful send.
- Turning the switch off stops sending and leaves already-sent records in place, saying so in one line.
- Changing the goal changes nothing in Health Connect: the records hold figures, not statuses.

Size: M. Dependencies: TIO-36, TIO-39. Mockups: « Santé et nutrition », « Bilan du jour ».
