package moredev.productionctrl.technology.materialconfiguration.util.filereader;

import moredev.productionctrl.technology.materialconfiguration.util.file.fuji.FUJIMachine;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Title FUJI
 * @description
 * @ClassName FujiFileReader
 * @author liuzq
 * @version 1.0 developer 2018-1-17 created
 * @see FujiFileReader
 * @since 2018-1-17
 * @Copyright: Copyright (c) 2018
 * @Company: morelean
 */
public class FujiFileReader {

    Pattern regFeeder = Pattern.compile("([a-z,A-Z,0-9,_|-]*?)_(Feeder)ReportUnit_[T|B].xml<\\?xml version=\"1.0\" encoding="
            + "\"UTF-8\"" + "\\?>");

    Pattern regUnit = Pattern.compile("([a-z,A-Z,0-9,_|-]*?)_(Part)ReportUnit_[T|B].xml<\\?xml version="
            + "\"1.0\" encoding=" + "\"UTF-8\"" + "\\?>");

    Pattern regTimmer = Pattern.compile("([a-z,A-Z,0-9,_|-]*?)_TimingReport(Header)_[T|B].xml<\\?xml version="
            + "\"1.0\" encoding=" + "\"UTF-8\"" + "\\?>");

    public List<FUJIMachine> Machines = new ArrayList<FUJIMachine>();

    BufferedReader tmpReader;

    public void loadFile(File file)
            throws FileNotFoundException
    {
        FileInputStream is = new FileInputStream(file);
        InputStreamReader isr = new InputStreamReader(is);
        tmpReader = new BufferedReader(isr);
        initFileName();
    }


    public void loadFile(InputStream file)
            throws FileNotFoundException
    {
        InputStreamReader isr = new InputStreamReader(file);
        tmpReader = new BufferedReader(isr);
        initFileName();
    }

    void initFileName()
    {
        Machines.clear();
        try
        {

            String tmpLine = null;
            Matcher tmpMatch = null;
            while ((tmpLine = tmpReader.readLine()) != null)
            {
                // cs
                /*
                 * if(tmpLine.indexOf("FeederReportUnit_T")!=-1){ int i=0; }
                 */
                tmpMatch = regFeeder.matcher(tmpLine);
                if (tmpReadXmlBlock(tmpMatch))
                {
                    continue;
                }

                tmpMatch = regUnit.matcher(tmpLine);
                if (tmpReadXmlBlock(tmpMatch))
                {
                    continue;
                }

                tmpMatch = regTimmer.matcher(tmpLine);
                if (tmpReadXmlBlock(tmpMatch))
                {
                    continue;
                }
            }

        }
        catch (IOException e)
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }
    private boolean tmpReadXmlBlock(Matcher match)
            throws IOException
    {
        if (match.find())
        {
            String tmpMachineName = match.group(1);
            String tmpFileName = match.group(2);
            tmpReader.readLine();
            String tmpFileValue = "<?xml version=\"1.0\" encoding=\"gb2312\"?>" + tmpReader.readLine();
            addMachineNode(tmpMachineName, tmpFileName, tmpFileValue);
            return true;
        }
        return false;
    }

    private void addMachineNode(String tmpMachineName, String tmpFileName, String tmpFileValue)
    {
        if (existsMachine(tmpMachineName))
        {
            for (FUJIMachine fujiMachine : Machines)
            {
                if (fujiMachine.getMachineName().equals(tmpMachineName))
                {
                    fujiMachine.getMapFiles().put(tmpFileName, tmpFileValue);
                }
            }
        }
        else
        {
            FUJIMachine e = new FUJIMachine();
            e.setMachineName(tmpMachineName);
            Map<String, String> tmpFiles = new HashMap<String, String>();
            tmpFiles.put(tmpFileName, tmpFileValue);
            e.setMapFiles(tmpFiles);
            Machines.add(e);
        }
    }

    private boolean existsMachine(String tmpMachineName)
    {
        for (FUJIMachine fujiMachine : Machines)
        {
            if (fujiMachine.getMachineName().equals(tmpMachineName))
            {
                return true;
            }
        }
        return false;
    }
}
