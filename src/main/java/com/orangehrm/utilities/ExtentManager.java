package com.orangehrm.utilities;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {

	private static ExtentReports extent;
	private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
	private static Map<Long, WebDriver> driverMap = new HashMap<>();

	// Initialize the Extent Report
	/*public synchronized static ExtentReports getReporter() {
		if (extent == null) {
			String reportPath = System.getProperty("user.dir" + "/src/test/resources/ExtentReport/ExtentReport.html");
			ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
			spark.config().setReportName("Automation Test Report");
			spark.config().setDocumentTitle("OrangeHRM Report");
			spark.config().setTheme(Theme.DARK);

			extent = new ExtentReports();
			extent.attachReporter(spark);
			// Adding system infrmation
			extent.setSystemInfo("Operating system", System.getProperty("os.name"));
			extent.setSystemInfo("Java Version", System.getProperty("java.version"));
			extent.setSystemInfo("User Name", System.getProperty("user.name"));

		}
		return extent;

	}*/
	
	//Chatgpt suggested
	public synchronized static ExtentReports getReporter() {

	    if (extent == null) {

	        String reportPath = System.getProperty("user.dir")
	                + "/src/test/resources/ExtentReport/ExtentReport.html";

	        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);

	        spark.config().setReportName("Automation Test Report");
	        spark.config().setDocumentTitle("OrangeHRM Report");
	        spark.config().setTheme(Theme.DARK);

	        extent = new ExtentReports();
	        extent.attachReporter(spark);

	        extent.setSystemInfo("Operating System", System.getProperty("os.name"));
	        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
	        extent.setSystemInfo("User Name", System.getProperty("user.name"));
	    }

	    return extent;
	}

	// My script start the Test
	public synchronized static ExtentTest startTest(String testName) {
		ExtentTest extentTest = getReporter().createTest(testName);
		test.set(extentTest);
		return extentTest;
	}
	
	//End a Test
	public synchronized static void endTest() {
		getReporter().flush();
	}
	
	//Get current Thread's test
	public synchronized static ExtentTest getTest() {
		return test.get();
	}
	
	//Method to get the name of the current test
	public static String getTestName() {
		ExtentTest currentTest = getTest();
		if(currentTest!=null) {
			return currentTest.getModel().getName();
		}
		else {
			return "No test is currently active for this thread";
		}
	}
	
	//Log a step
	public static void logStep(String logMessage) {
		getTest().info("logMessage");
	}
	
	//log a step validation with screenshot
	public static void logStepWithScreenshot(WebDriver driver, String logMessage,String screenShotMessage) {
		getTest().pass(logMessage);
		//screenshot method
		attachScreenshot(driver,screenShotMessage);
	}
	
	//Log a failure
	public static void logFailure(WebDriver driver, String logMessage,String screenShotMessage) {
		String colorMessage = String.format("<span style='color:red;'>%s</span>", logMessage);
		getTest().fail(colorMessage);
		//screenshot method
		attachScreenshot(driver,screenShotMessage);
		
	}
	
	//Log a skip
	public static void logSkip(String logMessage) {
		String colorMessage = String.format("<span style='color:orange;'>%s</span>", logMessage);
		getTest().skip(colorMessage);
		
	}
	
	//Take a screenshot with date and time in the file
/*
	public synchronized static String takeScreenShot(WebDriver driver, String screenshotName) {
		TakesScreenshot ts = (TakesScreenshot) driver;
		File src = ts.getScreenshotAs(OutputType.FILE);
		//Format date and time for file name
		String timestamp= new SimpleDateFormat("yyyy-mm-dd_HH-mm-ss").format(new Date());
		
		//saving the screenshot to a file
		String destpath = System.getProperty("user.dir" + "/src/test/resources/screenshots/"+screenshotName+"_"+timestamp+".png");
	
		File finalPath = new File(destpath);
		try {
			FileUtils.copyFile(src, finalPath);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//convert screenshot to Base64 for embeding in the Report
		String base64Format = "convertToBase64(src)";
		return base64Format;
		
	}*/
	
	//google suggested script
	public static String takeScreenShot(WebDriver driver, String screenshotName) {

	    String screenshotDir = System.getProperty("user.dir") + "/src/test/resources/screenshots/";

	    // Create directory if not exists
	    File dir = new File(screenshotDir);
	    if (!dir.exists()) {
	        dir.mkdirs();
	    }

	    String timestamp = String.valueOf(System.currentTimeMillis());

	    String destinationPath = screenshotDir
	            + screenshotName + "_" + timestamp + ".png";

	    try {
	        TakesScreenshot ts = (TakesScreenshot) driver;
	        File source = ts.getScreenshotAs(OutputType.FILE);
	        File destination = new File(destinationPath);
	        FileUtils.copyFile(source, destination);
	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return destinationPath;
	}

	
	//Convert screenshot to Base64 format
	public static String convertToBase64(File screenShotFile) {
		String base64Format="";
		//Read the file content into a byte array
		try {
			byte[]	fileContent = FileUtils.readFileToByteArray(screenShotFile);
			//convert the byte array to Base64 String
			base64Format = Base64.getEncoder().encodeToString(fileContent);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return base64Format;
	}
	
	//Attach Screenshot to report using Base64
	public synchronized static void attachScreenshot(WebDriver driver, String message) {
		try {
			String screenshotBase64 = takeScreenShot(driver,getTestName());
			getTest().info(message,com.aventstack.extentreports.MediaEntityBuilder.createScreenCaptureFromBase64String(screenshotBase64).build());
		} catch (Exception e) {
			getTest().fail("Failed to attach screenshot"+message);
			e.printStackTrace();
		}	
	}
	
	
	
	// Register WebDriver for current thread
	public static void registerDriver(WebDriver driver) {
		driverMap.put(Thread.currentThread().getId(), driver);

	}

}
