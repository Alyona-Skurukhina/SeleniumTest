package tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestsCDS {

    WebDriver driver;
    WebDriverWait wait;

    final String URL = "https://m.cdsvyatka.com/";

    @BeforeEach
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    public void quit() {
        driver.quit();
    }

    void screenshot(String name) throws IOException {
        Path folder = Path.of("screenshots", "cds");
        Files.createDirectories(folder);

        byte[] image = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.BYTES);

        Files.write(folder.resolve(name + ".png"), image);
    }

    @RegisterExtension
    TestExecutionExceptionHandler errorHandler = (context, error) -> {
        try {
            screenshot(context.getRequiredTestMethod().getName() + "_error");
        } catch (Exception e) {
            error.addSuppressed(e);
        }

        throw error;
    };

    void selectRoute(String route) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#id_CitySelect option[value='1']")));

        new Select(driver.findElement(By.id("id_CitySelect"))).selectByVisibleText("Киров");

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#id_MarshSelect option[value='" + route + "']")));

        new Select(driver.findElement(By.id("id_MarshSelect"))).selectByValue(route);
    }

    @Test
    public void mapTest() throws IOException, InterruptedException {
        driver.get(URL);

        selectRoute("1046");
        screenshot("map_parameters");

        driver.findElement(By.id("id_buttonMap")).click();
        wait.until(ExpectedConditions.urlContains("mobile_map.php"));

        WebDriverWait busWait = new WebDriverWait(driver, Duration.ofSeconds(40));

        WebElement marker = busWait.until(d ->
                (WebElement) ((JavascriptExecutor) d).executeScript("""
                    if (typeof gBusMarker_List === 'undefined'
                        || typeof map === 'undefined')
                        return null;

                    const bus = Object.values(gBusMarker_List)
                        .find(b => b.marker && map.hasLayer(b.marker));

                    return bus ? bus.marker._icon : null;
                    """));

        screenshot("route_map");

        marker.click();

        WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".leaflet-popup-content")));
        Thread.sleep(3000);
        screenshot("bus_information");

        String info = popup.getText();

        assertTrue(info.contains("Модель"));
        assertTrue(info.contains("Гос. номер"));
        assertTrue(info.contains("Скорость"));

        System.out.println(info);
    }
}