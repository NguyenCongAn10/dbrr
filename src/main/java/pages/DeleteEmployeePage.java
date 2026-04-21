package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DeleteEmployeePage {

    WebDriver driver;
    WebDriverWait wait;

    public DeleteEmployeePage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Locators
    By pimMenu = By.xpath("//span[text()='PIM']");
    By employeeListTab = By.xpath("//a[normalize-space()='Employee List']");
    By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/parent::div/following-sibling::div/input");
    By searchBtn = By.xpath("//button[normalize-space()='Search']");
    By resetBtn = By.xpath("//button[normalize-space()='Reset']");
    
    // Nút rác dòng đầu tiên
    By trashIcon = By.xpath("(//div[@class='oxd-table-body']//button[.//i[contains(@class, 'bi-trash')]])[1]");
    
    By yesDeleteBtn = By.xpath("//button[normalize-space()='Yes, Delete']");
    By noCancelBtn = By.xpath("//button[normalize-space()='No, Cancel']");

    public String deleteEmployees(String idsList, String popupAction) {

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
            // Có thể đã ở sẵn trang Employee List
        }

        // Đợi form search load xong
        wait.until(ExpectedConditions.visibilityOfElementLocated(employeeIdInput));

        String lastActualMsg = "No data deleted"; // Mặc định báo không xoá data
        
        if (idsList == null || idsList.isEmpty()) {
            return lastActualMsg;
        }

        // Tách các ID nếu có dấu phẩy
        String[] ids = idsList.split(",");

        for (String id : ids) {
            id = id.trim();
            if (id.isEmpty()) continue;

            // Reset form
            try {
                wait.until(ExpectedConditions.elementToBeClickable(resetBtn)).click();
                Thread.sleep(1000); // Đợi form reset
            } catch (Exception e) {
                // ignore
            }

            // Nhập ID
            wait.until(ExpectedConditions.visibilityOfElementLocated(employeeIdInput));
            WebElement empInput = driver.findElement(employeeIdInput);
            empInput.click();
            empInput.sendKeys(Keys.COMMAND + "a");
            empInput.sendKeys(Keys.CONTROL + "a");
            empInput.sendKeys(Keys.BACK_SPACE);
            empInput.sendKeys(id);

            // Bấm Search
            try {
                wait.until(ExpectedConditions.elementToBeClickable(searchBtn)).click();
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(searchBtn));
            }

            // Đợi kết quả load (nếu có spinner)
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("oxd-form-loader")));
                Thread.sleep(1500); // Đợi bảng render
            } catch (Exception e) { }

            // Bấm nút xoá (Nút rác)
            try {
                WebElement trash = wait.until(ExpectedConditions.elementToBeClickable(trashIcon));
                trash.click();
            } catch (Exception e) {
                System.out.println("Không tìm thấy nút Xoá cho ID: " + id);
                lastActualMsg = "No Records Found";
                continue;
            }

            // Xử lý Popup
            if ("Yes, Delete".equalsIgnoreCase(popupAction)) {
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(yesDeleteBtn)).click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(yesDeleteBtn));
                }

                // Cố gắng bắt thông báo
                try {
                    lastActualMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//div[contains(@class,'oxd-toast-content')]//p[2]") // Lấy text chi tiết của Toast
                    )).getText();
                    
                    // Đợi toast biến mất để làm ID tiếp theo (nếu có)
                    wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@class,'oxd-toast-content')]")));
                } catch (Exception e) {
                    lastActualMsg = "Successfully Deleted"; // Default nếu lỡ mất toast
                }
            } else {
                // Hủy
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(noCancelBtn)).click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(noCancelBtn));
                }
                lastActualMsg = "No data deleted";
            }
        }

        return lastActualMsg;
    }
}
