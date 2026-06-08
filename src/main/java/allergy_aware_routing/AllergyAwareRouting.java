package allergy_aware_routing;
import java.util.List;

import org.locationtech.spatial4j.shape.Point;

public interface AllergyAwareRouting {
  void addAvoidedGenus(String genus);
  void removeAvoidedGenus(String genus);
  void setAvoidanceRadius(double radius);
  void setPenaltyMultiplier(double multiplier);
  void addTree(TreeRecord tree);
  double adjustedWeight(Point from, Point to, double baseWeight);
  double exposureScore(List<Point> route);
  boolean avoidsGenus(String genus);
}
