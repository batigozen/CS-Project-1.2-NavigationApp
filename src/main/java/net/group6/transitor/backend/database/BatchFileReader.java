package net.group6.transitor.backend.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import net.group6.transitor.utils.DataParser;

public class BatchFileReader<T> {
    private boolean isClosed = false;
    private BufferedReader reader;
    private CSVParser parser = null; // Parser can be reused across multiple batch reads
    private Class<T> type;
    private int lastReadLineIndex = 0;
    private int columnCount;
    private String filePath;

    public BatchFileReader(String filePath, Class<T> type) throws IOException {
        this.filePath = filePath;
        this.type = type;
        this.reader = new BufferedReader(new FileReader(filePath));

        // Skip header row
        String firstLine = reader.readLine();
        if (firstLine == null) {
            throw new IOException("File is empty");
        } else {
            // Assuming headers are included in the first line and used for column counting
            columnCount = firstLine.split(",").length;
        }
    }

    public List<T> readBatch(int linesToRead) throws IOException {
        if (isClosed) {
            throw new IOException("Reader is closed");
        }

        List<T> objects = new ArrayList<>();
        if (parser == null) {
            // Initialize the CSVParser on the first call to readBatch
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setIgnoreEmptyLines(true)
                    .setTrim(true)
                    .build();
            parser = new CSVParser(reader, format);
        }

        int linesRead = 0;

        while (linesRead < linesToRead && parser.iterator().hasNext()) {
            CSVRecord record = parser.iterator().next();
            String[] rowData = new String[columnCount];
            for (int i = 0; i < columnCount; i++) {
                rowData[i] = record.get(i); // Access by index
            }
            T object = DataParser.parseGeneral(rowData, type);
            objects.add(object);
            linesRead++;
            lastReadLineIndex++;
        }

        if (!parser.iterator().hasNext()) { // Check if all records have been read
            close(); // Close only after all records are processed
        }

        return objects;
    }

    public int getLastReadLineIndex() {
        return lastReadLineIndex;
    }

    public void close() throws IOException {
        if (parser != null) {
            parser.close();
            parser = null;
        }
        if (reader != null) {
            reader.close();
            reader = null; // Help garbage collection
            isClosed = true;
        }
    }

    public boolean isClosed() {
        return isClosed;
    }
}
