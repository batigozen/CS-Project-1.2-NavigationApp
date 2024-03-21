package net.group6.transitor.frontend.handlers;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class StyleHandler {
    public static void ChangeButtonSelection(Button button, boolean state) { // Function to handle the route option
                                                                             // buttons' style
        String style = button.getStyle();

        if (state) {
            style = style.replace("white", "#00eaeb61"); // Change button style to selected
            style = style.replace("#d1d1d1", "#009a9b");
        } else {
            style = style.replace("#00eaeb61", "white"); // Change button style to unselected
            style = style.replace("#009a9b", "#d1d1d1");
        }

        button.setStyle(style);
    }

    public static void DiplayTextFiledError(TextField textField, boolean state) { // Function to handle the textfield
                                                                                  // error display
        String style = textField.getStyle();

        if (state) {
            style = style.replace("rgb(80,80,80);", "#ff3636;"); // Change textfield style to selected
            style = style.replace("white;", "#ff363619;");
        } else {
            style = style.replace("#ff3636;", "rgb(80,80,80);"); // Change textfield style to unselected
            style = style.replace("#ff363619;", "white;");
        }

        textField.setStyle(style);
    }

}
