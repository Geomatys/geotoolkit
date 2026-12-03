/**
 * Copyright (C) 2026 Geomatys and A5 contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.geotoolkit.dggs.a5.internal.core;

import org.apache.sis.maths.Vector;
import org.apache.sis.maths.Vector2D;
import org.apache.sis.maths.Vector3D;
import org.geotoolkit.dggs.a5.internal.projections.AuthalicProjection;
import static org.geotoolkit.dggs.a5.internal.core.Pentagon.BASIS;
import static org.geotoolkit.dggs.a5.internal.core.Pentagon.BASIS_INVERSE;

/**
 * Conversions between the coordinate systems of upstream {@code core/coordinate-systems.ts}.
 *
 * <p>Port of upstream {@code core/coordinate-transforms.ts}. The branded tuple types are SIS vectors :
 * Face [x, y], Polar [rho, gamma], IJ [i, j], Spherical [theta, phi] in radians and
 * LonLat [longitude, latitude] in degrees are {@link Vector2D.Double}, Cartesian [x, y, z] and
 * Barycentric [b0, b1, b2] are {@link Vector3D.Double}. A {@code FaceTriangle} and a {@code Contour}
 * are arrays of vectors. Every function returns new vectors and is thread-safe.</p>
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public final class CoordinateTransforms {

    private static final AuthalicProjection authalic = new AuthalicProjection();

    private CoordinateTransforms() {
    }

    /**
     * @param deg angle in degrees
     * @return angle in radians
     */
    public static double degToRad(double deg) {
        return (deg * (Math.PI / 180));
    }

    /**
     * @param rad angle in radians
     * @return angle in degrees
     */
    public static double radToDeg(double rad) {
        return (rad * (180 / Math.PI));
    }

    /**
     * @param xy Face [x, y]
     * @return Polar [rho, gamma]
     */
    public static Vector2D.Double toPolar(Vector2D.Double xy) {
        final double rho = xy.length(); // Radial distance from face center
        final double gamma = Math.atan2(xy.y, xy.x); // Azimuthal angle
        return new Vector2D.Double(rho, gamma);
    }

    /**
     * @param polar Polar [rho, gamma]
     * @return Face [x, y]
     */
    public static Vector2D.Double toFace(Vector2D.Double polar) {
        final double rho = polar.x, gamma = polar.y;
        final double x = rho * Math.cos(gamma);
        final double y = rho * Math.sin(gamma);
        return new Vector2D.Double(x, y);
    }

    /**
     * @param face Face [x, y]
     * @return IJ [i, j]
     */
    public static Vector2D.Double FaceToIJ(Vector2D.Double face) {
        return BASIS_INVERSE.transform(face);
    }

    /**
     * @param ij IJ [i, j]
     * @return Face [x, y]
     */
    public static Vector2D.Double IJToFace(Vector2D.Double ij) {
        return BASIS.transform(ij);
    }

    /**
     * Convert face coordinates to barycentric coordinates
     *
     * @param p Face [x, y]
     * @param triangle FaceTriangle, three Face [x, y] points
     * @return Barycentric [b0, b1, b2]
     */
    public static Vector3D.Double faceToBarycentric(Vector2D.Double p, Vector2D.Double[] triangle) {
        final Vector2D.Double p1 = triangle[0], p2 = triangle[1], p3 = triangle[2];
        final Vector2D.Double d31 = p1.subtract(p3);
        final Vector2D.Double d23 = p3.subtract(p2);
        final Vector2D.Double d3p = p.subtract(p3);

        final double det = d23.x * d31.y - d23.y * d31.x;
        final double b0 = (d23.x * d3p.y - d23.y * d3p.x) / det;
        final double b1 = (d31.x * d3p.y - d31.y * d3p.x) / det;
        final double b2 = 1 - (b0 + b1);
        return new Vector3D.Double(b0, b1, b2);
    }

    /**
     * Convert barycentric coordinates to face coordinates
     *
     * @param b Barycentric [b0, b1, b2]
     * @param triangle FaceTriangle, three Face [x, y] points
     * @return Face [x, y]
     */
    public static Vector2D.Double barycentricToFace(Vector3D.Double b, Vector2D.Double[] triangle) {
        return triangle[0].combine(b.x, triangle[1], b.y).combine(1.0, triangle[2], b.z);
    }

    /**
     * @param xyz Cartesian [x, y, z]
     * @return Spherical [theta, phi] in radians
     */
    public static Vector2D.Double toSpherical(Vector<?> xyz) {
        final double x = xyz.get(0), y = xyz.get(1), z = xyz.get(2);
        final double theta = Math.atan2(y, x);
        // atan2 keeps full precision near the poles, where acos(z/r) loses half of
        // the digits carried (its derivative blows up as z/r → ±1)
        final double rxy = Math.sqrt(x * x + y * y);
        final double phi = Math.atan2(rxy, z);
        return new Vector2D.Double(theta, phi);
    }

    /**
     * @param spherical Spherical [theta, phi] in radians
     * @return Cartesian [x, y, z]
     */
    public static Vector3D.Double toCartesian(Vector2D.Double spherical) {
        final double theta = spherical.x, phi = spherical.y;
        final double sinPhi = Math.sin(phi);
        final double x = sinPhi * Math.cos(theta);
        final double y = sinPhi * Math.sin(theta);
        final double z = Math.cos(phi);
        return new Vector3D.Double(x, y, z);
    }

    /**
     * Determine the offset longitude for the spherical coordinate system
     * This is the angle between the Greenwich meridian and vector between the centers
     * of the first two origins (dodecahedron face centers)
     *
     * It is chosen such that the majority of the world's population, around 99.9% (and thus land mass) is located
     * in the first 8.5 dodecahedron faces, and thus come first along the curve.
     */
    private static final double LONGITUDE_OFFSET = 93;

    /**
     * Convert longitude/latitude to spherical coordinates
     *
     * @param lonLat LonLat [longitude, latitude] in degrees, longitude 0 to 360, latitude -90 to 90
     * @return Spherical [theta, phi] in radians
     */
    public static Vector2D.Double fromLonLat(Vector2D.Double lonLat) {
        final double longitude = lonLat.x, latitude = lonLat.y;
        final double theta = degToRad((longitude + LONGITUDE_OFFSET));

        final double geodeticLat = degToRad(latitude);
        final double authalicLat = authalic.forward(geodeticLat);
        final double phi = (Math.PI / 2 - authalicLat);
        return new Vector2D.Double(theta, phi);
    }

    /**
     * Normalize a longitude value to the range [-180, 180)
     *
     * @param lon longitude in degrees
     * @return normalized longitude in degrees
     */
    public static double normalizeLongitude(double lon) {
        return (((((lon + 180) % 360) + 360) % 360) - 180);
    }

    /**
     * Convert spherical coordinates to longitude/latitude
     *
     * @param spherical Spherical [theta, phi] in radians, theta (longitude) 0 to 2π, phi (colatitude) 0 to π
     * @return LonLat [longitude, latitude] in degrees
     */
    public static Vector2D.Double toLonLat(Vector2D.Double spherical) {
        final double theta = spherical.x, phi = spherical.y;
        final double longitude = normalizeLongitude((radToDeg(theta) - LONGITUDE_OFFSET));

        final double authalicLat = (Math.PI / 2 - phi);
        final double geodeticLat = authalic.inverse(authalicLat);
        final double latitude = radToDeg(geodeticLat);
        return new Vector2D.Double(longitude, latitude);
    }

    /**
     * Normalizes longitude values in a contour to handle antimeridian crossing
     *
     * @param contour Array of LonLat [longitude, latitude] points
     * @return Normalized contour with consistent longitude values (new vectors)
     */
    public static Vector2D.Double[] normalizeLongitudes(Vector2D.Double[] contour) {
        // Accumulate the centroid in Cartesian space directly, without intermediate points array.
        Vector3D.Double center = new Vector3D.Double();
        for (int i = 0; i < contour.length; i++) {
            center = center.add(toCartesian(fromLonLat(contour[i])));
        }
        center = center.normalize();
        final Vector2D.Double centerLonLat = toLonLat(toSpherical(center));
        double centerLon = centerLonLat.x;
        final double centerLat = centerLonLat.y;
        if (centerLat > 89.99 || centerLat < -89.99) {
            // Near poles, use first point's longitude
            centerLon = contour[0].x;
        }

        centerLon = normalizeLongitude(centerLon);

        final Vector2D.Double[] out = new Vector2D.Double[contour.length];
        for (int i = 0; i < contour.length; i++) {
            double longitude = contour[i].x;
            final double latitude = contour[i].y;
            // Adjust longitude to be closer to center
            while (longitude - centerLon > 180) longitude = (longitude - 360);
            while (longitude - centerLon < -180) longitude = (longitude + 360);
            out[i] = new Vector2D.Double(longitude, latitude);
        }
        return out;
    }
}
