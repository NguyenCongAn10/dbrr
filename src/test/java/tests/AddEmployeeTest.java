package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;

import pages.LoginPage;
import pages.AddEmployeePage;
import utils.ExcelUtils;
import utils.ExcelWriter;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.testng.annotations.*;
import org.testng.Assert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AddEmployeeTest {

    WebDriver driver;

    // =============================
    // TẠO FILE EXCEL OUTPUT
    // =============================
    @BeforeClass
    public void initReport() {
        ExcelWriter.resetAndCreateHeader(
                "TC_ID", "First Name", "Middle Name", "Last Name", 
                "Employee ID", "Expected Result", "Expect Message", 
                "Actual Result", "Actual Message", "Status"
        );
    }

    // =============================
    // MỞ TRÌNH DUYỆT & LOGIN
    // =============================
    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Luôn mở trang và đăng nhập admin
        driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("Admin", "admin123");
        
        // Đảm bảo login thành công trước khi test Add Employee
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='PIM']")));
    }

    // =============================
    // DATA PROVIDER
    // =============================
    @DataProvider(name = "addEmployeeData")
    public Object[][] addEmployeeData() throws Exception {
        return ExcelUtils.getExcelData("src/main/resources/Add_Employee_Test_Data.xlsx");
    }

    // =============================
    // TEST ADD EMPLOYEE
    // =============================
    @Test(dataProvider = "addEmployeeData")
    public void testAddEmployee(String tcId,
                                String firstName,
                                String middleName,
                                String lastName,
                                String employeeId,
                                String profilePicPath, // Có thể có hoặc không trong test hiện tại
                                String expectedResult,
                                String expectedMessage) throws InterruptedException {

        System.out.println("Running Test: " + tcId);

        // Bỏ qua dòng trống bị Excel tự thêm
        if (tcId == null || tcId.trim().isEmpty()) {
            throw new org.testng.SkipException("Skip dòng Excel trống");
        }

        // handle null strings
        firstName = (firstName == null) ? "" : firstName;
        middleName = (middleName == null) ? "" : middleName;
        lastName = (lastName == null) ? "" : lastName;
        employeeId = (employeeId == null) ? "" : employeeId;
        expectedResult = (expectedResult == null) ? "" : expectedResult;
        expectedMessage = (expectedMessage == null) ? "" : expectedMessage;

        AddEmployeePage addPage = new AddEmployeePage(driver);
        addPage.addEmployee(firstName, middleName, lastName, employeeId);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        
        String actualResult = "";
        String actualMessage = "";

        // Kiểm tra xem trang có chuyển hướng hoặc hiển thị lỗi không
        try {
            // Chuyển hướng sang trang viewPersonalDetails => thêm thành công
            wait.until(ExpectedConditions.urlContains("viewPersonalDetails"));
            actualResult = "PASS";
            actualMessage = "Successfully Saved";
        } catch (Exception e) {
            actualResult = "FAIL";
            
            // Tìm error message của trường required
            try {
                actualMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//span[contains(@class,'oxd-input-field-error-message')]")
                )).getText();
            } catch (Exception ex) {
                actualMessage = "error - no message found";
            }
        }

        // =============================
        // SO SÁNH
        // =============================
        // Fix: actualMessage thường ngắn hơn expectedMessage ("Required" vs "Required (First Name)")
        boolean isMatch = expectedResult.trim().equalsIgnoreCase(actualResult.trim()) &&
                          expectedMessage.toLowerCase().contains(actualMessage.toLowerCase());

        String status = isMatch ? "MATCHED" : "NOT MATCHED";

        System.out.println(tcId +
                " | Expected Result: " + expectedResult +
                " | Actual Result: " + actualResult +
                " | Expected Message: " + expectedMessage +
                " | Actual Message: " + actualMessage +
                " | Status: " + status);

        // =============================
        // GHI EXCEL
        // =============================
        ExcelWriter.writeRowDynamic(
                tcId, firstName, middleName, lastName, employeeId,
                expectedResult, expectedMessage, actualResult, actualMessage, status
        );

        // =============================
        // ASSERT (QUAN TRỌNG NHẤT)
        // =============================
        Assert.assertTrue(isMatch, "❌ Test FAILED: " + tcId);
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
        ExcelWriter.save("TestAddEmployee.xlsx");
        System.out.println("Xuất file TestAddEmployee.xlsx thành công!");
    }
}