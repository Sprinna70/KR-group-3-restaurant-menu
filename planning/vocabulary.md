|Term|Type|Definition|
|---|---|---|
|Menu|Class|A collection of dishes offered together|
|Dish|Class|A prepared food item offered on a menu|
|Ingredient|Class|A food component used in a dish|
|hasIngredient|Relationship|Connects a dish or component to a direct or indirect ingredient|
|hasDirectIngredient|Relationship|Connects a dish to an immediate ingredient|
|VeganDish|Class|A dish whose ingredients are all vegan-compatible, including ingredients within sauces and other components|Tomato salad made only with tomatoes, basil, olive oil, and salt|
|VeganCompatibleIngredient|Class|An ingredient suitable for a vegan dish because it contains no animal-derived components|Tomato, olive oil, salt|
|AnimalDerivedIngredient|Class|An ingredient obtained from animals|
|MilkDerivedIngredient|Class|An ingredient consisting of or made from animal milk; a subclass of AnimalDerivedIngredient|
|butter|Individual|The butter ingredient represented in our knowledge base; an instance of MilkDerivedIngredient|
|cream|Individual|The cream ingredient represented in our knowledge base; an instance of MilkDerivedIngredient|
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||
||||