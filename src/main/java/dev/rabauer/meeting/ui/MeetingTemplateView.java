package dev.rabauer.meeting.ui;

import ch.martinelli.oss.vaadinjooq.util.VaadinJooqUtil;
import dev.rabauer.core.security.SecurityContext;
import dev.rabauer.core.ui.components.Notifier;
import dev.rabauer.meeting.domain.MeetingTemplateDAO;
import dev.rabauer.db.tables.records.MeetingTemplateRecord;
import dev.rabauer.db.tables.records.TemplateItemRecord;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.dnd.GridDropLocation;
import com.vaadin.flow.component.grid.dnd.GridDropMode;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.PermitAll;
import org.jooq.exception.DataAccessException;
import org.jspecify.annotations.Nullable;
import org.vaadin.lineawesome.LineAwesomeIcon;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static dev.rabauer.db.tables.MeetingTemplate.MEETING_TEMPLATE;

@PermitAll
@Route(value = "meeting-templates")
public class MeetingTemplateView extends Div implements HasUrlParameter<Long>, HasDynamicTitle {

	private final transient MeetingTemplateDAO meetingTemplateDAO;

	private final transient SecurityContext securityContext;

	private final Grid<MeetingTemplateRecord> templateGrid = new Grid<>();

	private final Binder<MeetingTemplateRecord> binder = new Binder<>();

	private final TextField titleField = new TextField(getTranslation("template.field.title"));

	private final TextArea descriptionField = new TextArea(getTranslation("template.field.description"));

	private final List<TemplateItemRecord> agendaItems = new ArrayList<>();

	private final Grid<TemplateItemRecord> itemsGrid = new Grid<>();

	@Nullable private transient TemplateItemRecord draggedItem;

	private final TextField itemTitleField = new TextField(getTranslation("template.item.field.title"));

	private final IntegerField timeLimitField = new IntegerField(getTranslation("template.item.field.time.limit"));

	private final TextArea expectedOutcomeField = new TextArea(getTranslation("template.item.field.expected.outcome"));

	private final Button save = new Button(getTranslation("action.save"));

	private final Button cancel = new Button(getTranslation("action.cancel"));

	@Nullable private transient MeetingTemplateRecord currentTemplate;

	public MeetingTemplateView(MeetingTemplateDAO meetingTemplateDAO, SecurityContext securityContext) {
		this.meetingTemplateDAO = meetingTemplateDAO;
		this.securityContext = securityContext;

		setSizeFull();

		var splitLayout = new SplitLayout();
		splitLayout.setSizeFull();
		splitLayout.setSplitterPosition(35);
		add(splitLayout);

		splitLayout.addToPrimary(createTemplateList());
		splitLayout.addToSecondary(createForm());
	}

	@Override
	public String getPageTitle() {
		return getTranslation("view.meeting.templates.title");
	}

	@Override
	public void setParameter(BeforeEvent event, @Nullable @OptionalParameter Long templateId) {
		if (templateId != null) {
			meetingTemplateDAO.findById(templateId).ifPresent(t -> currentTemplate = t);
		}
		else {
			currentTemplate = null;
		}
		refreshForm();
		templateGrid.select(currentTemplate);
	}

	private VerticalLayout createTemplateList() {
		templateGrid.setSizeFull();
		templateGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

		var titleColumn = templateGrid.addColumn(MeetingTemplateRecord::getTitle)
			.setHeader(getTranslation("template.field.title"))
			.setSortable(true)
			.setSortProperty(MEETING_TEMPLATE.TITLE.getName())
			.setAutoWidth(true);

		var addIcon = LineAwesomeIcon.PLUS_SOLID.create();
		addIcon.addClickListener(_ -> clearForm());
		templateGrid.addComponentColumn(t -> {
			var label = new Div();
			return label;
		}).setTextAlign(ColumnTextAlign.END).setHeader(addIcon).setKey("actions");

		templateGrid.sort(com.vaadin.flow.component.grid.GridSortOrder.asc(titleColumn).build());

		templateGrid.setItems(query -> {
			var userId = securityContext.getLoggedInUser().map(u -> u.getId()).orElse(null);
			if (userId == null) {
				return java.util.stream.Stream.empty();
			}
			return meetingTemplateDAO
				.findByCreatedBy(userId, query.getOffset(), query.getLimit(),
						VaadinJooqUtil.orderFields(MEETING_TEMPLATE, query))
				.stream();
		});

		templateGrid.asSingleSelect().addValueChangeListener(event -> {
			if (event.getValue() != null) {
				UI.getCurrent().navigate(MeetingTemplateView.class, event.getValue().getId());
			}
			else {
				clearForm();
				UI.getCurrent().navigate(MeetingTemplateView.class);
			}
		});

		var layout = new VerticalLayout(templateGrid);
		layout.setSizeFull();
		return layout;
	}

	private VerticalLayout createForm() {
		var formLayout = new FormLayout();

		binder.forField(titleField)
			.asRequired(getTranslation("notification.template.title.required"))
			.bind(MeetingTemplateRecord::getTitle, MeetingTemplateRecord::setTitle);

		binder.forField(descriptionField)
			.bind(MeetingTemplateRecord::getDescription, MeetingTemplateRecord::setDescription);

		formLayout.add(titleField, descriptionField);
		formLayout.setColspan(descriptionField, 2);

		var agendaSection = createAgendaSection();
		var addItemSection = createAddItemSection();
		var buttons = createButtonLayout();

		var layout = new VerticalLayout(formLayout, agendaSection, addItemSection, buttons);
		layout.setSizeFull();
		return layout;
	}

	private VerticalLayout createAgendaSection() {
		itemsGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_COMPACT);
		itemsGrid.setHeight("200px");

		itemsGrid.addColumn(item -> agendaItems.indexOf(item) + 1).setHeader("#").setWidth("60px").setFlexGrow(0);
		itemsGrid.addColumn(TemplateItemRecord::getTitle)
			.setHeader(getTranslation("template.item.field.title"))
			.setAutoWidth(true);
		itemsGrid.addColumn(TemplateItemRecord::getTimeLimitMinutes)
			.setHeader(getTranslation("template.item.field.time.limit"))
			.setWidth("100px")
			.setFlexGrow(0);
		itemsGrid.addColumn(TemplateItemRecord::getExpectedOutcome)
			.setHeader(getTranslation("template.item.field.expected.outcome"))
			.setAutoWidth(true);
		itemsGrid.addComponentColumn(item -> {
			var removeIcon = LineAwesomeIcon.TRASH_SOLID.create();
			removeIcon.addClickListener(_ -> {
				agendaItems.remove(item);
				itemsGrid.setItems(agendaItems);
			});
			return removeIcon;
		}).setTextAlign(ColumnTextAlign.END).setWidth("60px").setFlexGrow(0);

		itemsGrid.setRowsDraggable(true);
		itemsGrid.setDropMode(GridDropMode.BETWEEN);
		itemsGrid.addDragStartListener(e -> draggedItem = e.getDraggedItems().get(0));
		itemsGrid.addDropListener(e -> {
			var target = e.getDropTargetItem().orElse(null);
			var location = e.getDropLocation();
			var dragged = draggedItem;
			if (dragged == null || java.util.Objects.equals(dragged, target)) {
				draggedItem = null;
				return;
			}
			agendaItems.remove(dragged);
			int index = target != null ? agendaItems.indexOf(target) : agendaItems.size();
			if (location == GridDropLocation.BELOW && target != null) {
				index++;
			}
			if (index < 0) {
				index = 0;
			}
			agendaItems.add(index, dragged);
			draggedItem = null;
			itemsGrid.setItems(agendaItems);
		});

		return new VerticalLayout(new H4(getTranslation("template.agenda.items")), itemsGrid);
	}

	private HorizontalLayout createAddItemSection() {
		timeLimitField.setMin(1);
		timeLimitField.setMax(480);
		timeLimitField.setStep(5);
		timeLimitField.setWidth("120px");

		var addButton = new Button(getTranslation("action.add"));
		addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
		addButton.addClickListener(_ -> addAgendaItem());

		var row = new HorizontalLayout(itemTitleField, timeLimitField, expectedOutcomeField, addButton);
		row.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.END);
		row.setWidthFull();
		itemTitleField.setWidthFull();
		expectedOutcomeField.setWidthFull();

		return row;
	}

	private void addAgendaItem() {
		var title = itemTitleField.getValue().trim();
		Integer timeLimit = timeLimitField.getValue();

		if (title.isEmpty()) {
			Notifier.warning(getTranslation("notification.item.title.required"));
			return;
		}
		if (timeLimit == null || timeLimit < 1 || timeLimit > 480) {
			Notifier.warning(getTranslation("notification.item.time.limit.invalid"));
			return;
		}

		var item = new TemplateItemRecord();
		item.setTitle(title);
		item.setTimeLimitMinutes(timeLimit);
		var outcome = expectedOutcomeField.getValue().trim();
		if (!outcome.isEmpty()) {
			item.setExpectedOutcome(outcome);
		}
		item.setSortOrder(agendaItems.size());

		agendaItems.add(item);
		itemsGrid.setItems(agendaItems);

		itemTitleField.clear();
		timeLimitField.clear();
		expectedOutcomeField.clear();
	}

	private HorizontalLayout createButtonLayout() {
		cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
		save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

		cancel.addClickListener(_ -> {
			clearForm();
			refreshTemplateGrid();
			UI.getCurrent().navigate(MeetingTemplateView.class);
		});

		save.addClickListener(_ -> saveTemplate());

		return new HorizontalLayout(save, cancel);
	}

	@SuppressWarnings("java:S1141")
	private void saveTemplate() {
		var template = currentTemplate != null ? currentTemplate : new MeetingTemplateRecord();

		var validationStatus = binder.validate();
		if (!validationStatus.isOk()) {
			Notifier.error(getTranslation("notification.validation.errors"));
			return;
		}

		if (agendaItems.isEmpty()) {
			Notifier.warning(getTranslation("notification.template.items.required"));
			return;
		}

		try {
			binder.writeChangedBindingsToBean(template);
		}
		catch (ValidationException ex) {
			Notifier.error(getTranslation("notification.validation.errors"));
			return;
		}

		var userId = securityContext.getLoggedInUser().map(u -> u.getId()).orElse(null);
		if (userId == null) {
			Notifier.error(getTranslation("notification.template.save.error"));
			return;
		}

		if (template.getId() == null) {
			template.setCreatedBy(userId);
			template.setCreatedAt(LocalDateTime.now());
		}

		try {
			meetingTemplateDAO.saveWithItems(template, agendaItems);
			Notifier.success(getTranslation("notification.template.saved"));
			currentTemplate = template;
			refreshTemplateGrid();
			UI.getCurrent().navigate(MeetingTemplateView.class, template.getId());
		}
		catch (DataAccessException _) {
			Notifier.error(getTranslation("notification.template.save.error"));
		}
	}

	private void clearForm() {
		currentTemplate = null;
		agendaItems.clear();
		binder.readBean(null);
		itemsGrid.setItems(agendaItems);
	}

	private void refreshForm() {
		agendaItems.clear();

		if (currentTemplate != null && currentTemplate.getId() != null) {
			agendaItems.addAll(meetingTemplateDAO.findItemsByTemplateId(currentTemplate.getId()));
		}

		binder.readBean(currentTemplate);
		itemsGrid.setItems(agendaItems);
	}

	private void refreshTemplateGrid() {
		templateGrid.select(null);
		templateGrid.getDataProvider().refreshAll();
	}

}
