package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import net.group6.transitor.utils.DataParser;

public class BatchFileReader<T> {
    public boolean isClosed = false;
    private BufferedReader reader;
    private Class<T> type;
    private int lastReadLineIndex = 0;
    private int columnCount;

    public BatchFileReader(String filePath, Class<T> type) throws IOException {
        this.reader = new BufferedReader(new FileReader(filePath));
        this.type = type;

        // Skip header row
        String firstLine = reader.readLine();

        if (firstLine == null) {
            // Handle empty file scenario, possibly throw an exception or log a warning
            throw new IOException("File is empty");
        } else {
            columnCount = firstLine.split(",").length;
        }
    }

    public List<T> readBatch(int linesToRead) throws IOException {
        List<T> objects = new ArrayList<>();
        String line;
        int linesRead = 0;

        while (linesRead < linesToRead) {
            line = reader.readLine();
            if (line == null) { // Check for end of file inside the loop
                close(); // Handle closing inside a method to clean up and manage state
                break;
            }
            String[] row = line.split(",", -1);
            if (row.length == (columnCount - 1)) {
                // Handle invalid row length
                String[] temp = new String[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    if (i < row.length) {
                        temp[i] = row[i];
                    } else {
                        temp[i] = "";
                    }
                }
                row = temp;
            }

            T object = DataParser.parseGeneral(row, type);
            objects.add(object);
            linesRead++;
            lastReadLineIndex++;
        }

        return objects;
    }

    public int getLastReadLineIndex() {
        return lastReadLineIndex;
    }

    public void close() throws IOException {
        if (reader != null) {
            reader.close();
            isClosed = true;
            reader = null; // Help GC
        }
    }
}
