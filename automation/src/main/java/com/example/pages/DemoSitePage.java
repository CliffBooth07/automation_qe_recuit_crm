package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class DemoSitePage {
    private final WebDriver driver;

    private final By firstNameInput = By.name("firstname");
    private final By lastNameInput = By.name("lastname");
    private final By ageInput = By.name("age");
    private final By countryDropdown = By.name("country");
    private final By skillsMultiSelect = By.name("skills");
    private final By fileUploadInput = By.name("upload");
    private final By downloadButton = By.id("downloadButton");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By checkbox = By.cssSelector("input[type='checkbox']");
    private final By successMessage = By.id("successMessage");

    public DemoSitePage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get("https://www.selenium.dev/selenium/webdriver/");
    }

    public void enterTextFields(String firstName, String lastName, String age) {
        driver.findElement(firstNameInput).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(ageInput).sendKeys(age);
    }

    public void selectCountry(String value) {
        Select select = new Select(driver.findElement(countryDropdown));
        select.selectByVisibleText(value);
    }

    public void selectSkills(List<String> values) {
        Select select = new Select(driver.findElement(skillsMultiSelect));
        for (String value : values) {
            select.selectByVisibleText(value);
        }
    }

    public void uploadFile(String filePath) {
        driver.findElement(fileUploadInput).sendKeys(filePath);
    }

    public void clickDownload() {
        driver.findElement(downloadButton).click();
    }

    public void clickSubmit() {
        driver.findElement(submitButton).click();
    }

    public void toggleCheckbox() {
        driver.findElement(checkbox).click();
    }

    public boolean isSuccessMessageDisplayed() {
        return driver.findElement(successMessage).isDisplayed();
    }

    public boolean isCheckboxSelected() {
        return driver.findElement(checkbox).isSelected();
    }
}
