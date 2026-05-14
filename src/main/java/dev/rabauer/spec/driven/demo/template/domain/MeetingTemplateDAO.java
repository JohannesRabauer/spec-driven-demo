package dev.rabauer.spec.driven.demo.template.domain;

import org.jooq.DSLContext;
import org.jooq.OrderField;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

import static dev.rabauer.spec.driven.demo.db.tables.MeetingTemplate.MEETING_TEMPLATE;
import static dev.rabauer.spec.driven.demo.db.tables.TemplateItem.TEMPLATE_ITEM;
import static org.jooq.Records.mapping;
import static org.jooq.impl.DSL.count;

@Repository
public class MeetingTemplateDAO {

	private final DSLContext dslContext;

	public MeetingTemplateDAO(DSLContext dslContext) {
		this.dslContext = dslContext;
	}

	public List<MeetingTemplateRow> findByCreatedBy(long userId, int offset, int limit,
			List<OrderField<?>> orderFields) {
		return dslContext
			.select(MEETING_TEMPLATE.ID, MEETING_TEMPLATE.TITLE, MEETING_TEMPLATE.DESCRIPTION,
					count(TEMPLATE_ITEM.ID).as("item_count"), MEETING_TEMPLATE.CREATED_AT)
			.from(MEETING_TEMPLATE)
			.leftJoin(TEMPLATE_ITEM)
			.on(TEMPLATE_ITEM.TEMPLATE_ID.eq(MEETING_TEMPLATE.ID))
			.where(MEETING_TEMPLATE.CREATED_BY.eq(userId))
			.groupBy(MEETING_TEMPLATE.ID, MEETING_TEMPLATE.TITLE, MEETING_TEMPLATE.DESCRIPTION,
					MEETING_TEMPLATE.CREATED_BY, MEETING_TEMPLATE.CREATED_AT)
			.orderBy(orderFields)
			.offset(offset)
			.limit(limit)
			.fetch(mapping(MeetingTemplateRow::new));
	}

	public int countByCreatedBy(long userId) {
		var count = dslContext.selectCount()
			.from(MEETING_TEMPLATE)
			.where(MEETING_TEMPLATE.CREATED_BY.eq(userId))
			.fetchOne(0, Integer.class);
		return count != null ? count : 0;
	}

	@Transactional
	public void save(String title, @Nullable String description, long createdBy, List<TemplateItemData> items) {
		var template = dslContext.newRecord(MEETING_TEMPLATE);
		template.setTitle(title);
		if (description != null) {
			template.setDescription(description);
		}
		template.setCreatedBy(createdBy);
		template.setCreatedAt(OffsetDateTime.now());
		template.store();

		var templateId = template.getId();
		if (templateId == null) {
			throw new IllegalStateException("Template ID was not generated after store()");
		}

		for (int i = 0; i < items.size(); i++) {
			var data = items.get(i);
			var item = dslContext.newRecord(TEMPLATE_ITEM);
			item.setTemplateId(templateId);
			item.setTitle(data.title());
			item.setTimeLimitMinutes(data.timeLimitMinutes());
			var outcome = data.expectedOutcome();
			if (outcome != null) {
				item.setExpectedOutcome(outcome);
			}
			item.setSortOrder(i);
			item.store();
		}
	}

}
