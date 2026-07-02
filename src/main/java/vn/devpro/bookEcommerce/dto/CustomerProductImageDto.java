package vn.devpro.bookEcommerce.dto;

import java.time.LocalDate;

import vn.devpro.bookEcommerce.model.Product;

public class CustomerProductImageDto {

	private Integer id;
	private String title;
	private String path;
	private LocalDate createDate;
	private Boolean status;
	private Integer productId;
	
	public CustomerProductImageDto() {
		super();
	}
	
	public CustomerProductImageDto(Integer id, String title, String path, LocalDate createDate, Boolean status,
			Integer productId) {
		super();
		this.id = id;
		this.title = title;
		this.path = path;
		this.createDate = createDate;
		this.status = status;
		this.productId = productId;
	}

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}
	public LocalDate getCreateDate() {
		return createDate;
	}
	public void setCreateDate(LocalDate createDate) {
		this.createDate = createDate;
	}
	public Boolean getStatus() {
		return status;
	}
	public void setStatus(Boolean status) {
		this.status = status;
	}
	public Integer getProductId() {
		return productId;
	}
	public void setProductId(Integer productId) {
		this.productId = productId;
	}
	
	
}
