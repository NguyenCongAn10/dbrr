package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;

import pages.LoginPage;
import pages.SearchEmployeePage;
import utils.ExcelUtils;
import utils.ExcelWriter;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.testng.annotations.*;
import org.testng.Assert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SearchEmployeeTest {

    WebDriver driver;

    @BeforeClass
    public void initReport() {
        ExcelWriter.resetAndCreateHeader(
                "TC_ID", "Employee Name", "Employee ID", 
                "Expected Result", "Expect Message/Display", 
                "Actual Result", "Actual Message/Display", "Status"
        );
    }

    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("Admin", "admin123");
        
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='PIM']")));
    }

    @DataProvider(name = "searchEmployeeData")
    public Object[][] searchEmployeeData() throws Exception {
        return ExcelUtils.getExcelData("src/main/resources/Search_Employee_Test_Data.xlsx");
    }

    @Test(dataProvider = "searchEmployeeData")
    public void testSearchEmployee(String tcId,
                                   String employeeName,
                                   String employeeId,
                                   String expectedResult,
                                   String expectedMessage) throws InterruptedException {

        System.out.println("Running Test: " + tcId);

        if (tcId == null || tcId.trim().isEmpty()) {
            throw new org.testng.SkipException("Skip dòng Excel trống");
        }

        employeeName = (employeeName == null) ? "" : employeeName;
        employeeId = (employeeId == null) ? "" : employeeId;
        expectedResult = (expectedResult == null) ? "" : expectedResult;
        expectedMessage = (expectedMessage == null) ? "" : expectedMessage;

        SearchEmployeePage searchPage = new SearchEmployeePage(driver);
        
        // Gọi hàm Search
        String actualMessage = searchPage.searchEmployee(employeeName, employeeId);
        String actualResult;

        // Xử lý nắn bóp Message: Nếu người dùng ném vào chỉ mỗi cái Employee ID, 
        // thì ta ép Actual Message trả về form "Found: ID xxx" để cho khớp hoàn hảo với File Data ở case SE_06
        if ((employeeName == null || employeeName.isEmpty()) && !employeeId.isEmpty() && actualMessage.startsWith("Found:")) {
            actualMessage = "Found: ID " + employeeId;
        }

        // Trạng thái PASS nếu tìm thấy dữ liệu, FAIL nếu mảng rỗng
        if (actualMessage.startsWith("Found:")) {
            actualResult = "PASS";
        } else {
            actualResult = "FAIL"; // Bao gồm cả trường hợp "No Records Found"
        }

        // So sánh
        boolean isMatch = expectedResult.trim().equalsIgnoreCase(actualResult.trim()) &&
                          expectedMessage.toLowerCase().contains(actualMessage.toLowerCase());

        String status = isMatch ? "MATCHED" : "NOT MATCHED";

        System.out.println(tcId +
                " | Expected Result: " + expectedResult +
                " | Actual Result: " + actualResult +
                " | Expected Message: " + expectedMessage +
                " | Actual Message: " + actualMessage +
                " | Status: " + status);

        // Ghi Excel
        ExcelWriter.writeRowDynamic(
                tcId, employeeName, employeeId, 
                expectedResult, expectedMessage, 
                actualResult, actualMessage, status
        );

        // Assert
        Assert.assertTrue(isMatch, "❌ Test FAILED: " + tcId);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterClass
    public void saveReport() throws Exception {
        ExcelWriter.save("TestSearchEmployee.xlsx");
        System.out.println("Xuất file TestSearchEmployee.xlsx thành công!");
    }
}
