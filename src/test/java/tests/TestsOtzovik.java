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

    void openGardenForm() throws IOException {
        driver.get(URL);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.partialLinkText("Написать отзыв"))).click();

        WebElement product = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("tproduct")));

        product.sendKeys("Ботанический сад Киров");

        WebElement garden = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.partialLinkText("Ботанический сад ВятГУ")));

        screenshot("garden_search");
        garden.click();
    }

    @Test
    public void incompleteReviewTest() throws IOException {
        openGardenForm();

        WebElement title = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("content_title")));

        title.sendKeys("Прогулка по ботаническому саду");

        screenshot("incomplete_review");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("previewbtn"))).click();

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(normalize-space(.), 'Обнаружены ошибки') and not(.//div[contains(normalize-space(.), 'Обнаружены ошибки')])]")));

        screenshot("review_validation");

        assertTrue(error.isDisplayed());
        System.out.println(error.getText());
    }

    @Test
    public void completeReviewTest() throws IOException {
        openGardenForm();

        String title = "Тестовый отзыв о ботаническом саде"; // заголовок

        String review = "Текст для проверки работы формы, привет от Алёны! Надо набрать 20 слов, поэтому добавлю ещё слов в этот небольшой текст";

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".rating[data-name='rating0'] svg[data-value='5']"))).click();

        driver.findElement(By.id("content_title")).sendKeys(title);

        WebElement body = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("#content_body_main .editor-content textarea.text_area_auto_height_ta")));

        body.click();
        body.sendKeys(review);

        assertTrue(body.getDomProperty("value").contains(review), "Текст отзыва не был введён");

        driver.findElement(By.name("content_pros")).sendKeys("Тестовое описание достоинств"); // достоинства
        driver.findElement(By.name("content_cons")).sendKeys("Тестовое описание недостатков"); // недостатки
        driver.findElement(By.cssSelector("label:has(input[name='recommend'][value='Y'])")).click(); // рекомендую другу

        screenshot("completed_form");

        driver.findElement(By.id("previewbtn")).click();

        WebElement preview = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("preview_review")));

        screenshot("review_preview");

        assertTrue(preview.getText().contains(title));
        assertTrue(preview.getText().contains(review));
    }

    @AfterEach
    public void quit() {
        driver.quit();
    }
}