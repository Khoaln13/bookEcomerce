package vn.devpro.bookEcommerce.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import vn.devpro.bookEcommerce.model.User;
import vn.devpro.bookEcommerce.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepo;
	
	public UserService(UserRepository urp) {
		this.userRepo = urp;
	}
	
	public List<User> findAll(){
		return userRepo.findAll();
	}
	public List<User> findAllActive(){
		return userRepo.findByStatusTrue();
	}

	public User findById(int i) {
		
		return userRepo.findById(i).orElse(null);
	}
	
	public User findByUsername(String username) {
		return userRepo.findByUsername(username).orElse(null);
	}

	public User findByUsernameAndStatus(String name, boolean b) {
		return userRepo.findByUsernameAndStatus(name, b).orElse(new User());
	}
	
	public void register(User user) {
		userRepo.save(user);
	}
}
