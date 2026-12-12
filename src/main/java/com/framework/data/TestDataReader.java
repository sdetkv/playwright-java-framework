package com.framework.data;

import java.util.List;
import java.util.Map;

/** Chooses the reader from the file extension, so switching formats is a config change. */
public final class TestDataReader {

    private TestDataReader() { }

    public static List<Map<String, String>> load(String resourcePath) {
        String ext = resourcePath.substring(resourcePath.lastIndexOf('.') + 1).toLowerCase();
        DataReader reader = switch (ext) {
            case "xlsx", "xls" -> new ExcelDataReader();
            case "csv" -> new CsvDataReader();
            case "json" -> new JsonDataReader();
            default -> throw new IllegalArgumentException("Unsupported test data format: " + ext);
        };
        return reader.read(resourcePath);
    }

    public static Object[][] toDataProvider(List<Map<String, String>> rows) {
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            data[i][0] = rows.get(i);
        }
        return data;
    }
}
