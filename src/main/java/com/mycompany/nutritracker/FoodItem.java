
package com.mycompany.nutritracker;


public class FoodItem implements java.io.Serializable {
    private String name;
    private String servingUnit;
    
    private double servingAmount;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    
    public FoodItem(String name, double servingAmount, 
            String servingUnit, double calories, 
            double protein, double carbs, double fat) {
        
        this.name = name;
        this.servingAmount = servingAmount;
        this.servingUnit = servingUnit;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }
    
    public String getName() {
    return name;
    }

    public double getServingAmount() {
        return servingAmount;
    }

    public String getServingUnit() {
        return servingUnit;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    public double getCarbs() {
        return carbs;
    }

    public double getFat() {
        return fat;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
