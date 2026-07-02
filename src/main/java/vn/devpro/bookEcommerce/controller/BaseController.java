package vn.devpro.bookEcommerce.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;
import vn.devpro.bookEcommerce.dto.Cart;
import vn.devpro.bookEcommerce.model.User;

@Controller
public class BaseController {

	public Cart getCart(HttpSession session) {
		Cart cart = (Cart) session.getAttribute("CART");
		if(cart == null) {
			cart = new Cart();
			session.setAttribute("CART", cart);
		}
		return cart;
	} 
	
	@ModelAttribute("loginedUser")
		public User getLoginedUser() {
			Object loginedUser =
					SecurityContextHolder.getContext().getAuthentication().getPrincipal();
			if(loginedUser != null && loginedUser instanceof UserDetails) {
				User user = (User) loginedUser;
				return user;
			}
			return new User();
		}
	
	@ModelAttribute("isLogined")
	public boolean isLogined() {
		Object loginedUser =
				SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		if(loginedUser != null && loginedUser instanceof UserDetails) {
			return true;
		}
		return false;
	}
}
