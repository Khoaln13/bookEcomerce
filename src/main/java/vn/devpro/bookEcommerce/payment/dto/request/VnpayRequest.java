package vn.devpro.bookEcommerce.payment.dto.request;

public class VnpayRequest {
	
    private Integer orderId;
    
	public Integer getOrderId() {
		return orderId;
	}

	public void setOrderId(Integer orderId) {
		this.orderId = orderId;
	}

	public VnpayRequest( Integer orderId) {
		super();
		
		this.orderId = orderId;
	}

	public VnpayRequest() {
		super();
	}
    
}
