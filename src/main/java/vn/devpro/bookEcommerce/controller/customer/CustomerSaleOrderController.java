package vn.devpro.bookEcommerce.controller.customer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import vn.devpro.bookEcommerce.controller.BaseController;
import vn.devpro.bookEcommerce.dto.CustomerSaleOrderDto;
import vn.devpro.bookEcommerce.dto.CustomerSaleOrderProductDto;
import vn.devpro.bookEcommerce.model.SaleOrder;
import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.service.SaleOrderService;
import vn.devpro.bookEcommerce.service.UserService;

@RestController
@RequestMapping("/api/customer-order")
public class CustomerSaleOrderController extends BaseController {

	@Autowired
	private SaleOrderService saleOrderService;
	
	@Autowired
	private UserService userService;
	
	public CustomerSaleOrderDto convert(SaleOrder order){

		CustomerSaleOrderDto dto =
	            new CustomerSaleOrderDto();

	    dto.setId(order.getId());
	    dto.setCode(order.getCode());
	    dto.setTotal(order.getTotal());
	    dto.setCustomerName(order.getCustomerName());
	    dto.setCustomerMobile(order.getCustomerMobile());
	    dto.setCustomerEmail(order.getCustomerEmail());
	    dto.setCustomerAddress(order.getCustomerAddress());
	    dto.setCreateDate(order.getCreateDate());
	    dto.setUpdateDate(order.getUpdateDate());
	    dto.setDelivery(order.getDelivery());
	    dto.setDescription(order.getDescription());
	    dto.setOrderStatus(order.getOrderStatus().getName());
	    dto.setUserId(order.getUser().getId());

	    List<CustomerSaleOrderProductDto> products =
	            order.getSaleOrderProducts()
	            .stream()
	            .map(item -> {

	            	CustomerSaleOrderProductDto p =
	                        new CustomerSaleOrderProductDto();

	                p.setId(item.getId());
	                p.setName(item.getName());
	                p.setQuantity(item.getQuantity());
	                p.setPrice(item.getPrice());
	                p.setDescription(item.getDescription());
	                p.setProductId(item.getProduct().getId());
	                return p;

	            }).toList();

	    dto.setProducts(products);

	    return dto;
	}
	
	@GetMapping({"","/"})
	public Map<String, Object> viewOrders(
			@RequestParam(required = false) String code,
			@RequestParam(required = false) String phone
			){
		Map<String , Object> res = new HashMap<String, Object>();

		User user = getLoginedUser();
		
		if(user == null || "customer".equals(user.getUsername())) {
			user = userService.findByUsername("customer");
			if(user == null) {
				res.put("success", false);
				res.put("message", "Co loi khi lay don hang(user null)");
				return res;
			}
			List<SaleOrder> dbOrders = saleOrderService.findAllByCodeAndPhone(code, phone, user.getId());
			List<CustomerSaleOrderDto> orders = 
					dbOrders
					.stream()
					.map(o -> convert(o))
					.toList();
			res.put("orders", orders);
		} else {
			List<SaleOrder> dbOrders = saleOrderService.findAllByUserId(user.getId());
			List<CustomerSaleOrderDto> orders = 
					dbOrders
					.stream()
					.map(o -> convert(o))
					.toList();
			res.put("orders", orders);
		}

		res.put("success", true);
		return res;
	}
	
	
}
