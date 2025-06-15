package com.yugo.token.util;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;

@Component
public class GeoUtils {

    private static final int SRID = 4326; // WGS84
    private final GeometryFactory geometryFactory;

    public GeoUtils() {
        this.geometryFactory = new GeometryFactory(new PrecisionModel(), SRID);
    }

    public Point createPoint(double latitude, double longitude) {
        return geometryFactory.createPoint(new Coordinate(longitude, latitude));
    }

    public double calculateDistance(Point p1, Point p2) {
        return p1.distance(p2) * 111319.9; // Convert to meters (approximate)
    }
}