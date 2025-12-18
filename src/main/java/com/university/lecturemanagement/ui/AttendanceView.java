package com.university.lecturemanagement.ui;

import com.university.lecturemanagement.model.AttendanceRecord;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "attendance", layout = MainLayout.class)
@RolesAllowed({"ADMIN", "LECTURER", "STUDENT"})
public class AttendanceView extends VerticalLayout {

    private Grid<AttendanceRecord> attendanceGrid;
    private Button generateQRButton;
    private Image qrCodeImage;

    public AttendanceView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("Attendance Management"));

        initializeComponents();
        addAttendanceGrid();
    }

    private void initializeComponents() {
        generateQRButton = new Button("Generate QR Code");
        generateQRButton.addClickListener(e -> {
            Notification.show("QR Code generated successfully!");
        });

        qrCodeImage = new Image();
        qrCodeImage.setWidth("200px");
        qrCodeImage.setHeight("200px");
        qrCodeImage.setSrc("https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=SampleQR");

        TextField qrCodeInput = new TextField("Enter QR Code");
        Button verifyButton = new Button("Verify Attendance");
        verifyButton.addClickListener(e -> {
            Notification.show("Attendance verified!");
        });

        HorizontalLayout qrSection = new HorizontalLayout(generateQRButton, qrCodeImage);
        HorizontalLayout verifySection = new HorizontalLayout(qrCodeInput, verifyButton);

        add(qrSection, verifySection);
    }

    private void addAttendanceGrid() {
        attendanceGrid = new Grid<>(AttendanceRecord.class);
        attendanceGrid.setSizeFull();

        attendanceGrid.removeAllColumns();

        attendanceGrid.addColumn(record -> "Student Name")
                .setHeader("Student");
        attendanceGrid.addColumn(record -> "Course Name")
                .setHeader("Course");
        attendanceGrid.addColumn(record -> "2024-01-15 09:00")
                .setHeader("Time");
        attendanceGrid.addColumn(record -> "PRESENT")
                .setHeader("Status");
        attendanceGrid.addColumn(record -> true)
                .setHeader("Location Verified");

        add(attendanceGrid);
    }
}