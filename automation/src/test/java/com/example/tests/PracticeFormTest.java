package com.example.tests;

import com.example.base.BaseTest;
import com.example.pages.PracticeFormPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class PracticeFormTest extends BaseTest {

    @Test(priority = 1)
    public void tc01_validatePracticeFormLoads() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        Assert.assertTrue(page.isFormLoaded(), "Practice form did not load correctly");
    }

    @Test(priority = 2)
    public void tc02_enterTextAndNumberFields() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.fillBasicInfo("Aman", "Sharma", "aman@example.com", "9876543210");
        Assert.assertEquals(driver.findElement(org.openqa.selenium.By.id("firstName")).getAttribute("value"), "Aman", "First name not entered correctly");
        Assert.assertEquals(driver.findElement(org.openqa.selenium.By.id("lastName")).getAttribute("value"), "Sharma", "Last name not entered correctly");
        Assert.assertEquals(driver.findElement(org.openqa.selenium.By.id("userNumber")).getAttribute("value"), "9876543210", "Mobile number not entered correctly");
    }

    @Test(priority = 3)
    public void tc03_selectDropdownAndSubject() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.fillSubjects("Maths");
        page.selectStateAndCity("NCR", "Delhi");
        Assert.assertEquals(page.getSelectedState(), "NCR", "Selected state did not match");
        Assert.assertEquals(page.getSelectedCity(), "Delhi", "Selected city did not match");
    }

    @Test(priority = 4)
    public void tc04_uploadImage() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.uploadPicture("src/test/resources/sample.png");
        Assert.assertTrue(page.isUploadSuccessful("sample.png"), "Uploaded file name is not present in upload control");
    }

    @Test(priority = 5)
    public void tc05_submitFormSuccessfully() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.fillBasicInfo("Aman", "Sharma", "aman@example.com", "9876543210");
        page.fillSubjects("Maths");
        page.selectHobbies();
        page.uploadPicture("src/test/resources/sample.png");
        page.fillAddress("123 Main Street, Delhi");
        page.selectStateAndCity("NCR", "Delhi");
        page.submit();
        Assert.assertTrue(page.isSubmittedSuccessfully(), "Form submission modal was not shown");
    }

    @Test(priority = 6)
    public void tc06_validateEmptyMandatoryFields() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.submit();
        Assert.assertFalse(page.isSubmittedSuccessfully(), "Form should not submit with empty mandatory fields");
    }

    @Test(priority = 7)
    public void tc07_validateInvalidEmailFormat() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.enterEmail("invalid-email");
        page.submit();
        Assert.assertFalse(page.isSubmittedSuccessfully(), "Form should not submit with invalid email");
    }

    @Test(priority = 8)
    public void tc08_validatePhoneNumberLength() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.enterPhone("12345");
        Assert.assertEquals(driver.findElement(org.openqa.selenium.By.id("userNumber")).getAttribute("value"), "12345", "Phone number input did not accept short value as expected");
    }

    @Test(priority = 9)
    public void tc09_validateCheckboxSelection() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.selectHobbies();
        Assert.assertTrue(page.isHobbySelected(), "Hobby checkbox was not selected after clicking it");
    }

    @Test(priority = 10)
    public void tc10_validateDatePickerInteraction() {
        PracticeFormPage page = new PracticeFormPage(driver);
        page.open();
        page.openDatePicker();
        Assert.assertTrue(page.isDatePickerOpen(), "Date picker did not open after clicking the date field");
    }
}
