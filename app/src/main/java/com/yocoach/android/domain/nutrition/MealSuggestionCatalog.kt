package com.yocoach.android.domain.nutrition

data class MealSuggestion(
    val id: String,
    val name: String,
    val description: String,
    val portionDescription: String,
    val energyKcal: Double,
    val proteinGrams: Double,
    val carbohydrateGrams: Double,
    val fatGrams: Double,
    val preparationMinutes: Int,
    val ingredients: List<String>,
    val tags: List<String>,
    /** Optional bundled, rights-cleared illustrative food photograph. */
    val photoAssetName: String? = null
)

/**
 * Practical halal-friendly meal ideas. Values are estimates for one serving, not laboratory
 * measurements; actual portions, cooking oil and brands change the totals.
 */
object MealSuggestionCatalog {
    val meals = listOf(
        MealSuggestion("chicken-karahi", "Chicken karahi", "Tomato, ginger and spice chicken curry.", "1 generous bowl, about 350 g", 430.0, 48.0, 18.0, 18.0, 30, listOf("Chicken", "Tomatoes", "Ginger", "Garlic", "Yoghurt", "Spices"), listOf("High protein", "Halal-friendly"), "meal_photos/chicken_karahi.jpg"),
        MealSuggestion("chicken-shawarma-wrap", "Chicken shawarma wrap", "Spiced chicken, crunchy salad and yoghurt-garlic sauce in a wholemeal wrap.", "1 large wrap", 520.0, 43.0, 48.0, 17.0, 25, listOf("Chicken", "Wholemeal wrap", "Lettuce", "Tomato", "Yoghurt", "Garlic"), listOf("High protein", "Portable"), "meal_photos/chicken_shawarma.jpg"),
        MealSuggestion("lamb-bhuna", "Lamb bhuna", "Slow-cooked lamb in a reduced onion, tomato and spice masala.", "1 bowl with 1 chapati", 590.0, 39.0, 43.0, 27.0, 55, listOf("Lean lamb", "Onion", "Tomato", "Ginger", "Garlic", "Chapati"), listOf("Comfort food", "High protein"), "meal_photos/lamb_curry.jpg"),
        MealSuggestion("beef-keema", "Beef keema", "Lean minced beef cooked with peas, tomato and warming spices.", "1 bowl with 1 chapati", 510.0, 42.0, 42.0, 19.0, 30, listOf("Lean beef mince", "Peas", "Tomato", "Onion", "Chapati"), listOf("High protein", "Budget-friendly"), "meal_photos/beef_curry.jpg"),
        MealSuggestion("spinach-gosht", "Spinach and gosht", "Tender lean lamb in a gently spiced spinach gravy.", "1 bowl with 1 chapati", 540.0, 40.0, 39.0, 22.0, 50, listOf("Lean lamb", "Spinach", "Onion", "Tomato", "Ginger", "Chapati"), listOf("High protein", "Iron source"), "meal_photos/lamb_curry.jpg"),
        MealSuggestion("chicken-haandi", "Chicken haandi", "Creamy tomato and yoghurt chicken curry with a lighter finish.", "1 bowl with 1 chapati", 520.0, 47.0, 38.0, 19.0, 35, listOf("Chicken", "Yoghurt", "Tomato", "Onion", "Ginger", "Chapati"), listOf("High protein", "Family meal"), "meal_photos/chicken_karahi.jpg"),
        MealSuggestion("seekh-kebab-wrap", "Homemade seekh kebab wrap", "Lean beef seekh kebab with salad and mint-yoghurt sauce.", "2 small kebabs in 1 wrap", 490.0, 39.0, 42.0, 18.0, 30, listOf("Lean beef mince", "Wholemeal wrap", "Onion", "Fresh herbs", "Yoghurt", "Salad"), listOf("High protein", "Kebab night"), "meal_photos/seekh_kebabs.jpg"),
        MealSuggestion("chicken-tikka-traybake", "Chicken tikka traybake", "Yoghurt-marinated chicken with peppers, onions and sweet potato.", "1 large plate", 470.0, 46.0, 39.0, 13.0, 40, listOf("Chicken", "Yoghurt", "Peppers", "Onion", "Sweet potato", "Tikka spices"), listOf("High protein", "One-tray meal"), "meal_photos/chicken_tikka.jpg"),
        MealSuggestion("mango-chicken-curry", "Mango chicken curry", "A lightly sweet mango and tomato curry with lean chicken.", "1 bowl with 1 chapati", 500.0, 45.0, 47.0, 13.0, 30, listOf("Chicken", "Mango", "Tomato", "Onion", "Yoghurt", "Chapati"), listOf("High protein", "Sweet and savoury"), "meal_photos/chicken_karahi.jpg"),
        MealSuggestion("masoor-daal", "Masoor daal", "Red lentils simmered with tomato, garlic and a measured tadka.", "1 large bowl with 1 chapati", 460.0, 22.0, 67.0, 10.0, 30, listOf("Red lentils", "Tomato", "Garlic", "Cumin", "Chapati"), listOf("Plant protein", "Budget-friendly"), "meal_photos/masoor_daal.jpg"),
        MealSuggestion("chicken-kebab-plate", "Chicken kebab plate", "Grilled chicken kebabs with salad, flatbread and mint yoghurt.", "1 plate", 510.0, 49.0, 40.0, 16.0, 35, listOf("Chicken", "Flatbread", "Lettuce", "Tomato", "Cucumber", "Yoghurt"), listOf("High protein", "Kebab night"), "meal_photos/chicken_shawarma.jpg"),
        MealSuggestion("beef-stuffed-peppers", "Beef-stuffed peppers", "Lean spiced beef and tomato baked inside sweet peppers.", "2 stuffed pepper halves", 420.0, 37.0, 27.0, 18.0, 40, listOf("Lean beef mince", "Bell peppers", "Tomato", "Onion", "Fresh herbs"), listOf("High protein", "Lower carbohydrate"), "meal_photos/stuffed_pepper.jpg")
,
        MealSuggestion("chicken-jalfrezi", "Chicken jalfrezi", "Lean chicken tossed with peppers, onions and a punchy tomato masala.", "1 bowl with 1 chapati", 490.0, 46.0, 43.0, 15.0, 30, listOf("Chicken", "Bell peppers", "Onion", "Tomato", "Chapati"), listOf("High protein", "Spicy"), "meal_photos/chicken_karahi.jpg"),
        MealSuggestion("beef-kofta-curry", "Beef kofta curry", "Lean beef meatballs simmered in a spiced tomato and yoghurt sauce.", "4 koftas with sauce and 1 chapati", 560.0, 40.0, 42.0, 23.0, 40, listOf("Lean beef mince", "Tomato", "Onion", "Yoghurt", "Fresh coriander", "Chapati"), listOf("High protein", "Family meal"), "meal_photos/beef_curry.jpg"),
        MealSuggestion("lamb-keema-matar", "Lamb keema matar", "Lean minced lamb cooked with peas, tomato and ginger.", "1 bowl with 1 chapati", 570.0, 39.0, 43.0, 25.0, 35, listOf("Lean lamb mince", "Peas", "Tomato", "Onion", "Chapati"), listOf("High protein", "Comfort food"), "meal_photos/lamb_curry.jpg"),
        MealSuggestion("chicken-fajita-wrap", "Chicken fajita wrap", "Smoky chicken strips with peppers, onions and yoghurt salsa.", "1 large wholemeal wrap", 500.0, 44.0, 47.0, 14.0, 25, listOf("Chicken", "Wholemeal wrap", "Peppers", "Onion", "Yoghurt", "Lime"), listOf("High protein", "Quick meal"), "meal_photos/chicken_shawarma.jpg"),
        MealSuggestion("peri-peri-chicken", "Peri-peri chicken and wedges", "Grilled spicy chicken with oven-baked potato wedges and salad.", "1 chicken breast with wedges", 530.0, 48.0, 48.0, 14.0, 40, listOf("Chicken breast", "Potatoes", "Lettuce", "Tomato", "Peri-peri seasoning"), listOf("High protein", "Kebab alternative"), "meal_photos/peri_peri_chicken.jpg"),
        MealSuggestion("lamb-kofta-pita", "Lamb kofta pita", "Grilled lean lamb koftas with salad and mint yoghurt in a pitta.", "2 koftas in 1 pitta", 550.0, 38.0, 44.0, 22.0, 30, listOf("Lean lamb mince", "Pitta", "Mint", "Yoghurt", "Tomato", "Cucumber"), listOf("High protein", "Portable"), "meal_photos/seekh_kebabs.jpg"),
        MealSuggestion("chicken-tikka-salad", "Chicken tikka salad", "Tikka-marinated chicken over a crisp salad with yoghurt dressing.", "1 large salad bowl", 390.0, 48.0, 22.0, 12.0, 25, listOf("Chicken", "Yoghurt", "Lettuce", "Cucumber", "Tomato", "Tikka spices"), listOf("High protein", "Lighter meal"), "meal_photos/chicken_shawarma.jpg"),
        MealSuggestion("beef-chilli-potato", "Beef chilli baked potato", "Lean beef and tomato chilli served over a fluffy baked potato.", "1 large potato with chilli", 520.0, 39.0, 61.0, 13.0, 45, listOf("Lean beef mince", "Potato", "Tomato", "Kidney beans", "Onion", "Spices"), listOf("High protein", "Fibre source"), "meal_photos/baked_potatoes.jpg"),
        MealSuggestion("chicken-tomato-pasta", "Chicken tomato pasta", "Chicken breast and pasta in a rich tomato, garlic and herb sauce.", "1 medium bowl", 560.0, 46.0, 67.0, 11.0, 25, listOf("Chicken", "Pasta", "Tomato", "Garlic", "Basil", "Parmesan"), listOf("High protein", "Family meal"), "meal_photos/chicken_pasta.jpg"),
        MealSuggestion("lamb-chops-veg", "Lamb chops and roast vegetables", "Grilled lean lamb chops with roasted carrots, peppers and potatoes.", "2 chops with vegetables", 610.0, 42.0, 39.0, 29.0, 40, listOf("Lamb chops", "Carrots", "Peppers", "Potatoes", "Olive oil", "Herbs"), listOf("High protein", "Sunday dinner"), "meal_photos/lamb_chops.jpg"),
        MealSuggestion("lean-beef-burger", "Homemade lean beef burger", "Lean beef patty in a wholemeal bun with salad and yoghurt-mustard sauce.", "1 burger", 540.0, 41.0, 49.0, 18.0, 25, listOf("Lean beef mince", "Wholemeal bun", "Lettuce", "Tomato", "Yoghurt", "Mustard"), listOf("High protein", "Burger night"), "meal_photos/beef_burger.jpg"),
        MealSuggestion("chicken-burger", "Grilled chicken burger", "Grilled chicken breast in a wholemeal bun with crunchy salad.", "1 burger", 470.0, 45.0, 46.0, 10.0, 25, listOf("Chicken breast", "Wholemeal bun", "Lettuce", "Tomato", "Yoghurt sauce"), listOf("High protein", "Lighter burger"), "meal_photos/chicken_burger.jpg"),
        MealSuggestion("beef-meatballs-pasta", "Beef meatballs and pasta", "Lean beef meatballs with tomato sauce and a measured pasta portion.", "1 medium bowl", 590.0, 39.0, 66.0, 17.0, 35, listOf("Lean beef mince", "Pasta", "Tomato", "Garlic", "Onion", "Basil"), listOf("High protein", "Family meal"), "meal_photos/chicken_pasta.jpg"),
        MealSuggestion("chicken-vegetable-soup", "Chicken and vegetable soup", "Shredded chicken simmered with carrots, celery and herbs.", "1 large bowl with 1 slice wholemeal bread", 410.0, 39.0, 42.0, 8.0, 35, listOf("Chicken", "Carrots", "Celery", "Onion", "Wholemeal bread", "Herbs"), listOf("High protein", "Lighter meal"), "meal_photos/chicken_soup.jpg"),
        MealSuggestion("chicken-mushroom-haandi", "Chicken and mushroom haandi", "Chicken and mushrooms in a lighter creamy tomato and yoghurt sauce.", "1 bowl with 1 chapati", 500.0, 47.0, 38.0, 17.0, 35, listOf("Chicken", "Mushrooms", "Yoghurt", "Tomato", "Onion", "Chapati"), listOf("High protein", "Comfort food"), "meal_photos/chicken_karahi.jpg"),
        MealSuggestion("beef-steak-sweet-potato", "Steak and sweet potato", "Grilled lean beef steak with roasted sweet potato and green salad.", "1 steak with 1 medium sweet potato", 560.0, 46.0, 48.0, 17.0, 30, listOf("Lean beef steak", "Sweet potato", "Lettuce", "Cucumber", "Olive oil"), listOf("High protein", "Simple meal"), "meal_photos/beef_steak.jpg"),
        MealSuggestion("chicken-chapli-kebab", "Chicken chapli kebab", "Pan-seared chicken mince patties with tomato, herbs and spices.", "2 patties with salad and 1 chapati", 480.0, 43.0, 39.0, 15.0, 30, listOf("Chicken mince", "Tomato", "Onion", "Fresh coriander", "Spices", "Chapati"), listOf("High protein", "Pakistani-inspired"), "meal_photos/seekh_kebabs.jpg"),
        MealSuggestion("lamb-shish-flatbread", "Lamb shish flatbread", "Grilled lean lamb cubes with salad and garlic yoghurt in flatbread.", "1 filled flatbread", 570.0, 41.0, 45.0, 22.0, 35, listOf("Lean lamb", "Flatbread", "Lettuce", "Tomato", "Yoghurt", "Garlic"), listOf("High protein", "Kebab night"), "meal_photos/lamb_chops.jpg"),
    )
}
