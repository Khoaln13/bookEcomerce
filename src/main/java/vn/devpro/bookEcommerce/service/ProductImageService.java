package vn.devpro.bookEcommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;

import vn.devpro.bookEcommerce.model.ProductImage;
import vn.devpro.bookEcommerce.repository.ProductImageRepository;

@Service
public class ProductImageService {

	private ProductImageRepository pImageRepo;
	
	public ProductImageService(ProductImageRepository productImageRepo) {
		this.pImageRepo = productImageRepo;
	}
	
	public List<ProductImage> findAllByProductId(Integer productId){
		return pImageRepo.findAllByProductId(productId);
	}
}
