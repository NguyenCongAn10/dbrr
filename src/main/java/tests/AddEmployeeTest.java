package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;

import pages.LoginPage;
import pages.AddEmployeePage;

import io.github.bonigarcia.wdm.WebDriverManager;

// thêm wait
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;

public class AddEmployeeTest {
    public static void main(String[] args) {

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();

        driver.get("https://opensource-demo.orangehrmlive.com/");

        // tạo wait
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // 👉 chờ username xuất hiện (đảm bảo page load xong)
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));

        // login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("Admin", "admin123");

        // 👉 chờ login xong (dashboard load → có menu PIM)
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[text()='PIM']")
        ));

        System.out.println("Login OK");

        // add employee
        AddEmployeePage addPage = new AddEmployeePage(driver);
        addPage.addEmployee("Anh", "Test");

        // 👉 verify
        String url = driver.getCurrentUrl();

        if(url.contains("viewPersonalDetails")){
            System.out.println("Add Employee thành công");
        } else {
            System.out.println("Add Employee thất bại");
        }

        // giữ trình duyệt để bạn nhìn
        try {
            Thread.sleep(8000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        //driver.quit(); // để sau bật lại
    }
}