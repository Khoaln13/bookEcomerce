package vn.devpro.bookEcommerce.payment.dto.response;

public class PaymentResult {

    private boolean success;

    private Integer orderId;

    private String message;

	public PaymentResult() {
		super();
	}

	public PaymentResult(boolean success, Integer orderId, String message) {
		super();
		this.success = success;
		this.orderId = orderId;
		this.message = message;
	}

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public Integer getOrderId() {
		return orderId;
	}

	public void setOrderId(Integer orderId) {
		this.orderId = orderId;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

    
}
