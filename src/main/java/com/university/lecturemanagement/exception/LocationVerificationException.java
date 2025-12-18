package com.university.lecturemanagement.exception;

import lombok.Getter;

@Getter
public class LocationVerificationException extends RuntimeException {
    private final double[] requiredLocation;
    private final double[] actualLocation;
    private final double distance;

    public LocationVerificationException(String message,
                                         double[] requiredLocation,
                                         double[] actualLocation,
                                         double distance) {
        super(message);
        this.requiredLocation = requiredLocation;
        this.actualLocation = actualLocation;
        this.distance = distance;
    }
}