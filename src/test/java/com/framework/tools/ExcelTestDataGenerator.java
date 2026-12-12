package com.framework.tools;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Run main() once from your IDE to create src/test/resources/testdata/login.xlsx. */
public final class ExcelTestDataGenerator {

    public static void main(String[] args) throws Exception {
        String[][] rows = {
            {"username", "password", "expected"},
            {"standard_user", "secret_sauce", "Products"},
            {"locked_out_user", "secret_sauce", "Epic sadface: Sorry, this user has been locked out."},
            {"wrong_user", "wrong_pass", "Epic sadface: Username and password do not match any user in this service"}
        };
        Path out = Path.of("src/test/resources/testdata/login.xlsx");
        Files.createDirectories(out.getParent());

        try (Workbook wb = new XSSFWorkbook(); FileOutputStream fos = new FileOutputStream(out.toFile())) {
            Sheet sheet = wb.createSheet("login");
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r);
                for (int c = 0; c < rows[r].length; c++) {
                    row.createCell(c).setCellValue(rows[r][c]);
                }
            }
            wb.write(fos);
        }
        System.out.println("Created " + out.toAbsolutePath());
    }
}
