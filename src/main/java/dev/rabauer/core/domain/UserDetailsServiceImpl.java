package dev.rabauer.core.domain;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final UserDAO userDAO;

	public UserDetailsServiceImpl(UserDAO userDAO) {
		this.userDAO = userDAO;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		var userWithRoles = userDAO.findUserWithRolesByEmail(email)
			.orElseThrow(() -> new UsernameNotFoundException("No user present with email: " + email));
		var user = userWithRoles.getUser();
		return new User(user.getEmail(), user.getPasswordHash(), getAuthorities(userWithRoles));
	}

	private List<SimpleGrantedAuthority> getAuthorities(UserWithRoles userWithRoles) {
		return userWithRoles.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList();
	}

}
