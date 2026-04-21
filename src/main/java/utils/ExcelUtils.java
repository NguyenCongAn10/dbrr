package utils;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;

public class ExcelUtils {

    // Giữ nguyên cho LoginTest
    public static Object[][] getExcelData() throws Exception {
        return getExcelData("src/main/resources/LoginUser.xlsx");
    }

    // Hàm mới nhận path và xử lý null
    public static Object[][] getExcelData(String path) throws Exception {
        FileInputStream fis = new FileInputStream(path);

        Workbook workbook = WorkbookFactory.create(fis);
        Sheet sheet = workbook.getSheetAt(0);

        int rowCount = sheet.getPhysicalNumberOfRows();
        int colCount = sheet.getRow(0).getPhysicalNumberOfCells();

        Object[][] data = new Object[rowCount - 1][colCount];

        // DataFormatter giúp định dạng số y hệt như những gì nhìn thấy trên Excel (Bỏ đuôi .0)
        DataFormatter formatter = new DataFormatter();

        for (int i = 1; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                Cell cell = sheet.getRow(i).getCell(j);
                data[i - 1][j] = (cell == null) ? "" : formatter.formatCellValue(cell).trim();
            }
        }

        workbook.close();
        fis.close();

        return data;
    }
}