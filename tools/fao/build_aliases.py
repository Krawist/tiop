"""Writes the alias table the normalizer uses to match recipe lines to the FAO foods.

Usage: python3 -I tools/fao/build_aliases.py core/data/src/main/assets/food/wafct-2019.json \
    core/sources/src/main/resources/catalogue/aliases.json

Each entry names one FAO food by its code, with the names a recipe may use for it (English, French and local names,
singular; the normalizer also tries without a final « s »), and what converts a quantity to grams: the density for
volumes, the weight of one piece for counts, and the weight of a can. A code that is not in the table stops the script.
An entry without code is a line that brings no nutrient, such as water.
"""
import json
import sys

# code, names, density (g/ml), piece (g), can (g)
ALIASES = [
    ('04_018', ['onion', 'red onion', 'white onion', 'yellow onion', 'spring onion', 'shallot', 'oignon', 'échalote'], None, 150, None),
    ('04_021', ['tomato', 'fresh tomato', 'plum tomato', 'roma tomato', 'tomate', 'tomate fraîche'], None, 120, None),
    ('04_066', ['tomato paste', 'tomato purée', 'tomato puree', 'concentré de tomate', 'purée de tomate'], 1.1, None, 70),
    ('04_065', ['canned tomato', 'tinned tomato', 'chopped tomato', 'tomates en conserve', 'tomates pelées'], 1.0, None, 400),
    ('04_015', ['garlic', 'garlic clove', 'clove garlic', 'ail', "gousse d'ail"], None, 5, None),
    ('04_082', ['ginger', 'fresh ginger', 'ginger root', 'gingembre'], None, 20, None),
    ('01_036', ['rice', 'white rice', 'long grain rice', 'basmati rice', 'jasmine rice', 'parboiled rice', 'riz', 'riz blanc', 'riz parfumé'], 0.85, None, None),
    ('01_052', ['pasta', 'spaghetti', 'macaroni', 'penne', 'fusilli', 'linguine', 'pâtes', 'spaghettis', 'macaronis'], 0.45, None, None),
    ('01_077', ['instant noodles', 'indomie', 'noodles', 'nouilles'], None, 70, None),
    ('01_043', ['flour', 'plain flour', 'all-purpose flour', 'all purpose flour', 'wheat flour', 'white flour', 'farine', 'farine de blé'], 0.53, None, None),
    ('01_046', ['bread', 'white bread', 'pain', 'baguette'], None, 30, None),
    ('01_080', ['cornmeal', 'maize flour', 'corn flour', 'maize meal', 'farine de maïs'], 0.6, None, None),
    ('01_004', ['maize', 'corn', 'corn kernels', 'dried corn', 'maïs'], 0.75, None, None),
    ('01_050', ['fonio'], 0.8, None, None),
    ('01_072', ['sorghum flour', 'farine de sorgho'], 0.55, None, None),
    ('02_042', ['plantain', 'ripe plantain', 'plantain mûr', 'banane plantain'], None, 250, None),
    ('02_046', ['green plantain', 'unripe plantain', 'plantain vert'], None, 250, None),
    ('02_001', ['cassava', 'manioc', 'cassava tuber'], None, 400, None),
    ('02_004', ['cassava flour', 'farine de manioc'], 0.55, None, None),
    ('02_039', ['garri', 'gari', 'eba'], 0.6, None, None),
    ('02_041', ['water fufu', 'wet fufu', 'fufu'], None, None, None),
    ('02_019', ['yam', 'white yam', 'igname'], None, 500, None),
    ('02_009', ['potato', 'potatoes', 'irish potato', 'pomme de terre'], None, 150, None),
    ('02_049', ['sweet potato', 'patate douce'], None, 200, None),
    ('02_005', ['cocoyam', 'macabo'], None, 200, None),
    ('02_015', ['taro'], None, 200, None),
    ('08_001', ['egg', 'large egg', 'oeuf', 'œuf'], None, 50, None),
    ('07_030', ['chicken', 'chicken thigh', 'chicken leg', 'chicken drumstick', 'poulet', 'cuisse de poulet'], None, None, None),
    ('07_033', ['chicken breast', 'blanc de poulet', 'filet de poulet'], None, 150, None),
    ('07_002', ['beef', 'stew beef', 'stewing beef', 'beef meat', 'beef chuck', 'meat', 'bœuf', 'boeuf', 'viande', 'viande de bœuf'], None, None, None),
    ('07_023', ['ground beef', 'minced beef', 'mince', 'viande hachée', 'bœuf haché'], None, None, None),
    ('07_046', ['goat', 'goat meat', 'chèvre', 'viande de chèvre'], None, None, None),
    ('07_006', ['pork', 'pork meat', 'porc'], None, None, None),
    ('07_070', ['guinea fowl', 'pintade'], None, None, None),
    ('07_083', ['snail', 'escargot'], None, 30, None),
    ('09_041', ['fish', 'tilapia', 'white fish', 'fish fillet', 'poisson', 'tilapia fillet', 'bar'], None, None, None),
    ('09_053', ['dried fish', 'smoked fish', 'stockfish', 'dry fish', 'poisson fumé', 'poisson séché'], None, None, None),
    ('09_004', ['sardine', 'sardines', 'canned sardine'], None, 25, 125),
    ('09_005', ['tuna', 'canned tuna', 'thon', 'thon en boîte'], None, None, 140),
    ('09_003', ['mackerel', 'maquereau'], None, None, 125),
    ('09_018', ['catfish', 'silure'], None, None, None),
    ('09_059', ['shrimp', 'prawn', 'prawns', 'crevette'], None, 10, None),
    ('09_057', ['crayfish', 'ground crayfish', 'dried shrimp', 'écrevisse', 'crevettes séchées'], 0.45, None, None),
    ('09_055', ['crab', 'crabe'], None, None, None),
    ('10_001', ['milk', 'whole milk', 'lait', 'lait entier'], 1.03, None, None),
    ('10_016', ['evaporated milk', 'lait concentré non sucré', 'lait évaporé'], 1.07, None, 400),
    ('10_015', ['condensed milk', 'sweetened condensed milk', 'lait concentré sucré'], 1.3, None, 397),
    ('10_002', ['milk powder', 'powdered milk', 'lait en poudre'], 0.5, None, None),
    ('10_006', ['cheese', 'cheddar', 'fromage'], None, None, None),
    ('10_009', ['cream', 'heavy cream', 'crème', 'crème fraîche'], 1.0, None, None),
    ('10_005', ['yoghurt', 'yogurt', 'plain yogurt', 'yaourt'], 1.03, 125, None),
    ('11_001', ['butter', 'unsalted butter', 'beurre'], 0.91, None, None),
    ('11_006', ['margarine'], 0.91, None, None),
    ('11_004', ['palm oil', 'red palm oil', 'huile de palme'], 0.91, None, None),
    ('11_010', ['oil', 'vegetable oil', 'cooking oil', 'huile', 'huile végétale'], 0.92, None, None),
    ('11_016', ['sunflower oil', 'huile de tournesol'], 0.92, None, None),
    ('11_003', ['groundnut oil', 'peanut oil', "huile d'arachide"], 0.92, None, None),
    ('11_014', ['olive oil', "huile d'olive"], 0.92, None, None),
    ('11_013', ['corn oil', 'huile de maïs'], 0.92, None, None),
    ('11_002', ['coconut oil', 'huile de coco'], 0.92, None, None),
    ('06_025', ['peanut', 'groundnut', 'roasted peanut', 'arachide', 'cacahuète'], 0.6, None, None),
    ('06_026', ['peanut butter', 'groundnut paste', "pâte d'arachide", 'beurre de cacahuète'], 1.1, None, None),
    ('06_013', ['egusi', 'melon seed', 'ground egusi', 'pistache', 'graines de courge'], 0.5, None, None),
    ('06_002', ['coconut', 'grated coconut', 'noix de coco'], 0.35, None, None),
    ('06_006', ['coconut milk', 'lait de coco'], 1.0, None, 400),
    ('03_009', ['locust bean', 'dawadawa', 'iru', 'soumbala'], 0.6, None, None),
    ('13_002', ['sugar', 'white sugar', 'granulated sugar', 'caster sugar', 'brown sugar', 'sucre', 'sucre en poudre'], 0.85, None, None),
    ('13_001', ['honey', 'miel'], 1.42, None, None),
    ('13_015', ['salt', 'sea salt', 'sel'], 1.2, None, None),
    ('13_014', ['black pepper', 'pepper', 'ground pepper', 'poivre', 'poivre noir'], 0.5, None, None),
    ('04_046', ['chili', 'chilli', 'chili pepper', 'chilli pepper', 'hot pepper', 'scotch bonnet', 'habanero', 'piment', 'piment frais'], None, 10, None),
    ('13_006', ['chili powder', 'chilli powder', 'cayenne', 'cayenne pepper', 'dried chili', 'piment en poudre'], 0.5, None, None),
    ('13_022', ['curry powder', 'curry', 'poudre de curry'], 0.45, None, None),
    ('13_007', ['cinnamon', 'cannelle'], 0.55, None, None),
    ('13_009', ['cumin', 'cumin seed'], 0.45, None, None),
    ('13_016', ['allspice'], 0.45, None, None),
    ('13_019', ['baking soda', 'bicarbonate', 'bicarbonate de soude'], 1.0, None, None),
    ('13_017', ['yeast', 'dried yeast', 'levure'], 0.6, None, None),
    ('13_003', ['vinegar', 'vinaigre'], 1.0, None, None),
    ('13_008', ['maggi', 'stock cube', 'bouillon cube', 'seasoning cube', 'cube', 'knorr', 'cube maggi'], None, 10, None),
    ('04_083', ['thyme', 'dried thyme', 'thym'], 0.15, None, None),
    ('04_045', ['parsley', 'persil'], None, None, None),
    ('04_057', ['spinach', 'épinard', 'épinards'], None, None, None),
    ('04_022', ['bitter leaf', 'bitterleaf', 'bitter leaves', 'ndolé', 'ndole', 'vernonia', 'feuilles de ndolé'], None, None, None),
    ('04_078', ['waterleaf', 'water leaf', 'feuilles de water leaf'], None, None, None),
    ('04_023', ['amaranth', 'amaranth leaves', 'green', 'greens', 'amarante', 'folong'], None, None, None),
    ('04_008', ['cassava leaves', 'feuilles de manioc', 'kwem'], None, None, None),
    ('04_009', ['cocoyam leaves', 'feuilles de macabo'], None, None, None),
    ('04_053', ['pumpkin leaves', 'ugu', 'fluted pumpkin leaves', 'feuilles de citrouille'], None, None, None),
    ('04_038', ['jute mallow', 'ewedu', 'gboma', 'corète'], None, None, None),
    ('04_017', ['okra', 'okro', 'gombo'], None, 12, None),
    ('04_012', ['eggplant', 'aubergine', 'garden egg', 'african eggplant'], None, 250, None),
    ('04_006', ['carrot', 'carotte'], None, 60, None),
    ('04_005', ['cabbage', 'chou'], None, 900, None),
    ('04_040', ['lettuce', 'laitue', 'salade'], None, 300, None),
    ('04_032', ['cucumber', 'concombre'], None, 300, None),
    ('04_049', ['green pepper', 'green bell pepper', 'bell pepper', 'sweet pepper', 'poivron', 'poivron vert'], None, 150, None),
    ('04_047', ['red pepper', 'red bell pepper', 'poivron rouge'], None, 150, None),
    ('04_051', ['pumpkin', 'squash', 'citrouille', 'courge'], None, None, None),
    ('05_002', ['avocado', 'avocat'], None, 200, None),
    ('05_028', ['banana', 'ripe banana', 'banane'], None, 120, None),
    ('05_015', ['mango', 'mangue'], None, 250, None),
    ('05_014', ['lemon', 'citron'], None, 60, None),
    ('12_010', ['lemon juice', 'lime juice', 'jus de citron'], 1.03, None, None),
    ('12_011', ['orange juice', "jus d'orange"], 1.04, None, None),
    ('05_018', ['pineapple', 'ananas'], None, 900, None),
    ('05_022', ['watermelon', 'pastèque'], None, None, None),
    ('03_022', ['beans', 'white beans', 'haricots', 'haricots blancs', 'haricot'], 0.8, None, 400),
    ('03_004', ['black-eyed peas', 'black eyed peas', 'cowpeas', 'cowpea', 'niébé', 'koki beans'], 0.8, None, None),
    ('03_030', ['lentils', 'lentil', 'lentilles'], 0.8, None, None),
    ('03_008', ['soya beans', 'soybeans', 'soja'], 0.75, None, None),
    (None, ['water', 'cold water', 'hot water', 'boiling water', 'warm water', 'ice', 'eau', 'eau chaude', 'eau froide', 'glace'], 1.0, None, None),
]


def build(table, target):
    codes = {food['code'] for food in json.load(open(table, encoding='utf-8'))['foods']}
    entries = []
    for code, names, density, piece, can in ALIASES:
        if code is not None and code not in codes:
            sys.exit(f'Unknown FAO code {code} for {names[0]}')
        entries.append({'code': code, 'names': names, 'density': density, 'pieceGrams': piece, 'canGrams': can})
    with open(target, 'w', encoding='utf-8') as out:
        json.dump({'version': 1, 'aliases': entries}, out, ensure_ascii=False, indent=1)
    print(f'{len(entries)} aliases written to {target}')


if __name__ == '__main__':
    build(sys.argv[1], sys.argv[2])
