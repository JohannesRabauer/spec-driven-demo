package dev.rabauer.spec.driven.demo.template.ui;

import ch.martinelli.oss.vaadinjooq.util.VaadinJooqUtil;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.dnd.GridDropLocation;
import com.vaadin.flow.component.grid.dnd.GridDropMode;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import dev.rabauer.spec.driven.demo.core.domain.AppUserDAO;
import dev.rabauer.spec.driven.demo.core.domain.Role;
import dev.rabauer.spec.driven.demo.core.security.SecurityContext;
import dev.rabauer.spec.driven.demo.core.ui.components.Notifier;
import dev.rabauer.spec.driven.demo.db.tables.records.UserRecord;
import dev.rabauer.spec.driven.demo.template.domain.MeetingTemplateDAO;
import dev.rabauer.spec.driven.demo.template.domain.MeetingTemplateRow;
import dev.rabauer.spec.driven.demo.template.domain.TemplateItemData;
import jakarta.annotation.security.RolesAllowed;
import org.jspecify.annotations.Nullable;
import org.vaadin.lineawesome.LineAwesomeIcon;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;

import static dev.rabauer.spec.driven.demo.db.tables.MeetingTemplate.MEETING_TEMPLATE;

@RolesAllowed({ Role.USER, Role.ADMIN })
@Route(value = "templates")
public class MeetingTemplateView extends Div implements HasDynamicTitle {

	private final transient MeetingTemplateDAO templateDAO;

	private final long currentUserId;

	private final Grid<MeetingTemplateRow> templateGrid = new Grid<>();

	private final TextField titleField = new TextField(getTranslation("template.field.title"));

	private final TextArea descriptionField = new TextArea(getTranslation("template.field.description"));

	private final List<ItemBean> items = new ArrayList<>();

	private final Grid<ItemBean> itemGrid = new Grid<>();

	@Nullable private ItemBean draggedItem;

	private final TextField itemTitleField = new TextField(getTranslation("template.item.field.title"));

	private final IntegerField itemTimeLimitField = new IntegerField(getTranslation("template.item.field.time.limit"));

	private final TextField itemExpectedOutcomeField = new TextField(
			getTranslation("template.item.field.expected.outcome"));

	public MeetingTemplateView(MeetingTemplateDAO templateDAO, AppUserDAO appUserDAO, SecurityContext securityContext) {
		this.templateDAO = templateDAO;

		var username = securityContext.getLoggedInUser().map(UserRecord::getUsername).orElse("");
		currentUserId = appUserDAO.findByEmail(username).map(r -> {
			var id = r.getId();
			return id != null ? id : 0L;
		}).orElse(0L);

		if (currentUserId == 0L) {
			Notifier.error(getTranslation("error.app.user.not.found"));
			return;
		}

		setSizeFull();

		var splitLayout = new SplitLayout();
		splitLayout.setSizeFull();
		splitLayout.setSplitterPosition(60);
		add(splitLayout);

		splitLayout.addToPrimary(createTemplateGrid());
		splitLayout.addToSecondary(createForm());
	}

	@Override
	public String getPageTitle() {
		return getTranslation("view.templates.title");
	}

	private VerticalLayout createTemplateGrid() {
		templateGrid.setSizeFull();
		templateGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

		templateGrid.addColumn(MeetingTemplateRow::title)
			.setHeader(getTranslation("template.field.title"))
			.setSortable(true)
			.setSortProperty(MEETING_TEMPLATE.TITLE.getName())
			.setAutoWidth(true);
		templateGrid.addColumn(MeetingTemplateRow::itemCount)
			.setHeader(getTranslation("template.field.item.count"))
			.setAutoWidth(true);
		var createdAtColumn = templateGrid
			.addColumn(r -> r.createdAt().format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)))
			.setHeader(getTranslation("template.field.created.at"))
			.setSortable(true)
			.setSortProperty(MEETING_TEMPLATE.CREATED_AT.getName())
			.setAutoWidth(true);

		var addIcon = LineAwesomeIcon.PLUS_SOLID.create();
		addIcon.addClickListener(_ -> clearForm());
		templateGrid.addComponentColumn(_ -> new Div()).setHeader(addIcon).setKey("actions");

		templateGrid.sort(GridSortOrder.desc(createdAtColumn).build());
		templateGrid.setItems(
				query -> templateDAO
					.findByCreatedBy(currentUserId, query.getOffset(), query.getLimit(),
							VaadinJooqUtil.orderFields(MEETING_TEMPLATE, query))
					.stream());

		var gridLayout = new VerticalLayout(templateGrid);
		gridLayout.setSizeFull();
		return gridLayout;
	}

	private VerticalLayout createForm() {
		titleField.setRequired(true);
		titleField.setWidthFull();

		descriptionField.setWidthFull();
		descriptionField.setMaxLength(500);

		var templateFormLayout = new FormLayout(titleField, descriptionField);
		templateFormLayout.setWidthFull();
		templateFormLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

		setupItemGrid();

		var formLayout = new VerticalLayout(new H3(getTranslation("template.section.template")), templateFormLayout,
				new H3(getTranslation("template.section.agenda.items")), itemGrid,
				new H4(getTranslation("template.section.add.item")), createAddItemForm(), createButtonLayout());
		formLayout.setSizeFull();
		formLayout.setSpacing(false);
		formLayout.setPadding(true);
		return formLayout;
	}

	private void setupItemGrid() {
		itemGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
		itemGrid.setAllRowsVisible(true);

		itemGrid.addColumn(ItemBean::getTitle)
			.setHeader(getTranslation("template.item.field.title"))
			.setAutoWidth(true);
		itemGrid.addColumn(ItemBean::getTimeLimitMinutes)
			.setHeader(getTranslation("template.item.field.time.limit"))
			.setAutoWidth(true);
		itemGrid.addColumn(b -> b.getExpectedOutcome() != null ? b.getExpectedOutcome() : "")
			.setHeader(getTranslation("template.item.field.expected.outcome"))
			.setAutoWidth(true)
			.setFlexGrow(1);
		itemGrid.addComponentColumn(b -> {
			var deleteIcon = LineAwesomeIcon.TRASH_SOLID.create();
			deleteIcon.addClickListener(_ -> {
				items.remove(b);
				itemGrid.setItems(items);
			});
			return deleteIcon;
		}).setTextAlign(ColumnTextAlign.END).setKey("actions");

		itemGrid.setRowsDraggable(true);
		itemGrid.setDropMode(GridDropMode.BETWEEN);

		itemGrid.addDragStartListener(e -> {
			var dragged = e.getDraggedItems();
			draggedItem = dragged.isEmpty() ? null : dragged.get(0);
		});

		itemGrid.addDropListener(e -> {
			var localDragged = draggedItem;
			draggedItem = null;
			if (localDragged == null) {
				return;
			}
			e.getDropTargetItem().ifPresent(target -> {
				if (localDragged == target) {
					return;
				}
				int fromIdx = indexOfIdentity(localDragged);
				if (fromIdx < 0) {
					return;
				}
				items.remove(fromIdx);
				int toIdx = indexOfIdentity(target);
				if (toIdx < 0) {
					items.add(localDragged);
					itemGrid.setItems(items);
					return;
				}
				if (e.getDropLocation() == GridDropLocation.BELOW) {
					toIdx++;
				}
				items.add(toIdx, localDragged);
				itemGrid.setItems(items);
			});
		});

		itemGrid.setItems(items);
	}

	private int indexOfIdentity(ItemBean bean) {
		for (int i = 0; i < items.size(); i++) {
			if (items.get(i) == bean) {
				return i;
			}
		}
		return -1;
	}

	private HorizontalLayout createAddItemForm() {
		itemTimeLimitField.setMin(1);
		itemTimeLimitField.setMax(480);
		itemTimeLimitField.setValue(30);
		itemTimeLimitField.setStepButtonsVisible(true);

		var addButton = new Button(getTranslation("template.action.add.item"));
		addButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
		addButton.addClickListener(_ -> addItem());

		var row = new HorizontalLayout(itemTitleField, itemTimeLimitField, itemExpectedOutcomeField, addButton);
		row.setAlignItems(FlexComponent.Alignment.END);
		row.setWidthFull();
		return row;
	}

	private void addItem() {
		var title = itemTitleField.getValue().strip();
		var timeLimit = itemTimeLimitField.getValue();
		var expectedOutcome = itemExpectedOutcomeField.getValue().strip();

		var valid = true;
		if (title.isEmpty()) {
			itemTitleField.setInvalid(true);
			itemTitleField.setErrorMessage(getTranslation("validation.required"));
			valid = false;
		}
		else {
			itemTitleField.setInvalid(false);
		}

		if (timeLimit == null || timeLimit < 1 || timeLimit > 480) {
			itemTimeLimitField.setInvalid(true);
			itemTimeLimitField.setErrorMessage(getTranslation("validation.time.limit.range"));
			valid = false;
		}
		else {
			itemTimeLimitField.setInvalid(false);
		}

		if (!valid) {
			return;
		}

		items.add(new ItemBean(title, timeLimit, expectedOutcome.isEmpty() ? null : expectedOutcome));
		itemGrid.setItems(items);

		itemTitleField.clear();
		itemTimeLimitField.setValue(30);
		itemExpectedOutcomeField.clear();
	}

	private HorizontalLayout createButtonLayout() {
		var save = new Button(getTranslation("action.save"));
		save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
		save.addClickListener(_ -> saveTemplate());

		var cancel = new Button(getTranslation("action.cancel"));
		cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
		cancel.addClickListener(_ -> clearForm());

		return new HorizontalLayout(save, cancel);
	}

	private void saveTemplate() {
		var title = titleField.getValue().strip();

		if (title.isEmpty()) {
			titleField.setInvalid(true);
			titleField.setErrorMessage(getTranslation("validation.required"));
			return;
		}
		titleField.setInvalid(false);

		if (items.isEmpty()) {
			Notifier.error(getTranslation("notification.template.items.required"));
			return;
		}

		var description = descriptionField.getValue().strip();
		var itemsData = items.stream()
			.map(b -> new TemplateItemData(b.getTitle(), b.getTimeLimitMinutes(), b.getExpectedOutcome()))
			.toList();

		try {
			templateDAO.save(title, description.isEmpty() ? null : description, currentUserId, itemsData);
			Notifier.success(getTranslation("notification.template.saved"));
			clearForm();
			templateGrid.getDataProvider().refreshAll();
		}
		catch (Exception e) {
			Notifier.error(getTranslation("notification.template.save.error"));
		}
	}

	private void clearForm() {
		titleField.clear();
		titleField.setInvalid(false);
		descriptionField.clear();
		items.clear();
		itemGrid.setItems(items);
	}

	static class ItemBean {

		private String title;

		private int timeLimitMinutes;

		@Nullable private String expectedOutcome;

		ItemBean(String title, int timeLimitMinutes, @Nullable String expectedOutcome) {
			this.title = title;
			this.timeLimitMinutes = timeLimitMinutes;
			this.expectedOutcome = expectedOutcome;
		}

		public String getTitle() {
			return title;
		}

		public void setTitle(String title) {
			this.title = title;
		}

		public int getTimeLimitMinutes() {
			return timeLimitMinutes;
		}

		public void setTimeLimitMinutes(int timeLimitMinutes) {
			this.timeLimitMinutes = timeLimitMinutes;
		}

		public @Nullable String getExpectedOutcome() {
			return expectedOutcome;
		}

		public void setExpectedOutcome(@Nullable String expectedOutcome) {
			this.expectedOutcome = expectedOutcome;
		}

	}

}
