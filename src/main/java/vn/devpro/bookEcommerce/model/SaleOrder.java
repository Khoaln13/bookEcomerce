package vn.devpro.bookEcommerce.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "tbl_sale_order")
public class SaleOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	@Column(name = "code", nullable = false)
	private String code;
	
	@Column(name = "total")
	private BigDecimal total = BigDecimal.ZERO;
	
	@Column(name = "customer_name", nullable = false)
	private String customerName;
	
	@Column(name = "customer_email", nullable = true)
	private String customerEmail;
	
	@Column(name = "customer_mobile", nullable = true)
	private String customerMobile;
	
	@Column(name = "customer_address", nullable = true)
	private String customerAddress;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "create_date", nullable = true)
	private LocalDate createDate;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "update_date", nullable = true)
	private LocalDate updateDate;
	
	
	@Column(name="status")
	private Boolean status = Boolean.TRUE;
	
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@Column(name = "delivery", nullable = true)
	private LocalDate delivery;
	
	@Column(name = "description", nullable = true)
	private String description;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "order_status", referencedColumnName = "id")
	private OrderStatus orderStatus;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by", referencedColumnName = "id")
	private User createBy;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by", referencedColumnName = "id")
	private User updateBy;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "user_id", referencedColumnName = "id")
	private User user;
	
	// Mapping one-to-many: tbl_sale_order to tbl_sale_order_product
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, 
					mappedBy = "saleOrder")
	private List<SaleOrderProduct> saleOrderProducts = 
					new ArrayList<SaleOrderProduct>();

			// Add and remove elements out of sale-order-product list
			public void addRelationalSaleOrderProduct(SaleOrderProduct saleOrderProduct) {
				saleOrderProducts.add(saleOrderProduct);
				saleOrderProduct.setSaleOrder(this);
			}

			public void removeRelationalSaleOrderProduct(SaleOrderProduct saleOrderProduct) {
				saleOrderProducts.remove(saleOrderProduct);
				saleOrderProduct.setSaleOrder(this);
			}


	public SaleOrder() {
		super();
	}

	public SaleOrder(Integer id, String code, BigDecimal total, String customerName, String customerEmail,
			String customerMobile, String customerAddress, LocalDate createDate, LocalDate updateDate, Boolean status,
			LocalDate delivery, String description, OrderStatus orderStatus, User createBy, User updateBy, User user,
			List<SaleOrderProduct> saleOrderProducts) {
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
		this.status = status;
		this.delivery = delivery;
		this.description = description;
		this.orderStatus = orderStatus;
		this.createBy = createBy;
		this.updateBy = updateBy;
		this.user = user;
		this.saleOrderProducts = saleOrderProducts;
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

	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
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

	public OrderStatus getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public List<SaleOrderProduct> getSaleOrderProducts() {
		return saleOrderProducts;
	}

	public void setSaleOrderProducts(List<SaleOrderProduct> saleOrderProducts) {
		this.saleOrderProducts = saleOrderProducts;
	}


	
	
}
