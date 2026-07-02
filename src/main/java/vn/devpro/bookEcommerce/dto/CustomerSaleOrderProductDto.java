package vn.devpro.bookEcommerce.dto;

import java.math.BigDecimal;

public class CustomerSaleOrderProductDto {

	private Integer id;
	private String name;
	private Integer quantity;
	private BigDecimal price;
	private String description;
	private Integer productId;
	public CustomerSaleOrderProductDto() {
		super();
	}
	public CustomerSaleOrderProductDto(Integer id, String name, Integer quantity, BigDecimal price, String description,
			Integer productId) {
		super();
		this.id = id;
		this.name = name;
		this.quantity = quantity;
		this.price = price;
		this.description = description;
		this.productId = productId;
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Integer getQuantity() {
		return quantity;
	}
	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}
	public BigDecimal getPrice() {
		return price;
	}
	public void setPrice(BigDecimal price) {
		this.price = price;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Integer getProductId() {
		return productId;
	}
	public void setProductId(Integer productId) {
		this.productId = productId;
	}
	
}
