package dev.rabauer.spec.driven.demo.core.security;

import dev.rabauer.spec.driven.demo.core.domain.UserDAO;
import dev.rabauer.spec.driven.demo.db.tables.records.UserRecord;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityContext {

	private final AuthenticationContext authenticationContext;

	private final UserDAO userDAO;

	public SecurityContext(AuthenticationContext authenticationContext, UserDAO userDAO) {
		this.userDAO = userDAO;
		this.authenticationContext = authenticationContext;
	}

	public Optional<UserRecord> getLoggedInUser() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			return Optional.empty();
		}
		if (authentication.getPrincipal() instanceof Jwt jwt) {
			return userDAO.findById(jwt.getSubject());
		}
		return userDAO.findById(authentication.getName());
	}

	public void logout() {
		authenticationContext.logout();
	}

}
