package vn.devpro.bookEcommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import vn.devpro.bookEcommerce.model.SaleOrder;

@Repository
public interface SaleOrderRepository extends JpaRepository<SaleOrder, Integer>,
											JpaSpecificationExecutor<SaleOrder>{
	
	public List<SaleOrder> findAllByCodeAndCustomerMobile(
            String code,
            String customerMobile
    );
	public List<SaleOrder> findAllByUserId(Integer userId);
	public List<SaleOrder> findAllByCodeAndCustomerMobileAndUserId(
			String code, 
			String phone, 
			Integer userId);
	Optional<SaleOrder> findById(Integer id);

}
