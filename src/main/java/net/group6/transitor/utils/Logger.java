package net.group6.transitor.utils;

import java.util.logging.Level;

public class Logger {

    // Define log levels
    public static final int DEBUG = 1;
    public static final int INFO = 2;
    public static final int WARN = 3;
    public static final int ERROR = 4;
    public static final int FATAL = 5;

    // ANSI escape codes for colors
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";

    // Current level of the logger; can be configured to filter messages
    private static int currentLevel = DEBUG;

    public Logger(int level) {
        currentLevel = level;

        // Turn off Hikari logging level
        java.util.logging.Logger.getLogger("com.zaxxer.hikari.pool.HikariPool").setLevel(Level.WARNING);
        java.util.logging.Logger.getLogger("com.zaxxer.hikari.pool.HikariConfig").setLevel(Level.WARNING);
    }

    // Helper method to get the name of the class that called the logger
    private static String getCallerClassName() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        boolean loggerFound = false;
        String loggerClassName = Logger.class.getName();

        for (StackTraceElement ste : stackTrace) {
            // Skip all stack trace elements until after we have found the logger class
            if (!loggerFound) {
                if (ste.getClassName().equals(loggerClassName)) {
                    loggerFound = true;
                }
            } else {
                if (!ste.getClassName().equals(loggerClassName)) {
                    return ste.getClassName();
                }
            }
        }
        return "UnknownClass"; // Fallback if the class isn't found
    }

    // Generic log method
    private static void log(int level, String color, String levelStr, String message) {
        if (level >= currentLevel) {
            String timeStamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            String className = getCallerClassName();
            System.out.println(color + timeStamp + " [" + levelStr + "] " + className + " - " + message + ANSI_RESET);
        }
    }

    // Log an error message
    public static void error(String message) {
        log(ERROR, ANSI_RED, "ERROR", message);
    }

    // Log a warning message
    public static void warning(String message) {
        log(WARN, ANSI_YELLOW, "WARNING", message);
    }

    // Log an informational message
    public static void info(String message) {
        log(INFO, ANSI_BLUE, "INFO", message);
    }

    // Log a debug message
    public static void debug(String message) {
        log(DEBUG, ANSI_CYAN, "DEBUG", message);
    }

    // Log a fatal message
    public static void fatal(String message) {
        log(FATAL, ANSI_PURPLE, "FATAL", message);
    }
}