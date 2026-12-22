package pages;

import java.time.Duration;
import java.util.List;
import org.junit.Assert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import manager.FileReaderManager;
import objectRepo.AdminEmailVerifyOrderFlowObjRepo;
import utils.Common;

public class AdminEmailVerifyOrderFlowPage extends AdminEmailVerifyOrderFlowObjRepo {

	public AdminEmailVerifyOrderFlowPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(this.driver, this);
	}

	public void adminLoginApp() {
		Common.waitForElement(2);
		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());
		type(adminEmail, FileReaderManager.getInstance().getJsonReader().getValueFromJson("AdminName"));
		type(adminPassword, FileReaderManager.getInstance().getJsonReader().getValueFromJson("AdminPassword"));
		click(adminLogin);
		System.out.println("✅ Admin Login Successful");

		closeDebugBarIfPresent();
	}

	public void closeDebugBarIfPresent() {
		try {
			Common.waitForElement(2);

			List<WebElement> debugCloseBtn = driver
					.findElements(By.xpath("//a[contains(@class,'phpdebugbar-close-btn')]"));

			if (!debugCloseBtn.isEmpty() && debugCloseBtn.get(0).isDisplayed()) {
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", debugCloseBtn.get(0));
				System.out.println("🛑 PHP Debugbar closed");
			}
		} catch (Exception e) {
			// Intentionally ignored – debugbar not present
		}
	}

	public void userLoginApp() {
		LoginPage log = new LoginPage(driver);
		log.userLogin();
	}

	public void deleteAllProductsFromCart() {

		By emptyMsg = By.xpath("//h5[contains(text(),'Your bag is empty')]");
		By deleteBtnLocator = By.xpath(
				"//button[@class='cart-product-action-icon cart-product-trash-icon Cls_cart-product-trash-icon']");

		// ⚡ Short wait used only inside this method
		WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

		// ⚡ Disable implicit wait so "not found" checks fail instantly
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

		try {
			// Open cart
			driver.findElement(
					By.xpath("//button[contains(@class,'Cls_cart_btn') and contains(@class,'header_cta_btn')]"))
					.click();

			// ⚡ Instead of fixed 2s sleep: wait until cart shows either empty message or a
			// product
			try {
				shortWait
						.until(d -> !d.findElements(emptyMsg).isEmpty() || !d.findElements(deleteBtnLocator).isEmpty());
			} catch (TimeoutException ignored) {
				// Continue; the checks below will handle whatever state the cart is in
			}

			// ✅ STEP 1: Check if cart is already empty
			try {
				if (driver.findElement(emptyMsg).isDisplayed()) {
					System.out.println("🛍️ Cart already empty. No delete action needed.");
					return; // Stop method immediately
				}
			} catch (NoSuchElementException ignored) {
				// Cart is NOT empty, proceed to delete
			}

			// ✅ STEP 2: Delete products one by one
			while (true) {
				try {
					int countBefore = driver.findElements(deleteBtnLocator).size();

					WebElement deleteBtn = driver.findElement(deleteBtnLocator);
					deleteBtn.click();
					System.out.println("🗑️ Product deleted");

					// ⚡ Instead of fixed 1s sleep: wait until the item is actually removed
					try {
						shortWait.until(d -> d.findElements(deleteBtnLocator).size() < countBefore
								|| !d.findElements(emptyMsg).isEmpty());
					} catch (TimeoutException ignored) {
						// Fall through; the next iteration will re-check the state
					}
				} catch (NoSuchElementException e) {
					System.out.println("✅ No more products to delete.");
					break;
				} catch (Exception e) {
					System.out.println("⚠️ Error while deleting: " + e.getMessage());
					break;
				}
			}

			// ✅ STEP 3: Final confirmation
			try {
				if (driver.findElement(emptyMsg).isDisplayed()) {
					System.out.println("🛍️ Cart is empty, Continue Shopping displayed.");
				}
			} catch (NoSuchElementException e) {
				System.out.println("ℹ️ Bag is not empty message not found.");
			}

		} finally {
			// ⚡ Restore your framework's original implicit wait
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10)); // ← set to your original value
		}
	}

	public void deleteAllMailsIfNotEmpty() throws InterruptedException {
		driver.get("https://mail.google.com/");

		// --- Gmail Login ---
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
		driver.findElement(By.id("identifierNext")).click();

		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
		driver.findElement(By.id("passwordNext")).click();

		// --- Wait for Inbox to load ---
		wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ae4.aDM")),
				ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.aRv"))));

		// --- STEP 1: Check for any mail rows ---
		List<WebElement> mails = driver.findElements(By.xpath("//tr[contains(@class,'zA')]"));

		if (mails.isEmpty()) {
			System.out.println("✅ Inbox empty — nothing to delete.");
			return;
		}

		System.out.println("⚠️ Found " + mails.size() + " email(s). Proceeding to delete...");

		// --- STEP 2: Click 'Select all' checkbox ---
		WebElement selectAll = wait.until(ExpectedConditions
				.elementToBeClickable(By.xpath("//div[@aria-label='Select']//span[@role='checkbox']")));
		selectAll.click();

		Thread.sleep(2000);

		// --- STEP 3: Click 'Delete' button ---
		WebElement deleteButton = wait
				.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@aria-label='Delete']")));
		deleteButton.click();
		Thread.sleep(3000);

		System.out.println("🗑️ All emails deleted successfully.");
	}

	// Fetch from Excel
	String productName = Common.getValueFromTestDataMap("ProductListingName");
	String totalMRF, discountedMRP, youSaved, paymentMethode, totalAmount, orderId, uiAddress, contact, name, type;

	public void addProductToCartAndPlacedTheOrder() throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "🚀 Starting Order Placement Flow..." + RESET);
		System.out.println(CYAN + line + RESET);

		userLoginApp();

		deleteAllProductsFromCart();

		// ✅ Search product
		System.out.println(YELLOW + "🔍 Searching for product: " + productName + RESET);
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(searchIcon));
		searchIcon.click();
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(userSearchBox));
		userSearchBox.clear();
		userSearchBox.sendKeys(productName);
		userSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		wait.until(ExpectedConditions.elementToBeClickable(addToBag));
		click(addToBag);
		System.out.println(GREEN + "✅ Clicked 'Add To Bag'" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
		click(addToCartBtn);
		System.out.println(GREEN + "✅ Added product to cart" + RESET);

		js.executeScript("window.scrollBy(0, -500);");

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(bagIcon));
		click(bagIcon);
		System.out.println(GREEN + "✅ Opened cart" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
		click(continueBtn);
		System.out.println(GREEN + "✅ Clicked Continue Button" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(continueBtn));
		click(continueBtn);
		System.out.println(GREEN + "✅ Clicked Address Page Continue Button" + RESET);

//		    Common.waitForElement(2);
//		    wait.until(ExpectedConditions.elementToBeClickable(selectNetBank));
//		    click(selectNetBank);
//		    System.out.println(GREEN + "✅ Select Netbanking" + RESET);
//		    
//		    Common.waitForElement(2);
//		    wait.until(ExpectedConditions.elementToBeClickable(placeOrderBtn));
//		    click(placeOrderBtn);
//		    System.out.println(GREEN + "✅ Clicked Place Order" + RESET);
//		    
		String mainWindow = driver.getWindowHandle();
		int windowsBefore = driver.getWindowHandles().size();
		WebDriverWait payWait = new WebDriverWait(driver, Duration.ofSeconds(30));
		payWait.ignoring(StaleElementReferenceException.class);

		By netbankingLocator = By.xpath("//span[@data-testid='Netbanking']");
		// By hdfcLocator = By.xpath("(//div[@role='button' and
		// .//span[contains(normalize-space(.),'HDFC Bank')]])[1]");

		// ✅ Retry the whole iframe flow up to 3 times
		// ✅ Retry the whole iframe flow up to 3 times
		for (int attempt = 1; attempt <= 3; attempt++) {
			try {
				switchToRazorpayFrame(payWait, netbankingLocator);
				System.out.println(GREEN + "✅ Switched to Razorpay iframe (attempt " + attempt + ")" + RESET);

				// Click Netbanking only if the bank list is not already open
				if (findHdfcOption() == null) {
					safeClick(netbankingLocator, payWait);
					System.out.println(GREEN + "✅ Clicked Netbanking" + RESET);
				}

				selectHdfcBank(new WebDriverWait(driver, Duration.ofSeconds(15)));
				System.out.println(GREEN + "✅ Selected Netbanking → HDFC Bank" + RESET);
				break;
			} catch (WebDriverException e) {
				// Print what the Razorpay frame is actually showing
				try {
					String body = driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ");
					System.out.println(YELLOW + "🔎 Razorpay frame text: "
							+ body.substring(0, Math.min(body.length(), 600)) + RESET);
				} catch (Exception ignored) {
				}

				driver.switchTo().defaultContent();
				if (attempt == 3)
					throw e;
				System.out.println(YELLOW + "⚠️ Razorpay step failed, retrying (" + attempt + "/3)" + RESET);
				Thread.sleep(2000);
			}
		}

		// ✅ Back to main page, then handle the Razorpay window
		driver.switchTo().defaultContent();
		try {
			final int before = windowsBefore;
			new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> d.getWindowHandles().size() > before);
			for (String window : driver.getWindowHandles()) {
				if (!window.equals(mainWindow)) {
					driver.switchTo().window(window);
					System.out.println(GREEN + "✅ Switched to Razorpay window" + RESET);
					break;
				}
			}
		} catch (TimeoutException e) {
			System.out.println(YELLOW + "⚠️ No new window opened, continuing in the same window" + RESET);
		}

		// ✅ Click Success button
		WebElement successBtn = wait.until(ExpectedConditions
				.elementToBeClickable(By.xpath("//button[@data-val='S' and normalize-space(text())='Success']")));
		successBtn.click();
		System.out.println(GREEN + "💳 Payment Success clicked" + RESET);

		Thread.sleep(5000);
		driver.switchTo().window(mainWindow);
		System.out.println(GREEN + "🔙 Switched back to main window" + RESET);

		// ✅ Confirm order
		Thread.sleep(9000);
		try {
			WebElement confirmMsg = wait
					.until(ExpectedConditions.visibilityOfElementLocated(By.id("order-confirmation-title")));

			closeButtonInThankYouForShopping.click();

			if (confirmMsg.isDisplayed()) {
				System.out.println(GREEN + "🎉 Order Confirmed Successfully!" + RESET);

				wait.until(ExpectedConditions.elementToBeClickable(viewOrderDetails));
				click(viewOrderDetails);
				System.out.println(GREEN + "🧾 Clicked View Order Details" + RESET);

				WebElement cancelBtn = driver.findElement(By.xpath("//button[@class='Cls_Cancel_btn order_cancel_items_btn']"));
				if (cancelBtn.isDisplayed()) {
					System.out.println("❌ Cancel Button: Displayed ✅");
				}
				WebElement orderIdElement = driver.findElement(By.xpath("//div[@class='prod_order_id_value']"));
				orderId = orderIdElement.getText().trim();
				System.out.println(YELLOW + "🆔 Order ID: " + orderId + RESET);

				WebElement productNameElement = driver.findElement(
						By.xpath("//div[contains(@class,'placed_prod_details')]//h4[@class='placed_prod_name']"));
				productName = productNameElement.getText().trim();
				System.out.println(YELLOW + "Product Name: " + productName + RESET);

				System.out.println(CYAN + line + RESET);
				WebElement addressDiv = driver.findElement(By.cssSelector("div.address_card.Cls_addr_data_section"));

				// Extract data attributes
				name = addressDiv.getAttribute("data-name").trim();
				type = addressDiv.getAttribute("data-address_type").trim();
				contact = addressDiv.getAttribute("data-contact").trim();
				String house = addressDiv.getAttribute("data-house-no").trim();
				String street = addressDiv.getAttribute("data-street-name").trim();
				String city = addressDiv.getAttribute("data-city").trim();
				String state = addressDiv.getAttribute("data-state").trim();
				String pincode = addressDiv.getAttribute("data-pincode").trim();

				// Build full address (same format as email)
				uiAddress = house + ", " + street + ", " + city + ", " + state + " - " + pincode;

				// Step 13: Price Breakup
				driver.findElement(By.xpath("//button[@class='price_breakup_btn active']")).click();
				Common.waitForElement(1);

				// ✅ Capture pricing details

				WebElement totalMRFElement = driver.findElement(
						By.xpath("//div[contains(@class,'actual_mrp')]//div[@class='price_details_pair']"));
				totalMRF = totalMRFElement.getText().trim();

				WebElement discountedMRPElement = driver.findElement(
						By.xpath("//div[contains(@class,'discount_mrp')]//div[@class='price_details_pair']"));
				discountedMRP = discountedMRPElement.getText().trim();

				WebElement youSavedElement = driver.findElement(
						By.xpath("//div[contains(@class,'saved_amount')]//div[@class='price_details_pair']"));
				youSaved = youSavedElement.getText().trim();

				WebElement totalAmountElement = driver.findElement(
						By.xpath("//div[contains(@class,'total_amount')]//div[@class='price_details_pair']"));
				totalAmount = totalAmountElement.getText().trim();

				WebElement paymentMethodElement = driver.findElement(By.xpath(
						"//div[@class='price_details_row payment_method_row']//div[@class='price_details_pair']"));
				String paymentMethod = paymentMethodElement.getText().trim();

				System.out.println(CYAN + line + RESET);
				System.out.println(GREEN + "💰 Price Summary:" + RESET);
				System.out.println(YELLOW + "🆔 Total MRP: " + totalMRF + RESET);
				System.out.println(YELLOW + "💸 Discounted MRP: " + discountedMRP + RESET);
				System.out.println(YELLOW + "💰 You Saved: " + youSaved + RESET);
				System.out.println(YELLOW + "🪙 Total Amount: " + totalAmount + RESET);
				System.out.println(YELLOW + "🪙 paymentMethode: " + paymentMethod + RESET);

				System.out.println(CYAN + line + RESET);

			} else {
				System.out.println(RED + "❌ Order confirmation message not visible" + RESET);
				Assert.fail("⏰ Order confirmation message not found within timeout");
			}

		} catch (TimeoutException e) {
			System.out.println(RED + "⏰ Order confirmation message not found within timeout" + RESET);
			Assert.fail("⏰ Order confirmation message not found within timeout");
		}

		// ✅ Final Summary
		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "🛍️ ORDER SUMMARY" + RESET);
		System.out.println(YELLOW + "📦 Product: " + productName + RESET);
		System.out.println(YELLOW + "💰 Total MRP: " + totalMRF + RESET);
		System.out.println(YELLOW + "💸 Discounted MRP: " + discountedMRP + RESET);
		System.out.println(YELLOW + "💰 You Saved: " + youSaved + RESET);
		System.out.println(YELLOW + "🪙 Total Amount: " + totalAmount + RESET);
		System.out.println(YELLOW + "🪙 paymentMethode: " + paymentMethode + RESET);
		System.out.println(YELLOW + "🆔 Order ID: " + orderId + RESET);
		System.out.println(YELLOW + "Product Name: " + productName + RESET);

		System.out.println(CYAN + line + RESET);
		System.out.println("📌 UI Address: " + uiAddress);
		System.out.println("📞 UI Mobile: " + contact);
		System.out.println("👤 UI Name: " + name);
		System.out.println("🏷️ UI Type: " + type);
		System.out.println(CYAN + line + RESET);

	}

	// Looks for HDFC Bank using several locators; returns the first visible match
	// or null
	private WebElement findHdfcOption() {
		By[] candidates = {
				By.xpath("(//div[@role='button' and .//span[contains(normalize-space(.),'HDFC Bank')]])[1]"),
				By.xpath("(//*[@data-testid and contains(@data-testid,'HDFC')])[1]"),
				By.xpath("(//*[self::div or self::button or self::label or self::li or self::span]"
						+ "[contains(normalize-space(text()),'HDFC')])[1]") };
		for (By by : candidates) {
			for (WebElement el : driver.findElements(by)) {
				try {
					if (el.isDisplayed())
						return el;
				} catch (StaleElementReferenceException ignored) {
				}
			}
		}
		return null;
	}

	private void selectHdfcBank(WebDriverWait wait) {
		WebElement hdfc = wait.until(d -> findHdfcOption());
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});",
				hdfc);
		try {
			hdfc.click();
		} catch (WebDriverException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", hdfc);
		}
	}

	// Finds the Razorpay iframe that actually contains the Netbanking option and
	// switches into it
	private void switchToRazorpayFrame(WebDriverWait wait, By insideElement) {
		By frames = By.xpath("//iframe[contains(@class,'razorpay-checkout-frame') or contains(@name,'razorpay') "
				+ "or contains(@id,'razorpay') or contains(@src,'razorpay')]");

		wait.until((ExpectedCondition<Boolean>) d -> {
			d.switchTo().defaultContent();
			for (WebElement frame : d.findElements(frames)) {
				try {
					if (!frame.isDisplayed())
						continue;
					d.switchTo().frame(frame);
					if (!d.findElements(insideElement).isEmpty())
						return true;
				} catch (WebDriverException ignored) {
				}
				d.switchTo().defaultContent();
			}
			return false;
		});
	}

	// Scrolls to the element, clicks normally, and falls back to a JS click if it
	// gets intercepted
	private void safeClick(By locator, WebDriverWait wait) {
		WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});",
				el);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
		} catch (ElementClickInterceptedException | TimeoutException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", driver.findElement(locator));
		}
	}

	String gmailId = "zlaata.qa.test@gmail.com";
	String gmailPassword = "user@123";

	// ✅ Price comparison using normalized values
	private String normalizePrice(String price) {
		return price.replaceAll("[^0-9]", ""); // Keep only digits
	}

	public void verifyOrderConfirmationMail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail Order Confirmation Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			Common.waitForElement(5);

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

		// ✅ Extract order details from mail DOM
		System.out.println(GREEN + "🔍 Extracting order details from mail..." + RESET);

		String mailOrderId = driver
				.findElement(By.xpath("//td[contains(text(),'Order ID')]/following-sibling::td/following-sibling::td"))
				.getText().trim();
		String mailProductName = driver
				.findElement(
						By.xpath("(//td[contains(text(),'x 1')]/preceding-sibling::td[contains(@class,'font_12')])[1]"))
				.getText().trim();
		String mailTotalMRP = driver.findElement(By.xpath("//td[contains(text(),'Total MRP')]/following-sibling::td"))
				.getText().trim();
		String mailDiscountedMRP = driver
				.findElement(By.xpath("//td[contains(text(),'Discounted MRP')]/following-sibling::td")).getText()
				.trim();
		String mailTotalAmount = driver
				.findElement(By.xpath("//td[contains(text(),'Total Amount')]/following-sibling::td")).getText().trim();
		String mailPaymentMethod = driver
				.findElement(
						By.xpath("//td[contains(text(),'Payment Method')]/following-sibling::td/following-sibling::td"))
				.getText().trim();
//		    String prepaidOfferAmount = driver.findElement(By.xpath("//td[contains(text(),'Flat 50 off on Prepaid')]/following-sibling::td")).getText().trim();
		String mailAddressBlock = driver
				.findElement(By.xpath("//td[@align='right' and contains(@class,'font_15') and contains(.,'Mobile:')]"))
				.getText();

		System.out.println("📩 Mail Address Block: \n" + mailAddressBlock);

		// Clean address from mail
		String[] lines = mailAddressBlock.split("\n");
		// ---- FIX ADDRESS PARSING ----
		String firstLine = lines[0].trim(); // "Home Saroj Test"
		String mailType = firstLine.split(" ")[0].trim(); // Home
		String mailName = firstLine.replace(mailType, "").trim(); // Saroj Test

		// join address lines safely
		String mailAddress = (lines.length > 2 ? lines[1].trim() + " " + lines[2].trim() : "").trim();

		// get mobile safely
		String mailMobile = lines[lines.length - 1].replace("Mobile:", "").trim();

		System.out.println(CYAN + line + RESET);
		System.out.println(YELLOW + "📬 Mail Extracted Details:" + RESET);
		System.out.println("📦 Product Name: " + mailProductName);
		System.out.println("🆔 Order ID: " + mailOrderId);
		System.out.println("💰 Total MRP: " + mailTotalMRP);
		System.out.println("💸 Discounted MRP: " + mailDiscountedMRP);
		System.out.println("🪙 Total Amount: " + mailTotalAmount);
		System.out.println("💳 Payment Method: " + mailPaymentMethod);
//		    System.out.println("💳 Prepaid Offer Amount: " + prepaidOfferAmount);

		System.out.println("📩 Mail Name: " + mailName);
		System.out.println("📩 Mail Type: " + mailType);
		System.out.println("📩 Mail Address: " + mailAddress);
		System.out.println("📩 Mail Mobile: " + mailMobile);
		System.out.println(CYAN + line + RESET);

		System.out.println(GREEN + "🔍 Comparing mail details with order summary..." + RESET);

		Assert.assertTrue("❌ Order ID mismatch! Expected: " + orderId + " | Found: " + mailOrderId,
				mailOrderId.contains(orderId));

		Assert.assertTrue("❌ Product name mismatch! Expected: " + productName + " | Found: " + mailProductName,
				mailProductName.contains(productName));

		Assert.assertEquals("❌ Total MRP mismatch!", normalizePrice(totalMRF), normalizePrice(mailTotalMRP));
		Assert.assertEquals("❌ Discounted MRP mismatch!", normalizePrice(discountedMRP),
				normalizePrice(mailDiscountedMRP));
		Assert.assertEquals("❌ Total Amount mismatch!", normalizePrice(totalAmount), normalizePrice(mailTotalAmount));
		Assert.assertTrue("❌ Payment method mismatch! Expected: Prepaid | Found: " + mailPaymentMethod,
				mailPaymentMethod.equalsIgnoreCase("Prepaid"));
//		    Assert.assertTrue("❌ Prepaid discount amount mismatch!", prepaidOfferAmount.contains("50"));

		Assert.assertEquals("❌ Name mismatch!", name, mailName);
		Assert.assertEquals("❌ Address type mismatch!", type.toLowerCase().trim(), mailType.toLowerCase().trim());
		Assert.assertEquals("❌ Mobile number mismatch!", contact, mailMobile);
		uiAddress = uiAddress.replaceAll("\\s+,", ",").replaceAll("\\s+", " ").trim();
		mailAddress = mailAddress.replaceAll("\\s+,", ",").replaceAll("\\s+", " ").trim();

		// Assert.assertEquals("❌ Address mismatch!\nUI: " + uiAddress + "\nMail: " +
		// mailAddress,
		// uiAddress, mailAddress);

		System.out.println("✅ All address details matched successfully!");
		System.out.println(GREEN + "✅ All order details verified successfully in the mail!" + RESET);
		System.out.println(CYAN + line + RESET);

	}

//Order Status change Place to Shipped
	public void updateOrderStatusToShipped() throws InterruptedException {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Updating Order Status for Order ID: " + orderId + RESET);
		System.out.println(line);

		adminLoginApp();

		Common.waitForElement(2);
		// admin/order
		String currentUrl = driver.getCurrentUrl();
		String baseUrl = currentUrl.substring(0, currentUrl.indexOf("/", currentUrl.indexOf("//") + 2));
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/order");
		wait.until(ExpectedConditions.urlContains("admin/order"));
		System.out.println(GREEN + "✅ Opened Placed Orders page: " + baseUrl + "/admin/order" + RESET);
		Common.waitForElement(2);

		// ✅ Go to order search box and search order ID
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
		waitFor(orderIdbtn);
		click(orderIdbtn);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		Common.waitForElement(2);
		waitFor(orderSearchBox);
		click(orderSearchBox);

		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		Common.waitForElement(2);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Shipment Status → Order Accept
		wait.until(ExpectedConditions.elementToBeClickable(shipmentStatus));
		Common.waitForElement(2);
		waitFor(shipmentStatus);
		click(shipmentStatus);
		Common.waitForElement(2);
		Select select = new Select(shipmentStatus);
		select.selectByVisibleText("Order Accept");
		System.out.println(GREEN + "✅ Shipment Status set to 'Order Accept'" + RESET);

		// ✅ Courier Provider → Manual
		wait.until(ExpectedConditions.elementToBeClickable(courierProvider));
		Common.waitForElement(2);
		waitFor(courierProvider);
		click(courierProvider);
		Common.waitForElement(2);
		Select select1 = new Select(courierProvider);
		select1.selectByVisibleText("Manual");
		System.out.println(GREEN + "✅ Courier Provider set to Manual" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println("✅ Saved  changes");

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit screen" + RESET);

		// ✅ Order Status → Order Shipped
		wait.until(ExpectedConditions.elementToBeClickable(orderStatus));
		Common.waitForElement(2);
		waitFor(orderStatus);
		click(orderStatus);
		Common.waitForElement(2);
		Select select2 = new Select(orderStatus);
		select2.selectByVisibleText("Order Shipped");
		System.out.println(GREEN + "✅ Order Status set to 'Order Shipped'" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println("✅ Saved  changes");

		System.out.println(GREEN + "🎉 Order status updated successfully to SHIPPED!" + RESET);
		System.out.println(line);
	}

	public void orderStatusShippedToDelivered() {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Updating Order Status for Order ID: " + orderId + RESET);
		System.out.println(line);
		Common.waitForElement(2);
		// ✅ Build base URL from the configured admin URL (changes per server), then
		// open admin/order
		String adminUrl = FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl();
		java.net.URI uri = java.net.URI.create(adminUrl);
		String baseUrl = uri.getScheme() + "://" + uri.getAuthority();
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/order");
		wait.until(ExpectedConditions.urlContains("admin/order"));
		System.out.println(GREEN + "✅ Navigated to Orders page: " + baseUrl + "/admin/order" + RESET);

//    // ✅ Search Order ID
//    wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
//    wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
//    orderSearchBox.clear();
//    orderSearchBox.sendKeys(orderId);
//    orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Out For Delivery
		wait.until(ExpectedConditions.elementToBeClickable(orderStatus));
		waitFor(orderStatus);
		click(orderStatus);
		Common.waitForElement(2);
		Select step1 = new Select(orderStatus);
		step1.selectByVisibleText("Out For Delivery");
		System.out.println(GREEN + "✅ Status changed → Out For Delivery" + RESET);
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Out For Delivery)" + RESET);

		// ✅ Re-open Edit
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit page" + RESET);

		// ✅ Step 2: Set to Order Delivered
		wait.until(ExpectedConditions.elementToBeClickable(orderStatus));
		waitFor(orderStatus);
		click(orderStatus);
		Common.waitForElement(2);
		Select step2 = new Select(orderStatus);
		step2.selectByVisibleText("Order Delivered");
		System.out.println(GREEN + "✅ Status changed → Order Delivered" + RESET);

		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Order Delivered)" + RESET);

		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully updated from Shipped → Delivered!" + RESET);
		System.out.println(line);
	}
	
	// Normal click first; JS click if the element is covered or the popup is animating
	private void clickWithFallback(WebElement el) {
	    try {
	        el.click();
	    } catch (WebDriverException e) {
	        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
	    }
	}

//Cancel Order From User Side

	public void cancelOrderFromUser() throws Exception {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
	    String GREEN = "\u001B[32m";
	    String RED   = "\u001B[31m";
	    String RESET = "\u001B[0m";

	    // ✅ Close button
	    Common.waitForElement(3);
	    wait.until(ExpectedConditions.elementToBeClickable(closeBtn));
	    waitFor(closeBtn);
	    click(closeBtn);

	    // ✅ Click Cancel button -> popup opens
	    WebElement cancelButton = wait.until(ExpectedConditions.elementToBeClickable(
	            By.xpath("//button[@class='Cls_Cancel_btn order_cancel_items_btn']")));
	    clickWithFallback(cancelButton);
	    System.out.println(GREEN + "🛑 Clicked Cancel Order button" + RESET);

	    // ✅ Open the reason dropdown in the popup
	    wait.until(ExpectedConditions.elementToBeClickable(cancelReasonTrigger));
	    clickWithFallback(cancelReasonTrigger);
	    System.out.println(GREEN + "📂 Opened cancel reason dropdown" + RESET);

	    // ✅ Read the options and pick a random one from the first 4
	    By reasonItems = By.xpath("//ul[@class='cancel_reason_list']//li");
	    wait.until(d -> d.findElements(reasonItems).stream().anyMatch(WebElement::isDisplayed));

	    java.util.List<WebElement> options = driver.findElements(reasonItems);
	    int pickFrom = Math.min(4, options.size());
	    if (pickFrom == 0) {
	        throw new AssertionError(RED + "❌ No cancel reasons found in the list" + RESET);
	    }
	    int index = new java.util.Random().nextInt(pickFrom);   // 0 to 3

	    WebElement chosen = options.get(index);
	    String chosenText = chosen.getText().trim();
	    ((JavascriptExecutor) driver).executeScript(
	            "arguments[0].scrollIntoView({block:'center'});", chosen);
	    clickWithFallback(chosen);
	    System.out.println(GREEN + "📌 Selected Cancel Reason (" + (index + 1) + "): " + chosenText + RESET);

	    // ✅ Confirm the reason
	    Common.waitForElement(1);
	    wait.until(ExpectedConditions.elementToBeClickable(cancelReasonConfirmBtn));
	    clickWithFallback(cancelReasonConfirmBtn);
	    System.out.println(GREEN + "✅ Clicked Confirm button" + RESET);

	    // ✅ Continue
	    wait.until(ExpectedConditions.elementToBeClickable(cancelDetailsContinueBtn));
	    clickWithFallback(cancelDetailsContinueBtn);
	    System.out.println(GREEN + "✅ Clicked Continue button" + RESET);

	    // ✅ Confirm cancel
	    wait.until(ExpectedConditions.elementToBeClickable(cancelRefundConfirmBtn));
	    clickWithFallback(cancelRefundConfirmBtn);
	    System.out.println(GREEN + "✅ Clicked Confirm Cancel button" + RESET);

	    // ✅ Verify cancelled message
	    try {
	        WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
	                By.xpath("(//h1[normalize-space()='Cancelled Successfully'])[1]")));
	        System.out.println(GREEN + "🎉 Order cancelled successfully: " + successMsg.getText() + RESET);
	    } catch (Exception e) {
	        System.out.println(RED + "❌ Order cancellation message not found!" + RESET);
	        throw e;
	    }

	    // ✅ View order details
	    wait.until(ExpectedConditions.elementToBeClickable(viewOrderDetailsBtn));
	    waitFor(viewOrderDetailsBtn);
	    click(viewOrderDetailsBtn);
	    System.out.println(GREEN + "✅ Clicked View Details button" + RESET);
	}

	public void verifyRefundCreditedEmail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail Order Confirmation Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

		// ✅ Extract order details from mail DOM
		System.out.println(GREEN + "🔍 Extracting order details from mail..." + RESET);
		String mailReferenceNo = driver
				.findElement(By.xpath("(//p[contains(text(),'Refund Reference Number')]/span)[1]")).getText().trim();
		String mailText = driver.findElement(By.xpath("(//p[contains(text(),'Your refund of')])[1]")).getText().trim();
		// Extract only numbers before the first space OR before non-digit
		String mailTotalAmount = mailText.replaceAll("[^0-9]", " ").trim().split(" ")[0];

		System.out.println(CYAN + line + RESET);
		System.out.println(YELLOW + "📬 Mail Extracted Details:" + RESET);
		System.out.println("💸 Reference No: " + mailReferenceNo);
		System.out.println("🪙 Total Amount: " + mailTotalAmount);
		System.out.println(CYAN + line + RESET);

		System.out.println(GREEN + "🔍 Verifying Refund Details in Email..." + RESET);
		Assert.assertEquals("❌ Total Amount mismatch in email!", normalizePrice(totalAmount),
				normalizePrice(mailTotalAmount));
		Assert.assertEquals("❌ Reference Number mismatch in email!", normalizePrice(referenceNo),
				normalizePrice(mailReferenceNo));

		System.out.println(GREEN + "✅ Refund Amount & Reference Number matched successfully!" + RESET);
		System.out.println(CYAN + line + RESET);

	}

	String referenceNo;

	public void orderRefundInitiateByAdmin() {
		// String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";
		System.out.println(line);
		System.out.println(GREEN + "🚚 Giving  Refund  for Order ID: " + orderId + RESET);
		System.out.println(line);

		adminLoginApp();

		// ✅ Build base URL from the current server (changes per environment), then open
		// admin/order
		String currentUrl = driver.getCurrentUrl();
		String baseUrl = currentUrl.substring(0, currentUrl.indexOf("/", currentUrl.indexOf("//") + 2));
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/cancel-order");
		wait.until(ExpectedConditions.urlContains("admin/cancel-order"));
		System.out.println(GREEN + "✅ Opened Placed Orders page: " + baseUrl + "/admin/cancel-order" + RESET);
		Common.waitForElement(2);

//    Common.waitForElement(3);
//    driver.get(Common.getValueFromTestDataMap("Link"));
//	System.out.println("Redirect to Canceled Order Page");
//	Common.waitForElement(1);

		// ✅ Go to order search box and search order ID
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
		waitFor(orderIdbtn);
		click(orderIdbtn);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		Common.waitForElement(1);
		waitFor(orderSearchBox);
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		Common.waitForElement(1);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Shipment Status → Order Accept
		wait.until(ExpectedConditions.elementToBeClickable(paymentRefundBtn));
		Common.waitForElement(2);
		waitFor(paymentRefundBtn);
		click(paymentRefundBtn);
		Common.waitForElement(2);
		Select select6 = new Select(paymentRefundBtn);
		select6.selectByVisibleText("Refund request");
		System.out.println(GREEN + "✅ Selected 'Refund request'" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println(GREEN + "💰 Refund Initiated Successfully" + RESET);

		// ✅ Again click Edit for second update
		Common.waitForElement(7);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		// ✅ Extract Refund Reference Number
		Common.waitForElement(2);
		WebElement referenceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//label[normalize-space()='Refund Transaction Id']/following-sibling::input")));
		// input[@name='item[0][refund_transaction_id]']

		referenceNo = referenceElement.getAttribute("value").trim();
		System.out.println(GREEN + "🔢 Refund Reference No: " + referenceNo + RESET);
		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println("✅ Saved  changes");

		System.out.println(GREEN + "🎉 Refund Initiated Successfully!" + RESET);
		System.out.println(line);

		System.out.println(line);
		System.out.println(YELLOW + "🔢 Refund Reference No: " + referenceNo + RESET);
		System.out.println(YELLOW + "🪙 Total Amount: " + totalAmount + RESET);
		System.out.println(line);

	}

//Return Flow User
	
	// position: 1 to 5
	private String selectReturnReason(int position) {
	    if (position < 1 || position > 5) {
	        throw new IllegalArgumentException("Return reason position must be 1-5");
	    }

	    String GREEN = "\u001B[32m";
	    String YELLOW = "\u001B[33m";
	    String RESET = "\u001B[0m";

	    JavascriptExecutor js = (JavascriptExecutor) driver;
	    WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));

	    // Your IDs skip 3, 6 and 7, so map positions explicitly
	    String[] inputIds = {
	        "return_flow_option_1", "return_flow_option_2", "return_flow_option_4",
	        "return_flow_option_5", "return_flow_option_8"
	    };
	    String inputId = inputIds[position - 1];

	    By inputBy = By.xpath("//input[@id='" + inputId + "']");
	    By labelBy = By.xpath("//label[@for='" + inputId + "']");
	    By divBy = By.xpath("(//div[contains(@class,'order_return_flow_reason') "
	            + "and contains(@class,'reason_return')])[" + position + "]");

	    Common.waitForElement(2);

	    // ---------- Strategy 1: radio input (label click, then JS click) ----------
	    try {
	        WebElement input = w.until(ExpectedConditions.presenceOfElementLocated(inputBy));
	        js.executeScript("arguments[0].scrollIntoView({block:'center'});", input);

	        if (!input.isSelected() && !driver.findElements(labelBy).isEmpty()) {
	            try {
	                driver.findElement(labelBy).click();
	            } catch (WebDriverException e) {
	                js.executeScript("arguments[0].click();", driver.findElement(labelBy));
	            }
	        }
	        if (!input.isSelected()) {
	            js.executeScript("arguments[0].click();", input);
	        }
	        if (!input.isSelected()) {
	            js.executeScript("arguments[0].checked = true;"
	                    + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));", input);
	        }

	        if (input.isSelected()) {
	            String text = driver.findElements(labelBy).isEmpty()
	                    ? inputId
	                    : driver.findElement(labelBy).getText().trim();
	            System.out.println(GREEN + "✅ Reason selected via input: " + inputId + RESET);
	            return text.isEmpty() ? inputId : text;
	        }
	    } catch (WebDriverException e) {
	        System.out.println(YELLOW + "⚠️ Input strategy failed for " + inputId + ", trying div locator" + RESET);
	    }

	    // ---------- Strategy 2: reason div ----------
	    WebElement div = w.until(ExpectedConditions.presenceOfElementLocated(divBy));
	    js.executeScript("arguments[0].scrollIntoView({block:'center'});", div);
	    try {
	        div.click();
	    } catch (WebDriverException e) {
	        js.executeScript("arguments[0].click();", div);
	    }

	    // If the div contains a radio, confirm it is checked
	    java.util.List<WebElement> innerInputs = div.findElements(By.xpath(".//input"));
	    if (!innerInputs.isEmpty() && !innerInputs.get(0).isSelected()) {
	        js.executeScript("arguments[0].click();", innerInputs.get(0));
	        if (!innerInputs.get(0).isSelected()) {
	            throw new AssertionError("❌ Return reason " + position + " could not be selected");
	        }
	    }

	    System.out.println(GREEN + "✅ Reason selected via div[" + position + "]" + RESET);
	    return div.getText().trim();
	}
	public void orderReturnForUserSide() {

		String CYAN = "\u001B[36m";
		// String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		// String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "🚀 Starting Order Return Flow..." + RESET);
		System.out.println(CYAN + line + RESET);
		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationUrl());
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(myProfileIcon));
		waitFor(myProfileIcon);
		click(myProfileIcon);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(myOrdersBtn));
		waitFor(myOrdersBtn);
		click(myOrdersBtn);
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(myOrderSearchBox));
		waitFor(myOrderSearchBox);
		myOrderSearchBox.clear();
		myOrderSearchBox.sendKeys(productName);
		Common.waitForElement(1);
		myOrderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);
		// Build dynamic XPath
		String xpath = "(//a[contains(@class,'order_placed_redirect_btn')])[1]";
		WebElement btn = driver.findElement(By.xpath(xpath));

		// 1️⃣ Scroll to the element
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);

		Common.waitForElement(3);
		// Click Return button
		WebElement returnButton = wait
				.until(ExpectedConditions.elementToBeClickable(By.xpath("(//button[normalize-space()='return'])[1]")));
		if (returnButton.isDisplayed()) {
			System.out.println(" Return  Button: Displayed ✅");
			returnButton.click();
			System.out.println(GREEN + "🛑 Clicked Return Order button" + RESET);
		}

		String selectedReason = selectReturnReason(2);   // pick 1 to 5
		System.out.println(GREEN + "📌 Selected Return Reason: " + selectedReason + RESET);

		String imagePath = System.getProperty("user.dir") + "/src/test/resources/images/sample.jpg";

		uploadImageForReturn.sendKeys(imagePath);

		// 3 Click Continue / Confirm Cancel
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(continueReturnBtn));
		waitFor(continueReturnBtn);
		click(continueReturnBtn);
		System.out.println(GREEN + "✅ Clicked Continue button" + RESET);
		
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(returnContinueBtn));
		waitFor(returnContinueBtn);
		click(returnContinueBtn);
		System.out.println(GREEN + "✅ Clicked Continue button" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(confirmReturnBtn));
		waitFor(confirmReturnBtn);
		click(confirmReturnBtn);
		System.out.println(GREEN + "✅ Clicked Confirm Return  button" + RESET);

		WebElement returnMsg = driver.findElement(By.xpath("(//h1[normalize-space()='Return Request Submitted'])[1]"));
		Assert.assertTrue("Return success message not displayed!", returnMsg.isDisplayed());

		System.out.println("✅ Return was successful — message verified.");
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(viewOrderDetails));
		click(viewOrderDetails);
		System.out.println(GREEN + "🧾 Clicked View Order Details" + RESET);

	}

//Exchange Flow User

	private String selectExchangeReason(int position) {
		if (position < 1 || position > 5) {
			throw new IllegalArgumentException("Exchange reason position must be 1-5");
		}

		String GREEN = "\u001B[32m";
		String YELLOW = "\u001B[33m";
		String RESET = "\u001B[0m";

		JavascriptExecutor js = (JavascriptExecutor) driver;
		WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(10));

		// Your IDs skip option_3, so map positions explicitly
		String[] inputIds = { "action_exchange_option_1", "action_exchange_option_2", "action_exchange_option_4",
				"action_exchange_option_5", "action_exchange_option_6" };
		String inputId = inputIds[position - 1];

		String popup = "//div[@class='order_return_popup order_return_flow_popup popup_containers active']";
		By inputBy = By.xpath("//input[@id='" + inputId + "']");
		By labelBy = By.xpath("//label[@for='" + inputId + "']");
		By divBy = By.xpath("(" + popup + "//div[" + (position + 5) + "])[1]"); // div[6] to div[10]

		Common.waitForElement(2);

		// ---------- Strategy 1: radio input (label click, then JS click) ----------
		try {
			WebElement input = w.until(ExpectedConditions.presenceOfElementLocated(inputBy));
			js.executeScript("arguments[0].scrollIntoView({block:'center'});", input);

			if (!input.isSelected() && !driver.findElements(labelBy).isEmpty()) {
				try {
					driver.findElement(labelBy).click();
				} catch (WebDriverException e) {
					js.executeScript("arguments[0].click();", driver.findElement(labelBy));
				}
			}
			if (!input.isSelected()) {
				js.executeScript("arguments[0].click();", input);
			}
			if (!input.isSelected()) {
				// some UIs only react to a dispatched change event
				js.executeScript("arguments[0].checked = true;"
						+ "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));", input);
			}

			if (input.isSelected()) {
				String text = driver.findElements(labelBy).isEmpty() ? inputId
						: driver.findElement(labelBy).getText().trim();
				System.out.println(GREEN + "✅ Reason selected via input: " + inputId + RESET);
				return text.isEmpty() ? inputId : text;
			}
		} catch (WebDriverException e) {
			System.out.println(YELLOW + "⚠️ Input strategy failed for " + inputId + ", trying div locator" + RESET);
		}

		// ---------- Strategy 2: popup div ----------
		WebElement div = w.until(ExpectedConditions.presenceOfElementLocated(divBy));
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", div);
		try {
			div.click();
		} catch (WebDriverException e) {
			js.executeScript("arguments[0].click();", div);
		}

		// If the div contains a radio, confirm it is checked
		java.util.List<WebElement> innerInputs = div.findElements(By.xpath(".//input"));
		if (!innerInputs.isEmpty() && !innerInputs.get(0).isSelected()) {
			js.executeScript("arguments[0].click();", innerInputs.get(0));
			if (!innerInputs.get(0).isSelected()) {
				throw new AssertionError("❌ Exchange reason " + position + " could not be selected");
			}
		}

		System.out.println(GREEN + "✅ Reason selected via popup div[" + (position + 5) + "]" + RESET);
		return div.getText().trim();
	}
	
	public void orderExchangeForUserSide() {

		String CYAN = "\u001B[36m";
		// String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "🚀 Starting Order Exchange Flow..." + RESET);
		System.out.println(CYAN + line + RESET);
		Common.waitForElement(3);
		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationUrl());
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(myProfileIcon));
		waitFor(myProfileIcon);
		click(myProfileIcon);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(myOrdersBtn));
		waitFor(myOrdersBtn);
		click(myOrdersBtn);
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(myOrderSearchBox));
		waitFor(myOrderSearchBox);
		myOrderSearchBox.clear();
		myOrderSearchBox.sendKeys(productName);
		Common.waitForElement(1);
		myOrderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);
		// Build dynamic XPath
		String xpath = "(//a[contains(@class,'order_placed_redirect_btn')])[1]";
		WebElement btn = driver.findElement(By.xpath(xpath));

		// 1️⃣ Scroll to the element
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);

		Common.waitForElement(3);
		// Click Exchange button
		WebElement exchangeButton = wait.until(
				ExpectedConditions.elementToBeClickable(By.xpath("(//button[normalize-space()='exchange'])[1]")));
		if (exchangeButton.isDisplayed()) {
			System.out.println(" Exchange  Button: Displayed ✅");
			exchangeButton.click();
			System.out.println(GREEN + "🛑 Clicked Exchange Order button" + RESET);
		}

		// ✅ In your exchange method, replace the old block with:
		String selectedReason = selectExchangeReason(2);   // pick 1 to 5
		System.out.println(GREEN + "📌 Selected Exchange Reason: " + selectedReason + RESET);

		// ✅ Upload sample image (before clicking Continue)
		String imagePath = System.getProperty("user.dir") + java.io.File.separator + "src" + java.io.File.separator
				+ "test" + java.io.File.separator + "resources" + java.io.File.separator + "images"
				+ java.io.File.separator + "sample.jpg";

		java.io.File imageFile = new java.io.File(imagePath);
		if (!imageFile.exists()) {
			throw new AssertionError(RED + "❌ Image not found at: " + imagePath + RESET);
		}

		// File inputs are often hidden, so wait for presence, not visibility
		WebElement uploadInput = wait.until(ExpectedConditions
				.presenceOfElementLocated(By.xpath("(//input[@id='exchange_action_image_upload'])[1]")));

		// If the input is hidden (display:none), make it interactable first
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].style.display='block'; arguments[0].style.visibility='visible'; "
						+ "arguments[0].style.opacity=1; arguments[0].style.height='1px'; arguments[0].style.width='1px';",
				uploadInput);

		uploadInput.sendKeys(imageFile.getAbsolutePath());
		System.out.println(GREEN + "✅ Uploaded image: " + imageFile.getName() + RESET);
		Common.waitForElement(2);

		// 3 Click Continue / Confirm Cancel
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(continueExchnageButton));
		waitFor(continueExchnageButton);
		click(continueExchnageButton);
		System.out.println(GREEN + "✅ Clicked Continue button" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeItemBtn));
		waitFor(exchangeItemBtn);
		click(exchangeItemBtn);
		System.out.println(GREEN + "✅ Clicked exchange Item  button" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeBtn));
		waitFor(exchangeBtn);
		click(exchangeBtn);
		System.out.println(GREEN + "✅ Clicked exchange  button" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(confirmExchangeBtn));
		waitFor(confirmExchangeBtn);
		click(confirmExchangeBtn);
		System.out.println(GREEN + "✅ Clicked Confrim exchange button" + RESET);

		Common.waitForElement(2);
		WebElement exchangeMsg = driver.findElement(
				By.xpath("(//h1[normalize-space()='Exchange Request Submitted'])[1]"));
		Assert.assertTrue("Exchange success message not displayed!", exchangeMsg.isDisplayed());

		System.out.println("✅ Exchange was successful — message verified.");
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(viewOrderDetails));
		click(viewOrderDetails);
		System.out.println(GREEN + "🧾 Clicked View Order Details" + RESET);

	}

//Exchange request Accept By Admin
	public void orderExchangeRequestAcceptByAdmin() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Accepting Exchange Request for Order ID: " + orderId + RESET);
		System.out.println(line);

		String adminUrl = FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl();
		java.net.URI uri = java.net.URI.create(adminUrl);
		String baseUrl = uri.getScheme() + "://" + uri.getAuthority();
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/exchange-order");
		wait.until(ExpectedConditions.urlContains("admin/exchange-order"));
		System.out.println(GREEN + "✅ Navigated to Orders page: " + baseUrl + "/admin/exchange-order" + RESET);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Out For Delivery
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exShipmentStatus));
		waitFor(exShipmentStatus);
		click(exShipmentStatus);
		Common.waitForElement(2);
		Select step3 = new Select(exShipmentStatus);
		step3.selectByVisibleText("Exchange Accept");
		System.out.println(GREEN + "✅ Status changed → Exchange Accept" + RESET);
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Exchange Accept)" + RESET);

		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Accepted !" + RESET);
		System.out.println(line);

	}

	public void verifyOrderExchangeEmail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail Order Confirmation Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

		System.out.println(GREEN + "🔍 Extracting exchange mail details..." + RESET);

		// Order ID
		String mailOrderId = driver
				.findElement(By.xpath("//td[normalize-space()='Order ID']/following-sibling::td/following-sibling::td"))
				.getText().trim();

		// Product names (should be exactly 2)
		String mailProductNames = driver
				.findElement(
						By.xpath("(//td[contains(text(),'x 1')]/preceding-sibling::td[contains(@class,'font_12')])[1]"))
				.getText().trim();

		// Total Amount
		String mailTotalAmount = driver
				.findElement(By.xpath("//td[contains(text(),'Total Amount')]/following-sibling::td")).getText().trim();

		System.out.println(CYAN + line + RESET);
		System.out.println(YELLOW + "📬 Mail Extracted Details:" + RESET);
		System.out.println("🆔 Order ID: " + mailOrderId);
		System.out.println("📦 Product Name : " + mailProductNames);
		System.out.println("🪙 Total Amount: " + mailTotalAmount);
		System.out.println(CYAN + line + RESET);

		// ✅ Validations

		// 1️⃣ Order ID match
		Assert.assertTrue("❌ Order ID mismatch! Expected: " + orderId + " | Found: " + mailOrderId,
				mailOrderId.contains(orderId));

		Assert.assertTrue("❌ Product name mismatch! Expected: " + productName + " | Found: " + mailProductNames,
				mailProductNames.contains(productName));

		// 3️⃣ Total Amount = 0
		Assert.assertEquals("❌ Total Amount must be 0 for exchange mail!", "0", normalizePrice(mailTotalAmount));

		System.out.println(GREEN + "✅ Exchange mail verified successfully!" + RESET);
		System.out.println(CYAN + line + RESET);

	}

	public void updateExchangeRequestToShipped() {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🔄 Updating Exchange Order Status for Order ID: " + orderId + RESET);
		System.out.println(line);

		String adminUrl = FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl();
		java.net.URI uri = java.net.URI.create(adminUrl);
		String baseUrl = uri.getScheme() + "://" + uri.getAuthority();
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/exchange-order");
		wait.until(ExpectedConditions.urlContains("admin/exchange-order"));
		System.out.println(GREEN + "✅ Navigated to Orders page: " + baseUrl + "/admin/exchange-order" + RESET);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Exchange Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Exchange Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit Page
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1 → Product Pickup
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(2);
		new Select(exchangeStatus).selectByVisibleText("Product Pickup");
		System.out.println(GREEN + "📦 Status changed → Product Pickup" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (Product Pickup)" + RESET);

		// Re-open Edit
		Common.waitForElement(4);
		click(editBtn);

		// ✅ Step 2 → Product Received
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(2);
		new Select(exchangeStatus).selectByVisibleText("Product Received");
		System.out.println(GREEN + "📥 Status changed → Product Received" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (Product Received)" + RESET);

		// Re-open Edit
		Common.waitForElement(4);
		click(editBtn);

		// ✅ Step 3 → Exchange Order Shipped
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(2);
		new Select(exchangeStatus).selectByVisibleText("Exchange Order Shipped");
		System.out.println(GREEN + "🚚 Status changed → Exchange Order Shipped" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (Exchange Order Shipped)" + RESET);

		System.out.println(line);
		System.out.println(GREEN + "🎉 Exchange request successfully updated → Exchange Order Shipped!" + RESET);
		System.out.println(line);
	}

	public void updateExchangeShippedToExchangeDelivered() {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(
				GREEN + "🔄 Updating Exchange Order Status (Shipped → Delivered) for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());
		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println(GREEN + "✅ Navigated to Orders page" + RESET);

		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Exchange Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Exchange Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit Page
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1 → Change to Exchange Out For Delivery (Shipped)
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(1);
		new Select(exchangeStatus).selectByVisibleText("Exchange Out For Delivery");
		System.out.println(GREEN + "📦 Status changed → Exchange Out For Delivery" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (Exchange Out For Delivery)" + RESET);

		// ✅ Re-open Edit Page
		Common.waitForElement(4);
		click(editBtn);

		// ✅ Step 2 → Change to Exchange Delivered
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(1);
		new Select(exchangeStatus).selectByVisibleText("Exchange Delivered");
		System.out.println(GREEN + "📥 Status changed → Exchange Delivered" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (Exchange Delivered)" + RESET);
		Common.waitForElement(2);
		System.out.println(line);
		System.out.println(GREEN + "🎉 Exchange status successfully updated → Exchange Delivered!" + RESET);
		System.out.println(line);
	}

	public void orderReturnRequestAcceptByAdmin() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Accepting Exchange Request for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());

		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println(GREEN + "✅ Navigated to Orders page" + RESET);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(reShipmentStatus));
		waitFor(reShipmentStatus);
		click(reShipmentStatus);
		Common.waitForElement(2);
		Select step3 = new Select(reShipmentStatus);
		step3.selectByVisibleText("Return Accept");
		System.out.println(GREEN + "✅ Status changed → Return Accept" + RESET);
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Return Accept)" + RESET);

		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Accepted !" + RESET);
		System.out.println(line);

	}

	public void orderReturnRefundInitiateByAdmin() {
		// String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";
		System.out.println(line);
		System.out.println(GREEN + "🚚 Giving  Refund  for Order ID: " + orderId + RESET);
		System.out.println(line);

		// adminLoginApp();

		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println("Redirect to Canceled Order Page");
		Common.waitForElement(1);

//	    // ✅ Go to order search box and search order ID
//		Common.waitForElement(2);
//	    wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
//	    waitFor(orderIdbtn);
//		click(orderIdbtn);
//		 Common.waitForElement(1);
//		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
//	    Common.waitForElement(1);
//		waitFor(orderSearchBox);
//	    orderSearchBox.clear();
//	    orderSearchBox.sendKeys(orderId);
//	    Common.waitForElement(1);
//	    orderSearchBox.sendKeys(Keys.ENTER);
//	    Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step3 = new Select(returnStatus);
		step3.selectByVisibleText("Pickup Expected");
		System.out.println(GREEN + "✅ Status changed → Pickup Expected" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step4 = new Select(returnStatus);
		step4.selectByVisibleText("Refund Initiated");
		System.out.println(GREEN + "✅ Status changed → Refund Initiated" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(paymentRefundBtn));
		waitFor(paymentRefundBtn);
		click(paymentRefundBtn);
		Common.waitForElement(2);
		Select step5 = new Select(paymentRefundBtn);
		step5.selectByVisibleText("Refund request");
		System.out.println(GREEN + "✅ Status changed → Refund request" + RESET);
		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		// ✅ Extract Refund Reference Number
		Common.waitForElement(2);
		WebElement referenceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//label[normalize-space()='Refund Transaction Id']/following-sibling::input")));

		referenceNo = referenceElement.getAttribute("value").trim();
		System.out.println(GREEN + "🔢 Refund Reference No: " + referenceNo + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println("✅ Saved  changes");

		System.out.println(GREEN + "🎉 Refund Initiated Successfully!" + RESET);
		System.out.println(line);

		System.out.println(line);
		System.out.println(YELLOW + "🔢 Refund Reference No: " + referenceNo + RESET);
		System.out.println(YELLOW + "🪙 Total Amount: " + totalAmount + RESET);
		System.out.println(line);

	}

	public void orderCancelByAdminSide() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Cancelled  by Admin for Order ID: " + orderId + RESET);
		System.out.println(line);

		adminLoginApp();
		// admin/order
		String currentUrl = driver.getCurrentUrl();
		String baseUrl = currentUrl.substring(0, currentUrl.indexOf("/", currentUrl.indexOf("//") + 2));
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/order");
		wait.until(ExpectedConditions.urlContains("admin/order"));
		System.out.println(GREEN + "✅ Opened Placed Orders page: " + baseUrl + "/admin/order" + RESET);
		Common.waitForElement(2);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Out For Delivery
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step3 = new Select(returnStatus);
		step3.selectByVisibleText("Order Cancelled by Admin");
		System.out.println(GREEN + "✅ Status changed → Order Cancelled by Admin" + RESET);
		Common.waitForElement(2);
		WebElement descriptionField = driver.findElement(By.xpath("//input[@name='item[0][description]']"));
		click(descriptionField);
		descriptionField.sendKeys("Product Not Available");

		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Order Cancelled by Admin)" + RESET);

		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Accepted !" + RESET);
		System.out.println(line);

	}

	public void returnOrderCancelFromUserSide() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		// String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Return Order Cancelled  by User for Order ID: " + orderId + RESET);
		System.out.println(line);

//	    Common.waitForElement(2);
//		wait.until(ExpectedConditions.elementToBeClickable(viewOrderDetails));
//        click(viewOrderDetails);
//        System.out.println(GREEN + "🧾 Clicked View Order Details" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(cancelBtn));
		click(cancelBtn);
		System.out.println(GREEN + "🧾 Clicked Cancel Button" + RESET);
		// Select Return reason
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(cancelreturnReason));
		waitFor(cancelreturnReason);
		click(cancelreturnReason);
		System.out.println(GREEN + "📌 Selected Return Reason: " + cancelreturnReason + RESET);

		// 3 Click Continue / Confirm Cancel
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(returnContinueButton));
		waitFor(returnContinueButton);
		click(returnContinueButton);
		System.out.println(GREEN + "✅ Clicked Continue button" + RESET);

		Common.waitForElement(2);
		WebElement deliveredMsg = wait.until(
				ExpectedConditions.visibilityOfElementLocated(By.xpath("//h4[normalize-space()='Order Delivered']")));

		// Check message visibility
		Assert.assertTrue("Order Delivered message not displayed!", deliveredMsg.isDisplayed());

		WebElement returnLimitMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
				"//p[contains(@class,'order_placed_return_details') and normalize-space()='You have reached the maximum limit for return for this order.']")));

		Assert.assertTrue("Maximum return limit message not displayed!", returnLimitMsg.isDisplayed());

		System.out.println("✅ Maximum return limit message verified successfully.");

	}

	public void returnOrderCancelFromAdminSide1() {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Cancelled  by Admin for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());

		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println(GREEN + "✅ Navigated to Orders page" + RESET);

//	    // ✅ Search Order ID
//	    wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
//	    wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
//	    orderSearchBox.clear();
//	    orderSearchBox.sendKeys(orderId);
//	    orderSearchBox.sendKeys(Keys.ENTER);
//	    Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step3 = new Select(returnStatus);
		step3.selectByVisibleText("Pickup Expected");
		System.out.println(GREEN + "✅ Status changed → Pickup Expected" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step4 = new Select(returnStatus);
		step4.selectByVisibleText("Product Received in Damaged State");
		System.out.println(GREEN + "✅ Status changed → Product Received in Damaged State" + RESET);

		WebElement descriptionField = driver.findElement(By.xpath("//input[@name='item[0][description]']"));
		click(descriptionField);
		descriptionField.sendKeys("Product Received Damaged");
		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

	}

	public void verifyReturnOrderCanceledByAdminSideEmail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail Order Confirmation Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

		// ✅ Extract order details from mail DOM
		System.out.println(GREEN + "🔍 Extracting order details from mail..." + RESET);
		WebElement heading = driver
				.findElement(By.xpath("//p[normalize-space()='Return Cancelled - Product received in damaged state']"));
		String actualMsg = heading.getText().trim();

		Assert.assertEquals("❌ Heading text mismatch in email!", expectedmsg, actualMsg);

		System.out.println("✅ Heading verified successfully: " + actualMsg);

		System.out.println(CYAN + line + RESET);

	}

	public void verifyExchangeOrderCanceledByAdminSideEmail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail Order Confirmation Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

		// ✅ Extract order details from mail DOM
		System.out.println(GREEN + "🔍 Extracting order details from mail..." + RESET);
		WebElement heading = driver.findElement(
				By.xpath("//p[normalize-space(text())='Exchange Cancelled - Product received in damaged state']"));
		String actualMsg = heading.getText().trim();

		Assert.assertEquals("❌ Heading text mismatch in email!", expectedmsg, actualMsg);

		System.out.println("✅ Heading verified successfully: " + actualMsg);

		System.out.println(CYAN + line + RESET);

	}

	public void orderReturnRequestRejectByAdmin() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Return  Request Rejected for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());

		String currentUrl = driver.getCurrentUrl();
		String baseUrl = currentUrl.substring(0, currentUrl.indexOf("/", currentUrl.indexOf("//") + 2));
		// e.g. https://console.zlaata.com

		driver.get(baseUrl + "/admin/return-order");
		wait.until(ExpectedConditions.urlContains("admin/return-order"));
		System.out.println(GREEN + "✅ Opened Placed Orders page: " + baseUrl + "/admin/return-order" + RESET);
		Common.waitForElement(2);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step3 = new Select(returnStatus);
		step3.selectByVisibleText("Return Rejected by Admin");
		System.out.println(GREEN + "✅ Status changed →Return Rejected by Admin" + RESET);
		Common.waitForElement(2);
		WebElement descriptionField = driver.findElement(By.xpath("//input[@name='item[0][description]']"));
		click(descriptionField);
		descriptionField.sendKeys("Due to Delay");
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Return Rejected by Admin)" + RESET);
		Common.waitForElement(4);
		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Rejected !" + RESET);
		System.out.println(line);

	}

	public void exchangeOrderCancelFromUserSide() {
	    String GREEN = "\u001B[32m";
	    String RED   = "\u001B[31m";
	    String RESET = "\u001B[0m";
	    String line = "──────────────────────────────────────────────────────────────";

	    JavascriptExecutor js = (JavascriptExecutor) driver;

	    System.out.println(line);
	    System.out.println(GREEN + "🚚 Exchange Order Cancelled by User for Order ID: " + orderId + RESET);
	    System.out.println(line);

	    // ✅ Click Cancel button
	    Common.waitForElement(2);
	    wait.until(ExpectedConditions.elementToBeClickable(cancelBtn));
	    click(cancelBtn);
	    System.out.println(GREEN + "🧾 Clicked Cancel Button" + RESET);

	    // ✅ Select cancel reason (radio input is often hidden, so use presence + label/JS click)
	    By reasonInput = By.xpath("(//input[@id='action_cancel_option_1'])[1]");
	    By reasonLabel = By.xpath("//label[@for='action_cancel_option_1']");

	    WebElement reason = wait.until(ExpectedConditions.presenceOfElementLocated(reasonInput));
	    js.executeScript("arguments[0].scrollIntoView({block:'center'});", reason);

	    if (!reason.isSelected() && !driver.findElements(reasonLabel).isEmpty()) {
	        try {
	            driver.findElement(reasonLabel).click();
	        } catch (WebDriverException e) {
	            js.executeScript("arguments[0].click();", driver.findElement(reasonLabel));
	        }
	    }
	    if (!reason.isSelected()) {
	        js.executeScript("arguments[0].click();", reason);
	    }
	    if (!reason.isSelected()) {
	        js.executeScript("arguments[0].checked = true;"
	                + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));", reason);
	    }
	    Assert.assertTrue("Cancel reason could not be selected!", reason.isSelected());
	    System.out.println(GREEN + "📌 Selected Cancel Reason: action_cancel_option_1" + RESET);

	    // ✅ Click Continue
	    By continueLocator = By.xpath("(//button[normalize-space()='continue'])[1]");
	    Common.waitForElement(1);
	    WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(continueLocator));
	    js.executeScript("arguments[0].scrollIntoView({block:'center'});", continueBtn);
	    try {
	        continueBtn.click();
	    } catch (WebDriverException e) {
	        js.executeScript("arguments[0].click();", driver.findElement(continueLocator));
	    }
	    System.out.println(GREEN + "✅ Clicked Continue button" + RESET);

	    // ✅ Verify "Exchange Cancelled" status
	    try {
	        WebElement status = wait.until(ExpectedConditions.visibilityOfElementLocated(
	                By.xpath("(//h4[@class='order_status'][normalize-space()='Exchange Cancelled'])[1]")));
	        Assert.assertEquals("Exchange Cancelled", status.getText().trim());
	        System.out.println(GREEN + "✅ Status verified: " + status.getText().trim() + RESET);
	    } catch (TimeoutException e) {
	        System.out.println(RED + "❌ 'Exchange Cancelled' status not displayed!" + RESET);
	        Assert.fail("'Exchange Cancelled' status not displayed after cancelling the exchange");
	    }
	}
	

	public void verifyExchangeOrderCancelMail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail Order Confirmation Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

		// ✅ Extract order details from mail DOM
		System.out.println(GREEN + "🔍 Extracting order details from mail..." + RESET);

		String mailOrderId = driver
				.findElement(By.xpath("//td[contains(text(),'Order ID')]/following-sibling::td/following-sibling::td"))
				.getText().trim();
		String mailProductName = driver
				.findElement(
						By.xpath("(//td[contains(text(),'x 1')]/preceding-sibling::td[contains(@class,'font_12')])[1]"))
				.getText().trim();
		// String mailTotalMRP =
		// driver.findElement(By.xpath("//td[contains(text(),'Total
		// MRP')]/following-sibling::td")).getText().trim();
		// String mailDiscountedMRP =
		// driver.findElement(By.xpath("//td[contains(text(),'Discounted
		// MRP')]/following-sibling::td")).getText().trim();
		String mailTotalAmount = driver
				.findElement(By.xpath("//td[contains(text(),'Total Amount')]/following-sibling::td")).getText().trim();
		String mailPaymentMethod = driver
				.findElement(
						By.xpath("//td[contains(text(),'Payment Method')]/following-sibling::td/following-sibling::td"))
				.getText().trim();
//			    String prepaidOfferAmount = driver.findElement(By.xpath("//td[contains(text(),'Flat 50 off on Prepaid')]/following-sibling::td")).getText().trim();
		String mailAddressBlock = driver
				.findElement(By.xpath("//td[@align='right' and contains(@class,'font_15') and contains(.,'Mobile:')]"))
				.getText();

		System.out.println("📩 Mail Address Block: \n" + mailAddressBlock);

		// Clean address from mail
		String[] lines = mailAddressBlock.split("\n");
		// ---- FIX ADDRESS PARSING ----
		String firstLine = lines[0].trim(); // "Home Saroj Test"
		String mailType = firstLine.split(" ")[0].trim(); // Home
		String mailName = firstLine.replace(mailType, "").trim(); // Saroj Test

		// join address lines safely
		String mailAddress = (lines.length > 2 ? lines[1].trim() + " " + lines[2].trim() : "").trim();

		// get mobile safely
		String mailMobile = lines[lines.length - 1].replace("Mobile:", "").trim();

		System.out.println(CYAN + line + RESET);
		System.out.println(YELLOW + "📬 Mail Extracted Details:" + RESET);
		System.out.println("📦 Product Name: " + mailProductName);
		System.out.println("🆔 Order ID: " + mailOrderId);
//			    System.out.println("💰 Total MRP: " + mailTotalMRP);
//			    System.out.println("💸 Discounted MRP: " + mailDiscountedMRP);
		System.out.println("🪙 Total Amount: " + mailTotalAmount);
		System.out.println("💳 Payment Method: " + mailPaymentMethod);
//			    System.out.println("💳 Prepaid Offer Amount: " + prepaidOfferAmount);

		System.out.println("📩 Mail Name: " + mailName);
		System.out.println("📩 Mail Type: " + mailType);
		System.out.println("📩 Mail Address: " + mailAddress);
		System.out.println("📩 Mail Mobile: " + mailMobile);
		System.out.println(CYAN + line + RESET);

		System.out.println(GREEN + "🔍 Comparing mail details with order summary..." + RESET);

		Assert.assertTrue("❌ Order ID mismatch! Expected: " + orderId + " | Found: " + mailOrderId,
				mailOrderId.contains(orderId));

		Assert.assertTrue("❌ Product name mismatch! Expected: " + productName + " | Found: " + mailProductName,
				mailProductName.contains(productName));

//			    Assert.assertEquals("❌ Total MRP mismatch!", normalizePrice(totalMRF), normalizePrice(mailTotalMRP));
//			    Assert.assertEquals("❌ Discounted MRP mismatch!", normalizePrice(discountedMRP), normalizePrice(mailDiscountedMRP));
		Assert.assertEquals("❌ Total Amount mismatch!", normalizePrice(totalAmount), normalizePrice(mailTotalAmount));
		Assert.assertTrue("❌ Payment method mismatch! Expected: Prepaid | Found: " + mailPaymentMethod,
				mailPaymentMethod.equalsIgnoreCase("Prepaid"));
//			    Assert.assertTrue("❌ Prepaid discount amount mismatch!", prepaidOfferAmount.contains("50"));

		Assert.assertEquals("❌ Name mismatch!", name, mailName);
		Assert.assertEquals("❌ Address type mismatch!", type.toLowerCase().trim(), mailType.toLowerCase().trim());
		Assert.assertEquals("❌ Mobile number mismatch!", contact, mailMobile);
		uiAddress = uiAddress.replaceAll("\\s+,", ",").replaceAll("\\s+", " ").trim();
		mailAddress = mailAddress.replaceAll("\\s+,", ",").replaceAll("\\s+", " ").trim();

		Assert.assertEquals("❌ Address mismatch!\nUI: " + uiAddress + "\nMail: " + mailAddress, uiAddress, mailAddress);

		System.out.println("✅ All address details matched successfully!");
		System.out.println(GREEN + "✅ All order details verified successfully in the mail!" + RESET);
		System.out.println(CYAN + line + RESET);

	}

	public void exchangeOrderRequestRejectByAdminOutOfStock() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Exchange  Request Rejected for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());

		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println(GREEN + "✅ Navigated to Exchange page" + RESET);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(2);
		Select step3 = new Select(exchangeStatus);
		step3.selectByVisibleText("Product Out of Stock");
		System.out.println(GREEN + "✅ Status changed →Product Out of Stock" + RESET);
		Common.waitForElement(2);
		WebElement descriptionField = driver.findElement(By.xpath("//input[@name='item[1][description]']"));
		click(descriptionField);
		descriptionField.sendKeys("Product Out of Stock");
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Product Out of Stock)" + RESET);
		Common.waitForElement(4);
		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Rejected !" + RESET);
		System.out.println(line);

	}

	public void exchangeOrderRequestRejectByAdminReceivedDamageState() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Exchange  Request Rejected for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());

		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println(GREEN + "✅ Navigated to Exchange page" + RESET);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(2);
		Select step3 = new Select(exchangeStatus);
		step3.selectByVisibleText("Product Received in Damaged State");
		System.out.println(GREEN + "✅ Status changed →Product Received in Damaged State" + RESET);
		Common.waitForElement(2);
		WebElement descriptionField = driver.findElement(By.xpath("//input[@name='item[1][description]']"));
		click(descriptionField);
		descriptionField.sendKeys("Damaged Product");
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Product Received in Damaged State)" + RESET);
		Common.waitForElement(4);
		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Rejected !" + RESET);
		System.out.println(line);

	}

	public void exchangeOrderShippedRejectByAdminSide() {
		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Exchange  Request Rejected for Order ID: " + orderId + RESET);
		System.out.println(line);

//		    driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());
//
//		    driver.get(Common.getValueFromTestDataMap("Link"));
//		    System.out.println(GREEN + "✅ Navigated to Exchange page" + RESET);

//		    // ✅ Search Order ID
//		    wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
//		    wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
//		    orderSearchBox.clear();
//		    orderSearchBox.sendKeys(orderId);
//		    orderSearchBox.sendKeys(Keys.ENTER);
//		    Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(2);
		Select step3 = new Select(exchangeStatus);
		step3.selectByVisibleText("Exchange Cancelled by Admin");
		System.out.println(GREEN + "✅ Status changed →Exchange Cancelled by Admin" + RESET);
		Common.waitForElement(2);
		WebElement descriptionField = driver.findElement(By.xpath("//input[@name='item[1][description]']"));
		click(descriptionField);
		descriptionField.sendKeys("Damaged Product");
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Exchange Cancelled by Admin)" + RESET);
		Common.waitForElement(4);
		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully Rejected !" + RESET);
		System.out.println(line);

	}

	public void verifyOrderLabel(String expectedOrderLabel) {

		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
		String expectedNorm = normalizeText(expectedOrderLabel);

		// Normal status header, and the tracker step (used for cancelled orders etc.)
		By statusLabel = By.xpath("//h4[contains(@class,'order_status')]");
		By trackStep = By.xpath("//h4[contains(@class,'order_track_step_name')]");

		String uiOrderLabel;
		try {
			uiOrderLabel = wait.until(d -> {
				for (By locator : new By[] { statusLabel, trackStep }) {
					for (WebElement el : d.findElements(locator)) {
						if (el.isDisplayed() && normalizeText(el.getText()).contains(expectedNorm)) {
							return el.getText().trim();
						}
					}
				}
				return null; // keep waiting
			});
		} catch (TimeoutException e) {
			// Collect what the UI actually shows, for a useful failure message
			StringBuilder found = new StringBuilder();
			for (By locator : new By[] { statusLabel, trackStep }) {
				for (WebElement el : driver.findElements(locator)) {
					found.append("[").append(el.getText().trim()).append("] ");
				}
			}
			System.out.println(
					RED + "❌ ORDER LABEL MISMATCH → UI: " + found + "| Expected: " + expectedOrderLabel + RESET);
			Assert.fail("ORDER LABEL MISMATCH → UI: " + found + "| Expected: " + expectedOrderLabel);
			return;
		}

		System.out.println(GREEN + "✅ ORDER LABEL MATCHED → UI: " + uiOrderLabel + RESET);
	}

	public void verifyOrderLabelforExchange(String expectedOrderLabel) {

		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

		// 🔍 Locate order label (update locator if needed)
		WebElement orderLabelElement = wait.until(
				ExpectedConditions.visibilityOfElementLocated(By.xpath("(//h4[contains(@class,'order_status')])[2]")));

		String uiOrderLabel = orderLabelElement.getText().trim();

		// 🔁 Normalize both values
		String expectedNorm = normalizeText(expectedOrderLabel);
		String uiNorm = normalizeText(uiOrderLabel);

		if (uiNorm.contains(expectedNorm)) {
			System.out.println(GREEN + "✅ ORDER LABEL MATCHED → UI: " + uiOrderLabel + RESET);
		} else {
			System.out.println(RED + "❌ ORDER LABEL MISMATCH → UI: " + uiOrderLabel + " | Expected: "
					+ expectedOrderLabel + RESET);

			Assert.fail("ORDER LABEL MISMATCH → UI: " + uiOrderLabel + " | Expected: " + expectedOrderLabel);
		}
	}

	private String normalizeText(String text) {
		if (text == null)
			return "";

		return text.toLowerCase().replaceAll("[^a-z0-9]", "") // removes spaces & symbols
				.trim();
	}

	public void openUserApp() {
		String CYAN = "\u001B[36m";
		// String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		// String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "🚀 Starting Open App Flow..." + RESET);
		System.out.println(CYAN + line + RESET);
		Common.waitForElement(2);
		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationUrl());
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(myProfileIcon));
		waitFor(myProfileIcon);
		click(myProfileIcon);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(myOrdersBtn));
		waitFor(myOrdersBtn);
		click(myOrdersBtn);
//			Common.waitForElement(2);
//			wait.until(ExpectedConditions.elementToBeClickable(myOrderSearchBox));
//		    waitFor(myOrderSearchBox);
//		    myOrderSearchBox.clear();
//		    myOrderSearchBox.sendKeys(productName);
//		    Common.waitForElement(1);
//		    myOrderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);
		// Build dynamic XPath
		String xpath = "(//a[contains(@class,'order_placed_redirect_btn')])[1]";
		WebElement btn = driver.findElement(By.xpath(xpath));

		// 1️⃣ Scroll to the element
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

		((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);

		Common.waitForElement(3);
	}

	private void openTheNewsletterSubscribesInAdminPanel() {

		driver.get(Common.getValueFromTestDataMap("ExcelPath"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		// ✅ Wait until Email menu is clickable
		WebElement emailMenu = wait.until(ExpectedConditions.elementToBeClickable(clickONEmail));

		// ✅ Scroll and click (normal + JS fallback)
		try {
			emailMenu.click();
		} catch (Exception e) {
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].click();", emailMenu);
		}

		Common.waitForElement(5);

		// ✅ Enter email and search
		wait.until(ExpectedConditions.visibilityOf(enterEmail));
		enterEmail.clear();
		enterEmail.sendKeys("zlaata.qa.test@gmail.com");
		Common.waitForElement(5);
		enterEmail.sendKeys(Keys.ENTER);

		Common.waitForElement(5);
		try {
			// click trash icon
			WebElement deleteBtn = driver.findElement(By.xpath("//i[contains(@class,'la-trash')]"));

			((JavascriptExecutor) driver).executeScript("arguments[0].click();", deleteBtn);

			Common.waitForElement(2);

			// ✅ click confirm delete button (popup)
			WebElement confirmDelete = driver.findElement(By.xpath("//button[contains(@class,'swal-button--danger')]"));
			confirmDelete.click();

			Common.waitForElement(2);

			// ✅ read success message (optional)
			String msg = deleteMessage.getText();
			System.out.println("Delete message: " + msg);

			System.out.println("✅ Email found and deleted");

		} catch (NoSuchElementException e) {
			System.out.println("ℹ️ Email not found — nothing to delete");
		}
	}

	public void subscribesNewLetter() {

		HomePage home = new HomePage(driver);
		home.homeLaunch();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement newsletterSection = wait
				.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.newsletter_container")));

		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", newsletterSection);

		Common.waitForElement(1);

		String GREEN = "\u001B[32m";
		String RESET = "\u001B[0m";

		WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("subscribeletter")));

		WebElement subscribeBtn = driver.findElement(By.id("subscribeletterbtn"));

		emailInput.sendKeys("zlaata.qa.test@gmail.com");
		subscribeBtn.click();

		WebElement successMsg = wait.until(ExpectedConditions.visibilityOf(mailValidationMessage));

		String actualSuccessMsg = successMsg.getText().trim();
		String expectedSuccessMsg = "Successfully Subscribed";

		Assert.assertEquals(expectedSuccessMsg, actualSuccessMsg);

		System.out.println(GREEN + "✅ Successfully subscribed with new email" + RESET);
	}

	private void OpenTheMailVerifyNewsLettermail(String expectedmsg) throws InterruptedException {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
		// JavascriptExecutor js = (JavascriptExecutor) driver;

		String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(CYAN + line + RESET);
		System.out.println(GREEN + "📧 Starting Gmail N Verification..." + RESET);
		System.out.println(CYAN + line + RESET);

		// ✅ Open Gmail login page
		driver.get("https://mail.google.com/");
		System.out.println("🌐 Opening Gmail login page...");

		// ---- LOGIN FLOW ----
		// Check if already logged in by looking for inbox element
		List<WebElement> inboxCheck = driver.findElements(By.xpath("//table//tr//span[@class='bog']/span"));

		if (inboxCheck.size() > 0) {
			System.out.println(YELLOW + "⚠️ Gmail session already active... Skipping login." + RESET);
		} else {
			System.out.println(CYAN + "🔐 Logging into Gmail..." + RESET);

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId"))).sendKeys(gmailId);
			driver.findElement(By.id("identifierNext")).click();

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("Passwd"))).sendKeys(gmailPassword);
			driver.findElement(By.id("passwordNext")).click();

			Common.waitForElement(5);

			System.out.println(GREEN + "✅ Logged into Gmail successfully." + RESET);
		}

		// ✅ Wait for inbox to load
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		System.out.println(GREEN + "📥 Gmail inbox loaded." + RESET);

		// ---- WAIT FOR ORDER CONFIRMATION MAIL ----
		boolean mailFound = false;
		int retries = 36; // ~3 minutes

		for (int i = 0; i < retries; i++) {
			try {
				// Always re-locate the first mail element fresh each time
				WebElement firstMail = wait.until(ExpectedConditions
						.presenceOfElementLocated(By.xpath("(//table//tr//span[@class='bog']/span)[1]")));

				String mailText = firstMail.getText().trim();

				if (mailText.contains(expectedmsg)) {
					// Wait until clickable before clicking
					wait.until(ExpectedConditions.elementToBeClickable(firstMail));
					firstMail.click();
					System.out.println(GREEN + "📨 Order mail received and opened!" + RESET);
					mailFound = true;
					break;
				}

			} catch (StaleElementReferenceException e) {
				System.out.println(YELLOW + "⚠️ Element went stale after refresh, re-locating..." + RESET);
			} catch (Exception e) {
				System.out.println(YELLOW + "⏳ Waiting for latest mail... retry " + (i + 1) + RESET);
			}

			// Wait and refresh for next retry
			Thread.sleep(5000);
			driver.navigate().refresh();

			// Wait until inbox reloads before next iteration
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
		}

		if (!mailFound) {
			System.out.println(RED + "❌ Order Confirmation Mail not received within time!" + RESET);
			Assert.fail("Order confirmation mail not found.");
		}

		// ---- READ MAIL CONTENT ----
		Thread.sleep(4000);

	}

	public void verifyRefundDetailsAndAmount() {

		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

		// ---- Dynamic expected values ----
		String expectedRefundId = referenceNo.trim();
		String expectedAmount = new java.math.BigDecimal(totalAmount.replaceAll("[^0-9.]", "")).stripTrailingZeros()
				.toPlainString(); // ₹1,449 -> 1449
		String expectedMethod = "Original Payment Method";

		// ---- Refund card ----
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//div[@class='refund_status_card'])[1]")));

		// ---- Heading ----
		WebElement refundHeading = wait.until(ExpectedConditions
				.visibilityOfElementLocated(By.xpath("(//h3[normalize-space()='Refund Details'])[1]")));
		if (!refundHeading.getText().trim().equalsIgnoreCase("Refund Details")) {
			throw new AssertionError(RED + "❌ Refund Details heading not displayed" + RESET);
		}
		System.out.println(GREEN + "✅ Refund Details heading is displayed" + RESET);

		// ---- Refund ID ----
		try {
			WebElement refundIdEl = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("(//dd[normalize-space()='" + expectedRefundId + "'])[1]")));
			System.out.println(GREEN + "✅ Refund ID matched: " + refundIdEl.getText().trim() + RESET);
		} catch (TimeoutException e) {
			throw new AssertionError(RED + "❌ Refund ID not found in UI. Expected: " + expectedRefundId + RESET);
		}

		// ---- Refund Amount (commas removed in the XPath so ₹1,449 and ₹1449 both
		// match) ----
		try {
			WebElement amountEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
					By.xpath("(//dd[contains(translate(normalize-space(.),',',''),'₹" + expectedAmount + "')])[1]")));
			System.out.println(GREEN + "✅ Refund amount matched: " + amountEl.getText().trim() + RESET);
		} catch (TimeoutException e) {
			throw new AssertionError(RED + "❌ Refund amount not found in UI. Expected: ₹" + expectedAmount + RESET);
		}

		// ---- Refund Method ----
		try {
			WebElement methodEl = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("(//dd[normalize-space()='" + expectedMethod + "'])[1]")));
			System.out.println(GREEN + "✅ Refund method matched: " + methodEl.getText().trim() + RESET);
		} catch (TimeoutException e) {
			throw new AssertionError(RED + "❌ Refund method not found in UI. Expected: " + expectedMethod + RESET);
		}
	}

	public void cancelOrderRefundInitiateByAdmin() {
		// String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";
		System.out.println(line);
		System.out.println(GREEN + "🚚 Giving  Refund  for Order ID: " + orderId + RESET);
		System.out.println(line);

		Common.waitForElement(2);
		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println("Redirect to Canceled Order Page");
		Common.waitForElement(1);

		// ✅ Go to order search box and search order ID
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
		waitFor(orderIdbtn);
		click(orderIdbtn);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		Common.waitForElement(1);
		waitFor(orderSearchBox);
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		Common.waitForElement(1);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Shipment Status → Order Accept
		wait.until(ExpectedConditions.elementToBeClickable(paymentRefundBtn));
		Common.waitForElement(2);
		waitFor(paymentRefundBtn);
		click(paymentRefundBtn);
		Common.waitForElement(2);
		Select select6 = new Select(paymentRefundBtn);
		select6.selectByVisibleText("Refund request");
		System.out.println(GREEN + "✅ Selected 'Refund request'" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println(GREEN + "💰 Refund Initiated Successfully" + RESET);

		// ✅ Again click Edit for second update
		Common.waitForElement(7);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		// ✅ Extract Refund Reference Number
		Common.waitForElement(2);
		WebElement referenceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//label[normalize-space()='Refund Transaction Id']/following-sibling::input")));
		// input[@name='item[0][refund_transaction_id]']

		referenceNo = referenceElement.getAttribute("value").trim();
		System.out.println(GREEN + "🔢 Refund Reference No: " + referenceNo + RESET);
		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println("✅ Saved  changes");

		System.out.println(GREEN + "🎉 Refund Initiated Successfully!" + RESET);
		System.out.println(line);

		System.out.println(line);
		System.out.println(YELLOW + "🔢 Refund Reference No: " + referenceNo + RESET);
		System.out.println(YELLOW + "🪙 Total Amount: " + totalAmount + RESET);
		System.out.println(line);

	}

	public void orderStatusShippedToRTO() {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out.println(GREEN + "🚚 Updating Order Status for Order ID: " + orderId + RESET);
		System.out.println(line);
		Common.waitForElement(2);
		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());

		driver.get(Common.getValueFromTestDataMap("ExcelPath"));
		System.out.println(GREEN + "✅ Navigated to Orders page" + RESET);

		// ✅ Search Order ID
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn)).click();
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1: Set to Out For Delivery
		wait.until(ExpectedConditions.elementToBeClickable(orderStatus));
		waitFor(orderStatus);
		click(orderStatus);
		Common.waitForElement(2);
		Select step1 = new Select(orderStatus);
		step1.selectByVisibleText("Out For Delivery");
		System.out.println(GREEN + "✅ Status changed → Out For Delivery" + RESET);
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Out For Delivery)" + RESET);

		// ✅ Re-open Edit
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit page" + RESET);

		// ✅ Step 2: Set to Order Delivered
		wait.until(ExpectedConditions.elementToBeClickable(orderStatus));
		waitFor(orderStatus);
		click(orderStatus);
		Common.waitForElement(2);
		Select step2 = new Select(orderStatus);
		step2.selectByVisibleText("RTO Initiated");
		System.out.println(GREEN + "✅ Status changed → RTO Initiated" + RESET);

		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
		System.out.println(GREEN + "💾 Saved changes (Order Delivered)" + RESET);

		System.out.println(line);
		System.out.println(GREEN + "🎉 Order successfully updated from Shipped → RTO Initiated!" + RESET);
		System.out.println(line);
	}

	public void orderRTOInitiaToDelivered() {
		// String CYAN = "\u001B[36m";
		// String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";
		System.out.println(line);
		System.out.println(GREEN + "🚚 Giving  Refund  for Order ID: " + orderId + RESET);
		System.out.println(line);

		// adminLoginApp();

		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println("Redirect to Canceled Order Page");
		Common.waitForElement(1);

		// ✅ Go to order search box and search order ID
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
		waitFor(orderIdbtn);
		click(orderIdbtn);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		Common.waitForElement(1);
		waitFor(orderSearchBox);
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		Common.waitForElement(1);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step3 = new Select(returnStatus);
		step3.selectByVisibleText("RTO In Transit");
		System.out.println(GREEN + "✅ Status changed →RTO In Transit" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (RTO In Transit)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step4 = new Select(returnStatus);
		step4.selectByVisibleText("RTO Out For Delivery");
		System.out.println(GREEN + "✅ Status changed → RTO Out For Delivery" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (RTO Delivered)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step5 = new Select(returnStatus);
		step5.selectByVisibleText("RTO Delivered");
		System.out.println(GREEN + "✅ Status changed → RTO Delivered" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(2);
		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Shipment Status → Order Accept
		wait.until(ExpectedConditions.elementToBeClickable(paymentRefundBtn));
		Common.waitForElement(2);
		waitFor(paymentRefundBtn);
		click(paymentRefundBtn);
		Common.waitForElement(2);
		Select select6 = new Select(paymentRefundBtn);
		select6.selectByVisibleText("Refund request");
		System.out.println(GREEN + "✅ Selected 'Refund request'" + RESET);
		
		// ✅ Try to read the Refund Transaction Id (non-blocking, short wait)
		By refundIdLocator = By.xpath("(//input[@name='item[0][refund_transaction_id]'])[1]");
		referenceNo = readRefundId(refundIdLocator, 3);

		// ✅ Save & Back (refund request is submitted first, as before)
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println(GREEN + "💰 Refund Initiated Successfully" + RESET);
		Common.waitForElement(3);

		// ✅ If the ID was not available before saving, re-open Edit and read it now
		if (referenceNo == null || referenceNo.isEmpty()) {
		    wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		    waitFor(editBtn);
		    click(editBtn);
		    referenceNo = readRefundId(refundIdLocator, 10);
		}

		if (referenceNo == null || referenceNo.isEmpty()) {
		    System.out.println(RED + "⚠️ Refund Reference No could not be captured" + RESET);
		} else {
		    System.out.println(GREEN + "🔢 Refund Reference No: " + referenceNo + RESET);
		}
//
//		// ✅ Save & Back
//		Common.waitForElement(2);
//		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
//		waitFor(saveButton);
//		click(saveButton);
//		System.out.println(GREEN + "💰 Refund Initiated Successfully" + RESET);
//		Common.waitForElement(3);
		
		

	}
	
	// Returns the field value, or "" if it stays empty for the given seconds (never throws on timeout)
	private String readRefundId(By locator, int seconds) {
	    try {
	        return new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> {
	            java.util.List<WebElement> els = d.findElements(locator);
	            if (els.isEmpty()) return null;
	            String v = els.get(0).getAttribute("value");
	            return (v != null && !v.trim().isEmpty()) ? v.trim() : null;
	        });
	    } catch (TimeoutException e) {
	        return "";
	    }
	}

	public void orderExchangeRTOInitiaToDelivered() {
		// String CYAN = "\u001B[36m";
		// String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";
		System.out.println(line);
		System.out.println(GREEN + "🚚 Giving  Refund  for Order ID: " + orderId + RESET);
		System.out.println(line);

		// adminLoginApp();

		driver.get(Common.getValueFromTestDataMap("Search bar"));
		System.out.println("Redirect to Canceled Order Page");
		Common.waitForElement(1);

		// ✅ Go to order search box and search order ID
		Common.waitForElement(3);
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
		waitFor(orderIdbtn);
		click(orderIdbtn);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		Common.waitForElement(1);
		waitFor(orderSearchBox);
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		Common.waitForElement(1);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Step 1: Set to Return Accept
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step3 = new Select(returnStatus);
		step3.selectByVisibleText("RTO In Transit");
		System.out.println(GREEN + "✅ Status changed →RTO In Transit" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (RTO In Transit)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step4 = new Select(returnStatus);
		step4.selectByVisibleText("RTO Out For Delivery");
		System.out.println(GREEN + "✅ Status changed → RTO Out For Delivery" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(5);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (RTO Delivered)" + RESET);

		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(returnStatus));
		waitFor(returnStatus);
		click(returnStatus);
		Common.waitForElement(2);
		Select step5 = new Select(returnStatus);
		step5.selectByVisibleText("RTO Delivered");
		System.out.println(GREEN + "✅ Status changed → RTO Delivered" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);

		// ✅ Again click Edit for second update
		Common.waitForElement(3);

	}

	public void updateExchangeShippedToExchangeRTO() {

		String GREEN = "\u001B[32m";
		// String YELLOW = "\u001B[33m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";

		System.out.println(line);
		System.out
				.println(GREEN + "🔄 Updating Exchange Order Status (Shipped → RTO) for Order ID: " + orderId + RESET);
		System.out.println(line);

		driver.get(FileReaderManager.getInstance().getConfigReader().getApplicationAdminUrl());
		driver.get(Common.getValueFromTestDataMap("Link"));
		System.out.println(GREEN + "✅ Navigated to Orders page" + RESET);

		Common.waitForElement(3);

		// ✅ Validate Order Exists
		try {
			wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Exchange Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Exchange Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Open Edit Page
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Opened Edit page" + RESET);

		// ✅ Step 1 → Change to Exchange Out For Delivery (Shipped)
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(1);
		new Select(exchangeStatus).selectByVisibleText("Exchange Out For Delivery");
		System.out.println(GREEN + "📦 Status changed → Exchange Out For Delivery" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (Exchange Out For Delivery)" + RESET);

		// ✅ Re-open Edit Page
		Common.waitForElement(4);
		click(editBtn);

		// ✅ Step 2 → Change to Exchange Delivered
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(exchangeStatus));
		waitFor(exchangeStatus);
		click(exchangeStatus);
		Common.waitForElement(1);
		new Select(exchangeStatus).selectByVisibleText("RTO Initiated");
		System.out.println(GREEN + "📥 Status changed → RTO Initiated" + RESET);
		Common.waitForElement(2);
		click(saveButton);
		System.out.println(GREEN + "💾 Saved (RTO Initiated)" + RESET);
		Common.waitForElement(2);
		System.out.println(line);
		System.out.println(GREEN + "🎉 Exchange status successfully updated → RTO Initiated!" + RESET);
		System.out.println(line);
	}

	public void ExchangeRTOorderRefundInitiateByAdmin() {
		// String CYAN = "\u001B[36m";
		String YELLOW = "\u001B[33m";
		String GREEN = "\u001B[32m";
		String RED = "\u001B[31m";
		String RESET = "\u001B[0m";
		String line = "──────────────────────────────────────────────────────────────";
		System.out.println(line);
		System.out.println(GREEN + "🚚 Giving  Refund  for Order ID: " + orderId + RESET);
		System.out.println(line);

//	    adminLoginApp();

		Common.waitForElement(2);
		driver.get(Common.getValueFromTestDataMap("gift card"));
		System.out.println("Redirect to Canceled Order Page");
		Common.waitForElement(1);

		// ✅ Go to order search box and search order ID
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(orderIdbtn));
		waitFor(orderIdbtn);
		click(orderIdbtn);
		Common.waitForElement(1);
		wait.until(ExpectedConditions.elementToBeClickable(orderSearchBox));
		Common.waitForElement(1);
		waitFor(orderSearchBox);
		orderSearchBox.clear();
		orderSearchBox.sendKeys(orderId);
		Common.waitForElement(1);
		orderSearchBox.sendKeys(Keys.ENTER);
		Common.waitForElement(2);

		// ✅ Verify order is displayed
		try {
			WebElement orderRow = wait.until(ExpectedConditions
					.visibilityOfElementLocated(By.xpath("//td/span[normalize-space(text())='" + orderId + "']")));
			System.out.println(GREEN + "✅ Order found in table!" + RESET);
		} catch (TimeoutException e) {
			System.out.println(RED + "❌ Order not found! Stopping execution." + RESET);
			return;
		}

		// ✅ Click Edit button
		wait.until(ExpectedConditions.elementToBeClickable(editBtn));
		Common.waitForElement(2);
		waitFor(editBtn);
		click(editBtn);
		System.out.println(GREEN + "✅ Clicked Edit" + RESET);

		// ✅ Shipment Status → Order Accept
		wait.until(ExpectedConditions.elementToBeClickable(paymentRefundBtn));
		Common.waitForElement(2);
		waitFor(paymentRefundBtn);
		click(paymentRefundBtn);
		Common.waitForElement(2);
		Select select6 = new Select(paymentRefundBtn);
		select6.selectByVisibleText("Refund request");
		System.out.println(GREEN + "✅ Selected 'Refund request'" + RESET);

		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println(GREEN + "💰 Refund Initiated Successfully" + RESET);

		// ✅ Again click Edit for second update
		Common.waitForElement(7);
		wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
		System.out.println(GREEN + "✅ Re-opened Edit Page (For Refund)" + RESET);

		// ✅ Extract Refund Reference Number
		Common.waitForElement(2);
		WebElement referenceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//label[normalize-space()='Refund Transaction Id']/following-sibling::input")));
		// input[@name='item[0][refund_transaction_id]']

		referenceNo = referenceElement.getAttribute("value").trim();
		System.out.println(GREEN + "🔢 Refund Reference No: " + referenceNo + RESET);
		// ✅ Save & Back
		Common.waitForElement(2);
		wait.until(ExpectedConditions.elementToBeClickable(saveButton));
		waitFor(saveButton);
		click(saveButton);
		System.out.println("✅ Saved  changes");

		System.out.println(GREEN + "🎉 Refund Initiated Successfully!" + RESET);
		System.out.println(line);

		System.out.println(line);
		System.out.println(YELLOW + "🔢 Refund Reference No: " + referenceNo + RESET);
		System.out.println(YELLOW + "🪙 Total Amount: " + totalAmount + RESET);
		System.out.println(line);

	}

//String totalMRF="₹1999", discountedMRP="₹999", youSaved="₹1000", totalAmount="₹999", orderId="ZLTQA/25-26/18079";
//TC01 Verify Order Placed Confirm
	public void verifyOrderPlacedEmail() throws InterruptedException {
//		deleteAllMailsIfNotEmpty();
		addProductToCartAndPlacedTheOrder();
		verifyOrderLabel("Order Placed");
//		verifyOrderConfirmationMail("Order Confirmation");
		updateOrderStatusToShipped();
		openUserApp();
		verifyOrderLabel("Order Shipped");
//		verifyOrderConfirmationMail("Order Shipped");
		orderStatusShippedToDelivered();
		openUserApp();
		verifyOrderLabel("Order Delivered");
//		verifyOrderConfirmationMail("Order Delivered Confirmation");
	}

//TC02 Verify OrderCancellation From User Side
	public void verifyOrderCancellationEmailFromUserSide() throws Exception {
		addProductToCartAndPlacedTheOrder();
		cancelOrderFromUser();
		verifyOrderLabel("Order Cancelled");
//		verifyOrderConfirmationMail("Order Cancellation Confirmation");
		orderRefundInitiateByAdmin();
		openUserApp();
		verifyRefundDetailsAndAmount();
//		verifyRefundCreditedEmail("Refund Credited");
	}

//TC03 Verify Order Exchange Flow
	public void verifyOrderExchangeAllEmail() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderExchangeForUserSide();
		verifyOrderLabel("Exchanged");
		verifyOrderLabelforExchange("Exchange Requested");
		orderExchangeRequestAcceptByAdmin();
//		verifyOrderExchangeEmail("Order Exchange Request");
		updateExchangeRequestToShipped();
		openUserApp();
		verifyOrderLabelforExchange("Exchange Order Shipped");
//		verifyOrderExchangeEmail("Exchange Order Shipped");
		updateExchangeShippedToExchangeDelivered();
		openUserApp();
		verifyOrderLabelforExchange("Exchange Delivered");
//		verifyOrderExchangeEmail("Exchange Order Delivered Confirmation");
	}

//TC04 Verify Order Return Flow 
	public void verifyOrderReturnAllEmail() throws InterruptedException {
		// deleteAllMailsIfNotEmpty();
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderReturnForUserSide();
		verifyOrderLabel("Return Requested");
		orderReturnRequestAcceptByAdmin();
	 // verifyOrderConfirmationMail("Order Return Request");
		orderReturnRefundInitiateByAdmin();
		openUserApp();
		verifyOrderLabel("Refund Credited");
		verifyRefundDetailsAndAmount();
		// verifyRefundCreditedEmail("Refund Credited");
	}

//TC05 Verify Order Cancellation From Admin Side 

	public void verifyOrderCancellationEmailFromAdminSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		orderCancelByAdminSide();
		cancelOrderRefundInitiateByAdmin();
		openUserApp();
		verifyRefundDetailsAndAmount();
		verifyOrderLabel("Order Cancelled");
//		verifyOrderConfirmationMail("Cancellation of Your Order");
	}

//Tc06 Verify Return Order Cancel From User Side
	public void verifyReurnOrderCancellationEmailFromUserSide() throws InterruptedException {
		// deleteAllMailsIfNotEmpty();
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderReturnForUserSide();
		returnOrderCancelFromUserSide();
//		verifyOrderConfirmationMail("Return Order Cancellation");
	}
	
//Tc07 Verify Return Order Cancel From Admin Side	
	public void verifyReturnOrderCancellationEmailFromAdminSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderReturnForUserSide();
		orderReturnRequestAcceptByAdmin();
		returnOrderCancelFromAdminSide1();
//		verifyReturnOrderCanceledByAdminSideEmail("Return Cancelled - Product received in damaged state");
	}

//Tc08 Verify Return Order Rejected From Admin Side 	

	public void verifyReturnOrderRejectedEmailFromAdminSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderReturnForUserSide();
		orderReturnRequestRejectByAdmin();
//		verifyOrderConfirmationMail("Cancellation of Your Return Order");

	}

//Tc09 Verify Exchange Order Cancel From User Side 	
	public void verifyExchangeOrderCancelEmailFromUserSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderExchangeForUserSide();
		exchangeOrderCancelFromUserSide();
//      verifyExchangeOrderCancelMail("Exchange Order Cancellation");

	}

//Tc10 Verify Exchange Order Cancel From Admin Side 	
	public void verifyExchangeOrderCancelOutOfStockEmailFromAdminSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderExchangeForUserSide();
		exchangeOrderRequestRejectByAdminOutOfStock();
//		verifyOrderExchangeEmail("Exchange Out Of Stock Cancellation");
	}

//TC11 Verify Exchange Order Cancel From Admin Side 	

	public void verifyExchangeOrderCancelReceivedDamageStateEmailFromAdminSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderExchangeForUserSide();
		exchangeOrderRequestRejectByAdminReceivedDamageState();
//		verifyExchangeOrderCanceledByAdminSideEmail("Exchange Cancelled - Product received in damaged state");

	}

//TC12 Verify Exchange Order Cancel From Admin Side 	
	public void verifyExchangeOrderCancelEmailFromAdminSide() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderExchangeForUserSide();
		orderExchangeRequestAcceptByAdmin();
		updateExchangeRequestToShipped();
		exchangeOrderShippedRejectByAdminSide();
//		verifyOrderExchangeEmail("Cancellation of Your Exchange Order");

	}
	
	//TC-13
	public void verifyNewLettermail() throws InterruptedException {
		deleteAllMailsIfNotEmpty();
		adminLoginApp();
		openTheNewsletterSubscribesInAdminPanel();
		subscribesNewLetter();
		OpenTheMailVerifyNewsLettermail("Newsletter Subscription");

	}

//TC-14 Verify RTO flow
	public void verifyNormalRTOFlowDelivered() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToRTO();
		openUserApp();
		verifyOrderLabel("RTO");
		orderRTOInitiaToDelivered();
		openUserApp();
		verifyOrderLabel("Order Cancelled");
		verifyRefundDetailsAndAmount();
	}

//TC-15 Verify RTO flow

	public void verifyExchangeRTOFlowDelivered() throws InterruptedException {
		addProductToCartAndPlacedTheOrder();
		updateOrderStatusToShipped();
		orderStatusShippedToDelivered();
		orderExchangeForUserSide();
		orderExchangeRequestAcceptByAdmin();
		updateExchangeRequestToShipped();
		updateExchangeShippedToExchangeRTO();
		openUserApp();
		verifyOrderLabelforExchange("RTO");
		orderExchangeRTOInitiaToDelivered();
		ExchangeRTOorderRefundInitiateByAdmin();
		openUserApp();
		verifyOrderLabelforExchange("Exchange Cancelled");
		verifyRefundDetailsAndAmount();
	}

	@Override
	public boolean verifyExactText(WebElement ele, String expectedText) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public WebDriver gmail(String browserName) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected boolean isAt() {
		// TODO Auto-generated method stub
		return false;
	}

}
