package net.group6.transitor.backend.utils;

public class Utils {
    /**
     * Return the number of the postal code
     * 
     * @param postcode Postcode as a string
     * @return Return the Postal Number
     */
    public static int getPostalCodeNumber(String postcode) {
        return Integer.parseInt(postcode.substring(0, 4));
    }

    /**
     * Return the letters of the postal code
     * 
     * @param postcode Postcode as a string
     * @return Return the Postal Letters
     */
    public static String getPostalCodeLetters(String postcode) {
        return new String(postcode.substring(4));
    }
}
