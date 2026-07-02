package vn.devpro.bookEcommerce.controller.customer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

import vn.devpro.bookEcommerce.controller.BaseController;
import vn.devpro.bookEcommerce.dto.Cart;
import vn.devpro.bookEcommerce.dto.CartItem;
import vn.devpro.bookEcommerce.model.Product;
import vn.devpro.bookEcommerce.model.SaleOrder;
import vn.devpro.bookEcommerce.model.SaleOrderProduct;
import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.service.EmailService;
import vn.devpro.bookEcommerce.service.OrderStatusService;
import vn.devpro.bookEcommerce.service.ProductService;
import vn.devpro.bookEcommerce.service.SaleOrderService;
import vn.devpro.bookEcommerce.service.UserService;
import vn.devpro.bookEcommerce.model.OrderStatus;



@RestController
@RequestMapping("/api/cart")
public class CartController extends BaseController {

	@Autowired
	private ProductService prodService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private OrderStatusService osService;
	
	@Autowired
	private SaleOrderService saleOrderService;
	
	@Autowired
	private EmailService emailService;
	
	@GetMapping("")
	@ResponseBody
	public Map<String, Object> viewCart(
			HttpSession session ){
		
		Map<String, Object> res = new HashMap<String, Object>();
		Cart cart = getCart(session);
		BigDecimal cartTotalPrice = BigDecimal.ZERO;
		if(cart != null && cart.getTotalPrice().doubleValue() > 0) {
			cartTotalPrice.add(cart.getTotalPrice());
		}
		User loginedUser = getLoginedUser();

		if(isLogined()) {
			res.put("customerId", loginedUser.getId());
			res.put("customerName", loginedUser.getFirstname() + " "+ loginedUser.getLastname());
			res.put("customerEmail", loginedUser.getEmail());
			res.put("customerAddress", loginedUser.getAddress());
			res.put("customerMobile", loginedUser.getMobile());
		}
		res.put("success", true);
		res.put("cart", cart);
		res.put("isLogined", isLogined());
		res.put("cartTotalPrice", cartTotalPrice);
		res.put("totalProducts", cart.getTotalProducts());
		return res;
	}
	
	@GetMapping("/total-product")
	@ResponseBody
	public Map<String, Object> totalProducts(HttpSession session) {
		Cart cart = getCart(session);
		int totalProducts = 0;
		if(cart == null) {
			totalProducts = 0;
		} else {
			totalProducts = cart.getTotalProducts();
		}
		Map<String, Object> res = new HashMap<String, Object>();
		res.put("totalProducts", totalProducts);
		return res;
	}
	
	@PostMapping("/add")
	@ResponseBody
	public Map<String, Object> addToCart(
			@RequestParam Integer productId,
			@RequestParam(defaultValue = "1") Integer addQuantity,
//			@RequestParam String name,
			HttpSession session
			){
		
		Map<String, Object> res = new HashMap<String, Object>();
		Cart cart = getCart(session);
		
		Product product = prodService.findById(productId);
		if(product == null) {
			res.put("success", false);
			res.put("message", "Khong tim thay du lieu san pham");
			return res;
		}
		
		int index = cart.findIndexById(productId);
		
		if(index == -1) {
			CartItem item = new CartItem(
					product.getId(),
					product.getName(),
					addQuantity,
					product.getSalePrice().doubleValue() > 0 ? 
							product.getSalePrice() : product.getPrice(),
					product.getAvatar());
			cart.getItems().add(item);
		} else {
			cart.getItems().get(index).updateQuantity(addQuantity);
		}
		
		res.put("success", true);
		res.put("totalProducts", cart.getTotalProducts());
		res.put("totalCartPrice", cart.getTotalPrice());
		return res;
	}
	
	@PutMapping("/update")
	@ResponseBody
	public Map<String, Object> updateItem(
			@RequestParam Integer productId,
			@RequestParam Integer quantity,
			HttpSession session
			){
		
		Map<String, Object> res = new HashMap<String, Object>();
		Cart cart = getCart(session);
		
		Product product = prodService.findById(productId);
		if(product == null) {
			res.put("success", false);
			res.put("message", "Khong tim thay du lieu san pham");
			return res;
		}
		
		int index = cart.findIndexById(productId);
		
		if(index == -1) {
			res.put("success", false);
			res.put("message", "Khong tim thay san pham trong gio hang");
			return res;
		} else {
			cart.getItems().get(index).setQuantity(quantity);
		}
		
		res.put("success", true);
		res.put("totalProducts", cart.getTotalProducts());
		res.put("totalCartPrice", cart.getTotalPrice());
		return res;
	}
	
	@GetMapping("/delete")
	@ResponseBody
	public Map<String, Object> deleteItem(
			@RequestParam Integer productId,
			HttpSession session
			){
		
		Map<String, Object> res = new HashMap<String, Object>();
		Cart cart = getCart(session);
		
		Product product = prodService.findById(productId);
		if(product == null) {
			res.put("success", false);
			res.put("message", "Khong tim thay du lieu san pham");
			return res;
		}
		
		int index = cart.findIndexById(productId);
		
		if(index == -1) {
			res.put("success", false);
			res.put("message", "Khong tim thay du lieu san pham");
			return res;
		} else {
			cart.getItems().remove(index);
		}
		
		res.put("success", true);
		res.put("cart", cart);
		res.put("totalProducts", cart.getTotalProducts());
		res.put("totalCartPrice", cart.getTotalPrice());
		return res;
	}
	
	
	@PostMapping("/checkout")
	@ResponseBody
	@Transactional
	public Map<String, Object> checkout(
			@RequestParam String name,
			@RequestParam String mobile,
			@RequestParam String email,
			@RequestParam String address,
			HttpSession session
			){
		Map<String, Object> res = new HashMap<String, Object>();
		if(name == null || name.isBlank()) {
			res.put("success", false);
			res.put("message", "Ban chua nhap ten");
			return res;
		}
		
		if(mobile == null) {
			res.put("success", false);
			res.put("message", "Ban chua nhap so dien thoai");
			return res;
		}
		
		String regexp = "^[0-9]{10}$";
		if(!mobile.matches(regexp)) {
			res.put("success", false);
			res.put("message", "So dien thoai chua dung dinh dang");
			return res;
		}
		
		Cart cart = getCart(session);
		
		if(cart == null) {
			res.put("success", false);
			res.put("message", "Cart is null");
			return res;
		}
		
		if(cart.getItems() == null || cart.getItems().size() == 0) {
			res.put("success", false);
			res.put("message", "Gio hang trong,khong the dat hang");
			return res;
		}
		
		SaleOrder saleOrder = new SaleOrder();
		
		saleOrder.setId(null);
		String code = mobile + "_" + new Date().getTime();
		saleOrder.setCode(code);
		
		saleOrder.setCustomerName(name);
		saleOrder.setCustomerMobile(mobile);
		saleOrder.setCustomerEmail(email);
		saleOrder.setCustomerAddress(address);
		
		saleOrder.setCreateDate(LocalDate.now());
		saleOrder.setUpdateDate(null);
		saleOrder.setStatus(Boolean.TRUE);
		saleOrder.setTotal(cart.getTotalPrice());
		
		
		OrderStatus orderStatus = osService.findByName("PENDING");
		if(orderStatus == null) {
			res.put("success", false);
			res.put("message", "Co loi khi tao don hang(status null)");
			return res;
		}
		
		saleOrder.setOrderStatus(orderStatus);
		
		User user = getLoginedUser();
		
		
		if(user == null) {
			user = userService.findByUsername("customer");
			if(user == null) {
				res.put("success", false);
				res.put("message", "Co loi khi tao don hang(user null)");
				return res;
			}
		}
		
		saleOrder.setUser(user);
		
		for(CartItem cartItem : cart.getItems()) {
			SaleOrderProduct product = new SaleOrderProduct();
			
			product.setId(null);
			product.setCreateDate(LocalDate.now());
			product.setName(cartItem.getName());
			product.setQuantity(cartItem.getQuantity());
			product.setPrice(cartItem.getPrice());
			product.setSaleOrder(saleOrder);
			
			Product dbProduct = prodService.findById(cartItem.getId());
			
			if(dbProduct == null) {
				res.put("success", false);
				res.put("message", "Co loi khi tao don hang(dbproduct null)");
				return res;
			}
			
			product.setProduct(dbProduct);
			product.setStatus(true);
			saleOrder.addRelationalSaleOrderProduct(product);
		}
		
		saleOrderService.insert(saleOrder);

		cart = new Cart();
		session.setAttribute("CART", cart);

		try {

		    emailService.sendOrderEmail(saleOrder);

		} catch (Exception e) {

		    e.printStackTrace();

		}
		
		res.put("success", true);
		res.put("message", "Ban da dat hang thanh cong");
		return res;
	}
}
