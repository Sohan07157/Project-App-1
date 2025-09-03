package components;

/**
 * Created by Injarapu on 14/2/2018.
 */

public class mydemo {
    String phone,msg,Lat,Lon;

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

    public mydemo(String phone, String msg, String lat, String lon) {
        this.phone = phone;
        this.msg = msg;
        Lat = lat;
        Lon = lon;
    }

    public mydemo(){

    }
}
