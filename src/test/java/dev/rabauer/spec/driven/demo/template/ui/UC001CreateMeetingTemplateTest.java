package dev.rabauer.spec.driven.demo.template.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import dev.rabauer.spec.driven.demo.core.domain.Role;
import dev.rabauer.spec.driven.demo.core.ui.AbstractBrowserlessTest;
import dev.rabauer.spec.driven.demo.usecase.UseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;

@WithMockUser(username = "user", roles = Role.USER)
class UC001CreateMeetingTemplateTest extends AbstractBrowserlessTest {

	@Autowired
	JdbcTemplate jdbc;

	@AfterEach
	void cleanup() {
		jdbc.update("""
				DELETE FROM template_item
				WHERE template_id IN (
				    SELECT mt.id FROM meeting_template mt
				    JOIN app_user au ON mt.created_by = au.id
				    WHERE au.email = 'user'
				)
				""");
		jdbc.update("""
				DELETE FROM meeting_template
				WHERE created_by = (SELECT id FROM app_user WHERE email = 'user')
				""");
	}

	@Test
	@UseCase(id = "UC-001")
	void create_template_with_title_and_agenda_item_saves_successfully() {
		navigate(MeetingTemplateView.class);

		TextField titleField = $(TextField.class).withCaption("Title").atIndex(1);
		test(titleField).setValue("Sprint Planning");

		TextField itemTitleField = $(TextField.class).withCaption("Title").last();
		test(itemTitleField).setValue("Review backlog");

		Button addItemButton = $(Button.class).withText("Add Item").single();
		test(addItemButton).click();

		Button saveButton = $(Button.class).withText("Save").single();
		test(saveButton).click();

		assertThat($(Notification.class).exists()).isTrue();
		assertThat(test($(Notification.class).single()).getText()).isEqualTo("Template saved");
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A1: Organizer Removes an Agenda Item")
	void remove_agenda_item_before_saving() {
		navigate(MeetingTemplateView.class);

		TextField itemTitleField = $(TextField.class).withCaption("Title").last();
		test(itemTitleField).setValue("First item");
		test($(Button.class).withText("Add Item").single()).click();

		test(itemTitleField).setValue("Second item");
		test($(Button.class).withText("Add Item").single()).click();

		Grid<?> itemGrid = $(Grid.class).last();
		assertThat(test(itemGrid).size()).isEqualTo(2);

		SvgIcon deleteIcon = (SvgIcon) test(itemGrid).getCellComponent(0, "actions");
		test(deleteIcon).click();

		assertThat(test(itemGrid).size()).isEqualTo(1);
		assertThat(test(itemGrid).getCellText(0, 0)).isEqualTo("Second item");
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A2: Validation Error on Save", businessRules = { "BR-001" })
	void save_fails_when_title_is_missing() {
		navigate(MeetingTemplateView.class);

		TextField itemTitleField = $(TextField.class).withCaption("Title").last();
		test(itemTitleField).setValue("Some agenda item");
		test($(Button.class).withText("Add Item").single()).click();

		test($(Button.class).withText("Save").single()).click();

		TextField titleField = $(TextField.class).withCaption("Title").atIndex(1);
		assertThat(titleField.isInvalid()).isTrue();
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A2: Validation Error on Save", businessRules = { "BR-002" })
	void save_fails_when_no_agenda_items() {
		navigate(MeetingTemplateView.class);

		TextField titleField = $(TextField.class).withCaption("Title").atIndex(1);
		test(titleField).setValue("My Template");

		test($(Button.class).withText("Save").single()).click();

		assertThat($(NativeLabel.class).withText("At least one agenda item is required!").exists()).isTrue();
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A2: Validation Error on Save", businessRules = { "BR-003" })
	void add_item_fails_when_time_limit_is_out_of_range() {
		navigate(MeetingTemplateView.class);

		TextField itemTitleField = $(TextField.class).withCaption("Title").last();
		test(itemTitleField).setValue("Some agenda item");

		IntegerField timeLimitField = $(IntegerField.class).withCaption("Time Limit (min)").single();
		timeLimitField.setValue(null);

		test($(Button.class).withText("Add Item").single()).click();

		assertThat(timeLimitField.isInvalid()).isTrue();

		Grid<?> itemGrid = $(Grid.class).last();
		assertThat(test(itemGrid).size()).isEqualTo(0);
	}

	@Test
	@UseCase(id = "UC-001", scenario = "A3: Organizer Cancels Creation")
	void cancel_discards_data_and_clears_form() {
		navigate(MeetingTemplateView.class);

		TextField titleField = $(TextField.class).withCaption("Title").atIndex(1);
		test(titleField).setValue("Draft Template");

		TextArea descriptionField = $(TextArea.class).withCaption("Description").single();
		test(descriptionField).setValue("Some description");

		test($(Button.class).withText("Cancel").single()).click();

		assertThat(titleField.getValue()).isEmpty();
		assertThat(descriptionField.getValue()).isEmpty();
	}

}
