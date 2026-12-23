package org.dubizzel.utils;

/**
 * Utility class for common WebDriver operations
 */
public class WebDriverUtils {
    
    /**
     * Pause execution for the specified time
     * 
     * @param milliseconds Time to sleep in milliseconds
     */
    public static void safeSleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}