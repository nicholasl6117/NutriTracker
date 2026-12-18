
package com.mycompany.nutritracker;

import java.time.LocalDate;
import java.util.ArrayList;

public class DailyLog implements java.io.Serializable {
    private LocalDate date;
    private ArrayList<FoodEntry> foodEntries;
    
    
    public DailyLog(LocalDate date) {
        this.date = date;
        this.foodEntries = new ArrayList<>();
    }
    
    public void addFoodEntry(FoodEntry entry) {
        foodEntries.add(entry);
    }
    
    public void removeFoodEntry(FoodEntry entry) {
        foodEntries.remove(entry);
    }
    
    public LocalDate getDate() {
        return date;
    }

    public ArrayList<FoodEntry> getFoodEntries() {
        return foodEntries;
    }
    
    public double getTotalCalories() {
        double total = 0;
        
        for (FoodEntry entry : foodEntries) {
            total += entry.getTotalCalories();
        }
        
        return total;
    }
    
    public double getTotalProtein() {
        double total = 0;
        
        for (FoodEntry entry : foodEntries) {
            total += entry.getTotalProtein();
        }
        
        return total;
    }
    
    public double getTotalCarbs() {
        double total = 0;
        
        for (FoodEntry entry : foodEntries) {
            total += entry.getTotalCarbs();
        }
        
        return total;
    }
    
    public double getTotalFat() {
        double total = 0;
        
        for (FoodEntry entry : foodEntries) {
            total += entry.getTotalFat();
        }
        
        return total;
    }
    
    public double getMealCalories(String mealType) {
        double total = 0;

        for (FoodEntry entry : foodEntries) {
            if (entry.getMealType().equalsIgnoreCase(mealType)) {
                total += entry.getTotalCalories();
            }
        }

        return total;
    }
    
    public double getMealProtein(String mealType) {
        double total = 0;

        for (FoodEntry entry : foodEntries) {
            if (entry.getMealType().equalsIgnoreCase(mealType)) {
                total += entry.getTotalProtein();
            }
        }

        return total;
    }
    
    public double getMealCarbs(String mealType) {
        double total = 0;

        for (FoodEntry entry : foodEntries) {
            if (entry.getMealType().equalsIgnoreCase(mealType)) {
                total += entry.getTotalCarbs();
            }
        }

        return total;
    }
    
    public double getMealFat(String mealType) {
        double total = 0;

        for (FoodEntry entry : foodEntries) {
            if (entry.getMealType().equalsIgnoreCase(mealType)) {
                total += entry.getTotalFat();
            }
        }

        return total;
    }
}
