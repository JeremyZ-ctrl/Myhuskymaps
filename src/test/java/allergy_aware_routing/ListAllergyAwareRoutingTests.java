package allergy_aware_routing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.locationtech.spatial4j.context.SpatialContext;
import org.locationtech.spatial4j.shape.Point;
import org.locationtech.spatial4j.shape.ShapeFactory;

public class ListAllergyAwareRoutingTests {
  private final ShapeFactory factory = SpatialContext.GEO.getShapeFactory();
  private TreeRecord activeAcer() {
      return new TreeRecord(
          174228162,
          47.6022482367366,
          -122.290952743907,
          "Acer",
          "INSVC"
      );
  }

  private TreeRecord removedAcer() {
      return new TreeRecord(
          174228158,
          47.7082043183061,
          -122.356968344587,
          "Acer",
          "REMOVED"
      );
  }

  private TreeRecord activeTilia() {
      return new TreeRecord(
          174228156,
          47.613336644215,
          -122.336424769249,
          "Tilia",
          "INSVC"
      );
  }
  private Point activeAcerPoint() {
      return factory.pointLatLon(47.6022482367366, -122.290952743907);
  }

  private Point nearActiveAcerPoint() {
      return factory.pointLatLon(47.6023, -122.2910);
  }

  private Point farPoint() {
      return factory.pointLatLon(0, 0);
  }
  @Test
  void adjustedWeightIncreasesNearMatchingTree() {
      Point from = factory.pointLatLon(0, 0);
      Point to = factory.pointLatLon(0, 1);

      ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
      routing.addTree(new TreeRecord(1, 0, 0, "Acer", "INSVC"));
      routing.addAvoidedGenus("acer");
      routing.setAvoidanceRadius(1.0);
      routing.setPenaltyMultiplier(2.0);

      assertEquals(30.0, routing.adjustedWeight(from, to, 10.0));
  }

  @Test
  void addAndRemoveAvoidedGenus(){
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addAvoidedGenus(" ACER ");
    assertTrue(routing.avoidsGenus("acer"));
    assertTrue(routing.avoidsGenus("ACER"));

    routing.removeAvoidedGenus("acer");
    assertFalse(routing.avoidsGenus("ACER"));
  }

  @Test
  void activeAcerIncreasesAdjustedWeight(){
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addTree(activeAcer());
    routing.addAvoidedGenus("Acer");
    routing.setAvoidanceRadius(0.01);
    routing.setPenaltyMultiplier(2.0);

    double actual = routing.adjustedWeight(activeAcerPoint(), nearActiveAcerPoint(), 10.0);

    assertEquals(30.0, actual, 1e-9);
  }

  @Test
  void removedAcerDoesNotIncreaseAdjustedWeight() {
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addTree(removedAcer());
    routing.addAvoidedGenus("Acer");
    routing.setAvoidanceRadius(0.01);
    routing.setPenaltyMultiplier(2.0);

    double actual = routing.adjustedWeight(
        factory.pointLatLon(47.7082043183061, -122.356968344587),
        factory.pointLatLon(47.7083, -122.3570),
        10.0
    );

    assertEquals(10.0, actual, 1e-9);
  }

  @Test
  void tiliaDoesNotIncreaseWeightWhenAvoidingAcer() {
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addTree(activeTilia());
    routing.addAvoidedGenus("Acer");
    routing.setAvoidanceRadius(0.01);
    routing.setPenaltyMultiplier(2.0);

    double actual = routing.adjustedWeight(
        factory.pointLatLon(47.613336644215, -122.336424769249),
        factory.pointLatLon(47.6134, -122.3365),
        10.0
    );

    assertEquals(10.0, actual, 1e-9);
  }

  @Test
  void farAcerDoesNotIncreaseAdjustedWeight() {
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addTree(activeAcer());
    routing.addAvoidedGenus("Acer");
    routing.setAvoidanceRadius(0.001);
    routing.setPenaltyMultiplier(2.0);

    double actual = routing.adjustedWeight(farPoint(), factory.pointLatLon(0, 1), 10.0);

    assertEquals(10.0, actual, 1e-9);
  }

  @Test
  void removeAvoidedGenusRemovesPenalty() {
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addTree(activeAcer());
    routing.addAvoidedGenus("Acer");
    routing.removeAvoidedGenus("Acer");
    routing.setAvoidanceRadius(0.01);
    routing.setPenaltyMultiplier(2.0);

    double actual = routing.adjustedWeight(activeAcerPoint(), nearActiveAcerPoint(), 10.0);

    assertEquals(10.0, actual, 1e-9);
  }

  @Test
  void emptyAndSinglePointRoutesHaveZeroExposure() {
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();

    assertEquals(0.0, routing.exposureScore(List.of()), 1e-9);
    assertEquals(0.0, routing.exposureScore(List.of(activeAcerPoint())), 1e-9);
  }

  @Test
  void exposureScoreReturnsOnlyPenalty() {
    ListAllergyAwareRouting routing = new ListAllergyAwareRouting();
    routing.addTree(activeAcer());
    routing.addAvoidedGenus("Acer");
    routing.setAvoidanceRadius(0.01);
    routing.setPenaltyMultiplier(2.0);

    Point from = activeAcerPoint();
    Point to = nearActiveAcerPoint();

    double dLat = from.getLat() - to.getLat();
    double dLon = from.getLon() - to.getLon();
    double baseDistance = Math.sqrt(dLat * dLat + dLon * dLon);
    double expectedPenalty = baseDistance * 2.0;

    double actual = routing.exposureScore(List.of(from, to));

    assertEquals(expectedPenalty, actual, 1e-9);
  }
}
