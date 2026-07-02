package vn.devpro.bookEcommerce.dto;

import java.math.BigDecimal;

public class CartItem {

	private int id;
	private String name;
	private int quantity;
	private BigDecimal price;
	private String avatar;
	
	public BigDecimal getTotal() {
		return this.price.multiply(new BigDecimal(this.quantity));
	}
	
	public void updateQuantity(int quantity) {
		this.quantity = this.quantity + quantity;
	}

	public CartItem() {
		super();
	}

	public CartItem(int id, String name, int quantity, BigDecimal price, String avatar) {
		super();
		this.id = id;
		this.name = name;
		this.quantity = quantity;
		this.price = price;
		this.avatar = avatar;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	
}
