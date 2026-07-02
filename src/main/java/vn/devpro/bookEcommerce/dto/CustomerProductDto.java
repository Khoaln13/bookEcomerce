package vn.devpro.bookEcommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CustomerProductDto {

	private Integer id;
	private String categoryName;
	private String name;
	private String avatar;
	private BigDecimal price = new BigDecimal(0.0);
	private BigDecimal salePrice = new BigDecimal(0.0);
	private Boolean isHot = Boolean.FALSE;
	private LocalDate createDate;
	private LocalDate updateDate;
	private Boolean status = Boolean.TRUE;
	private String shortDescription;
	private String detailDescription;
	private String seo;
	public CustomerProductDto() {
		super();
	}
	public CustomerProductDto(Integer id, String categoryName, String name, String avatar, BigDecimal price,
			BigDecimal salePrice, Boolean isHot, LocalDate createDate, LocalDate updateDate, Boolean status,
			String shortDescription, String detailDescription, String seo) {
		super();
		this.id = id;
		this.categoryName = categoryName;
		this.name = name;
		this.avatar = avatar;
		this.price = price;
		this.salePrice = salePrice;
		this.isHot = isHot;
		this.createDate = createDate;
		this.updateDate = updateDate;
		this.status = status;
		this.shortDescription = shortDescription;
		this.detailDescription = detailDescription;
		this.seo = seo;
	}
	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getCategoryName() {
		return categoryName;
	}
	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getAvatar() {
		return avatar;
	}
	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}
	public BigDecimal getPrice() {
		return price;
	}
	public void setPrice(BigDecimal price) {
		this.price = price;
	}
	public BigDecimal getSalePrice() {
		return salePrice;
	}
	public void setSalePrice(BigDecimal salePrice) {
		this.salePrice = salePrice;
	}
	public Boolean getIsHot() {
		return isHot;
	}
	public void setIsHot(Boolean isHot) {
		this.isHot = isHot;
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
	public Boolean getStatus() {
		return status;
	}
	public void setStatus(Boolean status) {
		this.status = status;
	}
	public String getShortDescription() {
		return shortDescription;
	}
	public void setShortDescription(String shortDescription) {
		this.shortDescription = shortDescription;
	}
	public String getDetailDescription() {
		return detailDescription;
	}
	public void setDetailDescription(String detailDescription) {
		this.detailDescription = detailDescription;
	}
	public String getSeo() {
		return seo;
	}
	public void setSeo(String seo) {
		this.seo = seo;
	}
	
	
}
