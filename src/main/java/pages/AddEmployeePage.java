package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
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
    By lastName = By.name("lastName");
    By saveBtn = By.xpath("//button[normalize-space()='Save']");

    public void addEmployee(String fName, String lName){

        // 👉 chờ PIM hiển thị
        wait.until(ExpectedConditions.visibilityOfElementLocated(pimMenu));
        System.out.println("Đang click PIM...");

        // 👉 click PIM (có fallback nếu fail)
        try {
            wait.until(ExpectedConditions.elementToBeClickable(pimMenu)).click();
        } catch (Exception e) {
            System.out.println("Click thường fail → dùng JS click");
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", driver.findElement(pimMenu));
        }

        System.out.println("Đã click PIM");

        // 👉 chờ nút Add
        wait.until(ExpectedConditions.visibilityOfElementLocated(addBtn));

        // 👉 click Add
        wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();

        // 👉 nhập dữ liệu
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstName)).sendKeys(fName);
        driver.findElement(lastName).sendKeys(lName);

        // 👉 click Save
        // 👉 click Save (có fallback)
        try {
            wait.until(ExpectedConditions.elementToBeClickable(saveBtn)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", driver.findElement(saveBtn));
        }

        // 👉 chờ chuyển sang trang chi tiết
        wait.until(ExpectedConditions.urlContains("viewPersonalDetails"));

        System.out.println("Đã add employee xong");
    }
}