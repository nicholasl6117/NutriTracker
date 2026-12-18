
package com.mycompany.nutritracker;


public class NutritionGoals implements java.io.Serializable {
    private double calorieGoal;
    private double proteinGoal;
    private double carbsGoal;
    private double fatGoal;
    
    public NutritionGoals(double calorieGoal, double proteinGoal,
                      double carbsGoal, double fatGoal) {

        this.calorieGoal = calorieGoal;
        this.proteinGoal = proteinGoal;
        this.carbsGoal = carbsGoal;
        this.fatGoal = fatGoal;
    }
    
    public double getCalorieGoal() {
        return calorieGoal;
    }

    public double getProteinGoal() {
        return proteinGoal;
    }

    public double getCarbsGoal() {
        return carbsGoal;
    }

    public double getFatGoal() {
        return fatGoal;
    }
}
