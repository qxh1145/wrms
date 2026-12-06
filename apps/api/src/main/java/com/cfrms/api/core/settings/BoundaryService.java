package com.cfrms.api.core.settings;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import tools.jackson.databind.json.JsonMapper;

/**
 * Loads {@code config/boundary.geojson} once at startup, validates the three
 * non-overlapping area polygons with JTS, and resolves coordinates to {@link AreaCode}
 * with deterministic alphabetical edge tie-breaking (AD-17).
 */
@Service
public class BoundaryService {

	private static final String BOUNDARY_RESOURCE = "config/boundary.geojson";
	private static final int WGS84_SRID = 4326;

	private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), WGS84_SRID);
	private final BoundaryFeatureCollection featureCollection;
	private final List<AreaPolygon> areaPolygons;

	@Autowired
	public BoundaryService(JsonMapper jsonMapper) {
		this(jsonMapper, loadDefaultResource());
	}

	BoundaryService(JsonMapper jsonMapper, InputStream geoJsonStream) {
		try (geoJsonStream) {
			this.featureCollection = jsonMapper.readValue(geoJsonStream, BoundaryFeatureCollection.class);
		}
		catch (IOException ex) {
			throw new IllegalStateException("Failed to read boundary GeoJSON from " + BOUNDARY_RESOURCE, ex);
		}
		this.areaPolygons = parseAndValidate(featureCollection);
	}

	public void verifyLoaded() {
		if (areaPolygons.size() != AreaCode.values().length) {
			throw new IllegalStateException("Boundary geometry catalog is incomplete");
		}
	}

	public BoundaryFeatureCollection boundaryGeoJson() {
		return featureCollection;
	}

	/**
	 * Resolves {@code (lat, lng)} to its enclosing {@link AreaCode}. On shared borders between
	 * two areas, returns the alphabetically first area code ({@code HOA_CHAU} &lt;
	 * {@code HOA_PHUOC} &lt; {@code HOA_XUAN}). Returns empty if outside the ward.
	 */
	public Optional<AreaCode> findArea(double lat, double lng) {
		if (!Double.isFinite(lat) || !Double.isFinite(lng)) {
			throw new IllegalArgumentException("Coordinates must be finite numbers");
		}
		Point point = geometryFactory.createPoint(new Coordinate(lng, lat));
		for (AreaPolygon area : areaPolygons) {
			if (area.geometry().covers(point)) {
				return Optional.of(area.areaCode());
			}
		}
		return Optional.empty();
	}

	private List<AreaPolygon> parseAndValidate(BoundaryFeatureCollection fc) {
		if (fc == null || !"FeatureCollection".equals(fc.type())) {
			throw new IllegalStateException("Boundary GeoJSON root type must be FeatureCollection");
		}
		if (fc.features() == null || fc.features().size() != AreaCode.values().length) {
			throw new IllegalStateException(
				"Boundary GeoJSON must contain exactly " + AreaCode.values().length + " features"
			);
		}

		Set<AreaCode> seen = EnumSet.noneOf(AreaCode.class);
		List<AreaPolygon> loaded = new ArrayList<>(fc.features().size());
		for (BoundaryFeature feature : fc.features()) {
			if (feature == null || !"Feature".equals(feature.type()) || feature.properties() == null) {
				throw new IllegalStateException("Malformed Feature in boundary GeoJSON");
			}
			AreaCode areaCode;
			try {
				areaCode = AreaCode.valueOf(feature.properties().areaCode());
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException("Unknown areaCode in boundary GeoJSON: " + feature.properties().areaCode(), ex);
			}
			if (!seen.add(areaCode)) {
				throw new IllegalStateException("Duplicate areaCode in boundary GeoJSON: " + areaCode);
			}
			Geometry geom = toJtsGeometry(feature.geometry());
			if (!geom.isValid()) {
				throw new IllegalStateException("Invalid polygon geometry for areaCode " + areaCode);
			}
			loaded.add(new AreaPolygon(areaCode, geom));
		}

		for (int i = 0; i < loaded.size(); i++) {
			for (int j = i + 1; j < loaded.size(); j++) {
				AreaPolygon a = loaded.get(i);
				AreaPolygon b = loaded.get(j);
				if (a.geometry().relate(b.geometry(), "T********")) {
					throw new IllegalStateException(
						"Overlapping boundary polygons detected between " + a.areaCode() + " and " + b.areaCode()
					);
				}
			}
		}

		loaded.sort(Comparator.comparing(entry -> entry.areaCode().name()));
		return List.copyOf(loaded);
	}

	private Geometry toJtsGeometry(BoundaryGeometry geometry) {
		if (geometry == null || geometry.type() == null || geometry.coordinates() == null) {
			throw new IllegalStateException("Boundary feature is missing geometry coordinates");
		}
		return switch (geometry.type()) {
			case "Polygon" -> toPolygon(geometry.coordinates());
			case "MultiPolygon" -> toMultiPolygon(geometry.coordinates());
			default -> throw new IllegalStateException("Unsupported boundary geometry type: " + geometry.type());
		};
	}

	private Geometry toMultiPolygon(List<?> rawPolys) {
		if (rawPolys.isEmpty()) {
			throw new IllegalStateException("MultiPolygon must contain at least one polygon");
		}
		Polygon[] polygons = new Polygon[rawPolys.size()];
		for (int i = 0; i < rawPolys.size(); i++) {
			polygons[i] = toPolygon(asList(rawPolys.get(i), "MultiPolygon polygon element"));
		}
		return geometryFactory.createMultiPolygon(polygons);
	}

	private Polygon toPolygon(List<?> rawRings) {
		if (rawRings.isEmpty()) {
			throw new IllegalStateException("Polygon must have an exterior ring");
		}
		LinearRing shell = toLinearRing(asList(rawRings.getFirst(), "Polygon exterior ring"));
		LinearRing[] holes = new LinearRing[rawRings.size() - 1];
		for (int i = 1; i < rawRings.size(); i++) {
			holes[i - 1] = toLinearRing(asList(rawRings.get(i), "Polygon hole ring"));
		}
		return geometryFactory.createPolygon(shell, holes);
	}

	private LinearRing toLinearRing(List<?> rawPoints) {
		Coordinate[] coords = new Coordinate[rawPoints.size()];
		for (int i = 0; i < rawPoints.size(); i++) {
			List<?> pt = asList(rawPoints.get(i), "GeoJSON coordinate point");
			if (pt.size() < 2 || !(pt.get(0) instanceof Number lngNum) || !(pt.get(1) instanceof Number latNum)) {
				throw new IllegalStateException("GeoJSON coordinate point must contain numeric [lng, lat]");
			}
			double lng = lngNum.doubleValue();
			double lat = latNum.doubleValue();
			if (!Double.isFinite(lng) || !Double.isFinite(lat)) {
				throw new IllegalStateException("GeoJSON coordinate point must contain finite numbers");
			}
			coords[i] = new Coordinate(lng, lat);
		}
		try {
			return geometryFactory.createLinearRing(coords);
		}
		catch (IllegalArgumentException ex) {
			throw new IllegalStateException("Malformed GeoJSON linear ring", ex);
		}
	}

	private static List<?> asList(Object value, String label) {
		if (!(value instanceof List<?> list)) {
			throw new IllegalStateException("Expected array for " + label + " in boundary GeoJSON");
		}
		return list;
	}

	private static InputStream loadDefaultResource() {
		try {
			return new ClassPathResource(BOUNDARY_RESOURCE).getInputStream();
		}
		catch (IOException ex) {
			throw new IllegalStateException("Missing classpath boundary resource: " + BOUNDARY_RESOURCE, ex);
		}
	}

	private record AreaPolygon(AreaCode areaCode, Geometry geometry) {
	}
}
