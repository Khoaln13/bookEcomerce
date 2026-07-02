package vn.devpro.bookEcommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import vn.devpro.bookEcommerce.service.UserService;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private UserService us;
	
	@Override
	public UserDetails loadUserByUsername(String name)
			throws UsernameNotFoundException{
		return us.findByUsernameAndStatus(name, true);
	} 
}