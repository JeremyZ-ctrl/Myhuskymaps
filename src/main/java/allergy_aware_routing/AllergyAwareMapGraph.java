package allergy_aware_routing;

import org.locationtech.spatial4j.shape.Point;

import graphs.AStarGraph;
import graphs.MapGraph;
import graphs.Edge;
import graphs.shortestpaths.AStarSolver;
import java.util.ArrayList;
import java.util.List;

public class AllergyAwareMapGraph implements AStarGraph<Point>{
  private final MapGraph map;
  private final AllergyAwareRouting routing;

  public AllergyAwareMapGraph(MapGraph map, AllergyAwareRouting routing){
    this.map = map;
    this.routing = routing;
  }

  public List<Edge<Point>> neighbors(Point point){
    List<Edge<Point>> result = new ArrayList<>();
    List<Edge<Point>> neighbor = map.neighbors(point);
    for(Edge<Point> v: neighbor){
      double oldWeight = v.weight;
      double newWeight = routing.adjustedWeight(v.from, v.to, oldWeight);
      result.add(new Edge<Point>(v.from, v.to, newWeight));
    }
    return result;
  }

  public double estimatedDistance(Point start, Point end){
    return map.estimatedDistance(start, end);
  }

  public List<Point> shortestPath(Point start, Point goal){
    return new AStarSolver<>(this, map.closest(start), map.closest(goal)).solution();
  }
}
