package com.framework.data;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderHeaderAware;


import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** First line is the header. Quote fields that contain commas. */
public class CsvDataReader implements DataReader {

    @Override
    public List<Map<String, String>> read(String resourcePath) {
        List<Map<String, String>> rows = new ArrayList<>();
        try (CSVReaderHeaderAware reader = new CSVReaderHeaderAware(
                new InputStreamReader(DataReader.open(resourcePath), StandardCharsets.UTF_8))) {
            Map<String, String> row;
            while ((row = reader.readMap()) != null) {
                rows.add(row);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read CSV file: " + resourcePath, e);
        }
        return rows;
    }
}
