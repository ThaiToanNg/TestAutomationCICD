package ueh.testcomponents;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class Retry implements IRetryAnalyzer {
    int count = 0;
    int retryCount = 1;
    @Override
    public boolean retry(ITestResult result) {
        if(count < retryCount) {
            count++;
            return true;
        }
        return false;
    }
}
