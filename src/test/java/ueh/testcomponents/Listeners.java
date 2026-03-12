package ueh.testcomponents;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import ueh.resources.ExtentReport;

import java.io.IOException;
import java.lang.reflect.Field;

public class Listeners extends BaseTest implements ITestListener {
    ExtentTest test; //hold the entry of the report
    ExtentReports extent = ExtentReport.getExtentReport();
    ThreadLocal<ExtentTest> threadTest = new ThreadLocal<>(); //Thread safe mechanism
    @Override
    public void onTestStart(ITestResult result) {
        test = extent.createTest(result.getMethod().getMethodName());
        threadTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        //Log passed
        threadTest.get().log(Status.PASS,"Test case passed!");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        //Log failed
        threadTest.get().fail(result.getThrowable().getMessage());

        //Get the driver of the test:
        Object testInstance = result.getInstance();
        WebDriver driver = null;
        try {
            Field field = BaseTest.class.getDeclaredField("driver");
            field.setAccessible(true);
            driver = (WebDriver) field.get(testInstance);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new RuntimeException(e);
        }

        //Take screenshot
        String screenshotPath;
        try {
            screenshotPath = takeScreenshot(result.getMethod().getMethodName(), driver);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Attach screenshot to the report
        threadTest.get().addScreenCaptureFromPath(screenshotPath);
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }
}
