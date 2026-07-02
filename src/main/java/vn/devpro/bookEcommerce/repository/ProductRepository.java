package vn.devpro.bookEcommerce.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import vn.devpro.bookEcommerce.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> ,
							JpaSpecificationExecutor<Product>{

	Optional<Product> findById(Integer id);
	public Boolean existsByName(String name);
	public List<Product> findByStatusTrue();
	boolean existsByNameAndIdNot(String name, Integer id);
	List<Product> findTop15ByCategoryNameOrderByCreateDateDesc(String categoryName);
	List<Product> findTop20ByOrderByCreateDateDesc();
}
