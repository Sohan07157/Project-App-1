package components;


import java.io.Serializable;

public class ContactClass implements Serializable{
    private String name,phone;
    private boolean selected;

    private String crtPhone;
    private String dbName;

    public String getCrtPhone() {
        return crtPhone;
    }

    public void setCrtPhone(String crtPhone) {
        this.crtPhone = crtPhone;
    }

    public String getDbName() {
        return dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    public ContactClass(String name, String phone) {
        this.name = name;
        this.phone = phone;
        selected=false;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
