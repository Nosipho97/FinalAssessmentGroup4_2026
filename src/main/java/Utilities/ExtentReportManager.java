package Utilities;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ExtentReportManager {

    private static ExtentReports extent;
    public static String runDate;

    public static ExtentReports getInstance() {

        if (extent == null) {

            runDate = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
            );

            String reportPath = "target/ExtentReport_" + runDate + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);

            spark.config().setDocumentTitle("Ndosi Final Assessment");
            spark.config().setReportName("Group 4 - Final Assessment");

            extent = new ExtentReports();
            extent.attachReporter(spark);

            extent.setSystemInfo("Website", "Ndosi Practice Website");
            extent.setSystemInfo("Tool", "Selenium + Java + Chrome");
            extent.setSystemInfo("Group", "Do Not Use");
            extent.setSystemInfo("Tester", "Nosipho");
            extent.setSystemInfo("Run Date", runDate);
        }

        return extent;
    }
}
