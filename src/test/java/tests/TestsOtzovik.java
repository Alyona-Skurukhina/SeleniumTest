package tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestsOtzovik {

    WebDriver driver;
    final String URL = "https://otzovik.com/";
    WebDriverWait wait;

    @BeforeEach
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    void screenshot(String name) throws IOException {
        Path folder = Path.of("screenshots", "otzovik");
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

    @Test
    public void titleTest() throws IOException {
        driver.get(URL);
        screenshot("main_page");

        assertTrue(driver.getTitle().contains("Отзовик"));
    }

    @Test
    public void searchMetroTest() throws IOException {
        driver.get(URL);

        WebElement search = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("header-search-input")));

        search.sendKeys("яндекс");

        WebElement result = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.linkText("Yandex Metro - программа для Android")));

        screenshot("search_results");
        result.click();

        WebElement heading = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("h1.product-name")));

        assertTrue(heading.getText().contains("Yandex Metro"));

        WebElement reviews = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("span.votes")));

        screenshot("metro_reviews");

        String count = reviews.getText().replaceAll("[^0-9]", "");

        assertTrue(!count.isEmpty());
        assertTrue(Integer.parseInt(count) > 0);

        System.out.println("Количество отзывов: " + count);
    }

    @AfterEach
    public void quit() {
        driver.quit();
    }
}