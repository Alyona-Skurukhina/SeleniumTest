package tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestsVyatsu {

    WebDriver driver;
    WebDriverWait wait;

    final String URL = "https://old.vyatsu.ru/";

    @BeforeEach
    public void setup() {
        ChromeDriver chrome = new ChromeDriver();

        driver = chrome;
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    public void quit() {
        driver.quit();
    }

    void screenshot(String name) throws IOException {
        Path folder = Path.of("screenshots", "vyatsu");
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

    String subscribe(String email, String name) throws IOException {
        driver.get(URL);

        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[normalize-space(.)='Студенту']"))).click();

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(By.id("email-input")));
        input.sendKeys(email);

        screenshot(name + "_input");

        input.sendKeys(Keys.ENTER);

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        String message = alert.getText().strip();
        alert.accept();

        System.out.println(message);

        return message;
    }

    @Test
    public void titleTest() throws IOException {
        driver.get(URL);

        screenshot("main_page");

        assertEquals("Официальный сайт ВятГУ", driver.getTitle());
    }

    @Test
    public void standardsTest() throws IOException {
        driver.get(URL);

        WebElement menu = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#jsddm > li:first-child")));

        new Actions(driver).moveToElement(menu).perform();

        WebElement standards = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id='jsddm']/li[1]//a[contains(normalize-space(.), 'Образовательные стандарты')]")));

        screenshot("education_menu");

        standards.click();

        wait.until(ExpectedConditions.titleContains("Образовательные стандарты и требования"));

        screenshot("education_standards");

        assertTrue(driver.findElement(By.tagName("body"))
                .getText().contains("Федеральные государственные образовательные стандарты"));
    }

    @Test
    public void searchTest() throws IOException {
        driver.get(URL);

        WebElement search = wait.until(ExpectedConditions.elementToBeClickable(By.name("query")));

        search.sendKeys("отпуск");

        screenshot("search_input");

        search.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(., 'Результаты поиска')]")));

        List<WebElement> results = wait.until(
                ExpectedConditions.numberOfElementsToBeMoreThan(
                        By.xpath("//h3[contains(., 'Результаты поиска')]/following-sibling::div//a"),
                        0));

        screenshot("search_results");

        assertFalse(results.isEmpty());

        System.out.println("Найдено результатов: " + results.size());
    }

    @Test
    public void validEmailTest() throws IOException {
        String email = "12345678@123.ru";

        assertNotNull(email, "Укажите тестовый адрес электронной почты");

        String message = subscribe(email, "valid_email");

        assertTrue(
                message.equals("Ваш адрес e-mail \"" + email
                        + "\" успешно добавлен в список рассылки новостей")
                        || message.equals("Указанный e-mail уже находится в базе данных")
        );
    }

    @Test
    public void invalidEmailTest() throws IOException {
        String message = subscribe("12345678", "invalid_email");

        assertEquals("Неправильно введен e-mail", message);
    }
}