package com.example.data.local

object ForgeSeedData {

    val defaultProfile = UserProfileEntity(id = 1)

    val defaultDietPlans = listOf(
        DietPlanEntity(
            name = "16:8 Lean Cut",
            scheduleId = "16:8",
            fastingHours = 16,
            eatingHours = 8,
            calorieTarget = 2100,
            proteinTargetG = 175,
            carbsTargetG = 190,
            fatTargetG = 65,
            fibreTargetG = 32,
            description = "Balanced high-protein cut with a 12:00–20:00 eating window.",
            isActive = true
        ),
        DietPlanEntity(
            name = "14:10 Athletic Performance",
            scheduleId = "14:10",
            fastingHours = 14,
            eatingHours = 10,
            calorieTarget = 2500,
            proteinTargetG = 180,
            carbsTargetG = 280,
            fatTargetG = 72,
            fibreTargetG = 35,
            description = "Fueled for high-volume running and strength training."
        ),
        DietPlanEntity(
            name = "12:12 Circadian Baseline",
            scheduleId = "12:12",
            fastingHours = 12,
            eatingHours = 12,
            calorieTarget = 2300,
            proteinTargetG = 160,
            carbsTargetG = 240,
            fatTargetG = 75,
            fibreTargetG = 30,
            description = "Gentle overnight fast aligned with sleep and recovery."
        ),
        DietPlanEntity(
            name = "18:6 Metabolic Focus",
            scheduleId = "18:6",
            fastingHours = 18,
            eatingHours = 6,
            calorieTarget = 1950,
            proteinTargetG = 165,
            carbsTargetG = 165,
            fatTargetG = 65,
            fibreTargetG = 28,
            description = "Compact eating window — prioritize protein and hydration."
        )
    )

    val defaultFoods = listOf(
        FoodItemEntity(name = "Chicken Breast (Grilled)", servingDesc = "150 g", calories = 248, proteinG = 46.5, carbsG = 0.0, fatG = 5.4, fibreG = 0.0, sugarG = 0.0, sodiumMg = 110.0),
        FoodItemEntity(name = "Whole Eggs (Large)", servingDesc = "2 eggs (100 g)", calories = 143, proteinG = 12.6, carbsG = 0.7, fatG = 9.5, fibreG = 0.0, sugarG = 0.4, sodiumMg = 142.0),
        FoodItemEntity(name = "Egg Whites", servingDesc = "200 g", calories = 104, proteinG = 21.8, carbsG = 1.5, fatG = 0.3, fibreG = 0.0, sugarG = 1.4, sodiumMg = 332.0),
        FoodItemEntity(name = "Lean Beef Steak (Sirloin)", servingDesc = "170 g", calories = 290, proteinG = 46.0, carbsG = 0.0, fatG = 11.0, fibreG = 0.0, sugarG = 0.0, sodiumMg = 95.0),
        FoodItemEntity(name = "Atlantic Salmon Fillet", servingDesc = "150 g", calories = 309, proteinG = 30.0, carbsG = 0.0, fatG = 20.0, fibreG = 0.0, sugarG = 0.0, sodiumMg = 88.0),
        FoodItemEntity(name = "Canned Tuna (in water)", servingDesc = "120 g drained", calories = 132, proteinG = 29.0, carbsG = 0.0, fatG = 1.0, fibreG = 0.0, sugarG = 0.0, sodiumMg = 290.0),
        FoodItemEntity(name = "Whey Protein Isolate", servingDesc = "1 scoop (30 g)", calories = 115, proteinG = 25.0, carbsG = 1.5, fatG = 0.5, fibreG = 0.0, sugarG = 1.0, sodiumMg = 60.0),
        FoodItemEntity(name = "Greek Yogurt (0% Fat)", servingDesc = "200 g", calories = 118, proteinG = 20.0, carbsG = 7.2, fatG = 0.8, fibreG = 0.0, sugarG = 6.5, sodiumMg = 70.0),
        FoodItemEntity(name = "Paneer (Low-Fat)", servingDesc = "100 g", calories = 210, proteinG = 18.0, carbsG = 3.0, fatG = 14.0, fibreG = 0.0, sugarG = 2.0, sodiumMg = 35.0),
        FoodItemEntity(name = "Tofu (Firm)", servingDesc = "150 g", calories = 124, proteinG = 14.0, carbsG = 2.8, fatG = 7.2, fibreG = 1.8, sugarG = 0.9, sodiumMg = 21.0),
        FoodItemEntity(name = "Cottage Cheese (Low-Fat)", servingDesc = "150 g", calories = 123, proteinG = 18.0, carbsG = 5.0, fatG = 3.0, fibreG = 0.0, sugarG = 4.0, sodiumMg = 480.0),
        FoodItemEntity(name = "Turkey Breast (Roasted)", servingDesc = "150 g", calories = 202, proteinG = 44.0, carbsG = 0.0, fatG = 2.5, fibreG = 0.0, sugarG = 0.0, sodiumMg = 120.0),
        FoodItemEntity(name = "Cooked White Rice", servingDesc = "1 cup (158 g)", calories = 205, proteinG = 4.3, carbsG = 44.5, fatG = 0.4, fibreG = 0.6, sugarG = 0.1, sodiumMg = 2.0),
        FoodItemEntity(name = "Cooked Brown Rice", servingDesc = "1 cup (195 g)", calories = 216, proteinG = 5.0, carbsG = 44.8, fatG = 1.8, fibreG = 3.5, sugarG = 0.7, sodiumMg = 10.0),
        FoodItemEntity(name = "Rolled Oats (Dry)", servingDesc = "60 g", calories = 228, proteinG = 8.0, carbsG = 40.0, fatG = 4.0, fibreG = 6.0, sugarG = 0.6, sodiumMg = 2.0),
        FoodItemEntity(name = "Sweet Potato (Baked)", servingDesc = "150 g", calories = 135, proteinG = 3.0, carbsG = 31.0, fatG = 0.2, fibreG = 4.9, sugarG = 9.6, sodiumMg = 54.0),
        FoodItemEntity(name = "Quinoa (Cooked)", servingDesc = "1 cup (185 g)", calories = 222, proteinG = 8.1, carbsG = 39.4, fatG = 3.6, fibreG = 5.2, sugarG = 1.6, sodiumMg = 13.0),
        FoodItemEntity(name = "Whole Wheat Bread", servingDesc = "2 slices (64 g)", calories = 160, proteinG = 8.0, carbsG = 28.0, fatG = 2.2, fibreG = 4.0, sugarG = 3.0, sodiumMg = 260.0),
        FoodItemEntity(name = "Banana (Medium)", servingDesc = "118 g", calories = 105, proteinG = 1.3, carbsG = 27.0, fatG = 0.4, fibreG = 3.1, sugarG = 14.4, sodiumMg = 1.0),
        FoodItemEntity(name = "Apple (Medium)", servingDesc = "182 g", calories = 95, proteinG = 0.5, carbsG = 25.0, fatG = 0.3, fibreG = 4.4, sugarG = 19.0, sodiumMg = 2.0),
        FoodItemEntity(name = "Blueberries", servingDesc = "100 g", calories = 57, proteinG = 0.7, carbsG = 14.5, fatG = 0.3, fibreG = 2.4, sugarG = 10.0, sodiumMg = 1.0),
        FoodItemEntity(name = "Avocado", servingDesc = "1/2 fruit (75 g)", calories = 120, proteinG = 1.5, carbsG = 6.4, fatG = 11.0, fibreG = 5.0, sugarG = 0.5, sodiumMg = 5.0),
        FoodItemEntity(name = "Almonds (Raw)", servingDesc = "30 g", calories = 174, proteinG = 6.4, carbsG = 6.5, fatG = 15.0, fibreG = 3.7, sugarG = 1.3, sodiumMg = 0.0),
        FoodItemEntity(name = "Peanut Butter (Natural)", servingDesc = "2 tbsp (32 g)", calories = 188, proteinG = 8.0, carbsG = 6.0, fatG = 16.0, fibreG = 2.0, sugarG = 2.0, sodiumMg = 5.0),
        FoodItemEntity(name = "Extra Virgin Olive Oil", servingDesc = "1 tbsp (14 g)", calories = 119, proteinG = 0.0, carbsG = 0.0, fatG = 13.5, fibreG = 0.0, sugarG = 0.0, sodiumMg = 0.0),
        FoodItemEntity(name = "Broccoli (Steamed)", servingDesc = "150 g", calories = 52, proteinG = 3.6, carbsG = 10.8, fatG = 0.6, fibreG = 4.9, sugarG = 2.1, sodiumMg = 61.0),
        FoodItemEntity(name = "Spinach (Fresh)", servingDesc = "100 g", calories = 23, proteinG = 2.9, carbsG = 3.6, fatG = 0.4, fibreG = 2.2, sugarG = 0.4, sodiumMg = 79.0),
        FoodItemEntity(name = "Asparagus (Grilled)", servingDesc = "120 g", calories = 27, proteinG = 2.9, carbsG = 4.9, fatG = 0.3, fibreG = 2.4, sugarG = 2.0, sodiumMg = 17.0),
        FoodItemEntity(name = "Black Beans (Cooked)", servingDesc = "1 cup (172 g)", calories = 227, proteinG = 15.2, carbsG = 40.8, fatG = 0.9, fibreG = 15.0, sugarG = 0.5, sodiumMg = 2.0),
        FoodItemEntity(name = "Lentils (Cooked Dal)", servingDesc = "1 cup (198 g)", calories = 230, proteinG = 17.9, carbsG = 39.9, fatG = 0.8, fibreG = 15.6, sugarG = 3.6, sodiumMg = 4.0),
        FoodItemEntity(name = "Chickpeas (Cooked)", servingDesc = "1 cup (164 g)", calories = 269, proteinG = 14.5, carbsG = 45.0, fatG = 4.2, fibreG = 12.5, sugarG = 7.9, sodiumMg = 11.0),
        FoodItemEntity(name = "Whole Milk", servingDesc = "250 ml", calories = 152, proteinG = 8.0, carbsG = 12.0, fatG = 8.0, fibreG = 0.0, sugarG = 12.0, sodiumMg = 105.0),
        FoodItemEntity(name = "Skim Milk", servingDesc = "250 ml", calories = 86, proteinG = 8.5, carbsG = 12.2, fatG = 0.2, fibreG = 0.0, sugarG = 12.2, sodiumMg = 103.0),
        FoodItemEntity(name = "Whole Wheat Roti / Chapati", servingDesc = "1 medium (40 g)", calories = 120, proteinG = 3.5, carbsG = 22.0, fatG = 1.8, fibreG = 3.0, sugarG = 0.4, sodiumMg = 95.0),
        FoodItemEntity(name = "Black Coffee (Unsweetened)", servingDesc = "1 cup (240 ml)", calories = 2, proteinG = 0.3, carbsG = 0.0, fatG = 0.0, fibreG = 0.0, sugarG = 0.0, sodiumMg = 5.0),
        FoodItemEntity(name = "Dark Chocolate (85%)", servingDesc = "20 g", calories = 116, proteinG = 1.8, carbsG = 5.6, fatG = 9.2, fibreG = 2.2, sugarG = 2.8, sodiumMg = 4.0),
    )

    val defaultChallengeTasks = listOf(
        // DAY 0 — PREPARATION DAY
        DailyChallengeTaskEntity(dayNumber = 0, title = "Set up your training goals", sortOrder = 0),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Record starting weight", sortOrder = 1),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Record body measurements", sortOrder = 2),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Set up your diet plan", sortOrder = 3),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Calibrate your walking steps", sortOrder = 4),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Prepare your workout equipment", sortOrder = 5),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Set your sleep schedule", sortOrder = 6),
        DailyChallengeTaskEntity(dayNumber = 0, title = "Take starting progress photographs", sortOrder = 7),
        // DAY 1 — START
        DailyChallengeTaskEntity(dayNumber = 1, title = "Wake up early", reminderTime = "06:00", sortOrder = 0),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Drink 500 ml water immediately", reminderTime = "06:15", sortOrder = 1),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Go for a morning walk", reminderTime = "06:30", sortOrder = 2),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Complete scheduled training", sortOrder = 3),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Follow your selected nutrition plan", sortOrder = 4),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Track all meals", sortOrder = 5),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Complete daily water target", sortOrder = 6),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Take a cold shower (optional)", sortOrder = 7),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Complete your evening checklist", sortOrder = 8),
        DailyChallengeTaskEntity(dayNumber = 1, title = "Sleep at the scheduled time", reminderTime = "22:30", sortOrder = 9),
        // DAY 2 — CONSISTENCY
        DailyChallengeTaskEntity(dayNumber = 2, title = "Wake up on schedule", sortOrder = 0),
        DailyChallengeTaskEntity(dayNumber = 2, title = "Morning walk or running", sortOrder = 1),
        DailyChallengeTaskEntity(dayNumber = 2, title = "Complete scheduled workout", sortOrder = 2),
        DailyChallengeTaskEntity(dayNumber = 2, title = "Track calories and protein", sortOrder = 3),
        DailyChallengeTaskEntity(dayNumber = 2, title = "Complete daily hydration goal", sortOrder = 4),
        DailyChallengeTaskEntity(dayNumber = 2, title = "Complete all assigned tasks", sortOrder = 5),
        // DAY 3 — MOMENTUM
        DailyChallengeTaskEntity(dayNumber = 3, title = "Hit step target + 500 extra steps", sortOrder = 0),
        DailyChallengeTaskEntity(dayNumber = 3, title = "Complete 10-minute skipping warm-up", sortOrder = 1),
        DailyChallengeTaskEntity(dayNumber = 3, title = "Hit 100% of daily protein goal", sortOrder = 2),
        DailyChallengeTaskEntity(dayNumber = 3, title = "Log every meal and snack", sortOrder = 3),
        DailyChallengeTaskEntity(dayNumber = 3, title = "Complete fasting window cleanly", sortOrder = 4),
    )

    val defaultAchievements = listOf(
        AchievementEntity("first_workout", "First Workout", "Log your very first training session", "Workouts", 1),
        AchievementEntity("first_5k", "First 5 KM", "Run or walk 5.0 km in a single session", "Distance", 5000),
        AchievementEntity("streak_7", "7-Day Streak", "Stay consistent for 7 consecutive days", "Streak", 7),
        AchievementEntity("streak_14", "14-Day Streak", "Two full weeks of disciplined execution", "Streak", 14),
        AchievementEntity("streak_30", "30-Day Streak", "One month forged without breaking chain", "Streak", 30),
        AchievementEntity("workouts_100", "100 Workouts", "Complete 100 recorded workout sessions", "Workouts", 100),
        AchievementEntity("distance_100k", "100 KM Total Distance", "Accumulate 100 km across all GPS modes", "Distance", 100000),
        AchievementEntity("tracking_30", "30 Days of Consistent Tracking", "Log nutrition on 30 separate days", "Nutrition", 30),
    )

    val defaultNotifications = listOf(
        NotificationPrefEntity("morning_workout", "Morning Workout", "Daily call to start your scheduled training", true, 6, 30),
        NotificationPrefEntity("running_schedule", "Running Schedule", "Outdoor run/walk reminder", true, 7, 0),
        NotificationPrefEntity("skipping_schedule", "Skipping Schedule", "Quick conditioning rope session", false, 17, 30),
        NotificationPrefEntity("meal_logging", "Meal Logging", "Keep your food diary accurate", true, 13, 0),
        NotificationPrefEntity("water_intake", "Water Intake", "Hydration check throughout the day", true, 11, 0),
        NotificationPrefEntity("fasting_milestones", "Fasting Milestones", "Alerts when your window opens or ends", true, 12, 0),
        NotificationPrefEntity("daily_checklist", "Daily Checklist", "Finish remaining challenge tasks", true, 20, 0),
        NotificationPrefEntity("bedtime", "Bedtime", "Protect sleep and recovery", true, 22, 30),
        NotificationPrefEntity("weekly_report", "Weekly Progress Report", "Sunday performance & trend summary", true, 19, 0),
    )
}
