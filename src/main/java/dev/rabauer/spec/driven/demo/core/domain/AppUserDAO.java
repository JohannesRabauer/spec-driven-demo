package dev.rabauer.spec.driven.demo.core.domain;

import dev.rabauer.spec.driven.demo.db.tables.records.AppUserRecord;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static dev.rabauer.spec.driven.demo.db.tables.AppUser.APP_USER;

@Repository
public class AppUserDAO {

	private final DSLContext dslContext;

	public AppUserDAO(DSLContext dslContext) {
		this.dslContext = dslContext;
	}

	public Optional<AppUserRecord> findByEmail(String email) {
		return dslContext.selectFrom(APP_USER).where(APP_USER.EMAIL.eq(email)).fetchOptional();
	}

}
