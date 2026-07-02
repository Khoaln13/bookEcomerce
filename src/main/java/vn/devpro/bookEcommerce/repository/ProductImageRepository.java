package vn.devpro.bookEcommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.devpro.bookEcommerce.model.ProductImage;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Integer>  {

	List<ProductImage> findAllByProductId(Integer productId);
}
