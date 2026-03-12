package ueh.cucumber;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(features = "src/test/java/ueh/cucumber", glue = "ueh.stepdefinition",
monochrome = true, plugin = {"html:target/cucumber.html"}, tags = "@Negative")
public class TestNGTestRunner extends AbstractTestNGCucumberTests {

}
