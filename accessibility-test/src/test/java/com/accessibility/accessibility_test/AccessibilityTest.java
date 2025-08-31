package com.accessibility.accessibility_test;

import com.deque.axe.AXE;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.*;

import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class AccessibilityTest {

    private WebDriver driver;

    String USERNAME = "manisai50369"; 
    String ACCESS_KEY = "LT_bReXG3LGfIC7mhNuryxrpqrEq3AVAUMsFy663rdMlblcgRz"; 
    String GRID_URL = "https://" + USERNAME + ":" + ACCESS_KEY + "@hub.lambdatest.com/wd/hub";
    private URL axeScriptUrl;

    @BeforeClass
    public void setUp() throws Exception {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("browserName", "Chrome");
        capabilities.setCapability("browserVersion", "129.0");
        capabilities.setCapability("platformName", "Windows 10");

        Map<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("build", "LambdaTest Accessibility Suite");
        ltOptions.put("name", "Accessibility Tests");
        ltOptions.put("selenium_version", "4.0.0");

        ltOptions.put("accessibility", true);
        capabilities.setCapability("LT:Options", ltOptions);

        driver = new RemoteWebDriver(new URL(GRID_URL), capabilities);
        axeScriptUrl = AccessibilityTest.class.getResource("/axe.min.js");
        if (axeScriptUrl == null) {
            throw new RuntimeException("axe.min.js not found in resources.");
        }
    }

    @Test(priority = 1)
    public void testHomepageAccessibility() {
        driver.get("https://ecommerce-playground.lambdatest.io/");
        runAxeAudit("Homepage");
    }

    @Test(priority = 2)
    public void testLoginPageAccessibility() {
        driver.get("https://ecommerce-playground.lambdatest.io/index.php?route=account/login");
        runAxeAudit("LoginPage");
    }

    @Test(priority = 3)
    public void testProductPageAccessibility() {
        driver.get("https://ecommerce-playground.lambdatest.io/index.php?route=product/product&product_id=40");
        runAxeAudit("ProductPage");
    }

    private void runAxeAudit(String pageName) {
        System.out.println("\n🔍 Auditing: " + pageName);

        JSONObject responseJSON = new AXE.Builder(driver, axeScriptUrl)
                .options("{ runOnly: { type: 'tag', values: ['wcag2aa', 'best-practice', 'needs-review'] } }")
                .analyze();

        JSONArray violations = responseJSON.getJSONArray("violations");

        if (violations.length() == 0) {
            System.out.println("✅ No accessibility issues on " + pageName);
        } else {
            System.out.println("❌ " + violations.length() + " accessibility issues found on " + pageName);
            AXE.writeResults(pageName + "-accessibility-report", responseJSON);

            for (int i = 0; i < violations.length(); i++) {
                JSONObject issue = violations.getJSONObject(i);
                System.out.println("▶ " + issue.getString("help"));
                System.out.println("   Impact: " + issue.getString("impact"));
                System.out.println("   Tags: " + issue.getJSONArray("tags"));
                System.out.println("   Description: " + issue.getString("description"));
                System.out.println();
            }
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
