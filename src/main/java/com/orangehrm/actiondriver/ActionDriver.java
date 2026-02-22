package com.orangehrm.actiondriver;

import java.time.Duration;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.orangehrm.base.BaseClass;
import com.orangehrm.utilities.ExtentManager;

public class ActionDriver {

	private WebDriver driver;
	private WebDriverWait wait;
	public static final Logger logger = BaseClass.logger;

	public ActionDriver(WebDriver driver) {
		this.driver = driver;
		int explicitWait = Integer.parseInt(BaseClass.getProp().getProperty("explicitwait"));
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
	}

	// method to click an element
	public void click(By by) {
		String elementDescription = getElementDescription(by);
		try {
			applyBorder(by, "green");
			waitforElementToBeClickable(by);
			driver.findElement(by).click();
			ExtentManager.logStep("Clicked an element"+elementDescription);
			logger.info("clicked an element"+elementDescription);
		} catch (Exception e) {
			applyBorder(by, "red");
			System.out.println("unable to click an element" + e.getMessage());
			ExtentManager.logFailure(BaseClass.getDriver(), "unable to click an element", elementDescription+"unable to click an element");
			logger.error("unable to click an element");
		}
	}

	// method to enter text into an input field ---avoid code duplication -fix the
	// multiple call
	public void enterText(By by, String value) {
		try {
			waitforElementToBeVisible(by);
			applyBorder(by, "green");
			WebElement element = driver.findElement(by);
			element.clear();
			element.sendKeys(value);
			logger.info("Entered text:"+getElementDescription(by)+" " + value);
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("unable to enter the value" + e.getMessage());

		}
	}

	// method to get text from an input field
	public String getText(By by) {
		try {
			waitforElementToBeVisible(by);
			applyBorder(by, "green");
			return driver.findElement(by).getText();
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("unable to get the text" + e.getMessage());
			return "";
		}
	}

	// method to compare two text --Changed return Type
	public boolean compareText(By by, String expectedText) {
		try {
			waitforElementToBeVisible(by);
			String actualText = driver.findElement(by).getText();
			if (expectedText.equals(actualText)) {
				applyBorder(by, "green");
				logger.info("Text are matching" + actualText + "equals" + expectedText);
				ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "Compare Text", "Text verified successfully! "+actualText+ " equals "+expectedText);
				return true;
			} else {
				applyBorder(by, "red");
				logger.error("Text are not matching" + actualText + "equals" + expectedText);
				ExtentManager.logFailure(BaseClass.getDriver(), "Text Comparison Failed!", "Text comparison failed! "+actualText+ " not equals "+expectedText);
				return false;
			}
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("unable to compare the text" + e.getMessage());
		}
		return false;

	}

	// method to check if element is displayed

	/*
	 * public boolean isDisplayed(By by) { try { waitforElementToBeVisible(by);
	 * boolean isDisplayed = driver.findElement(by).isDisplayed(); if(isDisplayed) {
	 * System.out.println("element is displayed"); return isDisplayed; } else {
	 * return isDisplayed; } } catch (Exception e) {
	 * System.out.println("element is not displayed"+e.getMessage()); return false;
	 * } }
	 */

	// simplified the method and remove redundant conditions
	public boolean isDisplayed(By by) {
		try {
			waitforElementToBeVisible(by);
			applyBorder(by, "green");
			logger.info("Element is displayed"+getElementDescription(by));
			ExtentManager.logStep("Element is displayed: "+getElementDescription(by));
			ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "Element is displayed: ", "Element is displayed: "+getElementDescription(by));			
			return driver.findElement(by).isDisplayed();
			
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("element is not displayed" + e.getMessage());
			ExtentManager.logFailure(BaseClass.getDriver(),"Element is not displayed: ","Element is not displayed: "+getElementDescription(by));
			return false;
		}

	}

	// Scroll to an element
	public void scrollToElement(By by) {
		try {
			applyBorder(by, "green");
			JavascriptExecutor js = (JavascriptExecutor) driver;
			WebElement element = driver.findElement(by);
			js.executeScript("argumentd[0],scrollIntoView(true);", element);
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("unable to locate element " + e.getMessage());
		}
	}

	// wait for the page to load
	public void waitForPageLoad(int timeOutInSec) {
		try {
			wait.withTimeout(Duration.ofSeconds(timeOutInSec)).until(WebDriver -> ((JavascriptExecutor) WebDriver)
					.executeScript("return documrnt.readyState").equals("complete"));
			logger.info("page loaded successfully");
		} catch (Exception e) {
			logger.error("page didnot laod within" + timeOutInSec + "Seconds. Exeception: " + e.getMessage());
		}
	}

	// wait for element to be clickable
	private void waitforElementToBeClickable(By by) {
		try {
			wait.until(ExpectedConditions.elementToBeClickable(by));
		} catch (Exception e) {
			logger.error("element is not clickable" + e.getMessage());
		}
	}

	// wait for element to be visible
	private void waitforElementToBeVisible(By by) {
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(by));
		} catch (Exception e) {
			logger.error("element is not present" + e.getMessage());
		}
	}

	// method to get the description of an element using By locator
	public String getElementDescription(By locator) {
		// check for null driver or locator to avoid Nullpointer Exception
		if (driver == null)
			return "driver is null";
		if (locator == null)
			return "locator is null";

		try {
			// find the element using the locator
			WebElement element = driver.findElement(locator);

			// Get Element Attributes
			String name = element.getDomAttribute("name");
			String id = element.getDomAttribute("id");
			String text = element.getText();
			String classname = element.getDomAttribute("class");
			String placeholder = element.getDomAttribute("placeholder");

			// Return description based on element attributes
			if (isNotEmpty(name)) {
				return "Element with name:" + name;
			} else if (isNotEmpty(id)) {
				return "Element with id:" + id;
			} else if (isNotEmpty(text)) {
				return "Element with text:" + truncate(text, 50);
			}
			if (isNotEmpty(classname)) {
				return "Element with class:" + classname;
			} else if (isNotEmpty(placeholder)) {
				return "Element with placeHolder:" + placeholder;
			}
		} catch (Exception e) {
			logger.error("unable to describe the element" + e.getMessage());
		}
		return "unable to describe the element";

	}

	// Utility method to check a string is Not Null or empty
	private boolean isNotEmpty(String value) {
		return value != null && !value.isEmpty();
	}

	// utility method to truncate long string
	private String truncate(String value, int maxlength) {
		if (value == null || value.length() <= maxlength) {
			return value;
		}
		return value.substring(0, maxlength) + "...";
	}
	
	//Utility method to Border an element
	
	public void applyBorder(By by, String color) {
		try {
			//locate the element
			WebElement element = driver.findElement(by);
			//Apply the border
			String script = "arguments[0].style.border='3px solid "+color+"'";
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript(script, element);
			logger.info("Applied the border with color "+color+ " to element" +getElementDescription(by));
		} catch (Exception e) {
			logger.warn("Failed to apply the border to an element "+getElementDescription(by),e.getMessage());
		}
			
	}
}
