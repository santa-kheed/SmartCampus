package com.university.lecturemanagement.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "assignments", layout = MainLayout.class)
@RolesAllowed({"ADMIN", "LECTURER", "STUDENT"})
public class AssignmentView extends VerticalLayout {

    public AssignmentView() {
        add(new H2("Assignments"));
        setPadding(true);
    }
}