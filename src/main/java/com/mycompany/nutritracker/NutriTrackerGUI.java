
package com.mycompany.nutritracker;

import java.awt.CardLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class NutriTrackerGUI extends javax.swing.JFrame {
    private NutritionTracker tracker;
    private DataManager dataManager;
    private CardLayout cl;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(NutriTrackerGUI.class.getName());

    public NutriTrackerGUI(NutritionTracker tracker, DataManager dataManager) {
        initComponents();
        cl = (CardLayout) mainPanel.getLayout();
        this.tracker = tracker;
        this.dataManager = dataManager;
        loadFoodList("");
        
        for (FoodItem food : tracker.getFoodLibrary()) {
            foodComboBox.addItem(food.getName());
        }
        
        foodComboBoxActionPerformed(null);
        foodComboBox.setEditable(true);
        
        dateSpinner.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(),
                null, null, java.util.Calendar.DAY_OF_MONTH)); // set up date spinner
        dateSpinner.setEditor(new javax.swing.JSpinner.DateEditor(dateSpinner, "MMM dd, yyyy"));
        
        NutritionGoals goals = tracker.getNutritionGoals();

        calorieGoalField.setText(String.valueOf(goals.getCalorieGoal()));
        proteinGoalField.setText(String.valueOf(goals.getProteinGoal()));
        carbsGoalField.setText(String.valueOf(goals.getCarbsGoal()));
        fatGoalField.setText(String.valueOf(goals.getFatGoal()));

        refreshHistory();
        refreshDashboard();
        refreshDailyLog();
    }
    
    private void loadFoodList(String searchText) {
        javax.swing.DefaultListModel<String> listModel = new javax.swing.DefaultListModel<>();

        for (FoodItem food : tracker.getFoodLibrary()) {
            if (food.getName().toLowerCase().contains(searchText.toLowerCase())) {
                listModel.addElement(food.getName());
            }
        }

        foodList.setModel(listModel);
    }
    
    private LocalDate getSelectedDate() {
        Date selectedDate = (Date) dateSpinner.getValue();

        return selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    
    private void refreshFoodComboBox() {
        foodComboBox.removeAllItems();

        for (FoodItem food : tracker.getFoodLibrary()) {
            foodComboBox.addItem(food.getName());
        }

        foodComboBoxActionPerformed(null);
    }
    
    private void refreshDailyLog() {
        LocalDate date = getSelectedDate();
        DailyLog log = tracker.getDailyLog(date);

        javax.swing.DefaultListModel<String> listModel = new javax.swing.DefaultListModel<>(); // new list for every refresh, easier than having to add/remove/change dates for the same list

        dailyFoodList.setModel(listModel);

        double calories = 0;
        double protein = 0;
        double carbs = 0;
        double fat = 0;
        
        if (log != null) {
            for (FoodEntry entry : log.getFoodEntries()) {
                String foodText = entry.getFoodName() + " - " + entry.getServings()
                        + " servings - " + entry.getMealType();

                listModel.addElement(foodText);
            }
            
            calories = log.getTotalCalories();
            protein = log.getTotalProtein();
            carbs = log.getTotalCarbs();
            fat = log.getTotalFat();
        }

        dailyCaloriesLabel.setText("Calories: " + String.format("%.1f", calories) + " kcal");
        dailyProteinLabel.setText("Protein: " + String.format("%.1f", protein) + " g");
        dailyCarbsLabel.setText("Carbohydrates: " + String.format("%.1f", carbs) + " g");
        dailyFatLabel.setText("Fat: " + String.format("%.1f", fat) + " g");
    }
    
    private void refreshDashboard() {
        LocalDate today = LocalDate.now();

        DailyLog log = tracker.getDailyLog(today);
        NutritionGoals goals = tracker.getNutritionGoals();

        double calories = 0;
        double protein = 0;
        double carbs = 0;
        double fat = 0;

        if (log != null) {
            calories = log.getTotalCalories();
            protein = log.getTotalProtein();
            carbs = log.getTotalCarbs();
            fat = log.getTotalFat();
        }

        caloriesValueLabel.setText(String.format("%.1f", calories) + " / " + String.format("%.1f", goals.getCalorieGoal()) + " kcal");

        proteinValueLabel.setText(String.format("%.1f", protein) + " / " + String.format("%.1f", goals.getProteinGoal()) + " g");

        carbsValueLabel.setText(String.format("%.1f", carbs) + " / " + String.format("%.1f", goals.getCarbsGoal()) + " g");

        fatValueLabel.setText(String.format("%.1f", fat) + " / " + String.format("%.1f", goals.getFatGoal()) + " g");

        caloriesProgressBar.setMaximum((int) goals.getCalorieGoal());
        caloriesProgressBar.setValue((int) calories);

        proteinProgressBar.setMaximum((int) goals.getProteinGoal());
        proteinProgressBar.setValue((int) protein);

        carbsProgressBar.setMaximum((int) goals.getCarbsGoal());
        carbsProgressBar.setValue((int) carbs);

        fatProgressBar.setMaximum((int) goals.getFatGoal());
        fatProgressBar.setValue((int) fat);
        
        if (log != null) {
            breakfastCaloriesLabel.setText(log.getMealCalories("Breakfast") + " kcal");
            lunchCaloriesLabel.setText(log.getMealCalories("Lunch") + " kcal");
            dinnerCaloriesLabel.setText(log.getMealCalories("Dinner") + " kcal");
            snacksCaloriesLabel.setText(log.getMealCalories("Snack") + " kcal");
            breakfastFoodsTextArea.setText(getFoodNamesInMeal(log, "Breakfast"));
            lunchFoodsTextArea.setText(getFoodNamesInMeal(log, "Lunch"));
            dinnerFoodsTextArea.setText(getFoodNamesInMeal(log, "Dinner"));
            snacksFoodsTextArea.setText(getFoodNamesInMeal(log, "Snack"));
        } else {
            lunchCaloriesLabel.setText("0 kcal");
            lunchCaloriesLabel.setText("0 kcal");
            dinnerCaloriesLabel.setText("0 kcal");
            snacksCaloriesLabel.setText("0 kcal");
            breakfastFoodsTextArea.setText("No food logged yet.");
            lunchFoodsTextArea.setText("No food logged yet.");
            dinnerFoodsTextArea.setText("No food logged yet.");
            snacksFoodsTextArea.setText("No food logged yet.");
        }
    }
    
    private String getFoodNamesInMeal(DailyLog log, String mealType) {
        String foodNames = "";

        for (FoodEntry entry : log.getFoodEntries()) {
            if (entry.getMealType().equalsIgnoreCase(mealType)) {
                foodNames += entry.getFoodName() + " (" + entry.getServings() + " servings), ";
            }
        }

        if (foodNames.isEmpty()) {
            return "No foods added yet.";
        }

        return foodNames.substring(0, foodNames.length() - 2);
    }

    // had to split up refreshHistory and refreshHistorySummary 
    // to avoid error with population of the combo box, each time it ran 
    // it would automatically clear and reset, causing an infinite loop 
    // where it kept clearing and repopulating and therefore couldn't 
    // actually show any information for a date the user tried to select
    private void refreshHistory() { // clears drop down, repopulates it, and updates after completion
        historyDateComboBox.removeAllItems();

        for (LocalDate date : tracker.getDailyLogs().keySet()) {
            historyDateComboBox.addItem(date.toString());
        }

        refreshHistorySummary();
    }
    
    private void refreshHistorySummary() { // actually sets labels based on selected date
        String selectedDate = (String) historyDateComboBox.getSelectedItem();

        if (selectedDate == null) {
            historyCaloriesLabel.setText("Calories: 0 kcal");
            historyProteinLabel.setText("Protein: 0 g");
            historyCarbsLabel.setText("Carbohydrates: 0 g");
            historyFatLabel.setText("Fat: 0 g");
            weeklyAverageLabel.setText("Seven-Day Average: 0 kcal");
            return;
        }

        LocalDate date = LocalDate.parse(selectedDate);
        DailyLog log = tracker.getDailyLog(date);
        
        historyCaloriesLabel.setText("Calories: " + String.format("%.1f", log.getTotalCalories()) + " kcal");

        historyProteinLabel.setText("Protein: " + String.format("%.1f", log.getTotalProtein()) + " g");

        historyCarbsLabel.setText("Carbohydrates: " + String.format("%.1f", log.getTotalCarbs()) + " g");

        historyFatLabel.setText("Fat: " + String.format("%.1f", log.getTotalFat()) + " g");
        
        double totalCalories = 0;
        int daysCounted = 0;

        for (int i = 1; i <= 7; i++) {
            LocalDate currentDate = date.minusDays(i); //get selected (most recent) date and go back by one date for the next most-recent

            DailyLog dailyLog = tracker.getDailyLog(currentDate);

            if (dailyLog != null) {
                totalCalories += dailyLog.getTotalCalories();
                daysCounted++;
            }
        }

        double averageCalories = 0;

        if (daysCounted > 0) {
            averageCalories = totalCalories / daysCounted;
        }

        weeklyAverageLabel.setText("Previous Seven Day's Average: " + String.format("%.1f", averageCalories) + " kcal");
    }
    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        titleLabel = new javax.swing.JLabel();
        dashboardButton = new javax.swing.JButton();
        dailyLogButton = new javax.swing.JButton();
        foodLibraryButton = new javax.swing.JButton();
        historyButton = new javax.swing.JButton();
        nutritionGoalsButton = new javax.swing.JButton();
        mainPanel = new javax.swing.JPanel();
        dashboardPanel = new javax.swing.JPanel();
        dashboardTitleLabel = new javax.swing.JLabel();
        caloriesTitleLabel = new javax.swing.JLabel();
        caloriesValueLabel = new javax.swing.JLabel();
        caloriesProgressBar = new javax.swing.JProgressBar();
        proteinTitleLabel = new javax.swing.JLabel();
        proteinValueLabel = new javax.swing.JLabel();
        proteinProgressBar = new javax.swing.JProgressBar();
        carbsTitleLabel = new javax.swing.JLabel();
        carbsValueLabel = new javax.swing.JLabel();
        carbsProgressBar = new javax.swing.JProgressBar();
        fatTitleLabel = new javax.swing.JLabel();
        fatValueLabel = new javax.swing.JLabel();
        fatProgressBar = new javax.swing.JProgressBar();
        todaysMealsLabel = new javax.swing.JLabel();
        breakfastTitleLabel = new javax.swing.JLabel();
        lunchTitleLabel = new javax.swing.JLabel();
        dinnerTitleLabel = new javax.swing.JLabel();
        snacksTitleLabel = new javax.swing.JLabel();
        lunchCaloriesLabel = new javax.swing.JLabel();
        breakfastCaloriesLabel = new javax.swing.JLabel();
        dinnerCaloriesLabel = new javax.swing.JLabel();
        snacksCaloriesLabel = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        lunchFoodsTextArea = new javax.swing.JTextArea();
        jScrollPane4 = new javax.swing.JScrollPane();
        breakfastFoodsTextArea = new javax.swing.JTextArea();
        jScrollPane5 = new javax.swing.JScrollPane();
        snacksFoodsTextArea = new javax.swing.JTextArea();
        jScrollPane6 = new javax.swing.JScrollPane();
        dinnerFoodsTextArea = new javax.swing.JTextArea();
        dailyLogPanel = new javax.swing.JPanel();
        dailyLogTitleLabel = new javax.swing.JLabel();
        dateLabel = new javax.swing.JLabel();
        dateSpinner = new javax.swing.JSpinner();
        mealLabel = new javax.swing.JLabel();
        mealComboBox = new javax.swing.JComboBox<>();
        foodLabel = new javax.swing.JLabel();
        foodComboBox = new javax.swing.JComboBox<>();
        servingsLabel = new javax.swing.JLabel();
        servingsField = new javax.swing.JTextField();
        addFoodEntryButton = new javax.swing.JButton();
        loggedFoodsTitleLabel = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        dailyFoodList = new javax.swing.JList<>();
        removeFoodEntryButton = new javax.swing.JButton();
        dailyNutritionTitleLabel = new javax.swing.JLabel();
        dailyCaloriesLabel = new javax.swing.JLabel();
        dailyProteinLabel = new javax.swing.JLabel();
        dailyCarbsLabel = new javax.swing.JLabel();
        dailyFatLabel = new javax.swing.JLabel();
        servingSizeLabel = new javax.swing.JLabel();
        foodLibraryPanel = new javax.swing.JPanel();
        foodLibraryTitleLabel = new javax.swing.JLabel();
        foodSearchField = new javax.swing.JTextField();
        searchFoodButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        foodList = new javax.swing.JList<>();
        addCustomFoodButton = new javax.swing.JButton();
        removeFoodButton = new javax.swing.JButton();
        viewFoodDetailsButton = new javax.swing.JButton();
        historyPanel = new javax.swing.JPanel();
        historyTitleLabel = new javax.swing.JLabel();
        historyDateLabel = new javax.swing.JLabel();
        historyCaloriesLabel = new javax.swing.JLabel();
        historyProteinLabel = new javax.swing.JLabel();
        historyCarbsLabel = new javax.swing.JLabel();
        historyFatLabel = new javax.swing.JLabel();
        weeklyAverageLabel = new javax.swing.JLabel();
        historyDateComboBox = new javax.swing.JComboBox<>();
        nutritionGoalsPanel = new javax.swing.JPanel();
        nutritionGoalsTitleLabel = new javax.swing.JLabel();
        calorieGoalLabel = new javax.swing.JLabel();
        proteinGoalLabel = new javax.swing.JLabel();
        carbsGoalLabel = new javax.swing.JLabel();
        fatGoalLabel = new javax.swing.JLabel();
        calorieGoalField = new javax.swing.JTextField();
        proteinGoalField = new javax.swing.JTextField();
        carbsGoalField = new javax.swing.JTextField();
        fatGoalField = new javax.swing.JTextField();
        dailyTargetsLabel = new javax.swing.JLabel();
        saveGoalsButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("NutriTracker - Nutrition Tracker");
        setMaximumSize(new java.awt.Dimension(700, 700));
        setPreferredSize(new java.awt.Dimension(700, 700));

        sidebarPanel.setBackground(new java.awt.Color(45, 58, 75));
        sidebarPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(220, 700));

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        titleLabel.setForeground(new java.awt.Color(255, 255, 255));
        titleLabel.setText("NutriTracker");

        dashboardButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        dashboardButton.setText("Dashboard");
        dashboardButton.setPreferredSize(new java.awt.Dimension(180, 40));
        dashboardButton.addActionListener(this::dashboardButtonActionPerformed);

        dailyLogButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        dailyLogButton.setText("Daily Log");
        dailyLogButton.setPreferredSize(new java.awt.Dimension(180, 40));
        dailyLogButton.addActionListener(this::dailyLogButtonActionPerformed);

        foodLibraryButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        foodLibraryButton.setText("Food Library");
        foodLibraryButton.setPreferredSize(new java.awt.Dimension(180, 40));
        foodLibraryButton.addActionListener(this::foodLibraryButtonActionPerformed);

        historyButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyButton.setText("History & Statistics");
        historyButton.setPreferredSize(new java.awt.Dimension(180, 40));
        historyButton.addActionListener(this::historyButtonActionPerformed);

        nutritionGoalsButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        nutritionGoalsButton.setText("Nutrition Goals");
        nutritionGoalsButton.setPreferredSize(new java.awt.Dimension(180, 40));
        nutritionGoalsButton.addActionListener(this::nutritionGoalsButtonActionPerformed);

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGap(13, 13, 13)
                        .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dailyLogButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dashboardButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(foodLibraryButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(historyButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(nutritionGoalsButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 13, Short.MAX_VALUE)))
                .addContainerGap())
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(titleLabel)
                .addGap(18, 18, 18)
                .addComponent(dashboardButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(dailyLogButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(foodLibraryButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(historyButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(nutritionGoalsButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mainPanel.setBackground(new java.awt.Color(245, 247, 250));
        mainPanel.setToolTipText("");
        mainPanel.setPreferredSize(new java.awt.Dimension(480, 700));
        mainPanel.setLayout(new java.awt.CardLayout());

        dashboardPanel.setBackground(new java.awt.Color(245, 247, 250));

        dashboardTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        dashboardTitleLabel.setText("Daily Overview");

        caloriesTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        caloriesTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        caloriesTitleLabel.setText("Calories");

        caloriesValueLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        caloriesValueLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        caloriesValueLabel.setText("0 / 2000 kcal");

        caloriesProgressBar.setMaximum(2000);

        proteinTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        proteinTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        proteinTitleLabel.setText("Protein");

        proteinValueLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        proteinValueLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        proteinValueLabel.setText("0 / 150 g");

        proteinProgressBar.setMaximum(150);

        carbsTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        carbsTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        carbsTitleLabel.setText("Carbohydrates");

        carbsValueLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        carbsValueLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        carbsValueLabel.setText("0 / 250 g");

        carbsProgressBar.setMaximum(250);

        fatTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        fatTitleLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        fatTitleLabel.setText("Fat");

        fatValueLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        fatValueLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        fatValueLabel.setText("0 / 65 g");

        fatProgressBar.setMaximum(65);

        todaysMealsLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        todaysMealsLabel.setText("Today's Meals");

        breakfastTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        breakfastTitleLabel.setText("Breakfast");

        lunchTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lunchTitleLabel.setText("Lunch");

        dinnerTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        dinnerTitleLabel.setText("Dinner");

        snacksTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        snacksTitleLabel.setText("Snacks");

        lunchCaloriesLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lunchCaloriesLabel.setText("0 kcal");

        breakfastCaloriesLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        breakfastCaloriesLabel.setText("0 kcal");

        dinnerCaloriesLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dinnerCaloriesLabel.setText("0 kcal");

        snacksCaloriesLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        snacksCaloriesLabel.setText("0 kcal");

        jScrollPane3.setBorder(null);

        lunchFoodsTextArea.setEditable(false);
        lunchFoodsTextArea.setBackground(new java.awt.Color(245, 247, 250));
        lunchFoodsTextArea.setColumns(20);
        lunchFoodsTextArea.setLineWrap(true);
        lunchFoodsTextArea.setRows(2);
        lunchFoodsTextArea.setWrapStyleWord(true);
        lunchFoodsTextArea.setBorder(null);
        jScrollPane3.setViewportView(lunchFoodsTextArea);

        jScrollPane4.setBorder(null);

        breakfastFoodsTextArea.setEditable(false);
        breakfastFoodsTextArea.setBackground(new java.awt.Color(245, 247, 250));
        breakfastFoodsTextArea.setColumns(20);
        breakfastFoodsTextArea.setLineWrap(true);
        breakfastFoodsTextArea.setRows(2);
        breakfastFoodsTextArea.setWrapStyleWord(true);
        breakfastFoodsTextArea.setBorder(null);
        jScrollPane4.setViewportView(breakfastFoodsTextArea);

        jScrollPane5.setBorder(null);

        snacksFoodsTextArea.setEditable(false);
        snacksFoodsTextArea.setBackground(new java.awt.Color(245, 247, 250));
        snacksFoodsTextArea.setColumns(20);
        snacksFoodsTextArea.setLineWrap(true);
        snacksFoodsTextArea.setRows(2);
        snacksFoodsTextArea.setWrapStyleWord(true);
        snacksFoodsTextArea.setBorder(null);
        jScrollPane5.setViewportView(snacksFoodsTextArea);

        jScrollPane6.setBorder(null);

        dinnerFoodsTextArea.setEditable(false);
        dinnerFoodsTextArea.setBackground(new java.awt.Color(245, 247, 250));
        dinnerFoodsTextArea.setColumns(20);
        dinnerFoodsTextArea.setLineWrap(true);
        dinnerFoodsTextArea.setRows(2);
        dinnerFoodsTextArea.setWrapStyleWord(true);
        dinnerFoodsTextArea.setBorder(null);
        jScrollPane6.setViewportView(dinnerFoodsTextArea);

        javax.swing.GroupLayout dashboardPanelLayout = new javax.swing.GroupLayout(dashboardPanel);
        dashboardPanel.setLayout(dashboardPanelLayout);
        dashboardPanelLayout.setHorizontalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(dashboardPanelLayout.createSequentialGroup()
                                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(carbsTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(carbsValueLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(carbsProgressBar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                    .addComponent(caloriesTitleLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(caloriesValueLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(dashboardTitleLabel, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(caloriesProgressBar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(28, 28, 28)
                                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(fatValueLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(proteinProgressBar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                    .addComponent(proteinValueLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(proteinTitleLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(fatProgressBar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(fatTitleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(lunchTitleLabel)
                            .addGroup(dashboardPanelLayout.createSequentialGroup()
                                .addComponent(dinnerTitleLabel)
                                .addGap(73, 73, 73)
                                .addComponent(dinnerCaloriesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(todaysMealsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(dashboardPanelLayout.createSequentialGroup()
                                .addComponent(snacksTitleLabel)
                                .addGap(73, 73, 73)
                                .addComponent(snacksCaloriesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(dashboardPanelLayout.createSequentialGroup()
                                .addComponent(breakfastTitleLabel)
                                .addGap(50, 50, 50)
                                .addComponent(breakfastCaloriesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(dashboardPanelLayout.createSequentialGroup()
                                .addGap(124, 124, 124)
                                .addComponent(lunchCaloriesLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 529, Short.MAX_VALUE))))
        );
        dashboardPanelLayout.setVerticalGroup(
            dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashboardPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(dashboardTitleLabel)
                .addGap(18, 18, 18)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addComponent(caloriesTitleLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(caloriesValueLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(caloriesProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addComponent(proteinTitleLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(proteinValueLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(proteinProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addComponent(carbsTitleLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(carbsValueLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(carbsProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(dashboardPanelLayout.createSequentialGroup()
                        .addComponent(fatTitleLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(fatValueLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(fatProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(41, 41, 41)
                .addComponent(todaysMealsLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(breakfastTitleLabel)
                    .addComponent(breakfastCaloriesLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lunchTitleLabel)
                    .addComponent(lunchCaloriesLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dinnerTitleLabel)
                    .addComponent(dinnerCaloriesLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(dashboardPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(snacksTitleLabel)
                    .addComponent(snacksCaloriesLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(620, Short.MAX_VALUE))
        );

        mainPanel.add(dashboardPanel, "dashboard");

        dailyLogPanel.setBackground(new java.awt.Color(245, 247, 250));

        dailyLogTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        dailyLogTitleLabel.setText("Daily Food Log");

        dateLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        dateLabel.setText("Date:");

        dateSpinner.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        dateSpinner.addChangeListener(this::dateSpinnerStateChanged);

        mealLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        mealLabel.setText("Meal:");

        mealComboBox.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        mealComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Breakfast", "Lunch", "Dinner", "Snack" }));

        foodLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        foodLabel.setText("Food:");

        foodComboBox.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        foodComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select a food..." }));
        foodComboBox.setToolTipText("");
        foodComboBox.addActionListener(this::foodComboBoxActionPerformed);

        servingsLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        servingsLabel.setText("Servings:");

        servingsField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        servingsField.setText("1");

        addFoodEntryButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        addFoodEntryButton.setText("Add Food");
        addFoodEntryButton.addActionListener(this::addFoodEntryButtonActionPerformed);

        loggedFoodsTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        loggedFoodsTitleLabel.setText("Logged Foods");

        dailyFoodList.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jScrollPane2.setViewportView(dailyFoodList);

        removeFoodEntryButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        removeFoodEntryButton.setText("Remove Selected Food");
        removeFoodEntryButton.addActionListener(this::removeFoodEntryButtonActionPerformed);

        dailyNutritionTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        dailyNutritionTitleLabel.setText("Daily Nutrition");

        dailyCaloriesLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dailyCaloriesLabel.setText("Calories: 0 kcal");

        dailyProteinLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dailyProteinLabel.setText("Protein: 0 g");

        dailyCarbsLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dailyCarbsLabel.setText("Carbohydrates: 0 g");

        dailyFatLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dailyFatLabel.setText("Fat: 0 g");

        servingSizeLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        servingSizeLabel.setText("Serving Size: Select a food");

        javax.swing.GroupLayout dailyLogPanelLayout = new javax.swing.GroupLayout(dailyLogPanel);
        dailyLogPanel.setLayout(dailyLogPanelLayout);
        dailyLogPanelLayout.setHorizontalGroup(
            dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dailyLogPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dailyCaloriesLabel)
                    .addComponent(dailyCarbsLabel))
                .addGap(150, 150, 150)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dailyFatLabel)
                    .addComponent(dailyProteinLabel))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(dailyLogPanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dailyNutritionTitleLabel)
                    .addComponent(removeFoodEntryButton)
                    .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(dailyLogTitleLabel)
                        .addComponent(foodLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(servingsLabel)
                        .addGroup(dailyLogPanelLayout.createSequentialGroup()
                            .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(foodComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(dateLabel)
                                    .addGroup(dailyLogPanelLayout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(dateSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(dailyLogPanelLayout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(servingSizeLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, dailyLogPanelLayout.createSequentialGroup()
                                    .addGap(20, 20, 20)
                                    .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(addFoodEntryButton)
                                        .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(dailyLogPanelLayout.createSequentialGroup()
                                                .addGap(6, 6, 6)
                                                .addComponent(mealComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(mealLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addGroup(dailyLogPanelLayout.createSequentialGroup()
                            .addGap(6, 6, 6)
                            .addComponent(servingsField, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(loggedFoodsTitleLabel)
                        .addGroup(dailyLogPanelLayout.createSequentialGroup()
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 432, Short.MAX_VALUE)
                            .addGap(521, 521, 521))))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        dailyLogPanelLayout.setVerticalGroup(
            dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dailyLogPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(dailyLogTitleLabel)
                .addGap(18, 18, 18)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dateLabel)
                    .addComponent(mealLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dateSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(mealComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(dailyLogPanelLayout.createSequentialGroup()
                        .addComponent(foodLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(foodComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(servingSizeLabel))
                .addGap(18, 18, 18)
                .addComponent(servingsLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(servingsField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(addFoodEntryButton))
                .addGap(18, 18, 18)
                .addComponent(loggedFoodsTitleLabel)
                .addGap(3, 3, 3)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(removeFoodEntryButton)
                .addGap(18, 18, 18)
                .addComponent(dailyNutritionTitleLabel)
                .addGap(18, 18, 18)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dailyCaloriesLabel)
                    .addComponent(dailyProteinLabel))
                .addGap(18, 18, 18)
                .addGroup(dailyLogPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dailyFatLabel)
                    .addComponent(dailyCarbsLabel))
                .addContainerGap(685, Short.MAX_VALUE))
        );

        mainPanel.add(dailyLogPanel, "dailyLog");

        foodLibraryPanel.setBackground(new java.awt.Color(245, 247, 250));

        foodLibraryTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        foodLibraryTitleLabel.setText("Food Library");

        foodSearchField.setPreferredSize(new java.awt.Dimension(300, 30));

        searchFoodButton.setText("Search");
        searchFoodButton.addActionListener(this::searchFoodButtonActionPerformed);

        foodList.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(foodList);

        addCustomFoodButton.setText("Add Custom Food");
        addCustomFoodButton.addActionListener(this::addCustomFoodButtonActionPerformed);

        removeFoodButton.setText("Remove Selected Food");
        removeFoodButton.addActionListener(this::removeFoodButtonActionPerformed);

        viewFoodDetailsButton.setText("View Nutrition Facts");
        viewFoodDetailsButton.addActionListener(this::viewFoodDetailsButtonActionPerformed);

        javax.swing.GroupLayout foodLibraryPanelLayout = new javax.swing.GroupLayout(foodLibraryPanel);
        foodLibraryPanel.setLayout(foodLibraryPanelLayout);
        foodLibraryPanelLayout.setHorizontalGroup(
            foodLibraryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(foodLibraryPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(foodLibraryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(foodLibraryPanelLayout.createSequentialGroup()
                        .addGroup(foodLibraryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, foodLibraryPanelLayout.createSequentialGroup()
                                .addComponent(foodLibraryTitleLabel)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(foodLibraryPanelLayout.createSequentialGroup()
                                .addComponent(foodSearchField, javax.swing.GroupLayout.DEFAULT_SIZE, 336, Short.MAX_VALUE)
                                .addGap(18, 18, 18)
                                .addComponent(searchFoodButton))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(foodLibraryPanelLayout.createSequentialGroup()
                                .addComponent(addCustomFoodButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(removeFoodButton, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(535, 535, 535))
                    .addGroup(foodLibraryPanelLayout.createSequentialGroup()
                        .addComponent(viewFoodDetailsButton, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        foodLibraryPanelLayout.setVerticalGroup(
            foodLibraryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(foodLibraryPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(foodLibraryTitleLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(foodLibraryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(foodSearchField, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchFoodButton))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 372, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(foodLibraryPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(addCustomFoodButton)
                    .addComponent(removeFoodButton))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(viewFoodDetailsButton)
                .addContainerGap(757, Short.MAX_VALUE))
        );

        mainPanel.add(foodLibraryPanel, "foodLibrary");

        historyPanel.setBackground(new java.awt.Color(245, 247, 250));

        historyTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        historyTitleLabel.setText("History & Statistics");

        historyDateLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyDateLabel.setText("Select a Date:");

        historyCaloriesLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyCaloriesLabel.setText("Calories: 0 kcal");

        historyProteinLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyProteinLabel.setText("Protein: 0 g");

        historyCarbsLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyCarbsLabel.setText("Carbohydrates: 0 g");

        historyFatLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyFatLabel.setText("Fat: 0 g");

        weeklyAverageLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        weeklyAverageLabel.setText("Seven-Day Average: 0 kcal");

        historyDateComboBox.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        historyDateComboBox.addActionListener(this::historyDateComboBoxActionPerformed);

        javax.swing.GroupLayout historyPanelLayout = new javax.swing.GroupLayout(historyPanel);
        historyPanel.setLayout(historyPanelLayout);
        historyPanelLayout.setHorizontalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(historyPanelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(historyTitleLabel))
                    .addGroup(historyPanelLayout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(historyDateLabel)
                            .addComponent(historyDateComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(historyCaloriesLabel)
                            .addComponent(historyProteinLabel)
                            .addComponent(historyCarbsLabel)
                            .addComponent(historyFatLabel)
                            .addComponent(weeklyAverageLabel))))
                .addContainerGap(744, Short.MAX_VALUE))
        );
        historyPanelLayout.setVerticalGroup(
            historyPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(historyTitleLabel)
                .addGap(18, 18, 18)
                .addComponent(historyDateLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(historyDateComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(historyCaloriesLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(historyProteinLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(historyCarbsLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(historyFatLabel)
                .addGap(18, 18, 18)
                .addComponent(weeklyAverageLabel)
                .addContainerGap(986, Short.MAX_VALUE))
        );

        mainPanel.add(historyPanel, "history");

        nutritionGoalsPanel.setBackground(new java.awt.Color(245, 247, 250));

        nutritionGoalsTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        nutritionGoalsTitleLabel.setText("Nutrition Goals");

        calorieGoalLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        calorieGoalLabel.setText("Daily Calories (kcal)");

        proteinGoalLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        proteinGoalLabel.setText("Protein (g)");

        carbsGoalLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        carbsGoalLabel.setText("Carbohydrates (g)");

        fatGoalLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        fatGoalLabel.setText("Fat (g)");

        calorieGoalField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        calorieGoalField.setText("2000");

        proteinGoalField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        proteinGoalField.setText("150");
        proteinGoalField.addActionListener(this::proteinGoalFieldActionPerformed);

        carbsGoalField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        carbsGoalField.setText("250");

        fatGoalField.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        fatGoalField.setText("65");

        dailyTargetsLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        dailyTargetsLabel.setText("Daily Targets");

        saveGoalsButton.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        saveGoalsButton.setText("Save Goals");
        saveGoalsButton.addActionListener(this::saveGoalsButtonActionPerformed);

        javax.swing.GroupLayout nutritionGoalsPanelLayout = new javax.swing.GroupLayout(nutritionGoalsPanel);
        nutritionGoalsPanel.setLayout(nutritionGoalsPanelLayout);
        nutritionGoalsPanelLayout.setHorizontalGroup(
            nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nutritionGoalsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(nutritionGoalsTitleLabel)
                        .addComponent(dailyTargetsLabel)
                        .addGroup(nutritionGoalsPanelLayout.createSequentialGroup()
                            .addComponent(fatGoalLabel)
                            .addGap(99, 99, 99)
                            .addComponent(fatGoalField))
                        .addGroup(nutritionGoalsPanelLayout.createSequentialGroup()
                            .addComponent(carbsGoalLabel)
                            .addGap(25, 25, 25)
                            .addComponent(carbsGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(nutritionGoalsPanelLayout.createSequentialGroup()
                            .addComponent(calorieGoalLabel)
                            .addGap(18, 18, 18)
                            .addComponent(calorieGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(nutritionGoalsPanelLayout.createSequentialGroup()
                            .addComponent(proteinGoalLabel)
                            .addGap(73, 73, 73)
                            .addComponent(proteinGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(saveGoalsButton))
                .addContainerGap(672, Short.MAX_VALUE))
        );
        nutritionGoalsPanelLayout.setVerticalGroup(
            nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nutritionGoalsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(nutritionGoalsTitleLabel)
                .addGap(18, 18, 18)
                .addComponent(dailyTargetsLabel)
                .addGap(18, 18, 18)
                .addGroup(nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(calorieGoalLabel)
                    .addComponent(calorieGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(proteinGoalLabel)
                    .addComponent(proteinGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(carbsGoalLabel)
                    .addComponent(carbsGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(nutritionGoalsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fatGoalLabel)
                    .addComponent(fatGoalField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(saveGoalsButton)
                .addContainerGap(967, Short.MAX_VALUE))
        );

        mainPanel.add(nutritionGoalsPanel, "nutritionGoals");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(mainPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 967, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(979, 979, 979))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 1266, Short.MAX_VALUE)
                    .addComponent(sidebarPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 1266, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void dashboardButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dashboardButtonActionPerformed
        cl.show(mainPanel, "dashboard");
    }//GEN-LAST:event_dashboardButtonActionPerformed

    private void dailyLogButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dailyLogButtonActionPerformed
        cl.show(mainPanel, "dailyLog");
    }//GEN-LAST:event_dailyLogButtonActionPerformed

    private void foodLibraryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_foodLibraryButtonActionPerformed
        cl.show(mainPanel, "foodLibrary");
    }//GEN-LAST:event_foodLibraryButtonActionPerformed

    private void historyButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_historyButtonActionPerformed
        cl.show(mainPanel, "history");
    }//GEN-LAST:event_historyButtonActionPerformed

    private void nutritionGoalsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nutritionGoalsButtonActionPerformed
        cl.show(mainPanel, "nutritionGoals");
    }//GEN-LAST:event_nutritionGoalsButtonActionPerformed

    private void removeFoodButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeFoodButtonActionPerformed
        String selectedFoodName = foodList.getSelectedValue();

        if (selectedFoodName == null) { // check that a value is selected
            JOptionPane.showMessageDialog(this, "Please select a food to remove.",
                "No Food Selected", JOptionPane.WARNING_MESSAGE);
            
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove " // confirm deletion
                + selectedFoodName + "?", "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) { // cancel deletion
            return;
        }
        
        FoodItem selectedFood = tracker.findFood(selectedFoodName);
        tracker.removeFood(selectedFood); // delete
        dataManager.saveData(tracker);
        loadFoodList(foodSearchField.getText());
        refreshFoodComboBox();
    }//GEN-LAST:event_removeFoodButtonActionPerformed

    private void searchFoodButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFoodButtonActionPerformed
        loadFoodList(foodSearchField.getText());
    }//GEN-LAST:event_searchFoodButtonActionPerformed

    private void addCustomFoodButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addCustomFoodButtonActionPerformed
        JPanel inputPanel = new JPanel(); // create input panel
        inputPanel.setLayout(new java.awt.GridLayout(7, 2, 5, 5)); // 7 rows, 2 columns, spacing of 5
        JTextField nameField = new JTextField(15); // create nameField
        JLabel nameLabel = new JLabel("Food Name:"); // create nameLabel
        inputPanel.add(nameLabel); //add nameLabel
        inputPanel.add(nameField); //add nameField
        JLabel servingAmountLabel = new JLabel("Serving Amount:");
        JTextField servingAmountField = new JTextField(15);
        inputPanel.add(servingAmountLabel);
        inputPanel.add(servingAmountField);
        JLabel servingUnitLabel = new JLabel("Serving Unit:");
        JTextField servingUnitField = new JTextField(15);
        inputPanel.add(servingUnitLabel);
        inputPanel.add(servingUnitField);
        JLabel caloriesLabel = new JLabel("Calories:");
        JTextField caloriesField = new JTextField(15);
        inputPanel.add(caloriesLabel);
        inputPanel.add(caloriesField);
        JLabel proteinLabel = new JLabel("Protein (g):");
        JTextField proteinField = new JTextField(15);
        inputPanel.add(proteinLabel);
        inputPanel.add(proteinField);
        JLabel carbsLabel = new JLabel("Carbohydrates (g):");
        JTextField carbsField = new JTextField(15);
        inputPanel.add(carbsLabel);
        inputPanel.add(carbsField);
        JLabel fatLabel = new JLabel("Fat (g):");
        JTextField fatField = new JTextField(15);
        inputPanel.add(fatLabel);
        inputPanel.add(fatField);
        
        int result = JOptionPane.showConfirmDialog(this, inputPanel, "Add Custom Food",
                                                    JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                double servingAmount = Double.parseDouble(servingAmountField.getText());
                String servingUnit = servingUnitField.getText();
                double calories = Double.parseDouble(caloriesField.getText());
                double protein = Double.parseDouble(proteinField.getText());
                double carbs = Double.parseDouble(carbsField.getText());
                double fat = Double.parseDouble(fatField.getText());

                if (name.isEmpty() || servingUnit.isEmpty() || servingAmount <= 0 // checks that all fields are full and the values are in valid ranges
                        || calories < 0 || protein < 0 || carbs < 0 || fat < 0) {

                    JOptionPane.showMessageDialog(this, "Please enter valid name,"
                            + " unit, and non-negative values.", "Invalid Input",
                            JOptionPane.ERROR_MESSAGE);

                    return;
                }
                
                if (tracker.findFood(name) != null) { // checks that the food being added doesn't already exist
                    JOptionPane.showMessageDialog(this, "A food with that name already"
                            + " exists.", "Duplicate Food", JOptionPane.ERROR_MESSAGE);

                    return;
                }
                
                FoodItem newFood = new FoodItem(name, servingAmount, servingUnit, 
                                                calories, protein, carbs, fat);

                tracker.addFood(newFood);
                dataManager.saveData(tracker);
                loadFoodList(foodSearchField.getText());
                refreshFoodComboBox();
                
            } catch (NumberFormatException e) { // catch any error that may occur while gathering data to print error message
                JOptionPane.showMessageDialog( this, "Please enter numbers for "
                        + "nutritional information", "Invalid Input", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        
        
    }//GEN-LAST:event_addCustomFoodButtonActionPerformed

    private void viewFoodDetailsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewFoodDetailsButtonActionPerformed
        String selectedFoodName = foodList.getSelectedValue();

        if (selectedFoodName == null) { // check that a food is selected
            JOptionPane.showMessageDialog(this, "Please select a food first.",
                "No Food Selected", JOptionPane.WARNING_MESSAGE);
            
            return;
        }

        FoodItem selectedFood = tracker.findFood(selectedFoodName);
        
        String nutritionFacts = "Food: " + selectedFood.getName() // create a string with nutrition facts
                + "\nServing Size: " + selectedFood.getServingAmount()
                + " " + selectedFood.getServingUnit()
                + "\n\nCalories: " + selectedFood.getCalories() + " kcal"
                + "\nProtein: " + selectedFood.getProtein() + " g"
                + "\nCarbohydrates: " + selectedFood.getCarbs() + " g"
                + "\nFat: " + selectedFood.getFat() + " g";

        JOptionPane.showMessageDialog(this, nutritionFacts, "Nutrition Facts",
                JOptionPane.INFORMATION_MESSAGE); // display nutrition facts in pop up
    }//GEN-LAST:event_viewFoodDetailsButtonActionPerformed

    private void foodComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_foodComboBoxActionPerformed
        String selectedFoodName = (String) foodComboBox.getSelectedItem();

        if (selectedFoodName != null) {
            FoodItem selectedFood = tracker.findFood(selectedFoodName);

            if (selectedFood != null) {
                servingSizeLabel.setText(
                    "Serving Size: " + selectedFood.getServingAmount()
                    + " " + selectedFood.getServingUnit()
                );
            }
        }
    }//GEN-LAST:event_foodComboBoxActionPerformed

    private void addFoodEntryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addFoodEntryButtonActionPerformed
        String foodName = (String) foodComboBox.getSelectedItem();
        String mealType = (String) mealComboBox.getSelectedItem();

        if (foodName == null || foodName.equals("Select a Food")) {
            JOptionPane.showMessageDialog(this, "Please select a food.");
            return;
        }

        try {
            double servings = Double.parseDouble(servingsField.getText());

            if (servings <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number of servings.");
                return;
            }

            FoodItem food = tracker.findFood(foodName);
            
            if (food == null) {
                JOptionPane.showMessageDialog(this, "Food not found in your Food Library.");
                return;
            }

            tracker.addFoodToDailyLog(getSelectedDate(), food, servings, mealType);

            dataManager.saveData(tracker);
            refreshDailyLog();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number of servings.");
        }
        
        refreshDashboard();
        refreshHistory();
    }//GEN-LAST:event_addFoodEntryButtonActionPerformed

    private void removeFoodEntryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeFoodEntryButtonActionPerformed
        int selectedIndex = dailyFoodList.getSelectedIndex();

        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(this, "Please select a food to remove.");
            return;
        }

        LocalDate date = getSelectedDate();
        DailyLog log = tracker.getDailyLog(date);

        FoodEntry selectedEntry = log.getFoodEntries().get(selectedIndex);

        tracker.removeFoodFromDailyLog(date, selectedEntry);

        dataManager.saveData(tracker);

        refreshDailyLog();
        refreshDashboard();
        refreshHistory();
    }//GEN-LAST:event_removeFoodEntryButtonActionPerformed

    private void proteinGoalFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_proteinGoalFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_proteinGoalFieldActionPerformed

    private void saveGoalsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveGoalsButtonActionPerformed
        try {
            double calories = Double.parseDouble(calorieGoalField.getText());
            double protein = Double.parseDouble(proteinGoalField.getText());
            double carbs = Double.parseDouble(carbsGoalField.getText());
            double fat = Double.parseDouble(fatGoalField.getText());

            if (calories <= 0 || protein <= 0 || carbs <= 0 || fat <= 0) {
                JOptionPane.showMessageDialog(this, "All goals must be positive");
                return;
            }

            NutritionGoals goals = new NutritionGoals(calories, protein, carbs, fat);

            tracker.setNutritionGoals(goals);

            dataManager.saveData(tracker);

            refreshDashboard();

            JOptionPane.showMessageDialog(this, "Nutrition goals saved successfully!");

        } catch (NumberFormatException e) { // throws error if user enters values that aren't numbers that can be parsed into a double
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for all goals.");
        }
    }//GEN-LAST:event_saveGoalsButtonActionPerformed

    private void dateSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_dateSpinnerStateChanged
        refreshDailyLog();
    }//GEN-LAST:event_dateSpinnerStateChanged

    private void historyDateComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_historyDateComboBoxActionPerformed
        refreshHistorySummary();
    }//GEN-LAST:event_historyDateComboBoxActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addCustomFoodButton;
    private javax.swing.JButton addFoodEntryButton;
    private javax.swing.JLabel breakfastCaloriesLabel;
    private javax.swing.JTextArea breakfastFoodsTextArea;
    private javax.swing.JLabel breakfastTitleLabel;
    private javax.swing.JTextField calorieGoalField;
    private javax.swing.JLabel calorieGoalLabel;
    private javax.swing.JProgressBar caloriesProgressBar;
    private javax.swing.JLabel caloriesTitleLabel;
    private javax.swing.JLabel caloriesValueLabel;
    private javax.swing.JTextField carbsGoalField;
    private javax.swing.JLabel carbsGoalLabel;
    private javax.swing.JProgressBar carbsProgressBar;
    private javax.swing.JLabel carbsTitleLabel;
    private javax.swing.JLabel carbsValueLabel;
    private javax.swing.JLabel dailyCaloriesLabel;
    private javax.swing.JLabel dailyCarbsLabel;
    private javax.swing.JLabel dailyFatLabel;
    private javax.swing.JList<String> dailyFoodList;
    private javax.swing.JButton dailyLogButton;
    private javax.swing.JPanel dailyLogPanel;
    private javax.swing.JLabel dailyLogTitleLabel;
    private javax.swing.JLabel dailyNutritionTitleLabel;
    private javax.swing.JLabel dailyProteinLabel;
    private javax.swing.JLabel dailyTargetsLabel;
    private javax.swing.JButton dashboardButton;
    private javax.swing.JPanel dashboardPanel;
    private javax.swing.JLabel dashboardTitleLabel;
    private javax.swing.JLabel dateLabel;
    private javax.swing.JSpinner dateSpinner;
    private javax.swing.JLabel dinnerCaloriesLabel;
    private javax.swing.JTextArea dinnerFoodsTextArea;
    private javax.swing.JLabel dinnerTitleLabel;
    private javax.swing.JTextField fatGoalField;
    private javax.swing.JLabel fatGoalLabel;
    private javax.swing.JProgressBar fatProgressBar;
    private javax.swing.JLabel fatTitleLabel;
    private javax.swing.JLabel fatValueLabel;
    private javax.swing.JComboBox<String> foodComboBox;
    private javax.swing.JLabel foodLabel;
    private javax.swing.JButton foodLibraryButton;
    private javax.swing.JPanel foodLibraryPanel;
    private javax.swing.JLabel foodLibraryTitleLabel;
    private javax.swing.JList<String> foodList;
    private javax.swing.JTextField foodSearchField;
    private javax.swing.JButton historyButton;
    private javax.swing.JLabel historyCaloriesLabel;
    private javax.swing.JLabel historyCarbsLabel;
    private javax.swing.JComboBox<String> historyDateComboBox;
    private javax.swing.JLabel historyDateLabel;
    private javax.swing.JLabel historyFatLabel;
    private javax.swing.JPanel historyPanel;
    private javax.swing.JLabel historyProteinLabel;
    private javax.swing.JLabel historyTitleLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JLabel loggedFoodsTitleLabel;
    private javax.swing.JLabel lunchCaloriesLabel;
    private javax.swing.JTextArea lunchFoodsTextArea;
    private javax.swing.JLabel lunchTitleLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JComboBox<String> mealComboBox;
    private javax.swing.JLabel mealLabel;
    private javax.swing.JButton nutritionGoalsButton;
    private javax.swing.JPanel nutritionGoalsPanel;
    private javax.swing.JLabel nutritionGoalsTitleLabel;
    private javax.swing.JTextField proteinGoalField;
    private javax.swing.JLabel proteinGoalLabel;
    private javax.swing.JProgressBar proteinProgressBar;
    private javax.swing.JLabel proteinTitleLabel;
    private javax.swing.JLabel proteinValueLabel;
    private javax.swing.JButton removeFoodButton;
    private javax.swing.JButton removeFoodEntryButton;
    private javax.swing.JButton saveGoalsButton;
    private javax.swing.JButton searchFoodButton;
    private javax.swing.JLabel servingSizeLabel;
    private javax.swing.JTextField servingsField;
    private javax.swing.JLabel servingsLabel;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JLabel snacksCaloriesLabel;
    private javax.swing.JTextArea snacksFoodsTextArea;
    private javax.swing.JLabel snacksTitleLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel todaysMealsLabel;
    private javax.swing.JButton viewFoodDetailsButton;
    private javax.swing.JLabel weeklyAverageLabel;
    // End of variables declaration//GEN-END:variables
}
