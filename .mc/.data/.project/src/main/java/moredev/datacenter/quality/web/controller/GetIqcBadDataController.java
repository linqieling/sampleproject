package moredev.datacenter.quality.web.controller;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.datacenter.quality.dao.GetIqcBadDataDao;
import moredev.datacenter.quality.dao.GetIqcBadSampleRateDataDao;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年3月3日 下午2:06:53
 * @description IQC样本不良率、IQC样本不良数据分析
 */
@RestController
@RequestMapping("/webmvc/api/datacenter/iqcbaddata")
public class GetIqcBadDataController {
	
	/**
	 * 
	 * @Title: getIqcBadDataAnalysis 
	 * @author cgc
	 * @date 2023年3月3日下午2:07:20
	 * @Description:IQC样本不良数据分析查询
	 */
	@PostMapping("/getIqcBadDataAnalysis")
	@ResponseBody
	public List<Map<String, Object>> getIqcBadDataAnalysis(@RequestBody Map map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemCodeIds = (String) map.get("itemCodeId");
		String supplierIds = (String) map.get("supplier");
		String itemGenres = (String) map.get("itemGenre");
		int offset=(Integer)map.get("offset");
		int limit=(Integer)map.get("limit");;
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}
		String dataAuth = (String) map.get("dataAuth");
		String userId = userPrincipal.getUserId();
		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}

		/*if (StrKit.isBlank(dataAuth)) {
			// 当前组织机构
			dataAuth = userPrincipal.getDataAuth();
		}*/
		Pager pager = Pager.byPage(offset,limit);
		 List<Map<String, Object>> iqcBadDataAnalysis = GetIqcBadDataDao.getIqcBadDataAnalysis(itemCodeIds, supplierIds, itemGenres,
				 beginDate, endDate, dataAuth,userId,pager);
		iqcBadDataAnalysis = ServiceFacade.getDaoSupport().convertMapKey(iqcBadDataAnalysis, MapKeyCaseType.UPPER);


		return iqcBadDataAnalysis;
	}
	
	/**
	 * 
	 * @Title: getIqcBadSampleRateData 
	 * @author cgc
	 * @date 2023年3月1日上午10:40:03
	 * @Description:  获取IQC样本不良率报表数据
	 */
	@PostMapping("/getIqcBadSampleRateData")
	@ResponseBody
	public List<Map<String, Object>> getIqcBadSampleRateData(@RequestBody Map map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemCodeIds = (String) map.get("itemCodeId");
		String supplierIds = (String) map.get("supplier");
		String itemGenres = (String) map.get("itemGenre");
		String dateType = (String) map.get("dateType");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String beginDate = "";
		String endDate = "";
		if(!map.get("startTime").equals("")&& !map.get("endTime").equals("")) {
			beginDate = sdf.format(map.get("startTime"));
			endDate = sdf.format(map.get("endTime"));
		}
		String targetPassRate = (String) map.get("targetPassRate");
		String dataAuth = (String) map.get("dataAuth");
		String dataName = getDataAuthNameById(dataAuth);
		String userId = userPrincipal.getUserId();
		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}

		/*if (StrKit.isBlank(dataAuth)) {
			// 当前组织机构
			dataAuth = userPrincipal.getDataAuth();
		}*/

		 List<Map<String, Object>> iqcBadSampleRateData = GetIqcBadSampleRateDataDao.getIqcBadSampleRateData(itemCodeIds, supplierIds, itemGenres,
				dateType, beginDate, endDate, dataAuth,userId,targetPassRate);
		 
		 for (Map<String, Object> data : iqcBadSampleRateData) {
			    data.put("DATA_AUTH", dataName); // 将value替换为你要设置的值
			}

		return iqcBadSampleRateData;
	}
	
	public String getDataAuthNameById(String id) {
		String sql = "SELECT NAME FROM SY_DEPT WHERE ID = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {id});
		Map<String, Object> convertMapKey = MapKit.convertMapKey(queryForMap, MapKeyCaseEnum.UPPER);
		return (String)convertMapKey.get("NAME");
	}

}
