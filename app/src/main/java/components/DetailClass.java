package components;

/**
 * Created by Injarapu on 26/1/2018.
 */

public class DetailClass {

    private String Phone,Name;

    public DetailClass(String phone, String name) {
        Phone = phone;
        Name = name;
    }

    public String getPhone() {
        return Phone;
    }

    public void setPhone(String phone) {
        Phone = phone;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }
}
