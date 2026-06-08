package allergy_aware_routing;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.locationtech.spatial4j.shape.Point;

public class ListAllergyAwareRouting implements AllergyAwareRouting{
  private List<TreeRecord> trees;
  private Set<String> avoidedGenera;
  private double avoidanceRadius;
  private double penaltyMultiplier;

  public ListAllergyAwareRouting(List<TreeRecord> trees, Set<String> avoidedGenera,
    double avoidanceRadius,double penaltyMultiplier){
      this.trees = trees;
      this.avoidanceRadius = avoidanceRadius;
      this.avoidedGenera = avoidedGenera;
      this.penaltyMultiplier = penaltyMultiplier;
  }

  public ListAllergyAwareRouting(){
    this(new ArrayList<>(), new HashSet<>(), 0, 0);
  }

  public void addAvoidedGenus(String genus){
    avoidedGenera.add(normalized(genus));
  }

  public void removeAvoidedGenus(String genus){
    avoidedGenera.remove(normalized(genus));
  }

  public void setAvoidanceRadius(double radius){
    this.avoidanceRadius = radius;
  }

  public void setPenaltyMultiplier(double multiplier){
    this.penaltyMultiplier = multiplier;
  }

  public void addTree(TreeRecord tree){
    this.trees.add(tree);
  }

  public boolean avoidsGenus(String genus){
    return avoidedGenera.contains(normalized(genus));
  }

  public double adjustedWeight(Point from, Point to, double baseWeight){
    double penalty = 0;
    for(TreeRecord tree: trees){
      if (treeAffectsEdge(tree, from, to)){
        penalty += baseWeight * penaltyMultiplier;
      }
    }
    return baseWeight + penalty;
  }

  public double exposureScore(List<Point> route){
    double score = 0;
    for(int i = 0; i < route.size() - 1; i++){
      double baseWeight = distance(route.get(i),route.get(i + 1));
      score += adjustedWeight(route.get(i),route.get(i + 1),
      baseWeight) - baseWeight;
    }
    return score;
  }

  private boolean isInRange(TreeRecord tree, Point p){
    return distance(tree,p) <= avoidanceRadius;
  }

  private double distance(TreeRecord tree, Point p){
    double dLat = tree.getLatitude() - p.getLat();
    double dLon = tree.getLongitude() - p.getLon();
    return Math.sqrt(dLat * dLat + dLon * dLon);
  }
  private double distance(Point from, Point to){
    double dLat = from.getLat() - to.getLat();
    double dLon = from.getLon() - to.getLon();
    return Math.sqrt(dLat * dLat + dLon * dLon);
  }

  private boolean treeAffectsEdge(TreeRecord tree, Point from, Point to){
    return tree.isInService() && avoidsGenus(tree.getGenus()) &&
     (isInRange(tree, to) || isInRange(tree, from));
  }

  private String normalized(String e){
    return e.toLowerCase().trim();
  }
}
