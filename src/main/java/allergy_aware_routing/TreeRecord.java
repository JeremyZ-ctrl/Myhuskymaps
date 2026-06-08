package allergy_aware_routing;

public class TreeRecord {
  private final long id;
  private final double latitude;
  private final double longitude;
  private final String genus;
  private final String status;

  public TreeRecord(long id, double latitude, double longitude, String genus, String status){
    this.id = id;
    this.latitude = latitude;
    this.longitude = longitude;
    this.genus = normalized(genus);
    this.status = normalized(status);
  }

  public long getId(){
    return id;
  }

  public double getLatitude(){
    return latitude;
  }

  public double getLongitude(){
    return longitude;
  }

  public String getGenus(){
    return genus;
  }

  public boolean isInService() {
    return "insvc".equals(status);
  }

  private String normalized(String e){
    return e.toLowerCase().trim();
  }
}
