"""Evaluate the Nemo Datalog program on CQ1-CQ14 (integrated, fixtures, contradiction,
completeness tests and timings). Uses the official Nemo Python bindings (nemo-python 0.10.1).

Usage: python3 dl_eval.py <program.rls> {all|time N}
"""
import re, sys, time, json
import nmo_python as nmo

CQ_PRED = {1: "DishWithMilkIngredient", 2: "DishWithAnimalIngredient", 3: "VeganDish",
           4: "CheeseDish", 5: "milkThroughComponent", 6: "MenuWithVeganOption",
           7: "AnimalIngredientStarter", 8: "sharedDishPair", 9: "ThreeCourseMenu",
           10: "MeatAndVegetableDish", 11: "ThreeIngredientDish", 12: "VegetarianDish",
           13: "DairyOrEggDish", 14: "TomatoDish"}

D1 = {"Cheese omelette", "Cheese sandwich", "Chocolate pudding", "Mashed potatoes",
      "Mushroom pasta", "Tiramisu", "Tomato soup", "Vanilla pudding"}
PAIRS = {("Cheese omelette", "Cheese sandwich"), ("Cheese omelette", "Tiramisu"),
         ("Cheese sandwich", "Chicken sandwich"), ("Chicken salad", "Chicken sandwich"),
         ("Chicken salad", "Tomato salad"), ("Chicken salad", "Tomato soup"),
         ("Chocolate pudding", "Tiramisu"), ("Chocolate pudding", "Vanilla pudding"),
         ("Mashed potatoes", "Tomato salad"), ("Mashed potatoes", "Tomato soup"),
         ("Tiramisu", "Tomato soup"), ("Tiramisu", "Vanilla pudding"),
         ("Tomato salad", "Tomato soup")}
# Expected integrated answers (derived by hand; identical to the OWL expectations).
EXPECTED = {1: D1, 2: D1 | {"Chicken salad", "Chicken sandwich"}, 3: {"Tomato salad"},
            4: {"Cheese omelette", "Cheese sandwich"}, 5: {"Mushroom pasta"},
            6: {"Example lunch menu"}, 7: {"Tomato soup"}, 8: PAIRS,
            9: {"Example dinner menu"}, 10: {"Chicken salad", "Chicken sandwich"},
            11: {"Chicken salad", "Chicken sandwich", "Mashed potatoes", "Tiramisu",
                 "Tomato salad", "Tomato soup"},
            12: {"Tomato salad"}, 13: D1,
            14: {"Chicken salad", "Tomato salad", "Tomato soup"}}
# Isolated fixtures: seed individuals and expected answer (from competency_questions.md).
FIXTURES = {1: (["Mashed potatoes"], {"Mashed potatoes"}),
            2: (["Tomato soup"], {"Tomato soup"}),
            3: (["Tomato salad"], {"Tomato salad"}),
            4: (["Cheese sandwich"], {"Cheese sandwich"}),
            5: (["Mushroom pasta"], {"Mushroom pasta"}),
            6: (["Example lunch menu"], {"Example lunch menu"}),
            7: (["Tomato soup"], {"Tomato soup"}),
            8: (["Cheese sandwich", "Cheese omelette"], {("Cheese omelette", "Cheese sandwich")}),
            9: (["Example dinner menu"], {"Example dinner menu"}),
            10: (["Chicken salad"], {"Chicken salad"}),
            11: (["Tomato salad"], {"Tomato salad"}),
            12: (["Tomato salad"], {"Tomato salad"}),
            13: (["Cheese omelette"], {"Cheese omelette"}),
            14: (["Tomato salad", "Chicken salad"], {"Tomato salad", "Chicken salad"})}

INSTANCE_PREDS = {"assertedType", "hasDirectIngredient", "OffersDish", "hasMeat",
                  "hasVegetable", "completeRecipe"}
LINK_PREDS = {"hasDirectIngredient", "OffersDish", "hasMeat", "hasVegetable"}
FACT = re.compile(r'^(\w+)\((.*)\)\.\s*$')


def strip(v):
    v = str(v)
    return v[1:-1] if v.startswith('"') and v.endswith('"') else v


def run(text):
    e = nmo.NemoEngine(nmo.load_string(text))
    e.reason()
    return e


def answers(e):
    out = {}
    for k, p in CQ_PRED.items():
        rows = [tuple(strip(x) for x in r) for r in e.result(p)]
        out[k] = set(rows) if k == 8 else {r[0] for r in rows}
    return out


def rows(e, pred):
    return sorted(tuple(strip(x) for x in r) for r in e.result(pred))


def fixture(text, seeds):
    facts, other = [], []
    for line in text.splitlines():
        m = FACT.match(line)
        if m and m.group(1) in INSTANCE_PREDS:
            args = [a.strip().strip('"') for a in re.findall(r'"[^"]*"|[^,]+', m.group(2))]
            facts.append((m.group(1), args, line))
        else:
            other.append(line)
    keep, todo = set(), list(seeds)
    while todo:
        x = todo.pop()
        if x in keep:
            continue
        keep.add(x)
        for p, a, _ in facts:
            if p in LINK_PREDS and a[0] == x:
                todo.append(a[1])
    kept = [l for p, a, l in facts if a[0] in keep]
    return "\n".join(other + kept), sorted(keep)


def main_all(path):
    text = open(path, encoding="utf-8").read()
    e = run(text)
    res = answers(e)
    print("TYPECONFLICTS", rows(e, "typeConflict"))
    for k in range(1, 15):
        ok = res[k] == EXPECTED[k]
        print(f"INTEGRATED CQ{k} {'PASS' if ok else 'FAIL'} n={len(res[k])} {sorted(res[k])}")
    for k, (seeds, exp) in FIXTURES.items():
        ft, inds = fixture(text, seeds)
        got = answers(run(ft))[k]
        print(f"FIXTURE CQ{k} {'PASS' if got == exp else 'FAIL'} individuals={inds} answer={sorted(got)}")

    def variant(label, add="", remove=None):
        t = text if remove is None else text.replace(remove, "")
        e2 = run(t + "\n" + add + "\n")
        a = answers(e2)
        print(f"VARIANT {label}: typeConflict={rows(e2, 'typeConflict')} "
              f"CQ3={sorted(a[3])} CQ6={sorted(a[6])} CQ12={sorted(a[12])}")

    variant("T1 Butter asserted VeganCompatibleIngredient",
            'assertedType("Butter", VeganCompatibleIngredient).')
    variant("T2 Cream added to Tomato salad", 'hasDirectIngredient("Tomato salad", "Cream").')
    variant("T3 Example lunch menu asserted Dish", 'assertedType("Example lunch menu", Dish).')
    variant("C1 completeRecipe(Tomato salad) removed", remove='completeRecipe("Tomato salad").')
    variant("C2 complete recipes for four dairy dishes",
            'completeRecipe("Tomato soup").\ncompleteRecipe("Mashed potatoes").\n'
            'completeRecipe("Cheese omelette").\ncompleteRecipe("Vanilla pudding").')


def main_time(path, reps):
    for i in range(reps):
        t0 = time.perf_counter(); prog = nmo.load_file(path); t1 = time.perf_counter()
        e = nmo.NemoEngine(prog); e.reason(); t2 = time.perf_counter()
        answers(e); t3 = time.perf_counter()
        print(f"TIMING rep={i} load={(t1-t0)*1e3:.2f} reason={(t2-t1)*1e3:.2f} queries={(t3-t2)*1e3:.2f}")


if __name__ == "__main__":
    if sys.argv[2] == "all":
        main_all(sys.argv[1])
    else:
        main_time(sys.argv[1], int(sys.argv[3]))
