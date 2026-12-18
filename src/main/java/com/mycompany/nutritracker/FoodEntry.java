
package com.mycompany.nutritracker;

public class FoodEntry implements java.io.Serializable {
    private String foodName;
    private String mealType;
    private double servings;

    private double caloriesPerServing; // tracking nutrition facts seperate from FoodItem, so if FoodItem ever changes, previous meals will remain the same when logged
    private double proteinPerServing;
    private double carbsPerServing;
    private double fatPerServing;
    
    
    public FoodEntry (FoodItem food, double servings, String mealType) {
        this.foodName = food.getName();
        this.mealType = mealType;
        this.servings = servings;
        
        this.caloriesPerServing = food.getCalories();
        this.proteinPerServing = food.getProtein();
        this.carbsPerServing = food.getCarbs();
        this.fatPerServing = food.getFat();
    }
    
    public String getFoodName() {
        return foodName;
    }
    
    public String getMealType() {
        return mealType;
    }

    public double getServings() {
        return servings;
    }

    public double getCaloriesPerServing() {
        return caloriesPerServing;
    }

    public double getProteinPerServing() {
        return proteinPerServing;
    }

    public double getCarbsPerServing() {
        return carbsPerServing;
    }

    public double getFatPerServing() {
        return fatPerServing;
    }
    
    public double getTotalCalories() {
        return caloriesPerServing * servings;
    }

    public double getTotalProtein() {
        return proteinPerServing * servings;
    }

    public double getTotalCarbs() {
        return carbsPerServing * servings;
    }

    public double getTotalFat() {
        return fatPerServing * servings;
    }
}
