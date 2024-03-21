package net.group6.transitor.frontend.handlers;

import java.lang.reflect.Field;

public class RouteColor {
    public static String RED = "#dc261e";
    public static String YELLOW = "#fece00";
    public static String BLUE = "#0119a9";
    public static String GREEN = "02732a";
    public static String BROWN = "894e24";
    public static String PINK = "d89aae";
    public static String GREY = "d89aae";
    public static String VIOLET = "d89aae";
    public static String BLACK = "000000";
    public static String LIGHTBLUE = "01a0e3";
    public static String BLUISHGREEN = "01a0e3";
    public static String ORANGE = "76d0bc";
    public static String GREENISHBLUE = "00999a";
    public static String LIMEGREEN = "66c907";
    public static String PURPLE = "5f3f95";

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
        BLUISHGREEN,
        ORANGE,
        GREENISHBLUE,
        LIMEGREEN,
        PURPLE,
    };

    public static String getColorByID(int id){
        System.out.println(id%allColors.length + " COLORID");
        System.out.println(allColors[id%allColors.length]);
        return allColors[id%allColors.length];
    }
}
