package net.group6.transitor.frontend.handlers;

import java.lang.reflect.Field;

public class RouteColor {
    public static String RED = "#dc261e";
    public static String YELLOW = "#fece00";
    public static String BLUE = "#0119a9";
    public static String GREEN = "#02732a";
    public static String BROWN = "#894e24";
    public static String PINK = "#d89aae";
    public static String GREY = "#858f97";
    public static String VIOLET = "#731256";
    public static String BLACK = "#000000";
    public static String LIGHTBLUE = "#01a0e3";
    public static String BLUEISHGREEN = "#76d0bc";
    public static String ORANGE = "#ff6600";
    public static String GREENISHBLUE = "#00999a";
    public static String LIMEGREEN = "#66c907";
    public static String PURPLE = "#62419a";

    public static String[] allColors= {
        RED,
        YELLOW,
        BLUE,
        GREEN,
        BROWN,
        PINK,
        GREY,
        VIOLET,
        BLACK,
        LIGHTBLUE,
        BLUEISHGREEN,
        ORANGE,
        GREENISHBLUE,
        LIMEGREEN,
        PURPLE,
    };

    public static String getColorByID(int id){
        return allColors[id%allColors.length];
    }
}
