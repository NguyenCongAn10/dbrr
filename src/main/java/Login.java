import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;

public class Login {
    public static void main(String[] args) throws InterruptedException {

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();

        driver.get("https://opensource-demo.orangehrmlive.com/");

        Thread.sleep(3000);

        // nhập username
        driver.findElement(By.name("username")).sendKeys("Admin");

        // nhập password
        driver.findElement(By.name("password")).sendKeys("admin123");

        // click login
        driver.findElement(By.xpath("//button[@type='submit']")).click();

        Thread.sleep(5000);

      //  driver.quit();
    }
}