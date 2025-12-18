package com.university.lecturemanagement.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "", layout = MainLayout.class)
@PermitAll
public class DashboardView extends VerticalLayout {

    public DashboardView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // Header
        H2 welcomeHeader = new H2("University Lecture Management System");
        welcomeHeader.getStyle().set("margin-bottom", "2em");
        add(welcomeHeader);

        // Quick Stats - Using emojis instead of icons
        HorizontalLayout statsRow = new HorizontalLayout();
        statsRow.setWidthFull();
        statsRow.setSpacing(true);

        statsRow.add(
                createStatCard("📅", "Today's Classes", "3", "#4CAF50"),
                createStatCard("✅", "Attendance Rate", "92%", "#2196F3"),
                createStatCard("📚", "Assignments Due", "2", "#FF9800"),
                createStatCard("🏢", "Available Venues", "5", "#9C27B0")
        );

        add(statsRow);

        // Upcoming Assignments
        H3 assignmentsTitle = new H3("Upcoming Assignments");
        assignmentsTitle.getStyle().set("margin-top", "2em");
        add(assignmentsTitle);

        VerticalLayout assignmentsList = new VerticalLayout();
        assignmentsList.setSpacing(true);
        assignmentsList.setPadding(false);

        assignmentsList.add(
                createListItem("CS101 - Programming Assignment", "Due: Tomorrow, 11:59 PM"),
                createListItem("MATH201 - Linear Algebra Quiz", "Due: Friday, 10:00 AM"),
                createListItem("PHYS101 - Lab Report", "Due: Next Monday, 5:00 PM")
        );

        add(assignmentsList);

        // Recent Activity
        H3 activityTitle = new H3("Recent Activity");
        activityTitle.getStyle().set("margin-top", "2em");
        add(activityTitle);

        VerticalLayout activityList = new VerticalLayout();
        activityList.setSpacing(true);
        activityList.setPadding(false);

        activityList.add(
                createActivityItem("Attendance marked for CS101", "Today, 9:15 AM"),
                createActivityItem("New assignment created", "Yesterday, 2:30 PM"),
                createActivityItem("Venue LHA now available", "Yesterday, 4:45 PM"),
                createActivityItem("Student enrolled in CS201", "2 days ago")
        );

        add(activityList);

        // Attendance Overview
        H3 attendanceTitle = new H3("Attendance Overview");
        attendanceTitle.getStyle().set("margin-top", "2em");
        add(attendanceTitle);

        add(createAttendanceBar("Present", 85, "#4CAF50"));
        add(createAttendanceBar("Absent", 10, "#F44336"));
        add(createAttendanceBar("Late", 5, "#FF9800"));
    }

    private VerticalLayout createStatCard(String emoji, String title, String value, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setSpacing(false);
        card.setPadding(true);
        card.getStyle()
                .set("border", "1px solid #ddd")
                .set("border-radius", "8px")
                .set("background", "white")
                .set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
                .set("min-width", "200px");

        Span emojiSpan = new Span(emoji);
        emojiSpan.getStyle()
                .set("font-size", "24px")
                .set("margin-bottom", "10px");

        H3 valueText = new H3(value);
        valueText.getStyle()
                .set("margin", "0 0 5px 0")
                .set("font-size", "24px")
                .set("color", color);

        Paragraph titleText = new Paragraph(title);
        titleText.getStyle()
                .set("margin", "0")
                .set("font-size", "14px")
                .set("color", "#666");

        card.add(emojiSpan, valueText, titleText);
        card.setAlignItems(Alignment.CENTER);

        return card;
    }

    private HorizontalLayout createListItem(String title, String subtitle) {
        HorizontalLayout item = new HorizontalLayout();
        item.setSpacing(true);
        item.setAlignItems(Alignment.CENTER);
        item.setPadding(true);
        item.getStyle()
                .set("border", "1px solid #eee")
                .set("border-radius", "6px")
                .set("background", "#f9f9f9");

        Span bullet = new Span("•");
        bullet.getStyle()
                .set("color", "#2196F3")
                .set("font-size", "24px")
                .set("line-height", "1");

        VerticalLayout textLayout = new VerticalLayout();
        textLayout.setSpacing(false);
        textLayout.setPadding(false);

        Paragraph titleText = new Paragraph(title);
        titleText.getStyle()
                .set("margin", "0")
                .set("font-weight", "500");

        Paragraph subtitleText = new Paragraph(subtitle);
        subtitleText.getStyle()
                .set("margin", "0")
                .set("font-size", "12px")
                .set("color", "#666");

        textLayout.add(titleText, subtitleText);

        item.add(bullet, textLayout);

        return item;
    }

    private HorizontalLayout createActivityItem(String text, String time) {
        HorizontalLayout item = new HorizontalLayout();
        item.setSpacing(true);
        item.setAlignItems(Alignment.START);
        item.setPadding(true);
        item.getStyle()
                .set("border-left", "4px solid #2196F3")
                .set("background", "#f5f5f5")
                .set("border-radius", "0 4px 4px 0");

        Div dot = new Div();
        dot.getStyle()
                .set("width", "8px")
                .set("height", "8px")
                .set("background", "#2196F3")
                .set("border-radius", "50%")
                .set("margin-top", "8px");

        VerticalLayout textLayout = new VerticalLayout();
        textLayout.setSpacing(false);
        textLayout.setPadding(false);

        Paragraph activityText = new Paragraph(text);
        activityText.getStyle()
                .set("margin", "0")
                .set("font-weight", "400");

        Paragraph timeText = new Paragraph(time);
        timeText.getStyle()
                .set("margin", "0")
                .set("font-size", "12px")
                .set("color", "#666");

        textLayout.add(activityText, timeText);

        item.add(dot, textLayout);

        return item;
    }

    private HorizontalLayout createAttendanceBar(String label, int percentage, String color) {
        HorizontalLayout bar = new HorizontalLayout();
        bar.setWidthFull();
        bar.setAlignItems(Alignment.CENTER);
        bar.setSpacing(true);

        Paragraph labelText = new Paragraph(label);
        labelText.setWidth("100px");

        ProgressBar progress = new ProgressBar();
        progress.setValue(percentage / 100.0);
        progress.setWidthFull();
        progress.getStyle().set("--lumo-primary-color", color);

        Paragraph percentText = new Paragraph(percentage + "%");
        percentText.getStyle()
                .set("font-weight", "bold")
                .set("color", color);
        percentText.setWidth("50px");

        bar.add(labelText, progress, percentText);
        return bar;
    }
}