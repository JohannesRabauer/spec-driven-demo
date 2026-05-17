package dev.rabauer.meeting.domain;

import ch.martinelli.oss.jooqspring.JooqDAO;
import dev.rabauer.db.tables.MeetingTemplate;
import dev.rabauer.db.tables.records.MeetingTemplateRecord;
import dev.rabauer.db.tables.records.TemplateItemRecord;
import org.jooq.DSLContext;
import org.jooq.OrderField;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static dev.rabauer.db.tables.MeetingTemplate.MEETING_TEMPLATE;
import static dev.rabauer.db.tables.TemplateItem.TEMPLATE_ITEM;

@Repository
public class MeetingTemplateDAO extends JooqDAO<MeetingTemplate, MeetingTemplateRecord, Long> {

	public MeetingTemplateDAO(DSLContext dslContext) {
		super(dslContext, MEETING_TEMPLATE);
	}

	public List<MeetingTemplateRecord> findByCreatedBy(Long userId, int offset, int limit,
			List<OrderField<?>> orderFields) {
		return dslContext.selectFrom(MEETING_TEMPLATE)
			.where(MEETING_TEMPLATE.CREATED_BY.eq(userId))
			.orderBy(orderFields)
			.offset(offset)
			.limit(limit)
			.fetch();
	}

	public List<TemplateItemRecord> findItemsByTemplateId(Long templateId) {
		return dslContext.selectFrom(TEMPLATE_ITEM)
			.where(TEMPLATE_ITEM.TEMPLATE_ID.eq(templateId))
			.orderBy(TEMPLATE_ITEM.SORT_ORDER.asc())
			.fetch();
	}

	@Transactional
	public void saveWithItems(MeetingTemplateRecord template, List<TemplateItemRecord> items) {
		dslContext.attach(template);
		template.store();

		Long templateId = template.getId();

		dslContext.deleteFrom(TEMPLATE_ITEM).where(TEMPLATE_ITEM.TEMPLATE_ID.eq(templateId)).execute();

		for (int i = 0; i < items.size(); i++) {
			var item = items.get(i);
			item.setTemplateId(templateId);
			item.setSortOrder(i);
			dslContext.attach(item);
			item.store();
		}
	}

}
