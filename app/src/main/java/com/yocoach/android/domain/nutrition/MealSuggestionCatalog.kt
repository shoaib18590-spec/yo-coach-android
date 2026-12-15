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
    val tags: List<String>
)

/**
 * Practical halal-friendly meal ideas. Values are estimates for one serving, not laboratory
 * measurements; actual portions, cooking oil and brands change the totals.
 */
object MealSuggestionCatalog {
    val meals = listOf(
        MealSuggestion("chicken-karahi", "Chicken karahi", "Tomato, ginger and spice chicken curry.", "1 generous bowl, about 350 g", 430.0, 48.0, 18.0, 18.0, 30, listOf("Chicken", "Tomatoes", "Ginger", "Garlic", "Yoghurt", "Spices"), listOf("High protein", "Halal-friendly")),
        MealSuggestion("chicken-shawarma-wrap", "Chicken shawarma wrap", "Spiced chicken, crunchy salad and yoghurt-garlic sauce in a wholemeal wrap.", "1 large wrap", 520.0, 43.0, 48.0, 17.0, 25, listOf("Chicken", "Wholemeal wrap", "Lettuce", "Tomato", "Yoghurt", "Garlic"), listOf("High protein", "Portable")),
        MealSuggestion("lamb-bhuna", "Lamb bhuna", "Slow-cooked lamb in a reduced onion, tomato and spice masala.", "1 bowl with 1 chapati", 590.0, 39.0, 43.0, 27.0, 55, listOf("Lean lamb", "Onion", "Tomato", "Ginger", "Garlic", "Chapati"), listOf("Comfort food", "High protein")),
        MealSuggestion("beef-keema", "Beef keema", "Lean minced beef cooked with peas, tomato and warming spices.", "1 bowl with 1 chapati", 510.0, 42.0, 42.0, 19.0, 30, listOf("Lean beef mince", "Peas", "Tomato", "Onion", "Chapati"), listOf("High protein", "Budget-friendly")),
        MealSuggestion("spinach-gosht", "Spinach and gosht", "Tender lean lamb in a gently spiced spinach gravy.", "1 bowl with 1 chapati", 540.0, 40.0, 39.0, 22.0, 50, listOf("Lean lamb", "Spinach", "Onion", "Tomato", "Ginger", "Chapati"), listOf("High protein", "Iron source")),
        MealSuggestion("chicken-haandi", "Chicken haandi", "Creamy tomato and yoghurt chicken curry with a lighter finish.", "1 bowl with 1 chapati", 520.0, 47.0, 38.0, 19.0, 35, listOf("Chicken", "Yoghurt", "Tomato", "Onion", "Ginger", "Chapati"), listOf("High protein", "Family meal")),
        MealSuggestion("seekh-kebab-wrap", "Homemade seekh kebab wrap", "Lean beef seekh kebab with salad and mint-yoghurt sauce.", "2 small kebabs in 1 wrap", 490.0, 39.0, 42.0, 18.0, 30, listOf("Lean beef mince", "Wholemeal wrap", "Onion", "Fresh herbs", "Yoghurt", "Salad"), listOf("High protein", "Kebab night")),
        MealSuggestion("chicken-tikka-traybake", "Chicken tikka traybake", "Yoghurt-marinated chicken with peppers, onions and sweet potato.", "1 large plate", 470.0, 46.0, 39.0, 13.0, 40, listOf("Chicken", "Yoghurt", "Peppers", "Onion", "Sweet potato", "Tikka spices"), listOf("High protein", "One-tray meal")),
        MealSuggestion("mango-chicken-curry", "Mango chicken curry", "A lightly sweet mango and tomato curry with lean chicken.", "1 bowl with 1 chapati", 500.0, 45.0, 47.0, 13.0, 30, listOf("Chicken", "Mango", "Tomato", "Onion", "Yoghurt", "Chapati"), listOf("High protein", "Sweet and savoury")),
        MealSuggestion("masoor-daal", "Masoor daal", "Red lentils simmered with tomato, garlic and a measured tadka.", "1 large bowl with 1 chapati", 460.0, 22.0, 67.0, 10.0, 30, listOf("Red lentils", "Tomato", "Garlic", "Cumin", "Chapati"), listOf("Plant protein", "Budget-friendly")),
        MealSuggestion("chicken-kebab-plate", "Chicken kebab plate", "Grilled chicken kebabs with salad, flatbread and mint yoghurt.", "1 plate", 510.0, 49.0, 40.0, 16.0, 35, listOf("Chicken", "Flatbread", "Lettuce", "Tomato", "Cucumber", "Yoghurt"), listOf("High protein", "Kebab night")),
        MealSuggestion("beef-stuffed-peppers", "Beef-stuffed peppers", "Lean spiced beef and tomato baked inside sweet peppers.", "2 stuffed pepper halves", 420.0, 37.0, 27.0, 18.0, 40, listOf("Lean beef mince", "Bell peppers", "Tomato", "Onion", "Fresh herbs"), listOf("High protein", "Lower carbohydrate"))
    )
}
