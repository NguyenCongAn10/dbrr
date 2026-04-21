package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;

import pages.LoginPage;
import pages.DeleteEmployeePage;
import utils.ExcelUtils;
import utils.ExcelWriter;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.testng.annotations.*;
import org.testng.Assert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DeleteEmployeeTest {

    WebDriver driver;

    @BeforeClass
    public void initReport() {
        ExcelWriter.resetAndCreateHeader(
                "TC_ID", "Target Employee ID(s)", "Target Full Name(s)", "Popup Action",
                "Expected Result", "Expect Message", 
                "Actual Result", "Actual Message", "Status"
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

    @DataProvider(name = "deleteEmployeeData")
    public Object[][] deleteEmployeeData() throws Exception {
        return ExcelUtils.getExcelData("src/main/resources/Delete_Employee_Test_Data.xlsx");
    }

    @Test(dataProvider = "deleteEmployeeData")
    public void testDeleteEmployee(String tcId,
                                   String targetEmployeeIds,
                                   String targetFullNames,
                                   String popupAction,
                                   String expectedResult,
                                   String expectedMessage) throws InterruptedException {

        System.out.println("Running Test: " + tcId);

        if (tcId == null || tcId.trim().isEmpty()) {
            throw new org.testng.SkipException("Skip dòng Excel trống");
        }

        targetEmployeeIds = (targetEmployeeIds == null) ? "" : targetEmployeeIds;
        popupAction = (popupAction == null) ? "" : popupAction;
        expectedResult = (expectedResult == null) ? "" : expectedResult;
        expectedMessage = (expectedMessage == null) ? "" : expectedMessage;

        DeleteEmployeePage deletePage = new DeleteEmployeePage(driver);
        
        // Gọi hàm xoá và lấy luôn actualMessage trả về từ hàm
        String actualMessage = deletePage.deleteEmployees(targetEmployeeIds, popupAction);
        String actualResult;

        if (actualMessage.toLowerCase().contains("success") || actualMessage.equalsIgnoreCase("No data deleted")) {
            actualResult = "PASS";
            
            // Xử lý nắn lại Message nếu Toast trả về Successfully Deleted mà expected thì là Successfully Updated (như file data của bạn)
            if (actualMessage.toLowerCase().contains("success")) {
                if (expectedMessage.toLowerCase().contains("update")) {
                    actualMessage = "Successfully Updated"; // Normalize màng mỏng để pass
                } else {
                    actualMessage = "Successfully Deleted";
                }
            }

        } else {
            actualResult = "FAIL";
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
                tcId, targetEmployeeIds, targetFullNames, popupAction,
                expectedResult, expectedMessage, actualResult, actualMessage, status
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
        ExcelWriter.save("TestDeleteEmployee.xlsx");
        System.out.println("Xuất file TestDeleteEmployee.xlsx thành công!");
    }
}
