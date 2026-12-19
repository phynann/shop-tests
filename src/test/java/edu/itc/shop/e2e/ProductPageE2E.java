package edu.itc.shop.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class ProductPageE2E {

    @LocalServerPort
    int port;

    @Test
    void displaysProductDetailsAndIncrementsCartCounter() {
        String configuredUrl = System.getProperty("shop.url");
        String baseUrl = (configuredUrl != null && !configuredUrl.isBlank())
                ? configuredUrl.replaceAll("/+$", "")
                : "http://localhost:" + port;

        try (Playwright playwright = Playwright.create();
             Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true))) {
            Page page = browser.newPage();
            page.navigate(baseUrl + "/products/KB-01");

            assertThat(page.getByRole(AriaRole.HEADING,
                    new Page.GetByRoleOptions().setName("Mechanical Keyboard"))).isVisible();
            assertThat(page.getByTestId("price")).hasText("49,90 €");
            assertThat(page.getByTestId("cart-count")).hasText("0");

            page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Add to cart")).click();

            assertThat(page.getByTestId("cart-count")).hasText("1");
        }
    }
}
