package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import pages.LoginPage;
import utils.ExcelUtils;
import utils.ExcelWriter;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.testng.annotations.*;
import org.testng.Assert;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginTest {

    WebDriver driver;

    // =============================
    // TẠO FILE EXCEL OUTPUT
    // =============================
    @BeforeClass
    public void initReport() {
        ExcelWriter.createHeader();
    }

    // =============================
    // MỞ TRÌNH DUYỆT
    // =============================
    @BeforeMethod
    public void setup() {

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();

        driver.manage().window().maximize();

        // luôn vào đúng login page
        driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
    }

    // =============================
    // DATA PROVIDER
    // =============================
    @DataProvider(name = "loginData")
    public Object[][] loginData() throws Exception {
        return ExcelUtils.getExcelData();
    }

    // =============================
    // TEST LOGIN
    // =============================
    @Test(dataProvider = "loginData")
    public void loginTest(String testID,
                          String username,
                          String password,
                          String expectedResult,
                          String expectedMessage) throws InterruptedException {

        System.out.println("Running Test: " + testID);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));

        // fix null
        username = (username == null) ? "" : username;
        password = (password == null) ? "" : password;

        // login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        Thread.sleep(2000);

        String actualResult;
        String actualMessage;

        // ===== SUCCESS =====
        if (driver.getCurrentUrl().contains("dashboard")) {

            actualResult = "PASS";
            actualMessage = "Dashboard";

        } else {

            actualResult = "FAIL";

            // ===== INVALID =====
            try {
                actualMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//p[contains(@class,'oxd-alert-content-text')]")
                )).getText();

            } catch (Exception e1) {

                // ===== REQUIRED =====
                try {
                    actualMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//span[contains(@class,'oxd-input-field-error-message')]")
                    )).getText();

                } catch (Exception e2) {
                    actualMessage = "error" + e2;
                }
            }
        }

        // ===== SO SÁNH =====
        boolean isMatch =
                expectedResult.trim().equalsIgnoreCase(actualResult.trim()) &&
                        actualMessage.toLowerCase().contains(expectedMessage.toLowerCase());

        String status = isMatch ? "MATCHED" : "NOT MATCHED";

        System.out.println(testID +
                " | Expected: " + expectedResult +
                " | Actual: " + actualResult +
                " | Message: " + actualMessage +
                " | Status: " + status);

        // ===== ASSERT (QUAN TRỌNG NHẤT) =====
        Assert.assertTrue(isMatch, "❌ Test FAILED: " + testID);

        // ===== GHI EXCEL =====
        ExcelWriter.writeRow(
                "Login",
                testID,
                username,
                password,
                expectedResult,
                actualResult,
                status
        );
    }

    // =============================
    // ĐÓNG TRÌNH DUYỆT
    // =============================
    @AfterMethod
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }

    // =============================
    // LƯU FILE EXCEL
    // =============================
    @AfterClass
    public void saveReport() throws Exception {
        ExcelWriter.save("TestLogin.xlsx");
        System.out.println("Xuất file TestLogin.xlsx thành công!");
    }
}