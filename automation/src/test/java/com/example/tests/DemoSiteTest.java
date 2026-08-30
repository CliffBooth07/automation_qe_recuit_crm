package com.example.tests;

import com.example.base.BaseTest;
import com.example.pages.DemoSitePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;

public class DemoSiteTest extends BaseTest {

    @Test
    public void shouldFillFormAndSubmit() {
        DemoSitePage page = new DemoSitePage(driver);
        page.open();
        page.enterTextFields("Aman", "Sharma", "30");
        page.selectCountry("India");
        page.selectSkills(Arrays.asList("Java", "Selenium"));
        page.toggleCheckbox();
        page.clickSubmit();
        Assert.assertTrue(page.isCheckboxSelected());
    }

    @Test
    public void shouldHandleFileUpload() {
        DemoSitePage page = new DemoSitePage(driver);
        page.open();
        page.uploadFile("src/test/resources/sample.txt");
        Assert.assertTrue(driver.findElement(By.name("upload")).isDisplayed());
    }

    @Test
    public void shouldHandleDropdownSelection() {
        DemoSitePage page = new DemoSitePage(driver);
        page.open();
        page.selectCountry("United States");
        WebElement dropdown = driver.findElement(By.name("country"));
        Assert.assertEquals(dropdown.getAttribute("value"), "United States");
    }

    @Test
    public void shouldToggleCheckbox() {
        DemoSitePage page = new DemoSitePage(driver);
        page.open();
        page.toggleCheckbox();
        Assert.assertTrue(page.isCheckboxSelected());
    }

    @Test
    public void shouldClickDownloadButton() {
        DemoSitePage page = new DemoSitePage(driver);
        page.open();
        page.clickDownload();
        Assert.assertTrue(driver.findElement(By.id("downloadButton")).isDisplayed());
    }
}
