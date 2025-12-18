package com.university.lecturemanagement.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "reports", layout = MainLayout.class)
@RolesAllowed({"ADMIN", "LECTURER"})
public class ReportsView extends VerticalLayout {

    public ReportsView() {
        add(new H2("Reports"));
        setPadding(true);
    }
}