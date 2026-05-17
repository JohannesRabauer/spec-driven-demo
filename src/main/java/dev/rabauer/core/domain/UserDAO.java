package dev.rabauer.core.domain;

import ch.martinelli.oss.jooqspring.JooqDAO;
import dev.rabauer.db.tables.User;
import dev.rabauer.db.tables.records.UserRecord;
import dev.rabauer.db.tables.records.UserRoleRecord;
import org.jooq.DSLContext;
import org.jooq.OrderField;
import org.jooq.Record1;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static dev.rabauer.db.tables.User.USER;
import static dev.rabauer.db.tables.UserRole.USER_ROLE;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.multiset;
import static org.jooq.impl.DSL.select;

@Repository
public class UserDAO extends JooqDAO<User, UserRecord, Long> {

	public UserDAO(DSLContext dslContext) {
		super(dslContext, USER);
	}

	public Optional<UserRecord> findByEmail(String email) {
		return dslContext.selectFrom(USER).where(USER.EMAIL.eq(email)).fetchOptional();
	}

	public Optional<UserWithRoles> findUserWithRolesByEmail(String email) {
		return dslContext
			.select(USER,
					multiset(select(USER_ROLE.ROLE).from(USER_ROLE).where(USER_ROLE.USER_ID.eq(USER.ID)))
						.convertFrom(r -> r.map(Record1::value1)))
			.from(USER)
			.where(USER.EMAIL.eq(email))
			.fetchOptional(mapping(UserWithRoles::new));
	}

	public Optional<UserWithRoles> findUserWithRolesById(Long id) {
		return dslContext
			.select(USER,
					multiset(select(USER_ROLE.ROLE).from(USER_ROLE).where(USER_ROLE.USER_ID.eq(USER.ID)))
						.convertFrom(r -> r.map(Record1::value1)))
			.from(USER)
			.where(USER.ID.eq(id))
			.fetchOptional(mapping(UserWithRoles::new));
	}

	public List<UserWithRoles> findAllUserWithRoles(int offset, int limit, List<OrderField<?>> orderFields) {
		return dslContext
			.select(USER,
					multiset(select(USER_ROLE.ROLE).from(USER_ROLE).where(USER_ROLE.USER_ID.eq(USER.ID)))
						.convertFrom(r -> r.map(Record1::value1)))
			.from(USER)
			.orderBy(orderFields)
			.offset(offset)
			.limit(limit)
			.fetch(mapping(UserWithRoles::new));
	}

	@Transactional
	public void save(UserWithRoles userWithRoles) {
		var user = userWithRoles.getUser();
		dslContext.attach(user);
		user.store();

		dslContext.deleteFrom(USER_ROLE).where(USER_ROLE.USER_ID.eq(user.getId())).execute();

		for (var role : userWithRoles.getRoles()) {
			var userRole = new UserRoleRecord(user.getId(), role);
			dslContext.attach(userRole);
			userRole.store();
		}
	}

	@Transactional
	public void deleteUserAndRolesById(Long id) {
		dslContext.deleteFrom(USER_ROLE).where(USER_ROLE.USER_ID.eq(id)).execute();
		dslContext.deleteFrom(USER).where(USER.ID.eq(id)).execute();
	}

}
