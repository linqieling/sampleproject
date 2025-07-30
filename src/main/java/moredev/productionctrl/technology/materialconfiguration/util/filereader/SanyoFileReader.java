package moredev.productionctrl.technology.materialconfiguration.util.filereader;

/**
 * @ClassName: SanyoFileReader //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/3/21 16:04
 */
public class SanyoFileReader extends FileRead{
    @Override
    public String readSection(String section)
    {
        String begin = section;
        String end = ":";
        return cuteString(m_Data, begin, end).trim();
    }

}
