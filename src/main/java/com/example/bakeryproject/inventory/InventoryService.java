package com.example.bakeryproject.inventory;

import com.example.bakeryproject.product.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class InventoryService {
    private final CakeService cakeService; private final SavouryService savouryService; private final SweetService sweetService;
    public InventoryService(CakeService cakeService,SavouryService savouryService,SweetService sweetService){this.cakeService=cakeService;this.savouryService=savouryService;this.sweetService=sweetService;}
    public boolean hasStock(String itemName,int qty){ return getStock(itemName)>=qty; }
    public int getStock(String itemName){ Cake c=cakeService.findCakeByName(itemName); if(c!=null)return c.getQuantity(); Savoury s=savouryService.findSavouryByName(itemName); if(s!=null)return s.getQuantity(); Sweet sw=sweetService.findSweetByName(itemName); if(sw!=null)return sw.getQuantity(); return 0; }
    public void reduceStock(String itemName,int qty){ Cake c=cakeService.findCakeByName(itemName); if(c!=null){c.setQuantity(Math.max(0,c.getQuantity()-qty));cakeService.updateCake(c);return;} Savoury s=savouryService.findSavouryByName(itemName); if(s!=null){s.setQuantity(Math.max(0,s.getQuantity()-qty));savouryService.updateSavoury(s);return;} Sweet sw=sweetService.findSweetByName(itemName); if(sw!=null){sw.setQuantity(Math.max(0,sw.getQuantity()-qty));sweetService.updateSweet(sw);} }
    public List<String> getLowStockAlerts(){ List<String>alerts=new ArrayList<>(); for(Cake c:cakeService.getAllCakes()) if(c.getQuantity()<5) alerts.add("Cake: "+c.getCakeName()+" has only "+c.getQuantity()+" left"); for(Savoury s:savouryService.getAllSavouries()) if(s.getQuantity()<5) alerts.add("Savoury: "+s.getSavouryName()+" has only "+s.getQuantity()+" left"); for(Sweet sw:sweetService.getAllSweets()) if(sw.getQuantity()<5) alerts.add("Sweet: "+sw.getSweetName()+" has only "+sw.getQuantity()+" left"); return alerts; }
    public int getLowStockCount(){ return getLowStockAlerts().size(); }
    public int getOutOfStockCount(){ int count=0; for(Cake c:cakeService.getAllCakes()) if(c.getQuantity()<=0) count++; for(Savoury s:savouryService.getAllSavouries()) if(s.getQuantity()<=0) count++; for(Sweet sw:sweetService.getAllSweets()) if(sw.getQuantity()<=0) count++; return count; }
}
