package moredev.productionctrl.technology.materialconfiguration.util.file.philips;

/*
 * @File PpmActionInfo.java
 * @Package moredev.productionctrl.technology.materialconfiguration.util.file.philips
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-9-13 上午11:14:29
 * @version V1.0
 */
public class PpmActionInfo {
    private String ppmPos;

    public String FeederPos;

    public String Lane;

    public String ElRef;

    public String getPpmPos()
    {
        return ppmPos;
    }

    public void setPpmPos(String ppmPos)
    {
        this.ppmPos = ppmPos;
    }

    public String getFeederPos()
    {
        return FeederPos;
    }

    public void setFeederPos(String feederPos)
    {
        FeederPos = feederPos;
    }

    public String getLane()
    {
        return Lane;
    }

    public void setLane(String lane)
    {
        Lane = lane;
    }

    public String getElRef()
    {
        return ElRef;
    }

    public void setElRef(String elRef)
    {
        ElRef = elRef;
    }


}
