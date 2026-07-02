package vn.devpro.bookEcommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

import vn.devpro.bookEcommerce.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer>,
										JpaSpecificationExecutor<User>{

	public List<User> findByStatusTrue();
	Optional<User> findById(Integer id);
	Optional<User> findByUsername(String username);
	Optional<User> findByUsernameAndStatus(String name, boolean b);
	
}
