package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

public class ExcelWriter {

    public static Workbook workbook = new XSSFWorkbook();
    public static Sheet sheet = workbook.createSheet("Result");
    public static int rowNum = 1;

    // Cho LoginTest (để tương thích)
    public static void createHeader() {
        Row header = sheet.createRow(0);

        String[] cols = {
                "Module","TC_ID","Username","Password",
                "Expected","Actual","Status"
        };

        for(int i=0;i<cols.length;i++){
            header.createCell(i).setCellValue(cols[i]);
        }
    }

    // Cho AddEmployeeTest (reset workbook và tạo header tuỳ chỉnh)
    public static void resetAndCreateHeader(String... cols) {
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Result");
        rowNum = 1;
        Row header = sheet.createRow(0);
        for(int i=0; i<cols.length; i++) {
            header.createCell(i).setCellValue(cols[i]);
        }
    }

    // Cho LoginTest
    public static void writeRow(String module, String tcId,
                                String user, String pass,
                                String expected, String actual, String status){
        writeRowDynamic(module, tcId, user, pass, expected, actual, status);
    }

    // Cho AddEmployeeTest (ghi số lượng cột linh hoạt)
    public static void writeRowDynamic(String... data) {
        Row row = sheet.createRow(rowNum++);
        for(int i=0; i<data.length; i++) {
            row.createCell(i).setCellValue(data[i] != null ? data[i] : "");
        }
    }

    // Sửa lỗi: Cập nhật filename
    public static void save(String filename) throws Exception{
        FileOutputStream fos = new FileOutputStream(filename); // Sửa từ "filename.xlsx" sang filename
        workbook.write(fos);
        fos.close();
        workbook.close();
    }
}