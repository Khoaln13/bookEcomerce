package vn.devpro.bookEcommerce.controller.customer;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import vn.devpro.bookEcommerce.dto.CustomerProductDto;
import vn.devpro.bookEcommerce.dto.CustomerProductImageDto;
import vn.devpro.bookEcommerce.model.Product;
import vn.devpro.bookEcommerce.model.ProductImage;
import vn.devpro.bookEcommerce.service.ProductImageService;
import vn.devpro.bookEcommerce.service.ProductService;

@RestController
@RequestMapping("/api/customer-product")
public class CustomerProductController {

	@Autowired
	private ProductService prodService;
	
	@Autowired
	private ProductImageService pImageService;
	
	private CustomerProductDto convertToCustomerProductDto(Product p) {

	    CustomerProductDto dto =
	            new CustomerProductDto();

	    dto.setId(p.getId());

	    if (p.getCategory() != null) {
	        dto.setCategoryName(
	                p.getCategory().getName());
	    }

	    dto.setName(p.getName());
	    dto.setAvatar(p.getAvatar());
	    dto.setPrice(p.getPrice());
	    dto.setSalePrice(p.getSalePrice());
	    dto.setIsHot(p.getIsHot());
	    dto.setCreateDate(p.getCreateDate());
	    dto.setUpdateDate(p.getUpdateDate());
	    dto.setStatus(p.getStatus());
	    dto.setShortDescription(
	            p.getShortDescription());
	    dto.setDetailDescription(
	            p.getDetailDescription());
	    dto.setSeo(p.getSeo());

	    return dto;
	}
	
	private CustomerProductImageDto convertToCustomerProductImageDto(ProductImage pi) {

		CustomerProductImageDto dto =
	            new CustomerProductImageDto();

	    dto.setId(pi.getId());

	    if (pi.getProduct() != null) {
	        dto.setProductId(
	                pi.getProduct().getId());
	    }

	    dto.setTitle(pi.getTitle());
	    dto.setPath(pi.getPath());   
	    dto.setCreateDate(pi.getCreateDate());
	    dto.setStatus(pi.getStatus());

	    return dto;
	}
	
	@GetMapping("/products")
	@ResponseBody
	public Map<String, Object> search(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "12") int size,
			@RequestParam(required = false, defaultValue = "false") Boolean newprd,
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String categoryName,
			@RequestParam(required = false) BigDecimal fromPrice,
			@RequestParam(required = false) BigDecimal toPrice,
			@RequestParam(required = false, defaultValue = "name") String column,
	        @RequestParam(required = false, defaultValue = "desc") String direction
			
			){
		if(column == null || column.isBlank()) {
			column = "name";
		}
		
		Sort.Direction dir = "asc".equalsIgnoreCase(direction) ?
				Sort.Direction.ASC : Sort.Direction.DESC;
		PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, column));
		
		if(fromPrice != null && toPrice != null) {
			if(fromPrice.compareTo(toPrice) > 0) {
				BigDecimal t = fromPrice;
				fromPrice = toPrice;
				toPrice = t;
			}
		}
		Page<Product> productPage = 
				prodService.search(pageable, keyword, categoryName, fromPrice, toPrice, newprd);
		
		List<CustomerProductDto> products =
	            productPage.getContent()
	                    .stream()
	                    .map(product -> convertToCustomerProductDto(product))
	                    .toList();

		Map<String, Object> res = new HashMap<String, Object>();
		res.put("success", true);
		res.put("products", products);
		res.put("currentPage", page);
		res.put("totalPages", productPage.getTotalPages());
		return res;
	}
	
	@GetMapping("/products-cate")
	@ResponseBody
	public Map<String, Object> getNewestProductsOfCate(
	        @RequestParam(required = false) String categoryName) {

	    List<Product> dbproducts = prodService.getNewestProductsOfCate(categoryName);
	    List<CustomerProductDto> products =
	    		dbproducts
	                    .stream()
	                    .map(product -> convertToCustomerProductDto(product))
	                    .toList();

	    Map<String, Object> res = new HashMap<>();
	    res.put("success", true);
	    res.put("products", products);

	    return res;
	}
	
	@GetMapping("/products-limit")
	@ResponseBody
	public Map<String, Object> getNewestProducts(
	        ) {

		System.out.println("api run");
	    List<Product> dbproducts = prodService.getNewestProducts();

	    List<CustomerProductDto> products =
	    		dbproducts
	                    .stream()
	                    .map(product -> convertToCustomerProductDto(product))
	                    .toList();

	    
	    Map<String, Object> res = new HashMap<>();
	    res.put("success", true);
	    res.put("products", products);

	    return res;
	}
	
	
	@GetMapping("/product")
	@ResponseBody
	public Map<String, Object> productDetail(
			@RequestParam(required = true) int id
			){
		
		Map<String, Object> res = new HashMap<String, Object>();
		Product productDb = prodService.findById(id);
		if(productDb == null) {
			res.put("success", false);
			res.put("message", "khong tim thay san pham");
			return res;
		}
		
		CustomerProductDto product = convertToCustomerProductDto(productDb);
		List<ProductImage> productImagesDb = pImageService.findAllByProductId(product.getId());
		List<CustomerProductImageDto> productImages = 
				productImagesDb
				.stream()
				.map(productImageDb -> convertToCustomerProductImageDto(productImageDb))
				.toList();
		res.put("success", true);
		res.put("product", product);
		res.put("productImages", productImages);
		
		return res;
	}
}
