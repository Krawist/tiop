"""Converts the FAO/INFOODS Food Composition Table for Western Africa (2019) into Tiop's food table asset.

Source: https://www.fao.org/fileadmin/user_upload/faoweb/2020/WAFCT_2019.xlsx (3 060 230 bytes,
sha256 bca8e44f7a41fdd538998d9e31849ed26af4703ddb5a451803d73a2d9532cc85), sheet « 05 NV_sum_57 (per 100g EP) ».

Usage: python3 -I tools/fao/convert_wafct.py WAFCT_2019.xlsx core/data/src/main/assets/food/wafct-2019.json

Rules (TIO-32):
- Values are per 100 g of edible part. A blank cell is unknown and left out, never zero; « tr » (trace) is 0; a value
  in brackets (an estimate or a value taken from another table) is kept as it is.
- Salt is computed from sodium: salt in g = sodium in mg × 2.5 / 1 000.
- The table has no sugars. An added sugar (sugar, honey, syrup, sweetened condensed milk, jam, sweets) is flagged, and
  its available carbohydrates count as its sugars, which is nearly all of them for these foods.
- The French name is the name shown; the English name becomes an alias.
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from xlsx_read import load, rows  # noqa: E402

# Raise when the asset changes: the app imports it again, updating the ingredients in place.
VERSION = 1

SHEET = '05 NV_sum_57 (per 100g EP)'

# Column of each value in the sheet, by its INFOODS tag.
COLUMNS = {
    'edible': 'EDIBLE1',
    'energyKcal': 'ENERC_KCAL',
    'protein': 'PROTCNT',
    'fat': 'FAT',
    'carbohydrates': 'CHOAVLDF',
    'fibre': 'FIBTG',
    'calcium': 'CA',
    'iron': 'FE',
    'potassium': 'K',
    'sodium': 'NA',
    'vitaminC': 'VITC',
}

# Food groups of the table and the category Tiop gives them.
GROUPS = {
    'Cereals': 'Starch',
    'Starchy roots': 'Starch',
    'Legumes': 'Legume',
    'Vegetables': 'Vegetable',
    'Fruits': 'Fruit',
    'Nuts, seeds': 'Legume',
    'Meat, poultry': 'Meat',
    'Eggs': 'Egg',
    'Fish': 'Fish',
    'Milk': 'Dairy',
    'Fats and oils': 'Fat',
    'Beverages': 'Drink',
    'Miscellaneous': 'Condiment',
    'Soups and sauces': 'Other',
}

LEAF = re.compile(r'\bleaves?\b', re.I)
# Foods that are themselves an added sugar, by their English name. « Sweet potato » and « detar, sweet » are not.
ADDED_SUGAR = re.compile(r'^(sugar|honey|syrup|molasses|jam|jelly|sweets|candy|candies)\b|condensed, sweetened', re.I)
SWEET = re.compile(r'^(sugar|honey|syrup|molasses|jam|jelly|sweets|candy|candies|chocolate)\b', re.I)


def number(cell):
    """Returns the value of a cell, 0 for a trace, or None when it is blank or unreadable."""
    if cell is None:
        return None
    text = cell.strip().strip('[]').strip()
    if text == '' or text == '-':
        return None
    if text.lower() == 'tr':
        return 0.0
    try:
        return round(float(text), 4)
    except ValueError:
        return None


def category(group, english):
    """Returns Tiop's category of a food from its group in the table and its English name."""
    base = next((value for key, value in GROUPS.items() if group.startswith(key)), 'Other')
    if base == 'Vegetable' and LEAF.search(english):
        return 'LeafyGreen'
    if SWEET.search(english):
        return 'Sweet'
    return base


def convert(source, target):
    z, ss, sheets = load(source)
    table = rows(z, ss, dict(sheets)[SHEET])
    tags = [(t or '').strip() for t in table[2]]
    units = [(h or '') for h in table[0]]
    index = {}
    for i, tag in enumerate(tags):
        key = 'ENERC_KCAL' if tag == 'ENERC' and '(kcal)' in units[i] else tag
        index.setdefault(key, i)
    group = ''
    foods = []
    for row in table[3:]:
        if not row or not row[0]:
            continue
        if len(row) < 2 or row[1] is None:
            group = row[0]
            continue
        code, english, french = row[0].strip(), row[1].strip(), (row[2] or row[1]).strip()
        values = {key: number(row[index[tag]]) if index[tag] < len(row) else None for key, tag in COLUMNS.items()}
        sodium = values.pop('sodium')
        added = bool(ADDED_SUGAR.search(english))
        foods.append({
            'code': code,
            'name': french.replace('*', '').strip(),
            'englishName': english.replace('*', '').strip(),
            'category': category(group, english),
            'edible': values.pop('edible'),
            **{k: v for k, v in values.items()},
            'salt': None if sodium is None else round(sodium * 2.5 / 1000, 4),
            'sugars': values['carbohydrates'] if added else None,
            'addedSugar': added,
        })
    with open(target, 'w', encoding='utf-8') as out:
        json.dump({'version': VERSION, 'id': 'fao', 'source': 'FAO/INFOODS WAFCT 2019', 'foods': foods}, out, ensure_ascii=False, indent=0)
    print(f'{len(foods)} foods written to {target}')


if __name__ == '__main__':
    convert(sys.argv[1], sys.argv[2])
