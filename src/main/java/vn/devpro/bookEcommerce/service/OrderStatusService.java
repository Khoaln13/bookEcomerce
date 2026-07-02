package vn.devpro.bookEcommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;

import vn.devpro.bookEcommerce.model.OrderStatus;
import vn.devpro.bookEcommerce.repository.OrderStatusRepository;

@Service
public class OrderStatusService {

	private final OrderStatusRepository osRepo;
	
	public OrderStatusService(OrderStatusRepository osRepository) {
		this.osRepo = osRepository;
	}
	
	public OrderStatus findByName(String name) {
		return osRepo.findByName(name);
	}

	public List<OrderStatus> findAll() {
		
		return osRepo.findAll();
	}

	public OrderStatus findById(Integer id) {
		
		return osRepo.findById(id).orElse(null);
	}
}
