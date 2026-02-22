package com.orangehrm.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.LoggerManager;

public class BaseClass {

	protected static Properties prop;
	//protected static WebDriver driver;
	//private static ActionDriver actionDriver;
	
	private static ThreadLocal <WebDriver> driver = new ThreadLocal<>();
	private static ThreadLocal <ActionDriver> actionDriver = new ThreadLocal<>();
	
	public static final Logger logger = LoggerManager.getLogger(BaseClass.class);

	@BeforeSuite
	public void loadConfig() throws IOException {
		// load the configuration file
		prop = new Properties();
		FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
		prop.load(fis);
		logger.info("config.properties file loaded");
		
		//start the Extent Report
		//ExtentManager.getReporter(); --->This has been implemented in TestListner
	}

	@BeforeMethod
	public synchronized void setup() throws IOException {
		System.out.println("Setting up driver for:" + this.getClass().getSimpleName());
		launchBrowser();
		configureBrowser();
		staticwait(2);
		logger.info("WebDriver Initialized and browser maximized");
		logger.trace("this is Trace messages");
		logger.error("this is error messages");
		logger.debug("This is debug messages");
		logger.fatal("This is fatal messages");
		logger.warn("This is warn messages");
		
		//Initialize the actiondriver only once
		/*if(actionDriver == null) {
			actionDriver = new ActionDriver(driver);
			logger.info("Actiondriver instance is created."+Thread.currentThread().getId());
		}*/
		
		//Initialize ActionDriver for the current Thread
		actionDriver.set(new ActionDriver(getDriver()));
		logger.info("ActionDriver iniatialized for thread: "+Thread.currentThread().getId());
	}
	
	/*
	 * Initialize the webdriver based on browser defined in Config.properties file
	 */
	private synchronized void launchBrowser() {

		String browser = prop.getProperty("browser");

		if (browser.equalsIgnoreCase("chrome")) {
			//driver = new ChromeDriver();
			driver.set(new ChromeDriver()); //New Changes as per Thread
			ExtentManager.registerDriver(getDriver());
			logger.info("ChromeDriver Instance is created");
		} else if (browser.equalsIgnoreCase("firefox")) {
			//driver = new FirefoxDriver();
			driver.set(new FirefoxDriver()); //New Changes as per Thread
			ExtentManager.registerDriver(getDriver());
			logger.info("FirefoxDriver Instance is created");
		} else if (browser.equalsIgnoreCase("edge")) {
			//driver = new EdgeDriver();
			driver.set(new EdgeDriver()); //New Changes as per Thread
			ExtentManager.registerDriver(getDriver());
			logger.info("EdgeDriver Instance is created");
		} else {

			throw new IllegalArgumentException("Browser not supported:" + browser);
		}
	}

	/*
	 * Configure rowser settings such as implicitwait, maximize the browser and
	 * navigate to the url
	 */

	private void configureBrowser() {
		// Implicit wait
		int implicitWait = Integer.parseInt(prop.getProperty("ImplicitWait"));
		getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

		// Maximize the driver
		getDriver().manage().window().maximize();

		// Navigate to url
		try {
			getDriver().get(prop.getProperty("url"));
		} catch (Exception e) {
			System.out.println("Failed to navigate to the url:" + e.getMessage());
		}
	}

	// closing the driver
	@AfterMethod
	public synchronized void tearDown() {
		if (getDriver() != null) {
			try {
				getDriver().quit();
			} catch (Exception e) {
				logger.info("Unable to quit the driver:" + e.getMessage());
			}
		}
		logger.info("WebDriver instance is closed");
		driver.remove();
		actionDriver.remove();
		//driver = null;
		//actionDriver = null;
		//ExtentManager.endTest();--->This has been implemented in TestListner
	}
	
	/*
	//Driver getter method
	public WebDriver getDriver() {
		return driver;
	}
	
	//Driver setter method
	public void setDriver(WebDriver driver) {
		this.driver=driver;
	}
	*/
	
	//Getter method for WebDriver
	public static WebDriver getDriver() {
		if(driver.get() == null) {
			System.out.println("webdriver is not initialized");
			throw new IllegalStateException("webdriver is not initialized");
		}
		return driver.get();
	}
	
	//Getter method for ActionDriver
	public static ActionDriver getActionDriver() {
		if(actionDriver.get() == null) {
			System.out.println("Actiondriver is not initialized");
			throw new IllegalStateException("Actiondriver is not initialized");
		}
		return actionDriver.get();
	}
	
	//getter method for prop
	public static Properties getProp() {
		return prop;
	}
	
	//static wait for pause
	public void staticwait(int seconds) {
		LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds));
		
	}
	
	//Google suggested to get Extent report
	@AfterSuite
	public void tearDownSuite() {
	    ExtentManager.getReporter().flush();
	}

	
}
