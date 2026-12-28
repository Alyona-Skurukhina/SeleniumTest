package tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestsOtzovik {

    WebDriver driver;
    final String URL = "https://otzovik.com/";

    @BeforeEach
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @Test
    public void titleTest() {
        driver.get(URL);
        assertTrue(driver.getTitle().contains("Отзовик"));
    }

    @AfterEach
    public void quit() {
        driver.quit();
    }
}