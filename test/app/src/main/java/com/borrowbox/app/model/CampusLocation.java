package com.borrowbox.app.model;

import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

public class CampusLocation {
    private final String name;
    private final String details;
    private final double latitude;
    private final double longitude;

    public CampusLocation(@NonNull String name, @NonNull String details, double latitude, double longitude) {
        this.name = name;
        this.details = details;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public String getDetails() {
        return details;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }

    public static List<CampusLocation> getDiuLandmarks() {
        List<CampusLocation> list = new ArrayList<>();
        list.add(new CampusLocation("DIU Central Library", "2nd Floor Study & Discussion Zone", 23.8759, 90.3198));
        list.add(new CampusLocation("Engineering Building AB-4", "CSE & EEE High-Tech Computer Labs", 23.8768, 90.3204));
        list.add(new CampusLocation("Faculty of Science & IT (FSIT)", "Academic Classrooms & Dean Office", 23.8762, 90.3189));
        list.add(new CampusLocation("Roaders Cafe & Food Court", "Student Dining & Lakeside Refreshments", 23.8753, 90.3210));
        list.add(new CampusLocation("Daffodil Central Mosque", "Central Prayer Hall & Plaza", 23.8748, 90.3220));
        list.add(new CampusLocation("Knowledge Tower Auditorium", "Main Convocation Hall & Admin Building", 23.8770, 90.3195));
        list.add(new CampusLocation("Younus Khan Scholars' Garden (YKSG)", "Student Residential Halls 1, 2 & 3", 23.8785, 90.3175));
        list.add(new CampusLocation("Kathal Tola Student Lounge", "Open Greenery & Social Meeting Spot", 23.8756, 90.3193));
        list.add(new CampusLocation("DSC Main Gate & Bus Terminal", "Campus Entry point & University Shuttle Service", 23.8735, 90.3205));
        list.add(new CampusLocation("Central Sports Ground & Gym", "Football, Cricket & Indoor Fitness Ground", 23.8742, 90.3180));
        return list;
    }

    public static CampusLocation findClosestMatch(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new CampusLocation("Daffodil Smart City Campus", "DSC Savar, Dhaka", 23.8759, 90.3198);
        }
        String q = query.toLowerCase();
        for (CampusLocation loc : getDiuLandmarks()) {
            if (loc.getName().toLowerCase().contains(q) || loc.getDetails().toLowerCase().contains(q)) {
                return loc;
            }
        }
        // Custom spot within DIU DSC campus boundary
        return new CampusLocation(query.trim(), "Custom DIU Campus Location", 23.8759, 90.3198);
    }
}
