package com.example.pages;

import com.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class PracticeFormPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Consumer<String> logger;

    private final By firstName = By.id("firstName");
    private final By lastName = By.id("lastName");
    private final By email = By.id("userEmail");
    private final By genderMale = By.cssSelector("label[for='gender-radio-1']");
    private final By mobile = By.id("userNumber");
    private final By dateOfBirthInput = By.id("dateOfBirthInput");
    private final By subjectInput = By.id("subjectsInput");
    private final By hobbySports = By.cssSelector("label[for='hobbies-checkbox-1']");
    private final By uploadPicture = By.id("uploadPicture");
    private final By currentAddress = By.id("currentAddress");
    private final By stateDropdown = By.id("state");
    private final By cityDropdown = By.id("city");
    private final By reactSelectInput = By.xpath("//div[contains(@id,'react-select-')]/descendant::input");
    private final By hobbySportsInput = By.id("hobbies-checkbox-1");
    private final By selectedStateValue = By.xpath("//div[@id='state']//div[contains(@class,'singleValue')]");
    private final By selectedCityValue = By.xpath("//div[@id='city']//div[contains(@class,'singleValue')]");
    private final By datePickerContainer = By.cssSelector(".react-datepicker__month-container");
    private final By submitButton = By.id("submit");
    private final By modalTitle = By.id("example-modal-sizes-title-lg");

    public PracticeFormPage(WebDriver driver) {
        this(driver, null);
    }

    public PracticeFormPage(WebDriver driver, Consumer<String> logger) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.logger = logger != null ? logger : message -> {
            if (BaseTest.reportLogger != null) {
                BaseTest.reportLogger.accept(message);
            }
        };
    }

    private void log(String message) {
        logger.accept(message);
    }

    private void tsLog(String message) {
        String ts = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logger.accept(ts + " - " + message);
    }

    private WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    private void clickWithJs(By locator) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement element = waitForClickable(locator);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", element);
                return;
            } catch (Exception ex) {
                if (attempt == 3) {
                    throw ex;
                }
                log("Retrying click for " + locator + " after transient issue");
            }
        }
    }

    private void clickWithJs(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", element);
    }

    public void open() {
        log("Opening DemoQA Practice Form");
        driver.get("https://demoqa.com/automation-practice-form");
        wait.until(ExpectedConditions.urlContains("automation-practice-form"));
        waitForVisible(firstName);
        waitForVisible(lastName);
        waitForVisible(submitButton);
        wait.until(ExpectedConditions.elementToBeClickable(submitButton));
        log("Practice form is ready for interaction");
    }

    public boolean isFormLoaded() {
        boolean isLoaded = waitForVisible(firstName).isDisplayed() && waitForVisible(lastName).isDisplayed();
        log("Form loaded check: " + isLoaded);
        return isLoaded;
    }

    public void fillBasicInfo(String first, String last, String mail, String phone) {
        log("Filling basic information");
        waitForVisible(firstName).sendKeys(first);
        waitForVisible(lastName).sendKeys(last);
        waitForVisible(email).sendKeys(mail);
        clickWithJs(genderMale);
        waitForVisible(mobile).sendKeys(phone);
    }

    public void fillSubjects(String subject) {
        tsLog("Selecting subject: " + subject);
        WebElement input = waitForVisible(subjectInput);
        input.clear();
        input.sendKeys(subject);
        input.sendKeys(Keys.ENTER);
        try {
            Thread.sleep(250);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        tsLog("Subject entry attempted: " + subject);
    }

    public void selectHobbies() {
        tsLog("Selecting hobbies checkbox");
        clickWithJs(hobbySports);
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        try {
            if (isHobbySelected()) {
                tsLog("Hobbies selected successfully");
            } else {
                tsLog("Hobbies not selected after click");
            }
        } catch (Exception e) {
            tsLog("Hobbies selection check failed: " + e.getMessage());
        }
    }

    public void uploadPicture(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("Image file not found: " + filePath);
        }
        tsLog("Uploading image: " + file.getName());
        waitForVisible(uploadPicture).sendKeys(file.getAbsolutePath());
        try {
            Thread.sleep(250);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        try {
            if (isUploadSuccessful(file.getName())) {
                tsLog("Image uploaded successfully: " + file.getName());
            } else {
                tsLog("Image upload verification failed for: " + file.getName());
            }
        } catch (Exception e) {
            tsLog("Upload check error: " + e.getMessage());
        }
    }

    public void fillAddress(String address) {
        log("Entering address");
        waitForVisible(currentAddress).sendKeys(address);
    }

    public void selectStateAndCity(String state, String city) {
        tsLog("Selecting state and city: " + state + ", " + city);
        selectReactDropdownWithFallback(stateDropdown, state, selectedStateValue);
        selectReactDropdownWithFallback(cityDropdown, city, selectedCityValue);
    }

    private void selectReactDropdownWithFallback(By dropdown, String value, By selectedLocator) {
        clickWithJs(dropdown);
        WebElement activeInput;
        try {
            activeInput = wait.until(ExpectedConditions.elementToBeClickable(reactSelectInput));
        } catch (Exception e) {
            By altInput = dropdown.equals(stateDropdown)
                    ? By.xpath("//div[text()='Select State']/following-sibling::div//input")
                    : By.xpath("//div[text()='Select City']/following-sibling::div//input");
            try {
                activeInput = wait.until(ExpectedConditions.elementToBeClickable(altInput));
                clickWithJs(activeInput);
            } catch (Exception ignored) {
                activeInput = wait.until(ExpectedConditions.elementToBeClickable(reactSelectInput));
            }
        }
        activeInput.clear();
        activeInput.sendKeys(value);

        By optionLocator = By.xpath("//div[contains(@id,'react-select') and contains(normalize-space(.), '" + value + "')]");
        boolean selected = false;
        int attempts = 0;
        while (!selected && attempts < 5) {
            attempts++;
            try {
                WebElement option = wait.until(ExpectedConditions.presenceOfElementLocated(optionLocator));
                try {
                    clickWithJs(option);
                } catch (Exception clickEx) {
                    try {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    } catch (Exception jsEx) {
                        tsLog("JS click also failed for option '" + value + "': " + jsEx.getMessage());
                    }
                }
                try {
                    Thread.sleep(300);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                if (!driver.findElements(selectedLocator).isEmpty() && driver.findElement(selectedLocator).getText().contains(value)) {
                    selected = true;
                    break;
                }
            } catch (Exception ignored) {
                try {
                    Thread.sleep(400);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        if (!selected) {
            tsLog("Dropdown option click failed for '" + value + "' after " + attempts + " attempts, using ENTER fallback");
            activeInput.sendKeys(Keys.ENTER);
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(selectedLocator));
                wait.until(driver -> driver.findElement(selectedLocator).getText().contains(value));
                tsLog("Dropdown value selected via ENTER fallback: " + value);
            } catch (Exception ignore) {
                tsLog("Selected value did not appear for '" + value + "' after ENTER fallback");
            }
        } else {
            tsLog("Dropdown value selected: '" + value + "' after " + attempts + " attempts");
        }
    }

    public void enterEmail(String mail) {
        log("Entering email: " + mail);
        WebElement emailField = waitForVisible(email);
        emailField.clear();
        emailField.sendKeys(mail);
    }

    public void enterPhone(String phone) {
        log("Entering phone number: " + phone);
        WebElement phoneField = waitForVisible(mobile);
        phoneField.clear();
        phoneField.sendKeys(phone);
    }

    public void openDatePicker() {
        log("Opening date picker");
        clickWithJs(dateOfBirthInput);
    }

    public void submit() {
        log("Submitting the form");
        clickWithJs(submitButton);
    }

    public boolean isSubmittedSuccessfully() {
        try {
            boolean isVisible = wait.until(ExpectedConditions.visibilityOfElementLocated(modalTitle)).isDisplayed();
            log("Submission modal visibility check: " + isVisible);
            return isVisible;
        } catch (Exception e) {
            log("Submission modal was not shown");
            return false;
        }
    }

    public boolean isHobbySelected() {
        return driver.findElement(hobbySportsInput).isSelected();
    }

    public boolean isUploadSuccessful(String fileName) {
        String uploadedValue = waitForVisible(uploadPicture).getAttribute("value");
        return uploadedValue != null && uploadedValue.contains(fileName);
    }

    public String getSelectedState() {
        waitForVisible(selectedStateValue);
        return driver.findElement(selectedStateValue).getText();
    }

    public String getSelectedCity() {
        waitForVisible(selectedCityValue);
        return driver.findElement(selectedCityValue).getText();
    }

    public boolean isDatePickerOpen() {
        return !driver.findElements(datePickerContainer).isEmpty() && driver.findElement(datePickerContainer).isDisplayed();
    }
}
