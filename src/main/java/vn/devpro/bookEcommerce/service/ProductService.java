package vn.devpro.bookEcommerce.service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import vn.devpro.bookEcommerce.dto.AppConstance;
import vn.devpro.bookEcommerce.dto.ProductDto;
import vn.devpro.bookEcommerce.model.Category;
import vn.devpro.bookEcommerce.model.Product;
import vn.devpro.bookEcommerce.model.ProductImage;
import vn.devpro.bookEcommerce.repository.CategoryRepository;
import vn.devpro.bookEcommerce.repository.ProductImageRepository;
import vn.devpro.bookEcommerce.repository.ProductRepository;
import vn.devpro.bookEcommerce.repository.UserRepository;


@Service
public class ProductService implements AppConstance {

	private final ProductRepository prodRepo;
	private final CategoryRepository cateRepo;
	private final UserRepository userRepo;
	private final ProductImageRepository pimgRepo;
	
	public ProductService(ProductRepository prp, CategoryRepository crp,
							UserRepository urp, ProductImageRepository pimgr) {
		this.cateRepo = crp;
		this.prodRepo = prp;
		this.userRepo = urp;
		this.pimgRepo = pimgr;
	}

	public Page<Product> findAllSortPageableAndSearch(PageRequest pageable, String keyword, LocalDateTime fromDate,
			LocalDateTime toDate, BigDecimal fromPrice, BigDecimal toPrice, Boolean statusBool, Integer categoryId) {
		Specification<Product> spec = (root, q, cb) -> cb.conjunction();
		
		if(keyword != null && !keyword.isBlank()) {
			String kw = "%" + keyword.toLowerCase() + "%";
			
			spec = spec.and((root, q, cb) -> {
				q.distinct(true);
				List<Predicate> ors = new ArrayList<>();
				ors.add(cb.like(cb.lower(root.get("name")), kw));
				ors.add(cb.like(cb.lower(root.get("shortDescription")), kw));
				ors.add(cb.like(cb.lower(root.get("detailDescription")), kw));
				ors.add(cb.like(cb.lower(root.get("seo")), kw));
				
				Join< Product, Category> cat = root.join("category", JoinType.LEFT);
				ors.add(cb.like(cb.lower(cat.get("name")), kw));
				return cb.or(ors.toArray(new Predicate[0]));
			});
		}
		
		if(statusBool != null) {
			spec = spec.and((root, q, cb) -> {
				return cb.equal(root.get("status"), statusBool);
			});
		}
		
		if(categoryId != null && categoryId != 0) {
			spec = spec.and((root, q, cb) -> {
				return cb.equal(root.get("category").get("id"), categoryId);
			});
		}
		
		if(fromDate != null) {
			spec = spec.and((root, q, cb) -> {
				return cb.greaterThanOrEqualTo(root.get("createDate"), fromDate);
			});
		}
		
		if(toDate != null) {
			spec = spec.and((root, q, cb) -> {
				return cb.lessThanOrEqualTo(root.get("createDate"), toDate);
			});
		}
		
		if(fromPrice != null) {
			spec = spec.and((root, q, cb) -> {
				return cb.greaterThanOrEqualTo(root.get("price"), fromPrice);
			});
		}
		
		if(toPrice != null) {
			spec = spec.and((root, q, cb) -> {
				return cb.lessThanOrEqualTo(root.get("price"), toPrice);
			});
		}

		return prodRepo.findAll(spec, pageable);
	}

	public boolean existsByName(String name) {
		
		return prodRepo.existsByName(name);
	}

	public Boolean isExistFile(MultipartFile file) {
		if(file != null && file.getOriginalFilename() != null 
				&& file.getOriginalFilename().length() > 0) {
			return Boolean.TRUE;
		}
		return Boolean.FALSE;
	}
	
	public Boolean isExistFiles(MultipartFile[] files) {
		if(files != null && files.length> 0) {
			return Boolean.TRUE;
		}
		return Boolean.FALSE;
	}
	
	public void insert(
			@Valid ProductDto productDto, 
			MultipartFile avatarFile, 
			MultipartFile[] imageFiles) {
		
		Product product = new Product();
		product.setId(null); 
		
		if(productDto.getCategoryId() != null && productDto.getCategoryId() != 0) {
			product.setCategory(
					cateRepo.getReferenceById(productDto.getCategoryId())
					);
		}
		
		if(productDto.getCreateById() != null && productDto.getCreateById() != 0) {
			product.setCreateBy(
					userRepo.getReferenceById(productDto.getCreateById())
					);
		}
		
		if(productDto.getUpdateById() != null && productDto.getUpdateById() != 0) {
			product.setUpdateBy(
					userRepo.getReferenceById(productDto.getUpdateById())
					);
		}
		
		if(productDto.getName() != null && !productDto.getName().isBlank()) {
			product.setName(productDto.getName());
		}
		
		if(productDto.getStatus() != null) {
			product.setStatus(productDto.getStatus());
		} else {
			product.setStatus(Boolean.TRUE);
		}
		
		if(productDto.getIsHot() != null) {
			product.setIsHot(productDto.getIsHot());
		} else {
			product.setIsHot(Boolean.FALSE);
		}
		
		if(productDto.getPrice().compareTo(new BigDecimal(0.0)) >= 0) {
			product.setPrice(productDto.getPrice());
		} else {
			product.setPrice(new BigDecimal(0.0));
		}
		
		if(productDto.getSalePrice().compareTo(new BigDecimal(0.0)) >= 0) {
			product.setSalePrice(productDto.getSalePrice());
		} else {
			product.setSalePrice(new BigDecimal(0.0));
		}
		product.setCreateDate(productDto.getCreateDate());
		product.setUpdateDate(productDto.getUpdateDate());
		product.setShortDescription(productDto.getShortDescription());
		product.setDetailDescription(productDto.getDetailDescription());
		product.setSeo(productDto.getSeo());
		
		if(isExistFile(avatarFile)) {
			String path = FOLDER_PATH + "/Product/Avatar/"  + avatarFile.getOriginalFilename();
			File file = new File(path);
			
			try {
			avatarFile.transferTo(file);	
			} catch (IOException e) {
				e.printStackTrace();
				
			}
			
			product.setAvatar("/Product/Avatar/"  + avatarFile.getOriginalFilename());
		}
		
		if(isExistFiles(imageFiles)) {
			for(MultipartFile imageFile : imageFiles) {
				if(isExistFile(imageFile)) {
					String path = FOLDER_PATH + "/Product/Image/"  + imageFile.getOriginalFilename();
					File file = new File(path);
					
					try {
						imageFile.transferTo(file);	
					} catch (IOException e) {
						e.printStackTrace();
						
					}
					
					ProductImage productImage = new ProductImage();
					productImage.setId(null);
					productImage.setCreateDate(LocalDate.now());
					productImage.setPath("/Product/Image/"  + imageFile.getOriginalFilename());
					productImage.setTitle(imageFile.getOriginalFilename());
					productImage.setStatus(Boolean.TRUE);
					productImage.setProduct(product);
					
					product.addRelationalProductImage(productImage);
				}
			}
		}
		prodRepo.save(product);
	}

	public Product findById(Integer id) {
		
		return prodRepo.findById(id).orElse(null);
	}

	public boolean existsByNameAndIdNot(String name, Integer id) {
		
		return prodRepo.existsByNameAndIdNot(name, id);
	}

	public void update(
			@Valid ProductDto productDto, 
			MultipartFile avatarFile, 
			MultipartFile[] imageFiles, 
			Integer id,
			List<Integer> deleteImageIds) {
		Product product = findById(id);
		if(product == null) {
			return;
		}
		
		product.setName(productDto.getName());
		product.setCreateDate(productDto.getCreateDate());
		product.setUpdateDate(productDto.getUpdateDate());
		
		product.setShortDescription(productDto.getShortDescription());
		product.setDetailDescription(productDto.getDetailDescription());
		product.setSeo(productDto.getSeo());
		
		product.setStatus(productDto.getStatus());
		product.setIsHot(productDto.getIsHot());
		
		product.setPrice(productDto.getPrice());
		product.setSalePrice(productDto.getSalePrice());
		
		if(productDto.getCategoryId() != null && 
				productDto.getCategoryId() != 0 &&
						cateRepo.findById(productDto.getCategoryId()) != null
				) {
			product.setCategory(cateRepo.getReferenceById(productDto.getCategoryId()));
		}
		
		if(productDto.getCreateById() != null && 
				productDto.getCreateById() != 0 &&
						userRepo.findById(productDto.getCreateById()) != null
				) {
			product.setCreateBy(userRepo.getReferenceById(productDto.getCreateById()));
		} 
		
		if(productDto.getUpdateById() != null && 
				productDto.getUpdateById() != 0 &&
						userRepo.findById(productDto.getUpdateById()) != null
				) {
			product.setUpdateBy(userRepo.getReferenceById(productDto.getUpdateById()));
		}
		
		
		if(isExistFile(avatarFile)) {
			String path = FOLDER_PATH + product.getAvatar();
			File file = new File(path);
			file.delete();
			
			path = FOLDER_PATH + "/Product/Avatar/" + avatarFile.getOriginalFilename();
			file = new File(path);
			
			try {
				avatarFile.transferTo(file);
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			product.setAvatar("/Product/Avatar/" + avatarFile.getOriginalFilename());
		}
		
		if(isExistFiles(imageFiles)) {
			for(MultipartFile imageFile : imageFiles) {
				if(isExistFile(imageFile)) {
					ProductImage productImage = new ProductImage();
					String path = FOLDER_PATH + "/Product/Image/" + imageFile.getOriginalFilename();
					File file = new File(path);
					
					try {
						imageFile.transferTo(file);
					} catch (IOException e) {
						e.printStackTrace();
					}
					
					productImage.setId(null);
					productImage.setTitle(imageFile.getOriginalFilename());
					productImage.setPath("/Product/Image/" + imageFile.getOriginalFilename());
					productImage.setStatus(Boolean.TRUE);
					productImage.setCreateDate(LocalDate.now());
					
					productImage.setProduct(product);
					product.addRelationalProductImage(productImage);
				}
			}
		}
		
		if(deleteImageIds != null &&
		        !deleteImageIds.isEmpty()) {

		    for(Integer deleteImageId
		            : deleteImageIds){

		        ProductImage pimg =

		            pimgRepo.findById(
		                    deleteImageId
		            ).orElse(null);

		        if(
		            pimg == null ||

		            !pimg.getProduct()
		                 .getId()
		                 .equals(
		                    product.getId()
		                 )
		        ){

		            continue;

		        }

		        // xóa file

		        File file = new File(
		            FOLDER_PATH
		            + pimg.getPath()
		        );

		        if(file.exists()){

		            file.delete();

		        }

		        // xóa khỏi product

		        product.removeRelationalProductImage(
		                pimg
		        );

		    }

		}
		
		prodRepo.save(product);
	}

	public void inactive(Integer id) {
		Product product = prodRepo.findById(id).orElse(null);
		
		if(product == null) {
			return;
		}
		
		product.setStatus(Boolean.FALSE);
		prodRepo.save(product);
	}

	public Page<Product> search(
			PageRequest pageable, 
			String keyword, 
			String categoryName, 
			BigDecimal fromPrice, 
			BigDecimal toPrice, 
			Boolean newprd) {
		Specification<Product> spec = (root, q, cb) -> cb.conjunction();
		if(keyword != null && !keyword.isBlank()) {
			String kw = "%" + keyword.toLowerCase() + "%";
			
			spec = spec.and((root, q, cb) -> {
				q.distinct(true);
				List<Predicate> ors = new ArrayList<>();
				ors.add(cb.like(cb.lower(root.get("name")), kw));
				ors.add(cb.like(cb.lower(root.get("shortDescription")), kw));
				ors.add(cb.like(cb.lower(root.get("detailDescription")), kw));
				ors.add(cb.like(cb.lower(root.get("seo")), kw));
				
				Join< Product, Category> cat = root.join("category", JoinType.LEFT);
				ors.add(cb.like(cb.lower(cat.get("name")), kw));
				return cb.or(ors.toArray(new Predicate[0]));
			});
		}
		if(categoryName != null && !categoryName.isBlank()) {
			String ctn =  categoryName.toLowerCase();
			spec = spec.and((root, q, cb) -> {
				Join<Product, Category> cate =
						root.join("category", JoinType.LEFT);
				return cb.equal(cb.lower(cate.get("name")), ctn);
			});
		}
		
		if(fromPrice != null && fromPrice.compareTo(BigDecimal.ZERO) > 0) {
			spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("price"), fromPrice));
		}
		
		if(toPrice != null && toPrice.compareTo(BigDecimal.ZERO) > 0) {
			spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("price"), toPrice));
		}
		if(Boolean.TRUE.equals(newprd)) {

		    LocalDateTime oneMonthAgo =
		            LocalDateTime.now().minusMonths(1);

		    spec = spec.and((root, query, cb) ->
		            cb.greaterThanOrEqualTo(
		                    root.get("createDate"),
		                    oneMonthAgo
		            ));
		}
		return prodRepo.findAll(spec, pageable);
	}

	public List<Product> getNewestProductsOfCate(String categoryName) {
		 return prodRepo.findTop15ByCategoryNameOrderByCreateDateDesc(categoryName);
	}
	
	public List<Product> getNewestProducts() {
		 return prodRepo.findTop20ByOrderByCreateDateDesc();
	}


}
