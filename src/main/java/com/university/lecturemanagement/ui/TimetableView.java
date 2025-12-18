package com.university.lecturemanagement.ui;

import com.university.lecturemanagement.csp.TimetableConstraintSolver;
import com.university.lecturemanagement.model.LectureSchedule;
import com.university.lecturemanagement.service.LectureScheduleService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Route(value = "timetable", layout = MainLayout.class)
@RolesAllowed({"ADMIN", "LECTURER", "STUDENT"})
public class TimetableView extends VerticalLayout {

    private final LectureScheduleService scheduleService;
    private final TimetableConstraintSolver constraintSolver;
    private Grid<LectureSchedule> timetableGrid;
    private Button addScheduleButton;

    public TimetableView(LectureScheduleService scheduleService,
                         TimetableConstraintSolver constraintSolver) {
        this.scheduleService = scheduleService;
        this.constraintSolver = constraintSolver;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("Lecture Timetable"));

        addScheduleButton = new Button("Schedule Lecture", VaadinIcon.PLUS.create());
        addScheduleButton.addClickListener(e -> showScheduleDialog());

        HorizontalLayout toolbar = new HorizontalLayout(addScheduleButton);
        add(toolbar);

        initializeGrid();
        add(timetableGrid);
    }

    private void initializeGrid() {
        timetableGrid = new Grid<>(LectureSchedule.class);
        timetableGrid.setSizeFull();

        timetableGrid.removeAllColumns();

        timetableGrid.addColumn(schedule -> schedule.getCourse().getCourseCode())
                .setHeader("Course Code");
        timetableGrid.addColumn(schedule -> schedule.getCourse().getCourseName())
                .setHeader("Course Name");
        timetableGrid.addColumn(schedule -> schedule.getVenue().getName())
                .setHeader("Venue");
        timetableGrid.addColumn(LectureSchedule::getDayOfWeek)
                .setHeader("Day");
        timetableGrid.addColumn(schedule -> schedule.getStartTime().toString())
                .setHeader("Start Time");
        timetableGrid.addColumn(schedule -> schedule.getEndTime().toString())
                .setHeader("End Time");
        timetableGrid.addColumn(schedule -> schedule.getCourse().getLecturer().getFullName())
                .setHeader("Lecturer");
        timetableGrid.addColumn(LectureSchedule::isActive)
                .setHeader("Active");

        timetableGrid.setItems(scheduleService.getAllSchedules());
    }

    private void showScheduleDialog() {
        Dialog dialog = new Dialog();
        dialog.setWidth("500px");

        FormLayout form = new FormLayout();

        ComboBox<Object> courseCombo = new ComboBox<>("Course");
        ComboBox<Object> venueCombo = new ComboBox<>("Venue");

        Select<DayOfWeek> daySelect = new Select<>();
        daySelect.setLabel("Day of Week");
        daySelect.setItems(DayOfWeek.values());

        TimePicker startTime = new TimePicker("Start Time");
        startTime.setValue(LocalTime.of(9, 0));

        TimePicker endTime = new TimePicker("End Time");
        endTime.setValue(LocalTime.of(10, 30));

        form.add(courseCombo, venueCombo, daySelect, startTime, endTime);

        Button saveButton = new Button("Schedule", event -> {
            Notification.show("Lecture scheduled!");
            dialog.close();
        });

        Button cancelButton = new Button("Cancel", event -> dialog.close());

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        dialog.add(form, buttons);
        dialog.open();
    }
}