# Link between Tiop and Cauri (TIO-29)

Tiop and Cauri run on the same phone and talk to each other locally. Nothing goes through a server. Tiop sends a
pending expense when the user goes to buy a meal. Cauri lets Tiop read its food expenses, so Tiop can ask what was
eaten.

This page is the contract. Tiop follows it since TIO-29. Cauri needs its own ticket to follow it (see the end).

## Packages and permission

- Cauri is `com.cauri`, or `com.cauri.debug` for a debug build. Tiop uses the first one installed, in that order.
- Cauri declares one permission, `com.cauri.permission.LINK`, with the protection level `signature`. Both apps are
  signed with the same key, so Android grants it to Tiop without asking. Tiop declares
  `<uses-permission android:name="com.cauri.permission.LINK" />`.
- Tiop declares both packages in `<queries>`, so it can see whether Cauri is installed.
- Android grants a permission only when the app that declares it is already installed. When Tiop was installed
  before the version of Cauri that declares the permission, Tiop must be installed again (an update is enough).
- The link works only when the user turned it on in Tiop (Réglages, « Liens », « Cauri »). When it is off, Tiop sends
  nothing and reads nothing.

## Tiop to Cauri: a pending expense

Tiop sends one explicit broadcast when the user taps « J'y vais » on a dish to buy. Nothing is sent without that tap.

- Action: `com.cauri.action.ADD_PENDING_EXPENSE`, with the package of Cauri set on the intent.
- Cauri's receiver is exported and protected by `com.cauri.permission.LINK`.
- Extras:

| Extra                        | Type     | Content                                                          |
|------------------------------|----------|------------------------------------------------------------------|
| `com.cauri.extra.REFERENCE`  | `String` | Tiop's identifier of the expense, the same if the user taps twice |
| `com.cauri.extra.AMOUNT`     | `Long`   | The estimated amount, in CFA francs (the last price paid there)   |
| `com.cauri.extra.CATEGORY`   | `String` | Always `food`                                                    |
| `com.cauri.extra.MERCHANT`   | `String` | The name of the place                                            |
| `com.cauri.extra.LATITUDE`   | `Double` | Where the place is                                               |
| `com.cauri.extra.LONGITUDE`  | `Double` | Where the place is                                               |
| `com.cauri.extra.NOTE`       | `String` | The name of the dish                                             |
| `com.cauri.extra.SOURCE`     | `String` | Always `tiop`                                                    |

Cauri keeps the expense as pending. The user confirms it or corrects the amount later, in Cauri. A second broadcast
with the same reference replaces the first one.

## Cauri to Tiop: the food expenses

Cauri exports a read-only content provider, protected by `com.cauri.permission.LINK` (read and write).

- Authority: the package of Cauri followed by `.food`, such as `com.cauri.food`.
- Query: `content://<authority>/expenses?since=<epoch milliseconds>` gives the expenses made since that time, the oldest
  first. Only restaurant and supermarket expenses (Carrefour and the like) are given.
- Columns:

| Column        | Type      | Content                                                                    |
|---------------|-----------|----------------------------------------------------------------------------|
| `id`          | `TEXT`    | Cauri's identifier of the expense                                          |
| `amount_fcfa` | `INTEGER` | The amount, in CFA francs                                                  |
| `spent_at`    | `INTEGER` | When it was spent, in epoch milliseconds                                   |
| `merchant`    | `TEXT`    | The name of the place; `NULL` when unknown                                 |
| `kind`        | `TEXT`    | `restaurant` or `groceries`                                                |
| `reference`   | `TEXT`    | The Tiop reference when the expense came from « J'y vais »; else `NULL`   |
| `meal_id`     | `TEXT`    | The Tiop meal linked to it; `NULL` while none is linked                    |

- Update: `content://<authority>/expenses/<id>` with `meal_id` set links the expense to a Tiop meal. Tiop does it once
  the user said what they ate. An expense with a `meal_id` is never asked again.

Tiop reads the provider once a day and when the app starts. It asks « C'était quoi ? » on Aujourd'hui for each
restaurant expense of the last three days that has no meal. A supermarket expense is kept but not asked: it is
shopping, not a meal. The user answers with a meal, or with « Pas un repas »; either way the expense is not asked
again.

## What Cauri needs (its own ticket)

- The permission `com.cauri.permission.LINK` (`signature`).
- The receiver of `com.cauri.action.ADD_PENDING_EXPENSE`, which saves a pending expense of the category food.
- The provider `<package>.food` with the query and the update above.
