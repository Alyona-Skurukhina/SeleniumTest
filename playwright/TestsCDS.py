from pathlib import Path
import re
from time import sleep

from playwright.sync_api import Page, expect

URL = "https://m.cdsvyatka.com/"
SCREENSHOTS = Path("screenshots/playwright")


def screenshot(page, name):
    SCREENSHOTS.mkdir(parents=True, exist_ok=True)
    page.screenshot(path=SCREENSHOTS / f"{name}.png")


def select_route(page, route):
    page.locator("#id_CitySelect").select_option(label="Киров")
    page.locator("#id_MarshSelect").select_option(value=route)

def test_map(page: Page):
    page.goto(URL)

    select_route(page, "1001")
    page.locator("#id_enable_busstop").uncheck() # остановки мешаются при клике на автобус
    screenshot(page, "map_parameters")

    page.locator("#id_buttonMap").click()

    expect(page).to_have_url(re.compile(r"mobile_map\.php"))

    marker = page.wait_for_function("""
        () => {
            if (typeof gBusMarker_List === 'undefined'
                || typeof map === 'undefined')
                return null;

            const bus = Object.values(gBusMarker_List)
                .find(b => b.marker && map.hasLayer(b.marker));

            return bus ? bus.marker._icon : null;
        }
    """, timeout=40000).as_element()

    screenshot(page, "route_map")

    marker.click(force=True)

    popup = page.locator(".leaflet-popup-content")

    expect(popup).to_be_visible()
    expect(popup).to_contain_text("Модель")
    expect(popup).to_contain_text("Гос. номер")
    expect(popup).to_contain_text("Скорость")

    sleep(3)
    screenshot(page, "bus_information")

    print(popup.inner_text())

def test_prognoz(page: Page):
        page.goto(URL)

        select_route(page, "2046")

        page.locator("#id_StopSelect").select_option(value="127")

        screenshot(page, "prognoz_parameters")

        page.locator("#id_buttonPrediction").click()

        expect(page).to_have_url(re.compile(r"prediction\.php"))

        row = page.locator("//tr[td[2][contains(normalize-space(.), 'мин.')]]").first

        expect(row).to_be_visible()

        cells = row.locator("td")

        assert cells.count() >= 4

        time = cells.nth(1).inner_text()
        number = cells.nth(3).inner_text()

        screenshot(page, "prognoz_result")

        assert "мин." in time
        assert number.strip()

        print("Время ожидания:", time)
        print("Гос. номер автобуса:", number)