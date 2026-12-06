package com.cfrms.api.core.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class BoundaryServiceUnitTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();
	private final BoundaryService boundaryService = new BoundaryService(jsonMapper);

	@Test
	void resolvesInteriorPointsForAllThreeAreasAndRealLandmarks() {
		// JTS interior centroids + real Hòa Xuân / Hòa Châu / Hòa Phước landmarks
		assertThat(boundaryService.findArea(15.984742, 108.195222)).contains(AreaCode.HOA_CHAU);
		assertThat(boundaryService.findArea(15.984500, 108.192000)).contains(AreaCode.HOA_CHAU); // Phong Nam
		assertThat(boundaryService.findArea(15.968587, 108.210366)).contains(AreaCode.HOA_PHUOC);
		assertThat(boundaryService.findArea(15.969100, 108.210200)).contains(AreaCode.HOA_PHUOC); // Qua Giang
		assertThat(boundaryService.findArea(15.999936, 108.218051)).contains(AreaCode.HOA_XUAN);
		assertThat(boundaryService.findArea(15.999400, 108.221500)).contains(AreaCode.HOA_XUAN); // Hoa Xuan Stadium
	}

	@Test
	void sharedBoundaryEdgePicksAlphabeticallyFirstAreaCode() {
		// Shared edge HOA_CHAU - HOA_PHUOC -> HOA_CHAU
		assertThat(boundaryService.findArea(15.979872, 108.204097)).contains(AreaCode.HOA_CHAU);
		// Shared edge HOA_CHAU - HOA_XUAN -> HOA_CHAU
		assertThat(boundaryService.findArea(16.001973, 108.207067)).contains(AreaCode.HOA_CHAU);
		// Shared edge HOA_PHUOC - HOA_XUAN -> HOA_PHUOC
		assertThat(boundaryService.findArea(15.980982, 108.209853)).contains(AreaCode.HOA_PHUOC);
	}

	@Test
	void outsideWardCoordinatesReturnEmpty() {
		assertThat(boundaryService.findArea(16.061100, 108.227100)).isEmpty(); // Hai Chau center
		assertThat(boundaryService.findArea(15.930000, 108.215000)).isEmpty(); // South in Quang Nam
		assertThat(boundaryService.findArea(16.000000, 108.300000)).isEmpty(); // East Sea
	}

	@Test
	void repoRootConfigFilesMatchClassPathCopies() throws Exception {
		Path repoBoundary = Path.of("..", "..", "config", "boundary.geojson");
		Path classpathBoundary = Path.of("src", "main", "resources", "config", "boundary.geojson");
		assertThat(Files.readAllBytes(classpathBoundary)).isEqualTo(Files.readAllBytes(repoBoundary));

		Path repoSeed = Path.of("..", "..", "config", "seed", "settings-default.json");
		Path classpathSeed = Path.of("src", "main", "resources", "config", "seed", "settings-default.json");
		assertThat(Files.readAllBytes(classpathSeed)).isEqualTo(Files.readAllBytes(repoSeed));
	}

	@Test
	void supportsMultiPolygonGeoJsonGeometriesEndToEnd() {
		String multiPolygonGeoJson = """
			{
			  "type": "FeatureCollection",
			  "features": [
			    {"type":"Feature","properties":{"areaCode":"HOA_CHAU","name":"A"},"geometry":{"type":"MultiPolygon","coordinates":[[[[0,0],[2,0],[2,2],[0,2],[0,0]]],[[[10,10],[12,10],[12,12],[10,12],[10,10]]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_PHUOC","name":"B"},"geometry":{"type":"Polygon","coordinates":[[[3,0],[5,0],[5,2],[3,2],[3,0]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_XUAN","name":"C"},"geometry":{"type":"Polygon","coordinates":[[[6,0],[8,0],[8,2],[6,2],[6,0]]]}}
			  ]
			}
			""";
		BoundaryService service = new BoundaryService(
			jsonMapper,
			new ByteArrayInputStream(multiPolygonGeoJson.getBytes(StandardCharsets.UTF_8))
		);
		assertThat(service.findArea(1.0, 1.0)).contains(AreaCode.HOA_CHAU);
		assertThat(service.findArea(11.0, 11.0)).contains(AreaCode.HOA_CHAU);
		assertThat(service.findArea(1.0, 4.0)).contains(AreaCode.HOA_PHUOC);
		assertThat(service.findArea(20.0, 20.0)).isEmpty();
	}

	@Test
	void rejectsOverlappingPolygonsInBoundaryGeoJson() {
		String overlappingGeoJson = """
			{
			  "type": "FeatureCollection",
			  "features": [
			    {"type":"Feature","properties":{"areaCode":"HOA_CHAU","name":"A"},"geometry":{"type":"Polygon","coordinates":[[[0,0],[2,0],[2,2],[0,2],[0,0]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_PHUOC","name":"B"},"geometry":{"type":"Polygon","coordinates":[[[1,1],[3,1],[3,3],[1,3],[1,1]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_XUAN","name":"C"},"geometry":{"type":"Polygon","coordinates":[[[4,4],[5,4],[5,5],[4,5],[4,4]]]}}
			  ]
			}
			""";
		assertThatThrownBy(() -> new BoundaryService(
			jsonMapper,
			new ByteArrayInputStream(overlappingGeoJson.getBytes(StandardCharsets.UTF_8))
		)).isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("Overlapping boundary polygons");
	}

	@Test
	void rejectsEmptyMultiPolygonAndMalformedCoordinatesWithIllegalStateException() {
		String emptyMultiPolygon = """
			{
			  "type": "FeatureCollection",
			  "features": [
			    {"type":"Feature","properties":{"areaCode":"HOA_CHAU","name":"A"},"geometry":{"type":"MultiPolygon","coordinates":[]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_PHUOC","name":"B"},"geometry":{"type":"Polygon","coordinates":[[[3,0],[5,0],[5,2],[3,2],[3,0]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_XUAN","name":"C"},"geometry":{"type":"Polygon","coordinates":[[[6,0],[8,0],[8,2],[6,2],[6,0]]]}}
			  ]
			}
			""";
		assertThatThrownBy(() -> new BoundaryService(
			jsonMapper,
			new ByteArrayInputStream(emptyMultiPolygon.getBytes(StandardCharsets.UTF_8))
		)).isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("MultiPolygon must contain at least one polygon");

		String malformedCoord = """
			{
			  "type": "FeatureCollection",
			  "features": [
			    {"type":"Feature","properties":{"areaCode":"HOA_CHAU","name":"A"},"geometry":{"type":"Polygon","coordinates":[[[0],[2,0],[2,2],[0,2],[0,0]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_PHUOC","name":"B"},"geometry":{"type":"Polygon","coordinates":[[[3,0],[5,0],[5,2],[3,2],[3,0]]]}},
			    {"type":"Feature","properties":{"areaCode":"HOA_XUAN","name":"C"},"geometry":{"type":"Polygon","coordinates":[[[6,0],[8,0],[8,2],[6,2],[6,0]]]}}
			  ]
			}
			""";
		assertThatThrownBy(() -> new BoundaryService(
			jsonMapper,
			new ByteArrayInputStream(malformedCoord.getBytes(StandardCharsets.UTF_8))
		)).isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("numeric [lng, lat]");
	}
}
