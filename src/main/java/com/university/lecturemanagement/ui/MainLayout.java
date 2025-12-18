package com.university.lecturemanagement.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.springframework.security.core.context.SecurityContextHolder;

public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("University Lecture Management");
        logo.addClassNames("text-l", "m-m");

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Avatar avatar = new Avatar(username);

        Button logout = new Button("Logout", click -> {
            SecurityContextHolder.clearContext();
            getUI().ifPresent(ui -> ui.getPage().setLocation("/login"));
        });

        HorizontalLayout header = new HorizontalLayout(
                new DrawerToggle(),
                logo,
                avatar,
                logout
        );

        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames("py-0", "px-m");

        addToNavbar(header);
    }

    private void createDrawer() {
        Tabs tabs = new Tabs();

        // This line fixes the horizontal issue
        tabs.setOrientation(Tabs.Orientation.VERTICAL);

        // FIX: Pass class instances to RouterLink constructor
        tabs.add(createTab(VaadinIcon.DASHBOARD, "Dashboard", DashboardView.class));
        tabs.add(createTab(VaadinIcon.CALENDAR, "Timetable", TimetableView.class));
        tabs.add(createTab(VaadinIcon.CHECK, "Attendance", AttendanceView.class));
        tabs.add(createTab(VaadinIcon.BOOK, "Assignments", AssignmentView.class));
        tabs.add(createTab(VaadinIcon.BUILDING, "Venues", VenueView.class));
        tabs.add(createTab(VaadinIcon.CHART, "Reports", ReportsView.class));
        tabs.add(createTab(VaadinIcon.COG, "Settings", SettingsView.class));

        // Optional: Add some styling to make it fill the drawer width
        tabs.setWidthFull();

        addToDrawer(new VerticalLayout(tabs));
    }

    private Tab createTab(VaadinIcon icon, String title, Class<?> viewClass) {
        Icon iconComponent = new Icon(icon);
        iconComponent.getStyle().set("width", "16px").set("height", "16px");

        // FIX: Use raw type or proper generic syntax
        RouterLink link = new RouterLink(title, (Class) viewClass);
        link.add(iconComponent, new Span(title));
        link.setTabIndex(-1);

        return new Tab(link);
    }
}