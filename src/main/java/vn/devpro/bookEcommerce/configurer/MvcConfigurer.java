package vn.devpro.bookEcommerce.configurer;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfigurer implements WebMvcConfigurer{

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/UploadFiles/**").addResourceLocations(
				"file:D://DP_learn/springboost35/bookEcommerce/UploadFiles/");
	}
	
}
