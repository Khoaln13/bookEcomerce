package vn.devpro.bookEcommerce.configurer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

import vn.devpro.bookEcommerce.configurer.UrlAuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfigurer {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

	    http
	        .csrf(csrf -> csrf.disable())

	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/UploadFiles/**", "/customer/pages/signin.html", "/static/**", "/logout").permitAll()
	            //.requestMatchers("/admin/**").authenticated()
	            .requestMatchers("/admin/**").hasAuthority("ADMIN")
	            .requestMatchers("/staff/**").hasAuthority("STAFF")
	            .anyRequest().permitAll()
	        )

	        .requestCache(cache -> cache
	            .requestCache(new HttpSessionRequestCache())
	        )

	        .formLogin(login -> login
	            .loginPage("/customer/pages/signin.html")
	            .loginProcessingUrl("/login_processing_url")
	            .successHandler(urlAuthenticationSuccessHandler())
	            .failureUrl(
	            		"/customer/pages/signin.html?login_error=true"
	            		)
	            .permitAll()
	        )

	        .logout(logout -> logout
	            .logoutUrl("/logout")
	            .logoutSuccessUrl("/customer/pages/signin.html")
	            .invalidateHttpSession(true)
	            .deleteCookies("JSESSIONID")
	            .permitAll()
	        )

	        .rememberMe(remember -> remember
	            .key("secretKey")
	            .tokenValiditySeconds(7 * 24 * 60 * 60)
	            .rememberMeParameter("remember-me")
	        );

	    return http.build();
	}
	@Bean
    public PasswordEncoder passwordEncoder() {
	return new BCryptPasswordEncoder();
       
    }
	
	@Bean
	public AuthenticationSuccessHandler
				urlAuthenticationSuccessHandler() {
		return new UrlAuthenticationSuccessHandler();
	}
	 public static void main(String[] args) {
     	System.out.println(new BCryptPasswordEncoder(4).encode("123"));
     }
}
