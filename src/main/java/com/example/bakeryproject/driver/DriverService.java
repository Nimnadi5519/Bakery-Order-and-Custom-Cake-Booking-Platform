package com.example.bakeryproject.driver;

import com.example.bakeryproject.common.FileUtil;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DriverService {
    private final String FILE_PATH = "src/main/resources/data/drivers.txt";
    public void addDriver(Driver driver){ if(driver.getDriverId()==null || driver.getDriverId().trim().isEmpty()) driver.setDriverId(generateDriverId()); if(driver.getStatus()==null || driver.getStatus().trim().isEmpty()) driver.setStatus("Active"); FileUtil.saveLine(FILE_PATH, driver.toFileString()); }
    public List<Driver> getAllDrivers(){ List<Driver> drivers=new ArrayList<>(); for(String line: FileUtil.readLines(FILE_PATH)){ if(!line.trim().isEmpty()) drivers.add(Driver.fromFileString(line)); } return drivers; }
    public Driver findById(String id){ for(Driver d:getAllDrivers()) if(d.getDriverId().equals(id)) return d; return null; }
    public Driver login(String username,String password){ for(Driver d:getAllDrivers()) if(d.getUsername().equals(username)&&d.getPassword().equals(password)&&"Active".equalsIgnoreCase(d.getStatus())) return d; return null; }
    public void updateDriver(Driver updated){ List<String> lines=new ArrayList<>(); for(Driver d:getAllDrivers()){ lines.add(d.getDriverId().equals(updated.getDriverId())?updated.toFileString():d.toFileString()); } FileUtil.overwriteFile(FILE_PATH,lines); }
    public void deleteDriver(String id){ List<String> lines=new ArrayList<>(); for(Driver d:getAllDrivers()) if(!d.getDriverId().equals(id)) lines.add(d.toFileString()); FileUtil.overwriteFile(FILE_PATH,lines); }
    private String generateDriverId(){ int next=1001; for(Driver d:getAllDrivers()){ if(d.getDriverId()!=null&&d.getDriverId().matches("DRV\\d+")){ int n=Integer.parseInt(d.getDriverId().substring(3)); if(n>=next) next=n+1; } } return "DRV"+next; }
}
