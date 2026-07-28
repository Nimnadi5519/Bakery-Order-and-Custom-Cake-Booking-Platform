package com.example.bakeryproject.driver;

public class Driver {
    private String driverId;
    private String name;
    private String phone;
    private String vehicleNumber;
    private String username;
    private String password;
    private String status;

    public Driver() {}
    public Driver(String driverId, String name, String phone, String vehicleNumber, String username, String password, String status) {
        this.driverId = driverId; this.name = name; this.phone = phone; this.vehicleNumber = vehicleNumber; this.username = username; this.password = password; this.status = status;
    }
    public String toFileString() { return clean(driverId)+","+clean(name)+","+clean(phone)+","+clean(vehicleNumber)+","+clean(username)+","+clean(password)+","+clean(status); }
    public static Driver fromFileString(String line) {
        String[] d=line.split(",",-1);
        return new Driver(d.length>0?d[0]:"", d.length>1?d[1]:"", d.length>2?d[2]:"", d.length>3?d[3]:"", d.length>4?d[4]:"", d.length>5?d[5]:"", d.length>6?d[6]:"Active");
    }
    private static String clean(String v){return v==null?"":v.replace(","," ").replace("\n"," ").replace("\r"," ").trim();}
    public String getDriverId(){return driverId;} public void setDriverId(String driverId){this.driverId=driverId;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public String getVehicleNumber(){return vehicleNumber;} public void setVehicleNumber(String vehicleNumber){this.vehicleNumber=vehicleNumber;}
    public String getUsername(){return username;} public void setUsername(String username){this.username=username;}
    public String getPassword(){return password;} public void setPassword(String password){this.password=password;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
