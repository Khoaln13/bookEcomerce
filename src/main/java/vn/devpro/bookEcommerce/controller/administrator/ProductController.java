package vn.devpro.bookEcommerce.controller.administrator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import vn.devpro.bookEcommerce.dto.ProductDto;
import vn.devpro.bookEcommerce.model.Category;
import vn.devpro.bookEcommerce.model.Product;
import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.service.CategoryService;
import vn.devpro.bookEcommerce.service.ProductService;
import vn.devpro.bookEcommerce.service.UserService;

@Controller
@RequestMapping("/staff/product")
public class ProductController {

	@Autowired
	private ProductService prodService;
	
	@Autowired
	private CategoryService cateService;
	
	@Autowired
	private UserService userService;
	
	@GetMapping({"/",""})
	public String view(
			final Model model,
			@RequestParam(required = false, defaultValue = "name") String column,
			@RequestParam(required = false, defaultValue = "asc") String direction,
			
			@RequestParam(required = false, defaultValue = "0") Integer page,
			@RequestParam(required = false, defaultValue = "3") Integer size,
			
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Integer categoryId,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) BigDecimal fromPrice,
			@RequestParam(required = false) BigDecimal toPrice,
			@RequestParam(required = false)
				@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
			
			@RequestParam(required = false)
				@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate

			) {
		
		if(column == null || column.isBlank()) {
			column = "name";
		}
		LocalDateTime fromExclusive = null;
		LocalDateTime toExclusive = null;
		
		Boolean statusBool = null;
		if("true".equalsIgnoreCase(status)) statusBool = Boolean.TRUE;
		if("false".equalsIgnoreCase(status)) statusBool = Boolean.FALSE;
		
		if(fromDate != null) {
			fromExclusive = fromDate.atStartOfDay(); }
		
		if(toDate != null) {
			toExclusive = toDate.atTime(LocalTime.MAX);
		}
		
		if(fromPrice != null && toPrice != null && fromPrice.compareTo(toPrice) > 0) {
			BigDecimal t = fromPrice; fromPrice = toPrice; toPrice = t;
		}
		
		Sort.Direction dir = direction.equalsIgnoreCase("asc") ? 
				Sort.Direction.ASC : Sort.Direction.DESC;
		
		PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, column));
		
		Page<Product> pageData = 
				prodService.findAllSortPageableAndSearch(
						pageable, 
						keyword, 
						fromExclusive, toExclusive, 
						fromPrice, toPrice, 
						statusBool,
						categoryId == null ? 0 : categoryId);
		
		model.addAttribute("products", pageData.getContent());
		model.addAttribute("productsPage", pageData);
		
		model.addAttribute("currentPage", page);
		model.addAttribute("pageSize", size);
		model.addAttribute("column", column);
		model.addAttribute("direction", direction);
		
		model.addAttribute("categoryId", categoryId);
		model.addAttribute("status", status);
		model.addAttribute("fromPrice", fromPrice);
		model.addAttribute("toPrice", toPrice);
		model.addAttribute("fromDate", fromDate);
		model.addAttribute("toDate", toDate);
		model.addAttribute("keyword", keyword);
		
		model.addAttribute("categories", cateService.findAllActive());
		
		return "administrator/product/product";
	}
	
	@GetMapping("/add")
	public String add(
			final Model model
			) {
		ProductDto productDto = new ProductDto();
		
		productDto.setCreateDate(LocalDate.now());
		
		List<User> users = userService.findAllActive();
		List<Category> categories = cateService.findAllActive();
		
		model.addAttribute("categories", categories);
		model.addAttribute("users", users);
		model.addAttribute("productDto", productDto);
		
		return "administrator/product/add";
	}
	
	@PostMapping("/add/save")
	public String saveNewProduct(
			final Model model,
			@Valid @ModelAttribute ProductDto productDto,
			BindingResult result,
			@RequestParam MultipartFile avatarFile,
			@RequestParam MultipartFile[] imageFiles
			) {
		if(productDto.getName() != null && 
				!productDto.getName().isBlank() &&
				prodService.existsByName(productDto.getName())) {
			result.rejectValue("name", null, "Tên sản phẩm đã được sử dụng,hãy nhập tên khác");
		}
		if(productDto.getCategoryId() == null || productDto.getCategoryId() == 0) {
			result.rejectValue("categoryId", null, "Hãy nhập danh mục");
		}
		if(productDto.getCreateDate() == null) {
			result.rejectValue("createDate", null, "Hãy nhập ngày tạo");
		}
		 
		if(productDto.getCreateById() == null || productDto.getCreateById() == 0) {
			result.rejectValue("createById", null, "Hãy nhập người tạo");
		}
		
		if(productDto.getPrice().compareTo(new BigDecimal(0.0)) < 0) {
			result.rejectValue("price", null, "Giá sản phẩm không thể âm");
		}
		
		if(productDto.getSalePrice().compareTo(new BigDecimal(0.0)) < 0) {
			result.rejectValue("salePrice", null, "Giá khuyến mãi của sản phẩm không thể âm");
		}
		
		if(result.hasErrors()) {
			List<User> users = userService.findAllActive();
			List<Category> categories = cateService.findAllActive();
			
			model.addAttribute("categories", categories);
			model.addAttribute("users", users);
			model.addAttribute("productDto", productDto);
			return "administrator/product/add";
		}
		
		productDto.setUpdateById(null);
		productDto.setUpdateDate(null);
		try {
			prodService.insert(productDto, avatarFile, imageFiles);
		} catch(Exception e) {
			e.printStackTrace();
			List<User> users = userService.findAllActive();
			List<Category> categories = cateService.findAllActive();
			
			model.addAttribute("categories", categories);
			model.addAttribute("users", users);
			model.addAttribute("productDto", productDto);
			
			return "administrator/product/add";
		}
		List<User> users = userService.findAllActive();
		List<Category> categories = cateService.findAllActive();
		
		model.addAttribute("categories", categories);
		model.addAttribute("users", users);
		model.addAttribute("productDto", productDto);
		
		return "administrator/product/add";
	}
	
	@GetMapping("/edit")
	public String edit(
			final Model model,
			@RequestParam Integer id
			) {
		
		Product product = prodService.findById(id);
		if(product == null) {
			return "redirect:/staff/product";
		}
		
		ProductDto productDto = new ProductDto();
		
		productDto.setName(product.getName());
		if(product.getCategory() != null) {
			productDto.setCategoryId(product.getCategory().getId());
		}
		
		if(product.getCreateBy() != null) {
			productDto.setCreateById(product.getCreateBy().getId());
		}
		
		if(product.getUpdateBy() != null) {
			productDto.setUpdateById(product.getUpdateBy().getId());
		}
		
		productDto.setAvatar(product.getAvatar());
		productDto.setCreateDate(product.getCreateDate());
		productDto.setUpdateDate(LocalDate.now());
		
		productDto.setDetailDescription(product.getDetailDescription());
		productDto.setShortDescription(product.getShortDescription());
		productDto.setSeo(product.getSeo());
		
		productDto.setPrice(product.getPrice());
		productDto.setSalePrice(product.getSalePrice());
		
		productDto.setIsHot(product.getIsHot());
		productDto.setStatus(product.getStatus());
		
		List<User> users = userService.findAllActive();
		List<Category> categories = cateService.findAllActive()	;
		
		model.addAttribute("productDto", productDto);
		model.addAttribute("product", product);
		model.addAttribute("users", users);
		model.addAttribute("categories", categories);
		return "administrator/product/edit";
	}
	
	@PostMapping("/edit/save")
	public String saveEditedProduct(
			final Model model,
			@RequestParam Integer id,
			
			@Valid @ModelAttribute ProductDto productDto,
			BindingResult result,
			
			@RequestParam MultipartFile avatarFile,
			@RequestParam MultipartFile[] imageFiles,
			
			@RequestParam(required = false) List<Integer> deleteImageIds
			) {
		
		Product product = prodService.findById(id);
		if(product == null) {
			return "redirect:/staff/product";
		}
		
		if(productDto.getName() != null && 
				!productDto.getName().isBlank() &&
				prodService.existsByNameAndIdNot(productDto.getName(), id)) {
			result.rejectValue("name", null, "Tên sản phẩm đã được sử dụng,hãy nhập tên khác");
		}
		if(productDto.getCategoryId() == null || productDto.getCategoryId() == 0) {
			result.rejectValue("categoryId", null, "Hãy nhập danh mục");
		}
		if(productDto.getCreateDate() == null) {
			result.rejectValue("createDate", null, "Hãy nhập ngày tạo");
		}
		 
		if(productDto.getCreateById() == null || productDto.getCreateById() == 0) {
			result.rejectValue("createById", null, "Hãy nhập người tạo");
		}
		
		if(productDto.getUpdateById() == null || productDto.getUpdateById() == 0) {
			result.rejectValue("updateById", null, "Hãy nhập người sửa");
		}
		
		if(productDto.getUpdateDate() == null) {
			result.rejectValue("updateDate", null, "Hãy nhập ngày sửa");
		}

		if(productDto.getPrice().compareTo(new BigDecimal(0.0)) < 0) {
			result.rejectValue("price", null, "Giá sản phẩm không thể âm");
		}
		
		if(productDto.getSalePrice().compareTo(new BigDecimal(0.0)) < 0) {
			result.rejectValue("salePrice", null, "Giá khuyến mãi của sản phẩm không thể âm");
		}
		
		if(result.hasErrors()) {
			List<User> users = userService.findAllActive();
			List<Category> categories = cateService.findAllActive()	;
			
			model.addAttribute("productDto", productDto);
			model.addAttribute("product", product);
			model.addAttribute("users", users);
			model.addAttribute("categories", categories);
			return "/administrator/product/edit";
		}
		
		try {
			prodService.update(productDto, avatarFile, imageFiles, id, deleteImageIds);
		} catch (Exception e) {
			e.printStackTrace();
			List<User> users = userService.findAllActive();
			List<Category> categories = cateService.findAllActive()	;
			
			model.addAttribute("productDto", productDto);
			model.addAttribute("product", product);
			model.addAttribute("users", users);
			model.addAttribute("categories", categories);
			return "/administrator/product/edit";
		}
			
		return "redirect:/staff/product/edit?id=" + id;
	}

	@GetMapping("/delete")
	public String delete(
			final Model model,
			@RequestParam Integer id
			){
		if(id != null && id > 0) {
			prodService.inactive(id);
		}
		return "redirect:/staff/product";
	}
}
