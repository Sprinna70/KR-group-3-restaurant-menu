# Competency Questions
Our domain is restaurant menus, dishes, and ingredients.
1. **Which dishes contain milk or milk-derived ingredients?**
   *Example:*
   - Mashed potatoes contain butter
   - Butter is a milk-derived ingredient

   *Expected answer for this isolated example:* Mashed potatoes.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Mashed potatoes on the isolated fixture. Full knowledge base: Cheese omelette, Cheese sandwich, Chocolate pudding, Mashed potatoes, Mushroom pasta, Tiramisu, Tomato soup, Vanilla pudding.

1. **Which dishes contain animal-derived ingredients?**
   *Example:*
   - Tomato soup contains cream
   - Cream is a milk-derived ingredient
   - Every milk-derived ingredient is an animal-derived ingredient

   *Expected answer for this isolated example:* Tomato soup.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Tomato soup on the isolated fixture. Full knowledge base: the 8 dishes of CQ1 plus Chicken salad and Chicken sandwich.

1. **Which dishes are vegan?**
   *Example:*
   - Tomato salad contains only tomatoes, basil, olive oil, and salt.
   - Each of these ingredients is vegan-compatible.
   - Therefore, tomato salad is a vegan dish.

   *Expected answer for this isolated example:* Tomato salad.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Tomato salad on the isolated fixture and on the full knowledge base. It is the only dish with a closure axiom.

1. **Which dishes contain cheese?**
   *Example:*
   - A cheese sandwich contains cheddar.
   - Cheddar is an instance of Cheese.
   - Therefore, the cheese sandwich contains cheese.

   *Expected answer for this isolated example:* Cheese sandwich.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Cheese sandwich on the isolated fixture. Full knowledge base: Cheese omelette, Cheese sandwich.

1. **Which dishes contain milk-derived ingredients indirectly through another ingredient?**
   *Example:*
   - Mushroom pasta contains cream sauce.
   - Cream sauce contains cream.
   - Cream is a milk-derived ingredient.
   - Therefore, mushroom pasta contains a milk-derived ingredient indirectly.

   *Expected answer for this isolated example:* Mushroom pasta.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Mushroom pasta on the isolated fixture and on the full knowledge base.

1. **Which menus offer at least one vegan dish?**
   *Example:*
   - Example lunch menu offers tomato salad.
   - Tomato salad contains only tomatoes, basil, olive oil, and salt.
   - Each ingredient is vegan-compatible.
   - Therefore, Example lunch menu offers at least one vegan dish.

   *Expected answer for this isolated example:* Example lunch menu.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Example lunch menu on the isolated fixture and on the full knowledge base.

1. **Which starters contain animal-derived ingredients?**
   *Example:*
   - Tomato soup is a starter.
   - Tomato soup contains cream.
   - Cream is a milk-derived ingredient.
   - Every milk-derived ingredient is an animal-derived ingredient.
   - Therefore, tomato soup is a starter containing an animal-derived ingredient.

   *Expected answer for this isolated example:* Tomato soup.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Tomato soup on the isolated fixture and on the full knowledge base.

1. **Which dishes share at least one direct ingredient?**
   *Example:*
   - A cheese sandwich contains cheddar.
   - A cheese omelette contains cheddar.
   - Therefore, the cheese sandwich and cheese omelette share a direct ingredient.

   *Expected answer for this isolated example:* Cheese sandwich and Cheese omelette (a pair of distinct dishes).

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned {Cheese omelette, Cheese sandwich} on the isolated fixture. Full knowledge base: 13 unordered pairs of distinct dishes (see `evaluation/results/integrated.txt`). Self-pairs and non-dish pairs are filtered out.

1. **Which menus offer a starter, a main course, and a dessert?**
   *Example:*
   - Example dinner menu offers tomato soup, mushroom pasta, and vanilla pudding.
   - Tomato soup is a starter.
   - Mushroom pasta is a main course.
   - Vanilla pudding is a dessert.
   - Therefore, Example dinner menu offers all three course types.

   *Expected answer for this isolated example:* Example dinner menu.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Example dinner menu on the isolated fixture and on the full knowledge base.

1. **Which dishes contain both meat and vegetables?**
   *Example:*
   - Chicken salad contains chicken, lettuce, and tomatoes.
   - Chicken is a meat ingredient.
   - Lettuce and tomatoes are vegetables.
   - Therefore, chicken salad contains both meat and vegetables.

   *Expected answer for this isolated example:* Chicken salad.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Chicken salad on the isolated fixture. Full knowledge base: Chicken salad, Chicken sandwich.

1. **Which dishes contain at least three different direct ingredients?**
   *Example:*
   - Tomato salad has Tomato, Basil, Olive oil, and Salt as direct ingredients.
   - These are four different ingredients; explicitly assert that the four individuals are different in OWL.
   - Therefore, tomato salad contains at least three ingredients.

   *Expected answer for this isolated example:* Tomato salad.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Tomato salad on the isolated fixture. Full knowledge base: Chicken salad, Chicken sandwich, Mashed potatoes, Tiramisu, Tomato salad, Tomato soup.

1. **Which dishes are vegetarian under our project definition?**
   *Example:*
   - Tomato salad has only Tomato, Basil, Olive oil, and Salt as direct and indirect ingredients.
   - Each is explicitly known to be neither Meat nor Seafood.
   - Therefore, Tomato salad is vegetarian under the project definition. This simplified definition excludes meat and seafood; product details such as animal rennet require further modelling.

   *Expected answer for this isolated example:* Tomato salad.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Tomato salad on the isolated fixture and on the full knowledge base. Other dishes without meat or seafood (e.g. Tomato soup) are neither entailed vegetarian nor entailed non-vegetarian, because they have no closure axiom.

1. **Which dishes contain dairy ingredients or egg?**
   *Example:*
   - Cheese omelette contains Egg and Cheddar.
   - Cheddar is a MilkDerivedIngredient.
   - Therefore, Cheese omelette satisfies the query. A dish containing only Egg would also satisfy it.

   *Expected answer for this isolated example:* Cheese omelette.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Cheese omelette on the isolated fixture. Full knowledge base: the same 8 dishes as CQ1.

1. **Which dishes contain the specific ingredient Tomato?**
   *Example:*
   - Tomato salad and Chicken salad each contain the named ingredient Tomato.
   - Therefore, both are returned for this test. In OWL, the query can refer to the singleton containing Tomato.

   *Expected answer for this isolated example:* Tomato salad and Chicken salad.

   *Actual result (OWL, HermiT 1.4.5, 22 Nov 2026):* Pass. HermiT returned Chicken salad and Tomato salad on the isolated fixture. Full knowledge base: Chicken salad, Tomato salad, Tomato soup.
