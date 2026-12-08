"""Converts the USDA FoodData Central « SR Legacy » table into Tiop's second food table asset.

Source: https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip (6 074 592 bytes),
public domain. Unzip it and give its folder.

Usage: python3 -I tools/usda/convert_sr_legacy.py <unzipped folder> core/data/src/main/assets/food/usda-sr-legacy.json

Rules (TIO-15), the same shape as the FAO table (tools/fao/convert_wafct.py):
- Values are per 100 g of edible part. A missing value is unknown and left out, never zero.
- Carbohydrates are the available ones, as in the FAO table: USDA's carbohydrates by difference minus the fibre.
- Salt is computed from sodium: salt in g = sodium in mg × 2.5 / 1 000.
- Added sugars are the foods of « Sweets » that are sugar, honey, syrup, jam or sweets.
- The density comes from the weight of a cup (236.6 ml); the weight of a piece from a « medium » portion.
- Baby foods, fast foods, restaurant and branded foods, meals, snacks and quality-control samples are left out: recipes
  name their ingredients, not those.
- The names stay in English: the table has no French names.
"""
import csv
import json
import os
import sys

# Raise when the asset changes: the app imports it again, updating the ingredients in place.
VERSION = 1

CUP_ML = 236.6

# Nutrient IDs of FoodData Central and the field of each.
NUTRIENTS = {
    '1008': 'energyKcal',
    '1003': 'protein',
    '1004': 'fat',
    '1005': 'carbohydrates',
    '1079': 'fibre',
    '1087': 'calcium',
    '1089': 'iron',
    '1092': 'potassium',
    '1093': 'sodium',
    '1162': 'vitaminC',
    '2000': 'sugars',
    '1063': 'sugarsNlea',
}

# Food categories of the table and the category Tiop gives them; the ones missing are left out.
CATEGORIES = {
    '1': 'Dairy',
    '2': 'Condiment',
    '4': 'Fat',
    '5': 'Meat',
    '6': 'Condiment',
    '7': 'Meat',
    '8': 'Starch',
    '9': 'Fruit',
    '10': 'Meat',
    '11': 'Vegetable',
    '12': 'Legume',
    '13': 'Meat',
    '14': 'Drink',
    '15': 'Fish',
    '16': 'Legume',
    '17': 'Meat',
    '18': 'Starch',
    '19': 'Sweet',
    '20': 'Starch',
    '28': 'Drink',
}

ADDED_SUGARS = ('Sugars', 'Honey', 'Syrup', 'Syrups', 'Jams', 'Jellies', 'Marmalade', 'Candies')


def read(folder, name):
    with open(os.path.join(folder, name), encoding='utf-8') as file:
        return list(csv.DictReader(file))


def weights(portions):
    """Returns the density in g/ml and the weight of a piece in g of one food, from its portions."""
    density = piece = None
    for portion in portions:
        modifier = portion['modifier'].lower()
        amount = float(portion['amount'] or 1) or 1
        grams = float(portion['gram_weight']) / amount
        if density is None and (portion['measure_unit_id'] == '1000' or modifier.startswith('cup')):
            density = round(grams / CUP_ML, 3)
        if piece is None and 'medium' in modifier:
            piece = round(grams, 1)
    return density, piece


def convert(folder, target):
    amounts = {}
    for row in read(folder, 'food_nutrient.csv'):
        field = NUTRIENTS.get(row['nutrient_id'])
        if field and row['amount'] != '':
            amounts.setdefault(row['fdc_id'], {})[field] = float(row['amount'])
    portions = {}
    for row in read(folder, 'food_portion.csv'):
        portions.setdefault(row['fdc_id'], []).append(row)
    foods = []
    for food in read(folder, 'food.csv'):
        category = CATEGORIES.get(food['food_category_id'])
        if category is None:
            continue
        name = food['description']
        if category == 'Dairy' and name.startswith('Egg'):
            category = 'Egg'
        values = amounts.get(food['fdc_id'], {})
        carbohydrates = values.get('carbohydrates')
        if carbohydrates is not None and values.get('fibre') is not None:
            carbohydrates = round(max(carbohydrates - values['fibre'], 0.0), 2)
        sodium = values.get('sodium')
        density, piece = weights(portions.get(food['fdc_id'], []))
        foods.append({
            'code': food['fdc_id'],
            'name': name,
            'englishName': name,
            'category': category,
            'energyKcal': values.get('energyKcal'),
            'protein': values.get('protein'),
            'fat': values.get('fat'),
            'carbohydrates': carbohydrates,
            'fibre': values.get('fibre'),
            'calcium': values.get('calcium'),
            'iron': values.get('iron'),
            'potassium': values.get('potassium'),
            'vitaminC': values.get('vitaminC'),
            'salt': round(sodium * 2.5 / 1000, 4) if sodium is not None else None,
            'sugars': values.get('sugars', values.get('sugarsNlea')),
            'addedSugar': category == 'Sweet' and name.startswith(ADDED_SUGARS),
            'density': density,
            'pieceGrams': piece,
        })
    foods = [{key: value for key, value in food.items() if value is not None} for food in foods]
    with open(target, 'w', encoding='utf-8') as out:
        json.dump(
            {'version': VERSION, 'id': 'usda', 'source': 'USDA FoodData Central SR Legacy (2018)', 'foods': foods},
            out, ensure_ascii=False, separators=(',', ':'),
        )
    print(f'{len(foods)} foods written to {target}')


if __name__ == '__main__':
    convert(sys.argv[1], sys.argv[2])
