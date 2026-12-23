package org.dubizzel.utils;

/**
 * Utility class for common WebDriver operations
 */
public class WebDriverUtils {
    
    /**
     * Safe sleep method to avoid try-catch blocks throughout the code
     * @param milliseconds time to sleep in milliseconds
     */
    public static void safeSleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Thread interrupted: " + e.getMessage());
        }
    }
}