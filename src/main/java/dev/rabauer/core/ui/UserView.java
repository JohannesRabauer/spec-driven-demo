package dev.rabauer.core.ui;

import ch.martinelli.oss.vaadinjooq.util.VaadinJooqUtil;
import dev.rabauer.core.domain.Role;
import dev.rabauer.core.domain.UserDAO;
import dev.rabauer.core.domain.UserWithRoles;
import dev.rabauer.core.ui.components.Notifier;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.*;
import jakarta.annotation.security.RolesAllowed;
import org.jooq.exception.DataAccessException;
import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.vaadin.lineawesome.LineAwesomeIcon;

import java.util.Set;

import static dev.rabauer.db.tables.User.USER;

@RolesAllowed(Role.ADMIN)
@Route(value = "users")
public class UserView extends Div implements HasUrlParameter<Long>, HasDynamicTitle {

	private final transient UserDAO userDAO;

	private final transient PasswordEncoder passwordEncoder;

	private final Grid<UserWithRoles> grid = new Grid<>();

	private final Button cancel = new Button(getTranslation("action.cancel"));

	private final Button save = new Button(getTranslation("action.save"));

	private final Binder<UserWithRoles> binder = new Binder<>();

	private final TextField emailField = new TextField(getTranslation("user.field.email"));

	@Nullable private transient UserWithRoles user;

	public UserView(UserDAO userDAO, PasswordEncoder passwordEncoder) {
		this.userDAO = userDAO;
		this.passwordEncoder = passwordEncoder;

		setSizeFull();

		var splitLayout = new SplitLayout();
		splitLayout.setSizeFull();
		splitLayout.setSplitterPosition(75);
		add(splitLayout);

		splitLayout.addToPrimary(createGrid());
		splitLayout.addToSecondary(createForm());
	}

	@Override
	public String getPageTitle() {
		return getTranslation("view.users.title");
	}

	@Override
	public void setParameter(BeforeEvent beforeEvent, @Nullable @OptionalParameter Long id) {
		if (id != null) {
			userDAO.findUserWithRolesById(id).ifPresent(userRecord -> user = userRecord);
		}
		else {
			user = null;
		}
		binder.readBean(user);
		grid.select(user);

		if (user != null && user.getUser().getId() != null) {
			emailField.setReadOnly(true);
		}
	}

	private VerticalLayout createGrid() {
		grid.setSizeFull();
		grid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

		var emailColumn = grid.addColumn(u -> u.getUser().getEmail())
			.setHeader(getTranslation("user.field.email"))
			.setSortable(true)
			.setSortProperty(USER.EMAIL.getName())
			.setAutoWidth(true);
		grid.addColumn(u -> u.getUser().getDisplayName())
			.setHeader(getTranslation("user.field.display.name"))
			.setSortable(true)
			.setSortProperty(USER.DISPLAY_NAME.getName())
			.setAutoWidth(true);
		grid.addColumn(u -> String.join(", ", u.getRoles()))
			.setHeader(getTranslation("user.field.roles"))
			.setAutoWidth(true);

		var addIcon = LineAwesomeIcon.PLUS_SOLID.create();
		addIcon.addClickListener(_ -> clearForm());
		grid.addComponentColumn(u -> {
			var deleteIcon = LineAwesomeIcon.TRASH_SOLID.create();
			deleteIcon.addClickListener(_ -> new ConfirmDialog(getTranslation("notification.user.deleted.confirm"),
					getTranslation("notification.user.deleted.confirm.message", u.getUser().getEmail()),
					getTranslation("action.delete"), confirmEvent -> {
						userDAO.deleteUserAndRolesById(u.getUser().getId());
						clearForm();
						refreshGrid();
					}, getTranslation("action.cancel"), cancelEvent -> {
					})
				.open());
			return deleteIcon;
		}).setTextAlign(ColumnTextAlign.END).setHeader(addIcon).setKey("actions");

		grid.sort(GridSortOrder.asc(emailColumn).build());
		grid.setItems(query -> userDAO
			.findAllUserWithRoles(query.getOffset(), query.getLimit(), VaadinJooqUtil.orderFields(USER, query))
			.stream());

		grid.asSingleSelect().addValueChangeListener(event -> {
			if (event.getValue() != null) {
				UI.getCurrent().navigate(UserView.class, event.getValue().getUser().getId());
			}
			else {
				clearForm();
				UI.getCurrent().navigate(UserView.class);
			}
		});

		var gridLayout = new VerticalLayout(grid);
		gridLayout.setSizeFull();

		return gridLayout;
	}

	private void clearForm() {
		emailField.setReadOnly(false);
		user = new UserWithRoles();
		binder.readBean(user);
	}

	private VerticalLayout createForm() {
		var formLayout = new FormLayout();

		binder.forField(emailField).asRequired().bind(u -> u.getUser().getEmail(), (u, s) -> u.getUser().setEmail(s));

		var displayNameField = new TextField(getTranslation("user.field.display.name"));
		binder.forField(displayNameField)
			.asRequired()
			.bind(u -> u.getUser().getDisplayName(), (u, s) -> u.getUser().setDisplayName(s));

		var passwordField = new PasswordField(getTranslation("user.field.password"));
		binder.forField(passwordField).asRequired().bind(_ -> "", (u, s) -> {
			String encoded = passwordEncoder.encode(s);
			if (encoded != null) {
				u.getUser().setPasswordHash(encoded);
			}
		});

		var roleMultiSelect = new MultiSelectComboBox<String>(getTranslation("user.field.roles"));
		binder.forField(roleMultiSelect).bind(UserWithRoles::getRoles, UserWithRoles::setRoles);

		roleMultiSelect.setItems(Set.of(Role.ADMIN, Role.USER));

		formLayout.add(emailField, displayNameField, passwordField, roleMultiSelect);

		var buttons = createButtonLayout();

		var verticalLayout = new VerticalLayout(formLayout, buttons);
		verticalLayout.setSizeFull();
		return verticalLayout;
	}

	@SuppressWarnings("java:S1141")
	private HorizontalLayout createButtonLayout() {
		var buttonLayout = new HorizontalLayout();

		cancel.addClickListener(_ -> {
			clearForm();
			refreshGrid();
		});

		save.addClickListener(_ -> {
			var validationStatus = binder.validate();
			if (user != null && validationStatus.isOk()) {
				try {
					binder.writeChangedBindingsToBean(user);

					try {
						userDAO.save(user);
						Notifier.success(getTranslation("notification.user.saved"));
					}
					catch (DataAccessException _) {
						Notifier.error(getTranslation("notification.user.save.error"));
					}
				}
				catch (ValidationException ex) {
					Notifier.error(getTranslation("notification.validation.errors"));
					ex.getValidationErrors()
						.forEach(validationResult -> Notifier.error(validationResult.getErrorMessage()));
				}

				clearForm();
				refreshGrid();

				UI.getCurrent().navigate(UserView.class);
			}
		});

		cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
		save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

		buttonLayout.add(save, cancel);

		return buttonLayout;
	}

	private void refreshGrid() {
		grid.select(null);
		grid.getDataProvider().refreshAll();
	}

}
