package vn.devpro.bookEcommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import vn.devpro.bookEcommerce.model.OrderStatus;
import vn.devpro.bookEcommerce.model.SaleOrder;
import vn.devpro.bookEcommerce.repository.SaleOrderRepository;

@Service
public class SaleOrderService {
	
private final SaleOrderRepository soRepo;
	
	public SaleOrderService(SaleOrderRepository soRepository) {
		this.soRepo = soRepository;
	}

	public List<SaleOrder> findAll(){
		return soRepo.findAll();
	}
	
	public SaleOrder findById(Integer id) {
		return soRepo.findById(id).orElse(null);
	}
	
	public SaleOrder insert(SaleOrder saleOrder) {
		return soRepo.save(saleOrder);
	}
	
	public Page<SaleOrder> findAll(
			int page, int size, String column, String direction
			){
		Sort sort = "desc".equalsIgnoreCase(direction) ? 
				Sort.by( Sort.Direction.DESC, column) : Sort.by(Sort.Direction.ASC, column);
		
		Pageable pageable = PageRequest.of(page, size, sort);
		
		return soRepo.findAll(pageable);
	}

	public List<SaleOrder> findAllByCodeAndPhone(String code, String phone, Integer userId) {
		
		return soRepo.findAllByCodeAndCustomerMobileAndUserId(code, phone, userId);
	}

	public List<SaleOrder> findAllByUserId(Integer userId) {
		
		return soRepo.findAllByUserId(userId);
	}

	public Page<SaleOrder> search(
			String keyword, 
			Integer orderStatusId , 
			LocalDateTime fromDate, 
			LocalDateTime toDate,
			PageRequest pageable) {
		Specification<SaleOrder> spec = (root, q, cb) -> cb.conjunction();
		if(keyword != null && !keyword.isBlank()) {
			String kw = "%" + keyword.trim().toLowerCase() + "%";
			
			spec = spec.and((root, q, cb) -> {
				List<Predicate> ors = new ArrayList<>();
				
				ors.add(cb.like(cb.lower(root.get("customerName")), kw));
				ors.add(cb.like(cb.lower(root.get("customerEmail")), kw));
				ors.add(cb.like(cb.lower(root.get("customerMobile")), kw));
				ors.add(cb.like(cb.lower(root.get("customerAddress")), kw));
				ors.add(cb.like(cb.lower(root.get("description")), kw));
				
				Join<SaleOrder, OrderStatus> os = 
						root.join("orderStatus", JoinType.LEFT);
				ors.add(cb.like(cb.lower(os.get("name")), kw));
				
				return cb.or(ors.toArray(new Predicate[0]));
			});
		}
		
		if(orderStatusId != null) {
			spec.and((root, q, cb) -> {
				Join<SaleOrder, OrderStatus> os = 
						root.join("orderStatus", JoinType.LEFT);
				return cb.equal(os.get("id"), orderStatusId);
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
		return soRepo.findAll(spec, pageable);
	}

	public void save(SaleOrder order) {
		
		soRepo.save(order);
	}
}
