package com.university.lecturemanagement.ui;

import com.university.lecturemanagement.model.Venue;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import java.util.Arrays;

@Route(value = "venues", layout = MainLayout.class)
@RolesAllowed({"ADMIN", "LECTURER", "STUDENT"})
public class VenueView extends VerticalLayout {

    private Grid<Venue> venueGrid;

    public VenueView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("Venue Availability Tracker"));

        initializeGrid();
        add(venueGrid);
    }

    private void initializeGrid() {
        venueGrid = new Grid<>(Venue.class);
        venueGrid.setSizeFull();

        venueGrid.removeAllColumns();

        venueGrid.addColumn(Venue::getName)
                .setHeader("Venue Name");
        venueGrid.addColumn(Venue::getCode)
                .setHeader("Code");
        venueGrid.addColumn(Venue::getType)
                .setHeader("Type");
        venueGrid.addColumn(Venue::getCapacity)
                .setHeader("Capacity");
        venueGrid.addColumn(Venue::getStatus)
                .setHeader("Status");

        venueGrid.addComponentColumn(venue -> {
            ProgressBar progress = new ProgressBar();
            progress.setMax(100);
            progress.setValue(venue.getStatus() == Venue.VenueStatus.OCCUPIED ? 100 : 0);
            return progress;
        }).setHeader("Occupancy");

        Venue sampleVenue = new Venue();
        sampleVenue.setName("Lecture Hall A");
        sampleVenue.setCode("LHA");
        sampleVenue.setType(Venue.VenueType.LECTURE_HALL);
        sampleVenue.setCapacity(200);
        sampleVenue.setStatus(Venue.VenueStatus.VACANT);

        venueGrid.setItems(Arrays.asList(sampleVenue));
    }
}