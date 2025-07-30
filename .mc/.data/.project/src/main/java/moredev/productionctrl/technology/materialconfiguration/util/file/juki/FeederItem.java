package moredev.productionctrl.technology.materialconfiguration.util.file.juki;

/*
 * @File FeederItem.java
 * @Package moredev.productionctrl.technology.materialconfiguration.util.file.juki
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-8-29 下午2:17:58
 * @version V1.0
 */
public class FeederItem {
    private String componentName;

    private String location;

    private String type;

    private int stationNo;

    private String table;

    public String getComponentName()
    {
        return componentName;
    }

    public void setComponentName(String componentName)
    {
        this.componentName = componentName;
    }

    public String getLocation()
    {
        return location;
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public int getStationNo()
    {
        return stationNo;
    }

    public void setStationNo(int stationNo)
    {
        this.stationNo = stationNo;
    }

    public String getTable()
    {
        return table;
    }

    public void setTable(String table)
    {
        this.table = table;
    }

    public FeederItem(){

    }


    public FeederItem(String componentName, String location, String type, int stationNo, String table)
    {
        this.componentName = componentName;
        this.location = location;
        this.type = type;
        this.stationNo = stationNo;
        this.table = table;

    }

}
