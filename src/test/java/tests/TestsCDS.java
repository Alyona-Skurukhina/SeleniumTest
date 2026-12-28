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
import java.util.List;
import java.time.LocalDate;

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

    void prepareSchedule(String route, String stop, String date) {
        driver.get(URL);

        selectRoute(route);

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#id_StopSelect option[value='" + stop + "']")));

        new Select(driver.findElement(By.id("id_StopSelect"))).selectByValue(stop);

        WebElement dateField = driver.findElement(By.id("selected_date"));

        ((JavascriptExecutor) driver).executeScript("""
        arguments[0].value = arguments[1];
        arguments[0].dispatchEvent(new Event('change', {bubbles: true}));
        """, dateField, date);

        assertTrue(date.equals(dateField.getDomProperty("value")));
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

    @Test
    public void prognozTest() throws IOException {
        driver.get(URL);
        selectRoute("1046");

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#id_StopSelect option[value='2279']")));

        new Select(driver.findElement(By.id("id_StopSelect"))).selectByValue("2279");

        screenshot("prognoz_parameters");

        driver.findElement(By.id("id_buttonPrediction")).click();

        wait.until(ExpectedConditions.urlContains("prediction.php"));

        WebElement row = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("tr:has(td.minutes)")));

        screenshot("prognoz_result");

        List<WebElement> cells = row.findElements(By.tagName("td"));

        assertTrue(cells.size() >= 4);

        String time = cells.get(1).getText();
        String number = cells.get(3).getText();

        assertTrue(time.contains("мин."));
        assertTrue(!number.isBlank());

        System.out.println("Время ожидания: " + time);
        System.out.println("Номер автобуса: " + number);
    }

    @Test
    public void favoritesTest() throws IOException, InterruptedException {
        String[][] routes = {
                {"1009", "165", "ул. Андрея Упита"},
                {"1023", "648", "Школа №42"},
                {"1046", "2279", "Районный суд"}
        };

        String date = LocalDate.now().plusDays(1).toString();

        By favoriteLinks = By.cssSelector("#div_favorits a[href*='rasp.php']");

        for (int i = 0; i < routes.length; i++) {
            String route = routes[i][0];
            String stop = routes[i][1];
            String stopName = routes[i][2];

            prepareSchedule(route, stop, date);
            screenshot("schedule_parameters_" + route);

            driver.findElement(By.id("id_buttonRaspis")).click();

            wait.until(ExpectedConditions.urlContains("rasp.php"));

            assertTrue(driver.findElement(By.tagName("body")).getText().contains(stopName));
            screenshot("schedule_" + route);
            prepareSchedule(route, stop, date);

            wait.until(ExpectedConditions.elementToBeClickable(By.id("id_addRaspisToBookMarks_Btn"))).click();

            Thread.sleep(1000);
            wait.until(ExpectedConditions.numberOfElementsToBe(favoriteLinks, i + 1));

            screenshot("favorite_" + route);
        }

        List<WebElement> favorites = driver.findElements(favoriteLinks);

        assertTrue(favorites.size() == 3);

        for (String[] item : routes) {
            assertTrue(favorites.stream().anyMatch(link ->
                    link.getAttribute("href").contains("MarshSelect=" + item[0])
                            && link.getAttribute("href").contains("StopSelect=" + item[1])));
        }

        screenshot("favorites_result");
    }
}