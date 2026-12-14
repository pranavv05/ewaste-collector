package com.ewaste.collector.util;

/** Fixed choices offered in the spinners. */
public final class Options {

    public static final String[] CATEGORIES = {
            "Mobile Phone", "Battery", "Computer / Laptop",
            "Home Appliance", "Charger / Cables", "Other"
    };

    public static final String[] CONDITIONS = {"Working", "Not working", "Damaged"};

    public static final String[] TIME_SLOTS = {
            "9:00 AM - 12:00 PM", "12:00 PM - 3:00 PM", "3:00 PM - 6:00 PM"
    };

    private Options() {
    }
}
