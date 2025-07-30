package moredev.agv.agvinfo.web.constant;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @Description:
 * @author: JC
 * @date: 2023/6/8 15:32
 */
public class AGVDocDispatchConstant {

    // A类物料
    public final static String A = "1";
    public final static String A_Str = "A类物料";
    // B类物料
    public final static String B = "2";
    public final static String B_Str = "B类物料";
    // F类物料
    public final static String F = "3";
    public final static String F_Str = "F类物料";
    // Z类物料
    public final static String Z = "4";
    public final static String Z_Str = "Z类物料";

    private static volatile HashMap<String, String> map = null;
    public static String convertStrToNum(String createTypeStr){
        return getMap().get(createTypeStr);
    }

    public static HashMap<String, String> getMap(){
        if(map == null){
            synchronized (AGVDocDispatchConstant.class){
                if(map == null){
                    map = new HashMap<>();
                    map.put(A_Str, A);
                    map.put(B_Str, B);
                    map.put(F_Str, F);
                    map.put(Z_Str, Z);
                    return map;
                }
            }
        }
        return map;
    }
}
