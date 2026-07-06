package com.example.bakeryproject.notification;

import com.example.bakeryproject.common.FileUtil;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class NotificationService {
    private final String FILE_PATH="src/main/resources/data/notifications.txt";
    public void addNotification(String customerName,String orderId,String message){ Notification n=new Notification(generateId(),customerName,orderId,message,LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),"Unread"); FileUtil.saveLine(FILE_PATH,n.toFileString()); }
    public List<Notification> getByCustomer(String customerName){ List<Notification> list=new ArrayList<>(); if(customerName==null)return list; for(String line:FileUtil.readLines(FILE_PATH)){ if(!line.trim().isEmpty()){ Notification n=Notification.fromFileString(line); if(customerName.equalsIgnoreCase(n.getCustomerName())) list.add(n); }} Collections.reverse(list); return list; }
    public List<Notification> getAll(){ List<Notification> list=new ArrayList<>(); for(String line:FileUtil.readLines(FILE_PATH)) if(!line.trim().isEmpty()) list.add(Notification.fromFileString(line)); Collections.reverse(list); return list; }
    private String generateId(){ return "NOT"+System.currentTimeMillis(); }
}
