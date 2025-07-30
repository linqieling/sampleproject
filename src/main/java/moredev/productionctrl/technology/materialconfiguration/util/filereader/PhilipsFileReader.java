package moredev.productionctrl.technology.materialconfiguration.util.filereader;

import com.more.fw.common.tools.StrKit;

/*
 * @File philipsFileReader.java
 * @Package moredev.productionctrl.technology.materialconfiguration.util.filereader
 * @Copyinght Copyright (c) 2017
 * @Company morelean
 * @author msad013
 * @date 2017-7-17 下午2:01:54
 * @version V1.0
 */
public class PhilipsFileReader extends FileRead
{
    @Override
    public void setData(String indata)
    {
        m_Data = indata;
        if (m_Data.indexOf("\r\n") == -1 && m_Data.indexOf("\n") > -1)
        {
            m_Data = m_Data.replace("\n", "\r\n");
        }
    }

    public String readSection(String begin, String end)
    {
        int starIndex = m_Data.indexOf(begin);
        if (starIndex == -1)
        {
            return StrKit.EMPTY;
        }
        starIndex += begin.length();
        return m_Data.substring(starIndex);
    }
}
