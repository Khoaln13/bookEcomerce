package vn.devpro.bookEcommerce.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.service.RoleService;
import vn.devpro.bookEcommerce.service.UserService;
import vn.devpro.bookEcommerce.dto.UserDto;
import vn.devpro.bookEcommerce.model.Role;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController extends BaseController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private RoleService roleService;
	
	@GetMapping("/me")
	public Map<String , Object> LoginedUser(){
		Map<String, Object> res = new HashMap<String, Object>();
		boolean isLogined = isLogined();
		User user = new User();
		if(isLogined) {
		 user = getLoginedUser();
		 res.put("id", user.getId());
		 res.put("name", user.getFirstname() +" "+ user.getLastname());
		 res.put("avatar", user.getAvatar());
		}

		res.put("isLogined", isLogined);
		return res;
	}
	
	@PostMapping("/register")
	public Map<String, Object> register(
			@RequestBody UserDto userDto
			) {
		User user = new User();
		Map<String, Object> res = new HashMap<String, Object>();
		Boolean success = true;
		if(userDto.getUsername() == null || userDto.getUsername().isBlank()) {
			success = false;
			res.put("usernameError", "Chưa nhập tài khoản");
		}
		
		if(userDto.getPassword() == null || userDto.getPassword().isBlank()) {
			success = false;
			res.put("passwordError", "Chưa nhập mật khẩu");
		}
		
		if(userService.findByUsername(userDto.getUsername()) != null ) {
			success = false;
			res.put("usernameError", "Tài khoản đã tồn tại");
		}
		
		if(success) {
			user.setId(null);
			user.setUsername(userDto.getUsername());
			user.setPassword(new BCryptPasswordEncoder(4).encode(userDto.getPassword()));
			user.setEmail(userDto.getEmail());
			user.setMobile(userDto.getMobile());
			user.setFirstname(userDto.getFirstname());
			user.setLastname(userDto.getLastname());
			
			user.setStatus(Boolean.TRUE);
			user.setCreateDate(LocalDate.now());
			Role role = roleService.findByName("USER");
			user.addRelationalUserRole(role);
			
			userService.register(user);
		}
		res.put("success", success);
		
		return res;
	}
}
