package utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentReportManager {
    private static ExtentReports extent;

    public static ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(ConfigReader.get("report.path"));
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("API Automation Test Report");
            spark.config().setReportName("Hasil Eksekusi API - api.rizqifauzan.com");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Base URL", ConfigReader.get("base.url"));
            extent.setSystemInfo("HTTP Client", "OkHttp 4.12.0");
            extent.setSystemInfo("Framework", "JUnit 5");
        }
        return extent;
    }
}