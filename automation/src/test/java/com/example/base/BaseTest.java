package com.example.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.function.Consumer;

public class BaseTest {
    protected WebDriver driver;
    protected ExtentReports extentReports;
    protected ExtentTest test;
    public static Consumer<String> reportLogger = message -> System.out.println("[TEST] " + message);

    @BeforeSuite
    public void setupSuite() {
        ensureReportSetup();
    }

    private void ensureReportSetup() {
        if (extentReports == null) {
            File reportDir = new File("test-output");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(new File(reportDir, "extent-report.html"));
            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
        }
    }

    protected void logStep(String message) {
        if (test != null) {
            test.info(message);
        }
        if (reportLogger != null) {
            reportLogger.accept(message);
        }
    }

    @BeforeMethod
    public void setupMethod(Method method) {
        ensureReportSetup();

        EdgeOptions options = new EdgeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");

        String edgeDriverPath = System.getenv("EDGEWEBDRIVER_PATH");
        if (edgeDriverPath != null && !edgeDriverPath.isBlank()) {
            System.setProperty("webdriver.edge.driver", edgeDriverPath);
        } else {
            try {
                WebDriverManager.edgedriver().setup();
            } catch (Exception e) {
                System.out.println("[WARN] WebDriverManager failed: " + e.getMessage());
                String defaultEdgeDriver = "C:\\Users\\pawan\\AppData\\Local\\Microsoft\\WinGet\\Packages\\Microsoft.EdgeDriver_Microsoft.Winget.Source_8wekyb3d8bbwe\\msedgedriver.exe";
                if (new File(defaultEdgeDriver).exists()) {
                    System.setProperty("webdriver.edge.driver", defaultEdgeDriver);
                } else {
                    throw new IllegalStateException("Could not resolve Edge driver. Set EDGEWEBDRIVER_PATH or install EdgeDriver.", e);
                }
            }
        }

        driver = new EdgeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        test = extentReports.createTest(method.getName());
        reportLogger = message -> {
            if (test != null) {
                test.info(message);
            }
            System.out.println("[TEST] " + message);
        };
        logStep("Starting test: " + method.getName());
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            test.fail(result.getThrowable());
            logStep("Test failed: " + result.getThrowable().getMessage());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test passed");
            logStep("Test passed successfully");
        } else {
            test.skip("Test skipped");
            logStep("Test skipped");
        }
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterSuite
    public void tearDownSuite() {
        extentReports.flush();
    }
}
