package vn.devpro.bookEcommerce.dto;

import jakarta.validation.constraints.NotEmpty;

public class UserDto {
	@NotEmpty(message = "the username is required")
	private String username;
	
	@NotEmpty(message = "the password is required")
	private String password;
	
	private String email;
	private String mobile;
	private String firstname;
	private String lastname;
	public UserDto() {
		super();
	}
	public UserDto(@NotEmpty(message = "the username is required") String username,
			@NotEmpty(message = "the password is required") String password, String email, String mobile,
			String firstname, String lastname) {
		super();
		this.username = username;
		this.password = password;
		this.email = email;
		this.mobile = mobile;
		this.firstname = firstname;
		this.lastname = lastname;
		
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getFirstname() {
		return firstname;
	}
	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}
	public String getLastname() {
		return lastname;
	}
	public void setLastname(String lastname) {
		this.lastname = lastname;
	}
	
	
}
