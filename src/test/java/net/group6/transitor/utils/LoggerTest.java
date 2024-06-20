package net.group6.transitor.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

public class LoggerTest {
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void testDebugLogging() {
        Logger.debug("This is a debug message");
        assertTrue(outContent.toString().contains("DEBUG"));
        assertTrue(outContent.toString().contains("This is a debug message"));
    }

    @Test
    void testInfoLogging() {
        Logger.info("This is an info message");
        assertTrue(outContent.toString().contains("INFO"));
        assertTrue(outContent.toString().contains("This is an info message"));
    }

    @Test
    void testWarningLogging() {
        Logger.warning("This is a warning message");
        assertTrue(outContent.toString().contains("WARNING"));
        assertTrue(outContent.toString().contains("This is a warning message"));
    }

    @Test
    void testErrorLogging() {
        Logger.error("This is an error message");
        assertTrue(outContent.toString().contains("ERROR"));
        assertTrue(outContent.toString().contains("This is an error message"));
    }

    @Test
    void testFatalLogging() {
        Logger.fatal("This is a fatal message");
        assertTrue(outContent.toString().contains("FATAL"));
        assertTrue(outContent.toString().contains("This is a fatal message"));
    }

    // @Test
    // void testLogLevelFiltering() {

    //     Logger.debug("This debug message should not appear");
    //     assertFalse(outContent.toString().contains("This debug message should not appear"));

    //     Logger.info("This info message should not appear");
    //     assertFalse(outContent.toString().contains("This info message should not appear"));

    //     Logger.warning("This warning message should appear");
    //     assertTrue(outContent.toString().contains("This warning message should appear"));

    //     Logger.error("This error message should appear");
    //     assertTrue(outContent.toString().contains("This error message should appear"));

    //     Logger.fatal("This fatal message should appear");
    //     assertTrue(outContent.toString().contains("This fatal message should appear"));
    // }

}
