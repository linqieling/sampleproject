package moredev.productionctrl.technology.materialconfiguration.util.filereader;

import com.more.fw.common.tools.StrKit;

import java.io.*;

/**
 * @Title 文件读取
 * @description
 * @ClassName FileRead
 * @author msad013
 * @version 1.0 developer 2017-7-3 created
 * @see FileRead
 * @since 2017-7-3
 * @Copyright: Copyright (c) 2017
 * @Company: morelean
 */
public class FileRead {

    protected String m_Data;

    public void LoadFile(String filePath) {
        m_Data = readAllText(filePath);
    }

    public void LoadFile(File file) {
        m_Data = readAllText(file);
    }
    public void LoadFile(InputStream file) {
        m_Data = readAllText(file);
    }
    public void setData(String indata) {
        m_Data = indata;
    }

    /**
     *
     *
     * @param content
     * @param startStr
     * @param endStr
     * @return
     */
    public String cuteString(String content, String startStr, String endStr) {
        if (StrKit.isBlank(content)) {
            return "";
        }
        if (StrKit.isBlank(startStr) && StrKit.isBlank(endStr)) {
            return content;
        }

        int starIndex = 0;
        // int length = content.length();
        int k = 0;
        if (StrKit.isNotBlank(startStr)) {
            starIndex = content.indexOf(startStr);
            if (starIndex == -1) {
                return "";
            }
            starIndex += startStr.length();
        }

        if (StrKit.isNotBlank(endStr)) {
            String content1 = content.substring(starIndex);
            k = content1.indexOf(endStr);

        }
        try {

            return content.substring(starIndex, k + starIndex);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public String readSection(String section) {
        String begin = "[" + section + "]";
        String end = "[";
        return cuteString(m_Data, begin, end).trim();
    }

    /**
     * File 读取文件内容
     *
     * @param file
     * @return
     */
    public String readAllText(File file) {
        int len = 0;
        // 修改 需要使用 try..catch..finally 来正确关闭资源
        StringBuffer str = new StringBuffer("");
        FileInputStream is = null;
        InputStreamReader isr = null;
        BufferedReader in = null;
        try {
            // FileInputStream is = new FileInputStream(file);
            // InputStreamReader isr = new InputStreamReader(is);
            // BufferedReader in = new BufferedReader(isr);
            is = new FileInputStream(file);
            isr = new InputStreamReader(is);
            in = new BufferedReader(isr);

            String line = null;
            while ((line = in.readLine()) != null) {
                if (len != 0) // 处理换行符的问题
                {
                    str.append("\r\n" + line);
                } else {
                    str.append(line);
                }
                len++;

            }
            // in.close(); 在finallay里关闭资源
            // is.close();

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            try {
                in.close();
                is.close();
                isr.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        return str.toString();
    }

    /**
     * inputStreamReader+BufferedReader读取字符串 ， InputStreamReader类是从字节流到字符流的桥梁 按行读取
     *
     * @param filePath
     * @return
     */
    public String readAllText(String filePath) {
        int len = 0;
        StringBuffer str = new StringBuffer("");
        File file = new File(filePath);
        // 修改 需要使用 try..catch..finally 来正确关闭资源
        FileInputStream is = null;
        InputStreamReader isr = null;
        BufferedReader in = null;

        try {
            // FileInputStream is = new FileInputStream(file);
            // InputStreamReader isr = new InputStreamReader(is);
            // BufferedReader in = new BufferedReader(isr);
            is = new FileInputStream(file);
            isr = new InputStreamReader(is);
            in = new BufferedReader(isr);
            String line = null;
            while ((line = in.readLine()) != null) {

                if (len != 0) // 处理换行符的问题
                {
                    str.append("\r\n" + line);
                }

                else {
                    str.append(line);
                }
                len++;

            }

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            // 关闭资源
            try {
                in.close();
                is.close();
                isr.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        return str.toString();
    }
    /*
     * @description:
     * @param isr
     * @return: java.lang.String
     */
    public String readAllText(InputStream is) {
        int len = 0;
        StringBuffer str = new StringBuffer("");
        // 修改 需要使用 try..catch..finally 来正确关闭资源
        InputStreamReader isr = null;
        BufferedReader in = null;

        try {
            // FileInputStream is = new FileInputStream(file);
            // InputStreamReader isr = new InputStreamReader(is);
            // BufferedReader in = new BufferedReader(isr);
            isr = new InputStreamReader(is);
            in = new BufferedReader(isr);
            String line = null;
            while ((line = in.readLine()) != null) {

                if (len != 0) // 处理换行符的问题
                {
                    str.append("\r\n" + line);
                }

                else {
                    str.append(line);
                }
                len++;

            }

        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            // 关闭资源
            try {
                in.close();
                isr.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        return str.toString();
    }
}
