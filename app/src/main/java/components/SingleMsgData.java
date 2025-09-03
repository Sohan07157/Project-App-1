package components;

import java.io.Serializable;

/**
 * Created by Injarapu on 17/4/2018.
 */

public class SingleMsgData implements Serializable {
    String phone,msg,time,Lat,Lon;
    int isme;

    String action;

    public SingleMsgData(String phone, String msg, String time, String lat, String lon, String action) {
        this.phone = phone;
        this.msg = msg;
        this.time = time;
        Lat = lat;
        Lon = lon;
        this.action = action;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public int getIsme() {
        return isme;
    }

    public void setIsme(int isme) {
        this.isme = isme;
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
