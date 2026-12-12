package com.framework.data;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/** Strategy interface: one implementation per file format. */
public interface DataReader {

    List<Map<String, String>> read(String resourcePath);

    static InputStream open(String resourcePath) {
        InputStream in = DataReader.class.getClassLoader().getResourceAsStream(resourcePath);
        if (in == null) {
            throw new IllegalArgumentException("Test data not found on classpath: " + resourcePath);
        }
        return in;
    }
}
