package com.framework.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/** Expects an array of flat objects: [{"username":"..","password":".."}, ...] */
public class JsonDataReader implements DataReader {

    @Override
    public List<Map<String, String>> read(String resourcePath) {
        try (InputStream in = DataReader.open(resourcePath)) {
            return new ObjectMapper().readValue(in, new TypeReference<List<Map<String, String>>>() { });
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read JSON file: " + resourcePath, e);
        }
    }
}
