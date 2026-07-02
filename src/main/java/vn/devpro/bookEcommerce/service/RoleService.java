package vn.devpro.bookEcommerce.service;

import org.springframework.stereotype.Service;

import vn.devpro.bookEcommerce.model.Role;
import vn.devpro.bookEcommerce.repository.RoleRepository;

@Service
public class RoleService {

private RoleRepository roleRepo;
	
	public RoleService (RoleRepository roleRepo) {
		this.roleRepo = roleRepo;
	}
	
	public Role findByName(String name) {
		return roleRepo.findByName(name);
	}
}
