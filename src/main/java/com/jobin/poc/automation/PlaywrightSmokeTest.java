package com.jobin.poc.automation;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public class PlaywrightSmokeTest {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
            Page page = browser.newPage();
            page.navigate("https://aarpn.com/index.php/dummy-application-form/");
            System.out.println("Title: " + page.title());
            browser.close();
            System.out.println("Smoke test passed!");
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}