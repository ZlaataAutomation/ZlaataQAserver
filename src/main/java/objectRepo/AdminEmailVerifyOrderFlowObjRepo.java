package objectRepo;

import java.time.Duration;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import basePage.BasePage;

public abstract class AdminEmailVerifyOrderFlowObjRepo extends BasePage {

	public void waitFor(WebElement el) {
		new WebDriverWait(driver, Duration.ofSeconds(15))
		.until(ExpectedConditions.elementToBeClickable(el));
	}
	public void type(WebElement el, String value) {
		waitFor(el); el.clear(); el.sendKeys(value);
	}
	public void click(WebElement el) {
		waitFor(el); el.click();
	}



	@FindBy(name = "email")
	protected WebElement adminEmail;

	@FindBy(id = "password")
	protected WebElement adminPassword;

	@FindBy(xpath = "//button[@type='submit']")
	protected WebElement adminLogin;

	@FindBy(id = "digit-1")
	protected WebElement enterotp;

	@FindBy(xpath = "//button[@onclick='submitOTP()']")
	protected WebElement verifyotp;
	@FindBy(xpath = "//button[contains(@class,'account_icon_btn')]")
	protected WebElement profile;

	@FindBy(id = "userNumber")
	protected WebElement loginNumber;

	@FindBy(xpath = "//button[@class='send_otp_btn btn___2']")
	protected WebElement sendotp;

	@FindBy(xpath = "//form[@class='digit-group login_otp_input_form']")
	protected WebElement otpEnterTextBox;

	@FindBy(xpath = "//button[@id='searchBtn']")
	protected WebElement searchIcon;

	@FindBy(xpath = "//input[@id='globalSearchInput']")
	protected WebElement userSearchBox;


	@FindBy(xpath = "//button[contains(@class,'prod_add_to_cart') and contains(@class,'ClsSingleCart')]")
	protected WebElement addToBag;


	@FindBy(xpath = "//button[contains(@class,'add_bag_prod_buy_now_btn') and normalize-space()='Add to Bag']")
	protected WebElement addToCartBtn;

	@FindBy(xpath = "//button[contains(@class,'Cls_cart_btn') and contains(@class,'header_cta_btn')]")
	protected WebElement bagIcon;
//
//	@FindBy(xpath = "//button[@class='place_order_btn Cls_place_order btn___2 ']")
//	protected WebElement continueBtn;
	
	@FindBy(xpath = "//button[@class='cart-summary-checkout-button ']")
	protected WebElement continueBtn;

	@FindBy(xpath = "//button[@class='place_order_btn Cls_place_order btn___2 enabled']")
	protected WebElement continueBtn1;

	//button[@class='place_order_btn Cls_place_order btn___2 enabled']

	@FindBy(xpath = "//button[contains(@class,'place_order_btn') and normalize-space(text())='Place order']")
	protected WebElement placeOrderBtn;


	@FindBy(xpath = "(//input[@id='net-banking'])[1]")
	protected WebElement selectNetBank;

	@FindBy(xpath = "//div[@data-value='HDFC']//span[normalize-space(text())='HDFC Bank']")
	protected WebElement selectHdfcBank;

	@FindBy(xpath = "//a[@class='order-confirmation-action order-confirmation-action-view']")
	protected WebElement viewOrderDetails;

	@FindBy(xpath = "//input[@id='menuSearch']")  
	protected WebElement searchProductSortMenu;

	@FindBy(xpath = "(//a[@class='nav-link active'])[1]")  
	protected WebElement clickOrders;
	
	@FindBy(xpath = "(//a[@class='nav-link nav-dropdown-toggle'])[4]")
	protected WebElement ordersMenu;

	@FindBy(xpath = "(//a[normalize-space()='Placed'])[1]")
	protected WebElement placedOrdersMenu;

	@FindBy(xpath = "//a[normalize-space()='Orders']")
	protected WebElement ordersSection;


	@FindBy(xpath = "//a[normalize-space()='Order Id']")  
	protected WebElement orderIdbtn;

	@FindBy(xpath = "(//input[@role='searchbox'])[1]")  
	protected WebElement orderSearchBox;

	@FindBy(xpath = "//i[@class='las la-edit']")
	protected WebElement editBtn;

	@FindBy(xpath = "(//select[@class='form-control orderaccept courier-filed'])[1]")  
	protected WebElement shipmentStatus;

	@FindBy(xpath = "(//select[@class='form-control courier-provider'])[1]")  
	protected WebElement courierProvider;

	@FindBy(xpath="//span[@data-value='save_and_back']")
	protected WebElement saveButton;

	@FindBy(xpath="//select[@class='form-control order-status']")
	protected WebElement orderStatus;

	@FindBy(xpath="(//div[@class='popup_containers_cls_btn'])[5]")
	protected WebElement closeBtn;

	@FindBy(xpath="//label[normalize-space()='Incorrect size Ordered']")
	protected WebElement selectReason;

	@FindBy(xpath="//button[normalize-space()='Continue']")
	protected WebElement continueReturnBtn;
	
	@FindBy(xpath = "//button[@class='order_return_continue_btn btn___2 cls_cancel_order Cls_exchange_page']")
	protected WebElement continueExchnageButton;
	
	@FindBy(xpath = "//button[@class='cancel_reason_trigger']")
	protected WebElement cancelReasonTrigger;

	@FindBy(xpath = "(//button[normalize-space()='Confirm'])[1]")
	protected WebElement cancelReasonConfirmBtn;

	@FindBy(xpath = "(//button[@class='cart-summary-checkout-button cancel-details-continue-btn'])[1]")
	protected WebElement cancelDetailsContinueBtn;

	@FindBy(xpath = "(//button[@class='cart-summary-checkout-button cancel-refund-confirm-btn'])[1]")
	protected WebElement cancelRefundConfirmBtn;
	
	@FindBy(xpath = "//button[@class='order_return_continue_btn btn___2 cls_cancel_order']")
	protected WebElement returnContinueButton;
	
	@FindBy(xpath = "(//button[@class='cart-summary-checkout-button cancel-refund-confirm-btn'])[1]")
	protected WebElement confirmCancelButton;
	
	@FindBy(xpath = "(//a[normalize-space()='View Order Details'])[1]")
	protected WebElement viewOrderDetailsBtn;
	
	@FindBy(xpath="//label[normalize-space()='Payment Refund']/following-sibling::select")
	protected WebElement paymentRefundBtn;

	@FindBy(xpath="//button[contains(@class,'account_icon_btn')]")
	protected WebElement myProfileIcon;

	@FindBy(xpath="(//h2[normalize-space()='My Orders'])[1]")
	protected WebElement myOrdersBtn;

	@FindBy(xpath="(//input[@id='myOrdersSearch'])[1]")
	protected WebElement myOrderSearchBox;

	@FindBy(xpath="(//label[normalize-space()='Wrong size/color Received'])[1]")
	protected WebElement returnReason;

	@FindBy(xpath="(//label[normalize-space()='Replacement or exchange already arranged'])[1]")
	protected WebElement cancelreturnReason;
	
	@FindBy(xpath="//button[normalize-space()='Continue']")
	protected WebElement returnContinueBtn;

	@FindBy(xpath="(//span[normalize-space()='Confirm Return'])[1]")
	protected WebElement confirmReturnBtn;


	@FindBy(xpath="(//div[@class='order_return_reason reason_exchange active'])[2]")
	protected WebElement exchangeReason;

	@FindBy(xpath="(//button[normalize-space()='Exchange Item'])[1]")
	protected WebElement exchangeItemBtn;

	@FindBy(xpath="(//button[@class='cart-summary-checkout-button Cls_exchangeContinue'])[1]")
	protected WebElement exchangeBtn;
	
	@FindBy(xpath = "(//button[@class='cart-summary-checkout-button Cls_exchangeConfirm'])[1]")
	protected WebElement confirmExchangeBtn;

	@FindBy(xpath="//select[@name='item[1][courier_provider_status]']")
	protected WebElement exShipmentStatus;

	@FindBy(xpath="//select[@name='item[1][status]']")
	protected WebElement exchangeStatus;

	@FindBy(xpath="//select[@name='item[0][courier_provider_status]']")
	protected WebElement reShipmentStatus;

	@FindBy(xpath="//select[@name='item[0][status]']")
	protected WebElement returnStatus;

	@FindBy(xpath="//button[@class='prod_cancel_btn']")
	protected WebElement cancelBtn;

	@FindBy(xpath = "//div[@class='snackbar-container  snackbar-pos top-right']")
	protected WebElement mailValidationMessage;

	@FindBy(xpath = "//a[normalize-space()='Email']")
	protected WebElement clickONEmail;

	@FindBy(xpath = "//input[@role='searchbox']")
	protected WebElement enterEmail;

	@FindBy(xpath = "//i[@class='las la-trash']")
	protected WebElement deletTheEmailID;

	@FindBy(xpath = "//button[@class='swal-button swal-button--confirm swal-button--danger']")
	protected WebElement deleteButton;

	@FindBy(xpath = "//div[@class='noty_body']")
	protected WebElement deleteMessage;

	@FindBy(id = "return_flow_image_upload")
	protected WebElement uploadImageForReturn;
	
	@FindBy(xpath = "//div[@class='popup_containers_cls_btn feedback__closebtn Cls_popup_containers_cls_btn']")
	protected WebElement closeButtonInThankYouForShopping;

}

