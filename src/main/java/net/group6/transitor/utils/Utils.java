package net.group6.transitor.utils;

import java.util.Random;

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
     * It also ensures that the postal code is within a certain range, making sure
     * it belongs in Maastricht.
     * 
     * The postal code is valid if it matches the following regex:
     * ^[0-9]{4}[a-zA-Z]{2}$
     * 
     * The postal code's number must be between 6200 and 6299
     * 
     * @param postcode Postcode as a string
     * @return Return true if the postal code is valid
     */
    public static boolean validatePostalCode(String postcode) {
        if (!postcode.matches("^[0-9]{4}[a-zA-Z]{2}$")) {
            return false;
        }

        int number = getPostalCodeNumber(postcode);
        return number >= 6200 && number <= 6299;
    }

    /**
     * Convert kilometers to degrees
     * 
     * @param kilometers Kilometers to convert
     * @return Return the degrees
     */
    public static double kilometersToDegrees(double kilometers) {
        return kilometers / 111.0;
    }

    /**
     * Get a random color
     * 
     * @return Return a random color (HEX format, without the #)
     */
    public static String getRandomColor() {
        Random random = new Random();
        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);
        return String.format("%02x%02x%02x", r, g, b);
    }
}
