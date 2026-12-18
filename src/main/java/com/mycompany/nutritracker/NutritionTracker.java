
package com.mycompany.nutritracker;

import java.util.ArrayList;
import java.util.HashMap;
import java.time.LocalDate;

public class NutritionTracker implements java.io.Serializable {
    private ArrayList<FoodItem> foodLibrary;
    private HashMap<LocalDate, DailyLog> dailyLogs;
    private NutritionGoals nutritionGoals;
    
    public NutritionTracker() {
        foodLibrary = new ArrayList<>();
        dailyLogs = new HashMap<>();
        nutritionGoals = new NutritionGoals(2000, 150, 250, 65); // default goals, can be changed later
        loadDefaultFoods();
    }
    
    private void loadDefaultFoods() {
        
    FoodItem[] foods = {
        new FoodItem("Butter", 1, "tablespoon", 102, 0.1, 0, 11.5),
        new FoodItem("Olive Oil", 1, "tablespoon", 119, 0, 0, 13.5),
        new FoodItem("White Rice (Cooked)", 1, "cup", 205, 4.3, 44.5, 0.5),
        new FoodItem("Pasta (Cooked)", 1, "cup", 221, 8.1, 43.3, 1.3),
        new FoodItem("Large Egg (Cooked)", 1, "large egg", 72, 6.3, 0.4, 4.8),
        new FoodItem("Whole Milk", 1, "cup", 149, 7.7, 11.7, 8),
        new FoodItem("2% Reduced Fat Milk", 1, "cup", 122, 8.1, 11.7, 4.8),
        new FoodItem("Cheddar Cheese", 28, "grams", 113, 7, 0.4, 9.3),
        new FoodItem("Plain Greek Yogurt", 170, "grams", 100, 17, 6, 0.7),
        new FoodItem("Tomato (Raw)", 1, "medium tomato", 22, 1.1, 4.8, 0.2),
        new FoodItem("Chicken Breast (Cooked)", 100, "grams", 165, 31, 0, 3.6),
        new FoodItem("Chicken Thigh (Cooked)", 100, "grams", 179, 24.8, 0, 8.2),
        new FoodItem("Steak (Cooked, Sirloin)", 100, "grams", 183, 30, 0, 6.5),
        new FoodItem("Ground Beef (Cooked, 90% Lean)", 100, "grams", 214, 26, 0, 12),
        new FoodItem("Bacon (Cooked)", 2, "slices", 87, 6, 0.1, 6.7),
        new FoodItem("Pork Chop (Cooked)", 100, "grams", 209, 27.3, 0, 10.6),
        new FoodItem("Potato (Cooked)", 1, "medium potato", 161, 4.3, 36.6, 0.2),
        new FoodItem("Onions (Cooked)", 80, "grams", 32, 0.9, 7.5, 0.1),
        new FoodItem("Carrots (Cooked)", 78, "grams", 27, 0.6, 6.3, 0.2),
        new FoodItem("Bell Pepper (Raw)", 1, "medium pepper", 31, 1.2, 7.2, 0.4),
        new FoodItem("Broccoli (Cooked)", 1, "cup", 55, 3.7, 11.2, 0.6),
        new FoodItem("Banana", 1, "medium banana", 105, 1.3, 27, 0.4),
        new FoodItem("Apple", 1, "medium apple", 95, 0.5, 25.1, 0.3),
        new FoodItem("Orange", 1, "medium orange", 62, 1.2, 15.4, 0.2),
        new FoodItem("Grapes", 1, "cup", 104, 1.1, 27.3, 0.2),
        new FoodItem("Watermelon", 1, "cup diced", 46, 0.9, 11.6, 0.2),
        new FoodItem("Corn (Cooked)", 1, "cup", 143, 5.1, 31.3, 2.2),
        new FoodItem("Barley (Cooked)", 1, "cup", 193, 3.5, 44.3, 0.7),
        new FoodItem("Canned Tuna (Water)", 100, "grams", 116, 25.5, 0, 0.8),
        new FoodItem("Peanut Butter", 2, "tablespoons", 188, 8, 6.3, 16)
    };

        
        for (FoodItem food : foods) {
             addFood(food);
        }
    }
    
    public DailyLog getDailyLog(LocalDate date) { 
        return dailyLogs.get(date);
    }
    
    public DailyLog createDailyLog(LocalDate date) {
        if (hasDailyLog(date)) { // prevent a new log from being created if it already exists
            return dailyLogs.get(date);
        }

        DailyLog log = new DailyLog(date);
        dailyLogs.put(date, log);

        return log;
    }
    
    public NutritionGoals getNutritionGoals() {
        return nutritionGoals;
    }
    
    public void setNutritionGoals(NutritionGoals nutritionGoals) {
        this.nutritionGoals = nutritionGoals;
    }
    
    public void addFood(FoodItem food) {
        if (findFood(food.getName()) == null) {
            foodLibrary.add(food);
        }
    }
    
    public ArrayList<FoodItem> getFoodLibrary() {
        return foodLibrary;
    }
    
    public void removeFood(FoodItem food) {
        foodLibrary.remove(food);
    }
    
    public FoodItem findFood(String name) {
        for (FoodItem food : foodLibrary) {
            if (food.getName().equalsIgnoreCase(name)) {
                return food;
            }
        }
        
        return null;
    }
    
    // check whether a specific date as a daily log assigned to it
    public boolean hasDailyLog(LocalDate date) {
        // return true/false based on if the HashMap of daily logs
        // contains the selected date as a key
        return dailyLogs.containsKey(date);
    }
    
    // adds a food to the daily log assigned to the selected date
    public void addFoodToDailyLog(LocalDate date, FoodItem food,
                                double servings, String mealType) {
        // create variable that will hold the daily log
        DailyLog log;
        
        // check whether a daily log already exists for the selected date
        if (hasDailyLog(date)) {
            // If it exists, retrieve the existing log
            log = getDailyLog(date);
        } else {
            // If it doesn't exist, create a new log for this date
            log = createDailyLog(date);
        }
        
        // Create a new food entry with selected food/details
        FoodEntry entry = new FoodEntry(food, servings, mealType);
        
        // add the food entry to the daily log
        log.addFoodEntry(entry);
    }
    
    public void removeFoodFromDailyLog(LocalDate date, FoodEntry entry) {
        DailyLog log = getDailyLog(date);
        
        log.removeFoodEntry(entry);

    }
    
    public HashMap<LocalDate, DailyLog> getDailyLogs(){
        return dailyLogs;
    }
    
    public double getDailyCalories(LocalDate date) {
        DailyLog log = getDailyLog(date);
        
        return log.getTotalCalories();
    }
    
    public double getDailyProtein(LocalDate date) {
        DailyLog log = getDailyLog(date);
        
        return log.getTotalProtein();
    }
    
    public double getDailyCarbs(LocalDate date) {
        DailyLog log = getDailyLog(date);
        
        return log.getTotalCarbs();
    }
    
    public double getDailyFat(LocalDate date) {
        DailyLog log = getDailyLog(date);
        
        return log.getTotalFat();
    }
    
    
}
