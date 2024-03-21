package net.group6.transitor.backend.utils;

public class Utils {
    /**
     * 
     * @param zip Zip code as a string
     * @return Return the Postal Number
     */
    public static int seperatePostalNumber(String zip) {
        return Integer.parseInt(zip.substring(0, 4)); // Take the first 4 Indexes (Numbers)
    }
}
