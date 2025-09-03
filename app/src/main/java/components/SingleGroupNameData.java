package components;

import com.example.injarapu.projectapp1.ChatListActivity;

import java.io.Serializable;

/**
 * Created by Injarapu on 16/4/2018.
 */

public class SingleGroupNameData implements Serializable {
    private String groupName,lastTime;
    private String groupid;
    private boolean status;
    private String InactiveStatusTime;
    private int count=-1;

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        if(this.count==0){

        }else {
            ChatListActivity.totalnewMsgs-=this.count;
        }
        this.count = count;
    }
    public void IncrementCount(){
        this.count++;
    }

    public String getGroupid() {
        return groupid;
    }

    public void setGroupid(String groupid) {
        this.groupid = groupid;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getInactiveStatusTime() {
        return InactiveStatusTime;
    }

    public void setInactiveStatusTime(String inactiveStatusTime) {
        InactiveStatusTime = inactiveStatusTime;
    }

    public SingleGroupNameData(String groupName, String lastTime, String groupid, boolean status) {
        this.groupName = groupName;
        this.lastTime = lastTime;
        this.groupid = groupid;
        this.status = status;
        count=0;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {

        this.groupName = groupName;
    }

    public String getLastTime() {
        return lastTime;
    }

    public void setLastTime(String lastTime) {
        this.lastTime = lastTime;
    }


















    private String memPhone,memName;
    private boolean isAdmin,isYou=false;
    String memTime;

    public SingleGroupNameData(String memPhone, String memName, boolean isAdmin) {
        this.memPhone = memPhone;
        this.memName = memName;
        this.isAdmin = isAdmin;
    }

    public boolean isYou() {
        return isYou;
    }

    public void setYou(boolean you) {
        isYou = you;
    }

    public String getMemPhone() {
        return memPhone;
    }

    public void setMemPhone(String memPhone) {
        this.memPhone = memPhone;
    }

    public String getMemName() {
        return memName;
    }

    public void setMemName(String memName) {
        this.memName = memName;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public String getMemTime() {
        return memTime;
    }

    public void setMemTime(String memTime) {
        this.memTime = memTime;
    }
}
