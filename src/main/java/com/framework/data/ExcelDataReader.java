package com.framework.data;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads the first sheet. The first row is the header. */
public class ExcelDataReader implements DataReader {

    @Override
    public List<Map<String, String>> read(String resourcePath) {
        List<Map<String, String>> rows = new ArrayList<>();
        DataFormatter fmt = new DataFormatter();

        try (Workbook wb = WorkbookFactory.create(DataReader.open(resourcePath))) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            List<String> headers = new ArrayList<>();
            for (int c = 0; c < header.getLastCellNum(); c++) {
                headers.add(fmt.formatCellValue(header.getCell(c)).trim());
            }

            for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                Map<String, String> data = new LinkedHashMap<>();
                for (int c = 0; c < headers.size(); c++) {
                    data.put(headers.get(c), fmt.formatCellValue(row.getCell(c)).trim());
                }
                rows.add(data);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read Excel file: " + resourcePath, e);
        }
        return rows;
    }
}
