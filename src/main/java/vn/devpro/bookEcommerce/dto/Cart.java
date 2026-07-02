package vn.devpro.bookEcommerce.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {

	private List<CartItem> items = new ArrayList<CartItem>();
	
	public BigDecimal getTotalPrice() {
		BigDecimal total = BigDecimal.ZERO;
		for(CartItem item : items) {
			total = total.add(item.getTotal());
		}
		return total;
	}
	
	public int findIndexById(int id) {
		for(int i = 0; i< this.items.size(); i++) {
			if(this.items.get(i).getId() == id) {
				return i;
			}
		}
		return -1;
	}
	
	public int getTotalProducts() {
		int total = 0;
		for(CartItem item : items) {
			total = total + item.getQuantity();
		}
		return total;
	}

	public List<CartItem> getItems() {
		return items;
	}

	public void setItems(List<CartItem> items) {
		this.items = items;
	}
	
	
}
