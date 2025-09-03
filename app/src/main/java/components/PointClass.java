package components;

/**
 * Created by Injarapu on 15/2/2018.
 */

public class PointClass {
    private String latitude;
    private String longitude;
    private String pointTime;
    private String speed;

    public PointClass(String latitude, String longitude, String pointTime, String speed) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.pointTime = pointTime;
        this.speed = speed;
    }


    public PointClass(){

    }



    public String getlatitude() {
        return latitude;
    }

    public String getlongitude() {
        return longitude;
    }

    public String getpointTime() {
        return pointTime;
    }

    public String getSpeed() {
        return speed;
    }
}
