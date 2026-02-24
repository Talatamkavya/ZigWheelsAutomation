package Utils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class ExcelUtils {
    public static void writeToExcel(String fileName, String sheetName, int rowNum, int colNum, String data) {
        Workbook workbook = null;
        File file = new File(fileName);

        try {
            // Check if file exists AND is not empty (must be > 0 bytes)
            if (file.exists() && file.length() > 0) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    workbook = new XSSFWorkbook(fis);
                }
            } else {
                // If file doesn't exist or is 0 bytes, create a fresh workbook object
                workbook = new XSSFWorkbook();
            }

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.createSheet(sheetName);
            }

            Row row = sheet.getRow(rowNum);
            if (row == null) {
                row = sheet.createRow(rowNum);
            }

            Cell cell = row.createCell(colNum);
            cell.setCellValue(data);

            // Important: Use FileOutputStream AFTER all memory operations are done
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
                fos.flush(); // Ensure data is pushed to disk
            }

            System.out.println("Data saved: Row " + rowNum + ", Col " + colNum + " -> " + data);

        } catch (Exception e) {
            System.err.println("Error writing to Excel: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (workbook != null) workbook.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
