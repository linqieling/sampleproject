package moredev.productionctrl.technology.materialconfiguration.util.filereader;

import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.technology.materialconfiguration.util.datatable.CommPub;

/**
 * @ClassName: YamahaFileReader //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/3/21 16:09
 */
public class YamahaFileReader extends FileRead
{
    public String readString(String begin, String end, String key)
    {
        String sectionBody = readSection(begin, end);
        return readStringBySection(sectionBody, key);
    }

    public String readSection(String begin, String end)
    {
        return cuteString(m_Data, begin, end).trim();
    }

    public String readStringBySection(String sectionBody, String key)
    {
        sectionBody = CommPub.trimStart(sectionBody, " ");;
        if (StrKit.isNotEmpty(sectionBody))
        {
            String[] lines = sectionBody.split("\n");
            for (String item : lines)
            {
                if (StrKit.isNotEmpty(item.trim()) && item.indexOf("=") > -1)
                {
                    String[] NameValue = item.split("=");
                    if (NameValue[0].trim().equals(key))
                    {
                        return NameValue[1];
                    }
                }
            }
        }
        return StrKit.EMPTY;
    }

}

