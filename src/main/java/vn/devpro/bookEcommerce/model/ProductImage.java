package vn.devpro.bookEcommerce.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.*;

@Entity
@Table(name = "tbl_product_image")
public class ProductImage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	@Column(name = "title", nullable = true)
	private String title;

	@Column(name = "path", nullable = true)
	private String path;
	
	@DateTimeFormat(pattern = "yyyy/MM/dd")
	@Column(name = "create_date", nullable = true)
	private LocalDate createDate;
	
	@Column(name = "status")
	private Boolean status = Boolean.TRUE;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "product_id", referencedColumnName = "id")
	private Product product;

	public ProductImage() {
		super();
	}

	public ProductImage(Integer id, String title, String path, LocalDate createDate, Boolean status, Product product) {
		super();
		this.id = id;
		this.title = title;
		this.path = path;
		this.createDate = createDate;
		this.status = status;
		this.product = product;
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

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}
	
	
}
