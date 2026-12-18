
// all code in this file is not copied from but is heavily based off of code from https://www.tutorialspoint.com/java/java_serialization.htm

package com.mycompany.nutritracker;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.File;

public class DataManager {
    private static final String FILE_NAME = "nutritrack.ser";
    
    public void saveData(NutritionTracker tracker) {
        try {
            FileOutputStream fileOut = new FileOutputStream(FILE_NAME); //opens connection to file for writing (fileOut stores the connect)
            ObjectOutputStream objectOut = new ObjectOutputStream(fileOut); //converts objects to bytes for writing
            objectOut.writeObject(tracker); //serializes the object
            objectOut.close();
            fileOut.close(); // close out file connection
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public NutritionTracker loadData() {
        File file = new File(FILE_NAME); //reference to file

        if (!file.exists()) { // check file exists
            return new NutritionTracker();
        }
        
        try {
            FileInputStream fileIn = new FileInputStream(FILE_NAME); // opens an input connection to file
            ObjectInputStream objectIn = new ObjectInputStream(fileIn); // converts bytes back to original objects
            NutritionTracker tracker = (NutritionTracker) objectIn.readObject(); // reconstructs object
            objectIn.close();
            fileIn.close(); //close file connection
            
            return tracker;
        } catch (IOException e) {
            e.printStackTrace(); // describes error if there is an error
        } catch (ClassNotFoundException e) {
            e.printStackTrace(); // describes error if there is an error
        }  
        
        return new NutritionTracker();
    }
}
