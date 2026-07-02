package vn.devpro.bookEcommerce.controller.administrator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import vn.devpro.bookEcommerce.service.OrderStatusService;
import vn.devpro.bookEcommerce.service.SaleOrderService;
import vn.devpro.bookEcommerce.model.SaleOrder;

@Controller
@RequestMapping("/admin/order")
public class SaleOrderController {

	@Autowired
	private SaleOrderService soService;
	
	@Autowired
	private OrderStatusService osService;
	
	@GetMapping("")
	public String home(
			Model model,
			HttpServletRequest request,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "3") Integer size,
			
			@RequestParam(defaultValue = "createDate") String column,
			@RequestParam(defaultValue = "desc") String direction,
			
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Integer orderStatusId,
			
			@RequestParam(required = false)
			@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
		
			@RequestParam(required = false)
				@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate
			
			){
		LocalDateTime fromInclusive = null;
		LocalDateTime toInclusive = null;
		
		if(toDate != null) {
			toInclusive = toDate.atTime(LocalTime.MAX);
		}
		
		if(fromDate != null) {
			fromInclusive = fromDate.atStartOfDay();
		}
			
		Sort.Direction dir = "asc".equalsIgnoreCase(direction) ?
				Sort.Direction.ASC : Sort.Direction.DESC;
		
		PageRequest pageable =
				PageRequest.of(page, size, Sort.by(dir, column));
		Page<SaleOrder> ordersPage = soService.search(
				keyword,
				orderStatusId == null ? 0 : orderStatusId,
				fromInclusive,
				toInclusive,
				pageable
				);
		
		model.addAttribute("orders", ordersPage.getContent());
		model.addAttribute("ordersPage", ordersPage);
		
		model.addAttribute("pageSize", size);
		model.addAttribute("currentPage", page);
		model.addAttribute("column", column);
		model.addAttribute("direction", direction);
		
		model.addAttribute("keyword", keyword);
		model.addAttribute("orderStatusId", orderStatusId);
		model.addAttribute("fromDate", fromDate);
		model.addAttribute("toDate", toDate);
		model.addAttribute("orderStatuses", osService.findAll());
		
		return "/administrator/order/order";
	}
	
	@GetMapping("/edit")
	public String editOrder(
	        @RequestParam("id") Integer id,
	        Model model) {

	    SaleOrder order = soService.findById(id);

	    model.addAttribute("order", order);

	    model.addAttribute(
	            "orderStatuses",
	            osService.findAll()
	    );

	    return "administrator/order/edit-order";
	}
	
	@PostMapping("/edit/save")
	public String updateOrder(
	        @ModelAttribute SaleOrder form) {

	    SaleOrder order =
	            soService.findById(
	                    form.getId());

	    if(order == null) {
	        return "redirect:/admin/order";
	    }

	    // chỉ update trạng thái
	    order.setOrderStatus(
	            osService.findById(
	                    form.getOrderStatus().getId()
	            )
	    );

	    // updateBy
//	    order.setUpdateBy(
//	            userService.getLoginedUser()
//	    );

	    // updateDate
	    order.setUpdateDate(
	            LocalDate.now()
	    );

	    soService.save(order);

	    return "redirect:/admin/order";
	}
}
