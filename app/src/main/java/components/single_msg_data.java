package components;

/**
 * Created by Injarapu on 28/1/2018.
 */

public class single_msg_data {
    String phone,msg,time,Lat,Lon;
    boolean isme;

    public boolean isIsme() {
        return isme;
    }

    public void setIsme(boolean isme) {
        this.isme = isme;
    }

    public single_msg_data(String phone, String msg, String time, String lat, String lon) {
        this.phone = phone;
        this.msg = msg;
        this.time = time;
        Lat = lat;
        Lon = lon;
    }

    public String getLat() {
        return Lat;
    }

    public void setLat(String lat) {
        Lat = lat;
    }

    public String getLon() {
        return Lon;
    }

    public void setLon(String lon) {
        Lon = lon;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
