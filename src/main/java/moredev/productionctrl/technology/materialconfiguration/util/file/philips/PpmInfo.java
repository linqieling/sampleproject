package moredev.productionctrl.technology.materialconfiguration.util.file.philips;

import java.util.ArrayList;
import java.util.List;

/*
 * @File PpmInfo.java
 * @Package moredev.productionctrl.technology.materialconfiguration.util.file.philips
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-9-13 下午2:04:33
 * @version V1.0
 */
public class PpmInfo {
    private String sectionNum;

    private String ppmPos;

    private List<String> feederPos;

    public PpmInfo()
    {
        feederPos = new ArrayList<String>();
    }

    public String getSectionNum()
    {
        return sectionNum;
    }

    public void setSectionNum(String sectionNum)
    {
        this.sectionNum = sectionNum;
    }

    public String getPpmPos()
    {
        return ppmPos;
    }

    public void setPpmPos(String ppmPos)
    {
        this.ppmPos = ppmPos;
    }

    public List<String> getFeederPos()
    {
        return feederPos;
    }

    public void setFeederPos(List<String> feederPos)
    {
        this.feederPos = feederPos;
    }
}
