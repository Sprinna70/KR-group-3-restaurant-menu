|Term|Type|Definition|
|---|---|---|
|AnimalDerivedIngredient|Class|An ingredient obtained from animals|
|AnimalIngredientStarter|Class|A starter with some animal-derived ingredient|
|BreakfastMenu|Class|A collection of breakfast dishes offered together|
|Cheese|Class|A milk-derived ingredient|
|CheeseDish|Class|A dish with some direct or indirect cheese ingredient|
|DairyOrEggDish|Class|A dish containing a milk-derived ingredient or the named Egg ingredient|
|Dessert|Class|A prepared food item offered as a dessert on a menu|
|DinnerMenu|Class|A collection of dinner dishes offered together|
|Dish|Class|A prepared food item offered on a menu|
|DishWithAnimalIngredient|Class|A dish with some direct or indirect animal-derived ingredient|
|DishWithMilkIngredient|Class|A dish with some direct or indirect milk-derived ingredient|
|GlutenContainingIngredient|Class|An ingredient that contains gluten, such as wheat flour|
|Ingredient|Class|A food component used in a dish|
|LunchMenu|Class|A collection of lunch dishes offered together|
|MainCourse|Class|A prepared food item offered as a main course on a menu|
|Meat|Class|Animal flesh used as food; a subclass of AnimalDerivedIngredient; land-animal meat and seafood may overlap under this broad definition|
|MeatAndVegetableDish|Class|A dish containing both a Meat ingredient and a Vegetable ingredient|
|Menu|Class|A collection of dishes offered together|
|MenuWithVeganOption|Class|A menu offering at least one VeganDish|
|MilkDerivedIngredient|Class|An ingredient consisting of or made from animal milk; a subclass of AnimalDerivedIngredient|
|Salad|Class|A food item mainly consisting of greens|
|Sandwich|Class|A food item where the food is served between two slices of bread|
|Sauce|Class|A compound ingredient used in a dish; subclass of Ingredient|
|Seafood|Class|An ingredient obtained from fish or shellfish; a subclass of AnimalDerivedIngredient|
|Shellfish|Class|Seafood obtained from crustaceans or molluscs; a subclass of Seafood|
|SideDish|Class|A prepared food item offered as a side dish on a menu|
|Soup|Class|A liquid food item served in a bowl|
|Starter|Class|A prepared food item offered as a starter on a menu|
|ThreeCourseMenu|Class|A menu offering a starter, a main course, and a dessert|
|ThreeIngredientDish|Class|A dish with at least three distinct direct ingredients|
|TomatoDish|Class|A dish containing the named Tomato ingredient|
|VeganCompatibleIngredient|Class|An ingredient explicitly established to be vegan-compatible, including all components; disjoint with AnimalDerivedIngredient|
|VeganDish|Class|A dish with at least one ingredient whose direct and indirect ingredients are all explicitly established to be vegan-compatible|
|Vegetable|Class|A culinary vegetable ingredient; record its vegan-compatible classification explicitly|
|VegetarianDish|Class|A dish with at least one ingredient whose direct and indirect ingredients exclude Meat and Seafood under the project definition|
|Basil|Individual|A vegan-compatible basil ingredient|
|Beef|Individual|Meat from cows|
|Bell pepper / Paprika|Individual|Type of fruit/vegetable|
|Bread|Individual|The selected wheat-flour bread ingredient; its remaining components must be specified before dietary classification|
|Broccoli|Individual|Type of vegetable|
|Butter|Individual|Milk-derived ingredient|
|Carrot|Individual|Type of vegetable|
|Cheddar|Individual|Type of cheese|
|Cheese omelette|Individual|A selected Dish individual containing Egg and Cheddar|
|Cheese sandwich|Individual|Type of sandwich|
|Chicken|Individual|Meat from chickens|
|Chicken salad|Individual|A selected Salad individual containing Chicken, Lettuce, and Tomato|
|Chicken sandwich|Individual|Type of sandwich|
|Chocolate pudding|Individual|Type of Dessert|
|Cow's milk|Individual|Milk from cows|
|Crab|Individual|Type of shellfish|
|Cream|Individual|Milk-derived ingredient|
|Cream sauce|Individual|A selected Sauce individual containing Cream|
|Cucumber|Individual|Type of vegetable|
|Egg|Individual|Animal-derived ingredient|
|Example dinner menu|Individual|A DinnerMenu individual offering Tomato soup, Mushroom pasta, and Vanilla pudding|
|Example lunch menu|Individual|A LunchMenu individual offering Tomato salad|
|Garlic|Individual|A vegan-compatible garlic ingredient used for seasoning|
|Goat's milk|Individual|Milk from goats|
|Gouda|Individual|Type of cheese|
|Lamb|Individual|Meat from lambs|
|Lemon|Individual|Type of fruit|
|Lettuce|Individual|Type of vegetable|
|Lobster|Individual|Type of shellfish|
|Mashed potatoes|Individual|A selected SideDish individual containing Butter|
|Mozzarella|Individual|Type of cheese|
|Mushroom pasta|Individual|A selected MainCourse individual containing Cream sauce|
|Olive oil|Individual|A vegan-compatible olive-oil ingredient|
|Onion|Individual|Type of fruit/vegetable|
|Parmesan|Individual|A milk-derived cheese ingredient; vegetarian suitability requires checking the selected recipe or product|
|Pork|Individual|Meat from pigs|
|Potato|Individual|Type of fruit/vegetable|
|Rice|Individual|Type of grain|
|Salmon|Individual|Type of sea food|
|Salt|Individual|Type of ingredient, used as seasoning|
|Shrimp|Individual|Type of shellfish|
|Spinach|Individual|Type of vegetable|
|Sugar|Individual|Type of ingredient, used as seasoning|
|Tiramisu|Individual|Type of Dessert|
|Tomato|Individual|Type of fruit/vegetable|
|Tomato salad|Individual|A selected Salad individual containing only Tomato, Basil, Olive oil, and Salt|
|Tomato soup|Individual|A selected Soup and Starter individual containing Cream|
|Tuna|Individual|Type of sea food|
|Vanilla pudding|Individual|A selected Dessert individual|
|Wheat flour|Individual|Gluten-containing ingredient|
|Yogurt|Individual|Milk-derived ingredient|
|hasDirectIngredient|Relationship|Connects a dish or compound ingredient to an immediate ingredient|
|hasIngredient|Relationship|Connects a dish or component to a direct or indirect ingredient|
|hasMeat|Relationship|Connects a dish to a meat ingredient; a specialized subproperty of hasIngredient|
|hasVegetable|Relationship|Connects a dish to a vegetable ingredient; a specialized subproperty of hasIngredient|
|isDirectIngredientOf|Relationship|Inverse of hasDirectIngredient; connects an ingredient to an entity using it immediately|
|IsIngredientOf|Relationship|Connects an ingredient to a dish or component containing it directly or indirectly; inverse of hasIngredient|
|OffersDish|Relationship|Connects a menu to a dish it offers|
|SharesIngredientsWith|Relationship|Connects entities sharing a direct ingredient; competency-question results select distinct dishes|