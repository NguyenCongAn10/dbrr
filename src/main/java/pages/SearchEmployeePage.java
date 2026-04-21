package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SearchEmployeePage {

    WebDriver driver;
    WebDriverWait wait;

    public SearchEmployeePage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Locators
    By pimMenu = By.xpath("//span[text()='PIM']");
    By employeeListTab = By.xpath("//a[normalize-space()='Employee List']");
    
    // Thường ô Employee Name trong phần PIM là dạng auto-complete. Ta điền vào ô input bên trong
    By employeeNameInput = By.xpath("//label[normalize-space()='Employee Name']/parent::div/following-sibling::div//input");
    By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/parent::div/following-sibling::div/input");
    
    By searchBtn = By.xpath("//button[normalize-space()='Search']");
    By resetBtn = By.xpath("//button[normalize-space()='Reset']");
    
    // Kết quả bảng
    By noRecordsToast = By.xpath("//p[contains(normalize-space(),'No Records Found')]");
    By firstRowFirstName = By.xpath("(//div[@class='oxd-table-body']//div[contains(@class, 'oxd-table-row')])[1]/div[@role='cell'][3]");
    By firstRowLastName = By.xpath("(//div[@class='oxd-table-body']//div[contains(@class, 'oxd-table-row')])[1]/div[@role='cell'][4]");

    public String searchEmployee(String empName, String empId) {

        // 1. Vào PIM -> Employee List
        wait.until(ExpectedConditions.visibilityOfElementLocated(pimMenu));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(pimMenu)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(pimMenu));
        }

        try {
            wait.until(ExpectedConditions.elementToBeClickable(employeeListTab)).click();
        } catch (Exception e) {
            // Có thể đã ở sẵn trang
        }

        // Đợi form search load
        wait.until(ExpectedConditions.visibilityOfElementLocated(employeeIdInput));

        // Bấm Reset cho sạch form
        try {
            wait.until(ExpectedConditions.elementToBeClickable(resetBtn)).click();
            Thread.sleep(1000); 
        } catch (Exception e) {}

        // Điền Employee Name
        if (empName != null && !empName.isEmpty()) {
            WebElement nameField = driver.findElement(employeeNameInput);
            nameField.click();
            nameField.sendKeys(Keys.COMMAND + "a");
            nameField.sendKeys(Keys.CONTROL + "a");
            nameField.sendKeys(Keys.BACK_SPACE);
            nameField.sendKeys(empName);
            
            // Xử lý auto-complete của OrangeHRM: thường chọn mục hiện gợi ý
            try {
                // Chờ dropdown hiện ra và tự chọn (hoặc chờ xíu để HRM bắt kịp chữ)
                Thread.sleep(1500); 
                // Có thể ấn phím mũi tên xuống rồi Enter nếu cần thiết, hoặc click ra ngoài
                nameField.sendKeys(Keys.ARROW_DOWN);
                nameField.sendKeys(Keys.ENTER);
            } catch (Exception e) {}
        }

        // Điền Employee ID
        if (empId != null && !empId.isEmpty()) {
            WebElement idField = driver.findElement(employeeIdInput);
            idField.click();
            idField.sendKeys(Keys.COMMAND + "a");
            idField.sendKeys(Keys.CONTROL + "a");
            idField.sendKeys(Keys.BACK_SPACE);
            idField.sendKeys(empId);
        }

        // Bấm Search
        try {
            wait.until(ExpectedConditions.elementToBeClickable(searchBtn)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(searchBtn));
        }

        // Chờ kết quả
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("oxd-form-loader")));
            Thread.sleep(1500); // Buffer chờ DOM render record mới
        } catch (Exception e) {}

        // Xét kết quả
        // Check trường hợp No Records Found (thường thông báo qua toast nhỏ của HRM)
        try {
            boolean hasNoRecords = !driver.findElements(noRecordsToast).isEmpty();
            // Hoặc có thẻ div rỗng hiển thị text "No Records Found" ngay trong bảng
            boolean hasEmptyTableMsg = !driver.findElements(By.xpath("//div[normalize-space()='No Records Found']")).isEmpty();
            
            if (hasNoRecords || hasEmptyTableMsg) {
                return "No Records Found";
            }
            
            // Nếu có dữ liệu, bốc First Name và Last Name của dòng kết quả ĐẦU TIÊN
            String fName = wait.until(ExpectedConditions.visibilityOfElementLocated(firstRowFirstName)).getText();
            String lName = driver.findElement(firstRowLastName).getText();
            
            return "Found: " + fName + " " + lName;
            
        } catch (Exception e) {
            // Có bận không tìm được cả toast lẫn table
            return "No Records Found";
        }
    }
}
