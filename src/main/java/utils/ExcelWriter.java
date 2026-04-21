package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

public class ExcelWriter {

    public static Workbook workbook = new XSSFWorkbook();
    public static Sheet sheet = workbook.createSheet("Result");
    public static int rowNum = 1;

    // 👉 tạo header (chỉ chạy 1 lần)
    public static void createHeader(){
        Row header = sheet.createRow(0);

        String[] cols = {
                "Module","TC_ID","Username","Password",
                "Expected","Actual","Status"
        };

        for(int i=0;i<cols.length;i++){
            header.createCell(i).setCellValue(cols[i]);
        }
    }

    // 👉 ghi từng dòng
    public static void writeRow(String module, String tcId,
                                String user, String pass,
                                String expected, String actual, String status){

        Row row = sheet.createRow(rowNum++);

        row.createCell(0).setCellValue(module);
        row.createCell(1).setCellValue(tcId);
        row.createCell(2).setCellValue(user);
        row.createCell(3).setCellValue(pass);
        row.createCell(4).setCellValue(expected);
        row.createCell(5).setCellValue(actual);
        row.createCell(6).setCellValue(status);
    }

    // 👉 lưu file
    public static void save(String filename) throws Exception{
        FileOutputStream fos = new FileOutputStream("filename.xlsx");
        workbook.write(fos);
        fos.close();
        workbook.close();
    }
}