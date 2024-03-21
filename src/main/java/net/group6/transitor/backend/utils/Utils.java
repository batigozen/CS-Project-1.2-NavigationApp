package net.group6.transitor.backend.utils;

/**
 * Utils
 * 
 * A class that contains the utility functions
 * 
 * @method getPostalCodeNumber Return the number of the postal code
 * @method getPostalCodeLetters Return the letters of the postal code
 * @method validatePostalCode Validate the postal code (4 numbers and 2 letters)
 */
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

    /**
     * Validate the postal code (4 numbers and 2 letters)
     * 
     * @param postcode Postcode as a string
     * @return Return true if the postal code is valid
     */
    public static boolean validatePostalCode(String postcode) {
        return postcode.matches("^[0-9]{4}[a-zA-Z]{2}$");
    }
}
