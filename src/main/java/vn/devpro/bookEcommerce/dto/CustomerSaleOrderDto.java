package vn.devpro.bookEcommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CustomerSaleOrderDto {

	private Integer id;
	private String code;
	private BigDecimal total;
	private String customerName;
	private String customerEmail;
	private String customerMobile;
	private String customerAddress;
	private LocalDate createDate;
	private LocalDate updateDate;
	private LocalDate delivery;
	private String description;
	private String orderStatus;
	private Integer userId;
	List<CustomerSaleOrderProductDto> products;
	public CustomerSaleOrderDto() {
		super();
	}
	public CustomerSaleOrderDto(Integer id, String code, BigDecimal total, String customerName, String customerEmail,
			String customerMobile, String customerAddress, LocalDate createDate, LocalDate updateDate,
			LocalDate delivery, String description, String orderStatus, Integer userId,
			List<CustomerSaleOrderProductDto> products) {
		super();
		this.id = id;
		this.code = code;
		this.total = total;
		this.customerName = customerName;
		this.customerEmail = customerEmail;
		this.customerMobile = customerMobile;
		this.customerAddress = customerAddress;
		this.createDate = createDate;
		this.updateDate = updateDate;
		this.delivery = delivery;
		this.description = description;
		this.orderStatus = orderStatus;
		this.userId = userId;
		this.products = products;
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public BigDecimal getTotal() {
		return total;
	}
	public void setTotal(BigDecimal total) {
		this.total = total;
	}
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	public String getCustomerEmail() {
		return customerEmail;
	}
	public void setCustomerEmail(String customerEmail) {
		this.customerEmail = customerEmail;
	}
	public String getCustomerMobile() {
		return customerMobile;
	}
	public void setCustomerMobile(String customerMobile) {
		this.customerMobile = customerMobile;
	}
	public String getCustomerAddress() {
		return customerAddress;
	}
	public void setCustomerAddress(String customerAddress) {
		this.customerAddress = customerAddress;
	}
	public LocalDate getCreateDate() {
		return createDate;
	}
	public void setCreateDate(LocalDate createDate) {
		this.createDate = createDate;
	}
	public LocalDate getUpdateDate() {
		return updateDate;
	}
	public void setUpdateDate(LocalDate updateDate) {
		this.updateDate = updateDate;
	}
	public LocalDate getDelivery() {
		return delivery;
	}
	public void setDelivery(LocalDate delivery) {
		this.delivery = delivery;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}
	public Integer getUserId() {
		return userId;
	}
	public void setUserId(Integer userId) {
		this.userId = userId;
	}
	public List<CustomerSaleOrderProductDto> getProducts() {
		return products;
	}
	public void setProducts(List<CustomerSaleOrderProductDto> products) {
		this.products = products;
	}
	
}
