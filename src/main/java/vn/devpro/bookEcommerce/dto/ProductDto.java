package vn.devpro.bookEcommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProductDto {

	@NotNull(message = "Hãy chọn danh mục")
	private Integer categoryId;
	
	@NotNull(message = "Hãy nhập tên sản phẩm ")
	@NotBlank(message = "Tên sản phẩm không được để trống")
	private String name;
	
	private String avatar;
	@DecimalMin(value = "0.00")
	private BigDecimal price = new BigDecimal(0.0);
	@DecimalMin(value = "0.00")
	private BigDecimal salePrice = new BigDecimal(0.0);
	private Boolean isHot = Boolean.FALSE;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate createDate;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate updateDate;
	
	@NotNull(message = "Hãy chọn trạng thái sản phẩm")
	private Boolean status = Boolean.TRUE;
	
	private String shortDescription;
	private String detailDescription;
	private String seo;
	private Integer createById;
	private Integer updateById;
    
	public ProductDto() {
		super();
	}
	public ProductDto(@NotNull(message = "Hãy chọn danh mục") Integer categoryId,
			@NotNull(message = "Hãy nhập tên sản phẩm ") @NotBlank(message = "Tên sản phẩm không được để trống") String name,
			String avatar, @DecimalMin("0.00") BigDecimal price, @DecimalMin("0.00") BigDecimal salePrice,
			Boolean isHot, LocalDate createDate, LocalDate updateDate,
			@NotNull(message = "Hãy chọn trạng thái sản phẩm") Boolean status, String shortDescription,
			String detailDescription, String seo, Integer createById, Integer updateById) {
		super();
		this.categoryId = categoryId;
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
		this.createById = createById;
		this.updateById = updateById;
	}
	public Integer getCategoryId() {
		return categoryId;
	}
	public void setCategoryId(Integer categoryId) {
		this.categoryId = categoryId;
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
	public Integer getCreateById() {
		return createById;
	}
	public void setCreateById(Integer createById) {
		this.createById = createById;
	}
	public Integer getUpdateById() {
		return updateById;
	}
	public void setUpdateById(Integer updateById) {
		this.updateById = updateById;
	}
	
}
