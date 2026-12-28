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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestsOtzovik {

    WebDriver driver;
    final String URL = "https://otzovik.com/";

    @BeforeEach
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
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

        assertTrue(driver.getTitle().contains("Неверный заголовок"));
    }

    @AfterEach
    public void quit() {
        driver.quit();
    }
}