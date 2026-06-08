package allergy_aware_routing;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.locationtech.spatial4j.shape.Point;

import java.util.Map;

public class HashMapAllergyAwareRouting implements AllergyAwareRouting{
    private Map<String, List<TreeRecord>> treesByGenus;
    private Set<String> avoidedGenera;
    private double avoidanceRadius;
    private double penaltyMultiplier;

    public HashMapAllergyAwareRouting(Map<String, List<TreeRecord>> treesByGenus, Set<String> avoidedGenera,double avoidanceRadius,double penaltyMultiplier){
        this.treesByGenus = treesByGenus;
        this.avoidedGenera = avoidedGenera;
        this.avoidanceRadius = avoidanceRadius;
        this.penaltyMultiplier = penaltyMultiplier;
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
        String genus = tree.getGenus();
        if(!treesByGenus.keySet().contains(normalized(genus))){
            treesByGenus.put(normalized(genus), new ArrayList<>());
        }
        List<TreeRecord> temp = treesByGenus.get(genus);
        temp.add(tree);
        treesByGenus.put(genus, temp);
    }

    public double adjustedWeight(Point from, Point to, double baseWeight){
        double penalty = 0;
        for(String genus: avoidedGenera){
            for(TreeRecord tree : treesByGenus.getOrDefault(genus, List.of())){
                if(treeAffectsEdge(tree, from, to)){
                    penalty += baseWeight * penaltyMultiplier;
                }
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
    public boolean avoidsGenus(String genus){
        return avoidedGenera.contains(normalized(genus));
    }

    private String normalized(String e){
        return e.toLowerCase().trim();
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
        return tree.isInService() && (isInRange(tree, to) || isInRange(tree, from));
    }
}
