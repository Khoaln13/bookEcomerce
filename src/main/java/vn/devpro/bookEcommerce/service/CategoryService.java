package vn.devpro.bookEcommerce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.validation.Valid;
import vn.devpro.bookEcommerce.dto.CategoryDto;
import vn.devpro.bookEcommerce.model.Category;
import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.repository.CategoryRepository;
import vn.devpro.bookEcommerce.repository.UserRepository;

@Service
public class CategoryService {

	private final CategoryRepository cateRepo;
	private final UserRepository userRepo;
	
	public CategoryService(CategoryRepository crp, UserRepository urp) {
		this.cateRepo = crp;
		this.userRepo = urp;
	}

	public List<Category> findAll() {
		return cateRepo.findAll();
	}
	
	public List<Category> findAllActive(){
		return cateRepo.findByStatusTrue();
	}
	
	public Boolean existsByName(String name) {
		return cateRepo.existsByName(name);
	}
	public Page<Category> findAllSortPageableAndSearch(
			PageRequest pageable, String name, 
			LocalDateTime fromInclusive, LocalDateTime toInclusive) {
		
		Specification<Category> spec = (root, q, cb) -> cb.conjunction();
		
		if(name != null && !name.isBlank()) {
			spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
		}
		
		if(fromInclusive != null) {
			spec = spec.and(
					(root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createDate"),fromInclusive ));
		}
		if(toInclusive != null) {
			spec = spec.and(
					(root, q, cb) -> cb.lessThanOrEqualTo(root.get("createDate"), toInclusive));
		}
		
		return cateRepo.findAll(spec, pageable);
	}

	public Category insert(@Valid CategoryDto categoryDto) {
		Category category = new Category();
		
		category.setId(null);
		category.setName(categoryDto.getName());
		category.setUpdateDate(categoryDto.getUpdateDate());
		category.setCreateDate(category.getCreateDate());
		category.setStatus(categoryDto.getStatus() != null ? 
				categoryDto.getStatus() : Boolean.TRUE);
		category.setDescription(categoryDto.getDescription());
		
		if(categoryDto.getCreateById() != null && categoryDto.getCreateById() != 0) {
			User createBy = userRepo.getReferenceById(categoryDto.getCreateById());
			category.setCreateBy(createBy);
		} else {category.setCreateBy(null);}
		
		if(categoryDto.getUpdateById() != null && categoryDto.getUpdateById() != 0) {
			User UpdateBy = userRepo.getReferenceById(categoryDto.getUpdateById());
			category.setUpdateBy(UpdateBy);
		} else {category.setUpdateBy(null);}
		
		if(categoryDto.getCategoryId() != null && categoryDto.getCategoryId() != 0) {
			Category categoryParent = cateRepo.getReferenceById(categoryDto.getCategoryId());
			category.setParentCategory(categoryParent);
		} else {category.setParentCategory(null);}
		
		return cateRepo.save(category);
	}

	public Category findById(int id) {	
		return cateRepo.findById(id).orElse(null);
	}

	public Category update(Integer id, @Valid CategoryDto categoryDto) {
		Category category = findById(id);
		
		category.setName(categoryDto.getName());
		if(categoryDto.getCategoryId() != null && 
				categoryDto.getCategoryId()!= 0 &&
				cateRepo.existsById(categoryDto.getCategoryId())) {
			category.setParentCategory(cateRepo.getReferenceById(categoryDto.getCategoryId()));
		} else {category.setParentCategory(null);}
		
		if(categoryDto.getCreateById() != null && 
				categoryDto.getCreateById()!= 0 &&
				userRepo.existsById(categoryDto.getCreateById())) {
			category.setCreateBy(userRepo.getReferenceById(categoryDto.getCreateById()));
		} else {category.setCreateBy(null);}
		
		if(categoryDto.getUpdateById() != null && 
				categoryDto.getUpdateById()!= 0 &&
				userRepo.existsById(categoryDto.getUpdateById())) {
			category.setUpdateBy(userRepo.getReferenceById(categoryDto.getUpdateById()));
		} else {category.setUpdateBy(null);}
		
		category.setDescription(categoryDto.getDescription());
		category.setUpdateDate(categoryDto.getUpdateDate());
		category.setCreateDate(categoryDto.getCreateDate());
		category.setStatus(categoryDto.getStatus());
		
		return cateRepo.save(category);
	}

	public Category inactive(Integer id) {
		Category category = findById(id);
		category.setStatus(Boolean.FALSE);
		return cateRepo.save(category);
	}

}
