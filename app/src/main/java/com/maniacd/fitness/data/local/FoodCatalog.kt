package com.maniacd.fitness.data.local

/**
 * Offline nutrition catalog inspired by HealthifyMe's Indian + Global database.
 * Works 100% offline even when the user has not configured an AI API key.
 */
data class FoodCatalogItem(
    val name: String,
    val serving: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val category: String
)

object FoodCatalog {
    val items: List<FoodCatalogItem> = listOf(
        // Indian staples
        FoodCatalogItem("Whole Wheat Roti / Chapati", "1 medium (35g)", 104, 3.1, 21.0, 0.8, 2.7, "Indian"),
        FoodCatalogItem("Dal Tadka (Yellow Lentils)", "1 katori (150g)", 168, 8.6, 22.0, 5.2, 4.5, "Indian"),
        FoodCatalogItem("Steamed White Rice", "1 katori (150g)", 195, 4.1, 42.8, 0.4, 0.6, "Indian"),
        FoodCatalogItem("Paneer Bhurji", "1 katori (150g)", 295, 16.5, 6.2, 22.5, 1.8, "Indian"),
        FoodCatalogItem("Paneer Tikka (Grilled)", "6 pieces (150g)", 280, 18.0, 7.5, 19.5, 2.0, "Indian"),
        FoodCatalogItem("Poha with Peanuts", "1 bowl (180g)", 250, 5.4, 41.0, 7.2, 3.2, "Indian"),
        FoodCatalogItem("Idli with Sambar", "2 idlis + 1 katori", 230, 7.8, 43.0, 2.6, 4.4, "Indian"),
        FoodCatalogItem("Masala Dosa", "1 medium", 365, 8.2, 54.0, 12.8, 4.8, "Indian"),
        FoodCatalogItem("Chicken Curry (Homestyle)", "1 bowl (200g)", 290, 28.0, 8.5, 15.5, 2.1, "Indian"),
        FoodCatalogItem("Rajma Masala", "1 katori (180g)", 215, 10.2, 33.0, 4.6, 8.4, "Indian"),
        FoodCatalogItem("Moong Dal Chilla", "2 medium", 220, 12.6, 30.0, 5.4, 5.2, "Indian"),
        FoodCatalogItem("Curd / Plain Dahi", "1 katori (100g)", 62, 3.5, 4.7, 3.3, 0.0, "Indian"),
        FoodCatalogItem("Sprouts Salad", "1 bowl (150g)", 135, 9.8, 21.5, 1.1, 5.6, "Indian"),

        // Fitness & Global staples
        FoodCatalogItem("Boiled Whole Eggs", "2 large eggs", 156, 12.6, 1.1, 10.6, 0.0, "Protein"),
        FoodCatalogItem("Egg Whites (Boiled)", "4 egg whites", 68, 14.4, 1.0, 0.2, 0.0, "Protein"),
        FoodCatalogItem("Grilled Chicken Breast", "150g cooked", 248, 46.5, 0.0, 5.4, 0.0, "Protein"),
        FoodCatalogItem("Whey Protein Shake (Water)", "1 scoop (32g)", 125, 24.0, 3.0, 1.8, 0.5, "Protein"),
        FoodCatalogItem("Rolled Oats (Cooked)", "1 bowl (50g dry)", 190, 6.8, 33.5, 3.5, 5.1, "Breakfast"),
        FoodCatalogItem("Greek Yogurt (Unsweetened)", "1 cup (150g)", 110, 15.0, 6.0, 2.5, 0.0, "Protein"),
        FoodCatalogItem("Banana", "1 medium (118g)", 105, 1.3, 27.0, 0.4, 3.1, "Fruit"),
        FoodCatalogItem("Apple", "1 medium (182g)", 95, 0.5, 25.0, 0.3, 4.4, "Fruit"),
        FoodCatalogItem("Roasted Almonds", "15 pieces (18g)", 104, 3.8, 3.9, 9.0, 2.2, "Snack"),
        FoodCatalogItem("Peanut Butter (Natural)", "1 tbsp (16g)", 96, 4.0, 3.2, 8.0, 1.3, "Snack"),
        FoodCatalogItem("Brown Bread Toast", "2 slices", 148, 6.0, 27.5, 1.8, 3.8, "Breakfast"),
        FoodCatalogItem("Black Coffee (No Sugar)", "1 cup (240ml)", 5, 0.3, 0.0, 0.0, 0.0, "Beverage")
    )

    fun search(query: String): List<FoodCatalogItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }
}

data class WorkoutPreset(
    val name: String,
    val category: String,
    val met: Double
)

object WorkoutCatalog {
    val presets = listOf(
        WorkoutPreset("Brisk Walking", "Cardio", 4.3),
        WorkoutPreset("Running (Moderate)", "Cardio", 9.8),
        WorkoutPreset("Weight Training", "Strength", 5.5),
        WorkoutPreset("HIIT Circuit", "HIIT", 8.5),
        WorkoutPreset("Cycling (Outdoor)", "Cardio", 7.5),
        WorkoutPreset("Yoga / Mobility", "Flexibility", 3.0),
        WorkoutPreset("Swimming", "Cardio", 8.0),
        WorkoutPreset("Jump Rope", "HIIT", 11.0)
    )

    fun estimateCalories(met: Double, weightKg: Double, durationMinutes: Int): Int {
        return ((met * 3.5 * weightKg / 200.0) * durationMinutes).toInt().coerceAtLeast(1)
    }
}
