package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class AddEmployeePage {

    WebDriver driver;
    WebDriverWait wait;

    public AddEmployeePage(WebDriver driver){
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // locator
    By pimMenu = By.xpath("//span[text()='PIM']");
    By addBtn = By.xpath("//button[normalize-space()='Add']");
    By firstName = By.name("firstName");
    By middleName = By.name("middleName");
    By lastName = By.name("lastName");
    // Locator employee id (orangehrm: input after label 'Employee Id')
    By employeeId = By.xpath("//label[text()='Employee Id']/parent::div/parent::div//input");
    By saveBtn = By.xpath("//button[normalize-space()='Save']");

    public void addEmployee(String fName, String mName, String lName, String empId){

        // chờ PIM hiển thị
        wait.until(ExpectedConditions.visibilityOfElementLocated(pimMenu));
        System.out.println("Đang click PIM...");

        try {
            wait.until(ExpectedConditions.elementToBeClickable(pimMenu)).click();
        } catch (Exception e) {
            System.out.println("Click thường fail → dùng JS click");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(pimMenu));
        }
        System.out.println("Đã click PIM");

        // chờ nút Add và click
        wait.until(ExpectedConditions.visibilityOfElementLocated(addBtn));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(addBtn));
        }

        // nhập dữ liệu
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstName)).sendKeys(fName);
        
        if (mName != null && !mName.isEmpty()) {
            driver.findElement(middleName).sendKeys(mName);
        }
        
        if (lName != null) {
            driver.findElement(lastName).sendKeys(lName);
        }

        if (empId != null && !empId.isEmpty()) {
            try {
                WebElement empIdField = driver.findElement(employeeId);
                empIdField.click();
                // Gửi cả 2 lệnh Command A (cho MacOS) và Control A (cho Win) để bao lô hệ điều hành
                empIdField.sendKeys(Keys.COMMAND + "a");
                empIdField.sendKeys(Keys.CONTROL + "a");
                empIdField.sendKeys(Keys.BACK_SPACE);
                empIdField.sendKeys(empId);
            } catch (Exception e) {
                System.out.println("Lỗi nhập Employee ID: " + e.getMessage());
            }
        }

        // click Save
        try {
            wait.until(ExpectedConditions.elementToBeClickable(saveBtn)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(saveBtn));
        }

        // Return immediately so test can handle assertions without TimeoutException
        System.out.println("Đã click Save employee");
    }
}