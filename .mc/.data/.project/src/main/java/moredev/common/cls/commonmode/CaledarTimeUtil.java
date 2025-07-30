package moredev.common.cls.commonmode;

import java.util.HashMap;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

public class CaledarTimeUtil {
	
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	public static Map<String, Object> getWorkClass(String areaSn, String dateAuth) {

		//String proc = "P_C_GET_PERIOD_NEW";
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dateAuth);
		params.put("M_DATE", new java.sql.Timestamp(DateKit.currentTime().getTime()));
		params.put("M_WORK_STATIONID", "");
		params.put("M_WORK_STATIONSN", areaSn);
		params.put("M_LANG", "");
		Map<String, Object> result1 = daoSupport.executeProcedure("P_C_GET_PERIOD", params);
//		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
//	    inArgIndexValueMap.put(1, dateAuth);
//	    //inArgIndexValueMap.put(2,DateKit.currentTime());
//	    inArgIndexValueMap.put(2, "");
//	    inArgIndexValueMap.put(3, areaSn);
//	    inArgIndexValueMap.put(4, "");
//		
//	    Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
//	    outIndexTypeMap.put(5, Types.TIMESTAMP);
//	    outIndexTypeMap.put(6, Types.VARCHAR);
//	    outIndexTypeMap.put(7, Types.VARCHAR);
//	    outIndexTypeMap.put(8, Types.TIMESTAMP);
//	    outIndexTypeMap.put(9, Types.TIMESTAMP);
//	    outIndexTypeMap.put(10, Types.NUMERIC);
//	    outIndexTypeMap.put(11, Types.VARCHAR);
//	    Object[] result = daoSupport.executeProcedure(proc, inArgIndexValueMap, outIndexTypeMap);
//
		Map<String,Object> map =new HashMap<String, Object>();
//		if (result != null) {
//			map.put("M_WORK_DATE", result[0]);
//			map.put("M_GROUP", result[1]);
//			map.put("M_PERIOD", result[2]);
//			map.put("M_BEGIN_TIME", result[3]);
//			map.put("M_END_TIME", result[4]);
//			map.put("M_REST_TIME", result[5]);
//			map.put("RES", result[6]);
//			return map;
//		}
		if (result1 != null&&result1.size()>0) {
			return result1;
		}
		return map;
	}

}
