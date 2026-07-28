package com.example.bakeryproject.notification;

public class Notification {
    private String notificationId, customerName, orderId, message, dateTime, status;
    public Notification() {}
    public Notification(String notificationId, String customerName, String orderId, String message, String dateTime, String status){this.notificationId=notificationId;this.customerName=customerName;this.orderId=orderId;this.message=message;this.dateTime=dateTime;this.status=status;}
    public String toFileString(){return clean(notificationId)+","+clean(customerName)+","+clean(orderId)+","+clean(message)+","+clean(dateTime)+","+clean(status);} 
    public static Notification fromFileString(String line){String[]d=line.split(",",-1);return new Notification(d.length>0?d[0]:"",d.length>1?d[1]:"",d.length>2?d[2]:"",d.length>3?d[3]:"",d.length>4?d[4]:"",d.length>5?d[5]:"Unread");}
    private static String clean(String v){return v==null?"":v.replace(","," ").replace("\n"," ").replace("\r"," ").trim();}
    public String getNotificationId(){return notificationId;} public void setNotificationId(String notificationId){this.notificationId=notificationId;}
    public String getCustomerName(){return customerName;} public void setCustomerName(String customerName){this.customerName=customerName;}
    public String getOrderId(){return orderId;} public void setOrderId(String orderId){this.orderId=orderId;}
    public String getMessage(){return message;} public void setMessage(String message){this.message=message;}
    public String getDateTime(){return dateTime;} public void setDateTime(String dateTime){this.dateTime=dateTime;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
