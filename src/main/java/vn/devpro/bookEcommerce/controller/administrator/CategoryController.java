package vn.devpro.bookEcommerce.controller.administrator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import vn.devpro.bookEcommerce.dto.CategoryDto;
import vn.devpro.bookEcommerce.model.Category;
import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.service.CategoryService;
import vn.devpro.bookEcommerce.service.UserService;

@Controller
@RequestMapping("/admin/category")
public class CategoryController {

	@Autowired
	private CategoryService cateService;
	
	@Autowired
	private UserService userService;

	@GetMapping({ "", "/" })
	public String view(final Model model,
			// Phan trang
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "3") Integer size,
			// Sap xep
			@RequestParam(required = false, defaultValue = "name") String column,
			@RequestParam(defaultValue = "asc") String direction,
			// Tim kiem
			@RequestParam(required = false) String name,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate) {
		if (column == null || column.isBlank()) {
			column = "name";
		}

		Sort.Direction dir = direction.equalsIgnoreCase("asc") ? Direction.ASC : Direction.DESC;

		LocalDateTime fromInclusive = null;
		LocalDateTime toInclusive = null;

		if (fromDate != null)
			fromInclusive = fromDate.atStartOfDay();
		if (toDate != null)
			toInclusive = toDate.atTime(LocalTime.MAX);

		PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, column));

		Page<Category> pageData = cateService.findAllSortPageableAndSearch(pageable, name, fromInclusive, toInclusive);

		model.addAttribute("categories", pageData.getContent());
		model.addAttribute("categoriesPage", pageData);
		model.addAttribute("currentPage", page);
		model.addAttribute("pageSize", size);
		model.addAttribute("direction", direction);
		model.addAttribute("column", column);
		model.addAttribute("name", name);
		model.addAttribute("fromDate", fromDate);
		model.addAttribute("toDate", toDate);
		return "administrator/category/category";
	}
	
	@GetMapping("/add")
	public String add(final Model model) {
		CategoryDto categoryDto = new CategoryDto();
		categoryDto.setCreateDate(LocalDate.now());
		
		List<Category> categories = cateService.findAllActive();
		List<User> users = userService.findAllActive();
		
		model.addAttribute("users", users);
		model.addAttribute("categories", categories);
		model.addAttribute("categoryDto", categoryDto);
		return "administrator/category/add";
	}

	@PostMapping("/add/save")
	public String addNewCategory(
			final Model model,
			@Valid @ModelAttribute("categoryDto") CategoryDto categoryDto,
			BindingResult result
			) {
		if(cateService.existsByName(categoryDto.getName())) {
			result.rejectValue("name", null, "Ten danh muc da ton tai");
		}
		
		if(categoryDto.getCreateDate() == null) {
			result.rejectValue("createDate", null, "Chua chon ngay tao");
		}
		
		if(categoryDto.getCreateById() == null) {
			result.rejectValue("createById", null, "Chua chon nguoi tao");
		}
		
		categoryDto.setUpdateById(null);
		categoryDto.setUpdateDate(null);
		if(result.hasErrors()) {
			List<Category> categories = cateService.findAllActive();
			List<User> users = userService.findAllActive();
			categoryDto.setCreateDate(LocalDate.now());
			
			model.addAttribute("users", users);
			model.addAttribute("categories", categories);
			model.addAttribute("categoryDto", categoryDto);
			return "administrator/category/add";
		}

		try {
			cateService.insert(categoryDto);
		}catch(Exception e) {
			e.printStackTrace();
			List<Category> categories = cateService.findAllActive();
			List<User> users = userService.findAllActive();
			categoryDto.setCreateDate(LocalDate.now());
			
			model.addAttribute("users", users);
			model.addAttribute("categories", categories);
			model.addAttribute("categoryDto", categoryDto);
			
		}
		
		return "administrator/category/add";
	}
	
	@GetMapping("/edit")
	public String edit(
			final Model model,
			@RequestParam int id
			) {
		Category category = cateService.findById(id);
		if(category == null) {
			return "redirect:/admin/category";
		}
		
		CategoryDto categoryDto = new CategoryDto();
		
		categoryDto.setName(category.getName());
		if(category.getParentCategory() != null) {
			categoryDto.setCategoryId(category.getParentCategory().getId());
		}
		
		if(category.getCreateBy() != null) {
			categoryDto.setCreateById(category.getCreateBy().getId());
		}
		
		if(category.getUpdateBy() != null) {
			categoryDto.setUpdateById(category.getUpdateBy().getId());
		}
		
		categoryDto.setCreateDate(category.getCreateDate());
		categoryDto.setUpdateDate(LocalDate.now());
		categoryDto.setDescription(category.getDescription());
		categoryDto.setStatus(category.getStatus());
		
		List<Category> categories = cateService.findAllActive();
		List<User> users = userService.findAllActive();
		
		model.addAttribute("users", users);
		model.addAttribute("categories", categories);
		model.addAttribute("categoryDto", categoryDto);
		model.addAttribute("category", category);

		return "administrator/category/edit";
	}
	
	@PostMapping("/edit/save")
	public String saveEditedCategory(
			final Model model,
			@Valid @ModelAttribute("categoryDto") CategoryDto categoryDto,
			@RequestParam Integer id,
			BindingResult result
			) {
		Category category = cateService.findById(id);
		
		if(category == null) {
			return "redirect:/admin/category";
		}
		if(categoryDto.getName() == null || categoryDto.getName().isBlank()) {
			result.rejectValue("name", null, "Ten khong duoc de trong");
		}
		
		if(!categoryDto.getName().equalsIgnoreCase(category.getName()) && 
				cateService.existsByName(categoryDto.getName())) {
			result.rejectValue("name", null, "Ten da ton tai");
		}
		
		if(categoryDto.getCategoryId() != null && 
				categoryDto.getCategoryId() != 0 && categoryDto.getCategoryId() == category.getId()) {
			result.rejectValue("categoryId", null, "Danh muc khong the lam danh muc cha cua no");
		}
		
		if(categoryDto.getUpdateById() == null || categoryDto.getUpdateById() == 0) {
			result.rejectValue("updateById", null, "Hay chon nguoi sua");
		}
		
		if(categoryDto.getCreateById() == null || categoryDto.getCreateById() == 0) {
			result.rejectValue("createById", null, "Hay chon nguoi tao");
		}
		
		if(categoryDto.getUpdateDate() == null) {
			result.rejectValue("updateDate", null, "Hay chon ngay sua");
		}
		
		if(categoryDto.getCreateDate() == null) {
			result.rejectValue("createDate", null, "Hay chon ngay tao");
		}
		
		if(result.hasErrors()) {
			List<Category> categories = cateService.findAllActive();
			List<User> users = userService.findAllActive();
			
			model.addAttribute("users", users);
			model.addAttribute("categories", categories);
			model.addAttribute("categoryDto", categoryDto);
			model.addAttribute("category", category);

			return "administrator/category/edit";
		}
		
		try {
			cateService.update(id, categoryDto);
		} catch (Exception e) {
			List<User> users = userService.findAll();
			List<Category> categories = cateService.findAll();
			
			model.addAttribute("categories", categories);
			model.addAttribute("categoryDto", categoryDto);
			model.addAttribute("users", users);
			model.addAttribute("category", category);
			return "administrator/category/edit";
		}
		
		List<Category> categories = cateService.findAllActive();
		List<User> users = userService.findAllActive();
		
		model.addAttribute("users", users);
		model.addAttribute("categories", categories);
		model.addAttribute("categoryDto", categoryDto);
		model.addAttribute("category", category);
		return "administrator/category/edit";
	}
	
	@GetMapping("/delete")
	public String delete(@RequestParam Integer id) {
		if(id != null && id > 0) {
			try {
			cateService.inactive(id);
			}catch(Exception e) {
				e.printStackTrace();
				return "redirect:/admin/category";
			}
		}
		return "redirect:/admin/category";
	}
}
