
package com.mycompany.nutritracker;


public class NutriTracker {

    public static void main(String[] args) {
        DataManager dataManager = new DataManager();
        NutritionTracker tracker = dataManager.loadData();
        
        NutriTrackerGUI gui = new NutriTrackerGUI(tracker, dataManager);
        gui.setVisible(true);
    }
}
