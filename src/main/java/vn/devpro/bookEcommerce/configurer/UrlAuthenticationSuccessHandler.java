package vn.devpro.bookEcommerce.configurer;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class UrlAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	private final RedirectStrategy redirectStrategy =
            new DefaultRedirectStrategy();
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		handle(request, response, authentication);
		clearAuthenticationAttributes(request);
		
	}
	private boolean canAccess(
	        String url,
	        Set<String> roles) {

	    if(url.contains("/admin")) {
	        return roles.contains("ADMIN");
	    }

	    if(url.contains("/staff")) {
	        return roles.contains("STAFF");
	    }

	    return true;
	}
	protected void handle(
			HttpServletRequest request, 
			HttpServletResponse response, 
			Authentication authentication) 
					throws IOException {
		RequestCache requestCache = new HttpSessionRequestCache();
		String targetUrl;
		
		if(response.isCommitted()) {
			return;
		}
		//Nếu trước đó user bị redirect sang login từ 1 url protected,
		// savedRequest ko null -> quay lại url đó
		SavedRequest savedRequest =
		        requestCache.getRequest(request, response);

		Set<String> roles =
		        authentication.getAuthorities()
		        .stream()
		        .map(GrantedAuthority::getAuthority)
		        .collect(Collectors.toSet());

		if(savedRequest != null
		        && canAccess(
		                savedRequest.getRedirectUrl(),
		                roles)) {

		    targetUrl = savedRequest.getRedirectUrl();

		} else {

		    targetUrl = determineTargetUrl(authentication);
		}
		
		clearAuthenticationAttributes(request);
		redirectStrategy.sendRedirect(request, response, targetUrl);
		
	}

	private String determineTargetUrl(Authentication authentication) 
	throws IllegalStateException{
		final Collection<? extends GrantedAuthority> authorities =
				authentication.getAuthorities();
		
		Set<String> roles = authorities.stream()
				.map(GrantedAuthority::getAuthority)
				.collect(Collectors.toSet());
		
		if(roles.contains("ADMIN")) {
			return "/admin/home";
		}
		if(roles.contains("STAFF")) {
			return "/staff/product";
		}
		return "/customer/pages/homepage.html";
	}

	protected void clearAuthenticationAttributes(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if(session == null) {
			return;
		}
		
		session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
	}

}

