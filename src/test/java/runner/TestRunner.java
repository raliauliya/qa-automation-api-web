package runner;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import tests.ApiAutomationTest;

@Suite
@SelectClasses({
        ApiAutomationTest.class
})
public class TestRunner {
}