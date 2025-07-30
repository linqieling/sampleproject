package moredev.datacenter.quality.web.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.datacenter.quality.dao.IQCReportDao;
import moredev.datacenter.quality.dao.InspectInfoDao;
import moredev.datacenter.quality.model.vo.InspectInfoPassRateReport;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2023年3月3日 下午2:03:09
 * @description IQC检验合格率Controller
 */
@RestController
@RequestMapping("/webmvc/api/datacenter/iqcpassrate")
public class GetIqcPassRateController {
	
	/**
	 * 
	 * @Title: getIqcPassRate 
	 * @author cgc
	 * @date 2023年3月3日下午2:04:19
	 * @Description: IQC检验合格率 查询
	 */
	@PostMapping("/getIqcPassRate")
	@ResponseBody
	public List<InspectInfoPassRateReport> getIqcPassRate(@RequestBody Map map) {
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

		if(StrKit.isBlank(beginDate) || StrKit.isBlank(endDate)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选时间错误", "default_module"));
		}

		if (StrKit.isBlank(dataAuth)) {
			// 当前组织机构
			dataAuth = userPrincipal.getDataAuth();
		}

		List<InspectInfoPassRateReport> srcList = IQCReportDao.getIqcPassRate(itemCodeIds, supplierIds, itemGenres,
				dateType, beginDate, endDate, dataAuth);

		// 数据重组
		List<InspectInfoPassRateReport> newDataList = gourbyDateType(srcList, DateKit.parse(beginDate),
				DateKit.parse(endDate), dateType, dataAuth);

		// 合格率计算
		for (int i = 0; i < newDataList.size(); i++) {
			InspectInfoPassRateReport data = newDataList.get(i);
			// 目标合格率
			data.setTargetPassRate(targetPassRate);
			// 合格率计算
			// 检验批次
			BigDecimal totalCount = data.getTotalCount();
			// 允许批次
			BigDecimal acceptCount = data.getAcceptCount();
			// 让步批次
			BigDecimal concessionCount = data.getConcessionCount();
			if (totalCount.compareTo(NumberKit.toBigDecimal(0)) > 0) {
				// 让步接收配置
				List<SysParameterIni> setList = DBUtil.getParameterList("QM009", dataAuth);
				if (setList.size() > 0 && "1".equals(setList.get(0).getVrValue())) {
					data.setPassRate(acceptCount.add(concessionCount).multiply(new BigDecimal(100)).divide(totalCount,
							2, BigDecimal.ROUND_HALF_UP) + "");
				} else {

					data.setPassRate(
							acceptCount.multiply(new BigDecimal(100)).divide(totalCount, 2, BigDecimal.ROUND_HALF_UP)
									+ "");
				}
			} else {
				data.setPassRate("0");
			}
		}
		return newDataList;
	}
	
	   /**
     * 
     * @MethodName: gourbyDateType
     * @Description: 数据按时间分组
     * @author wangxiang
     * @param srcList
     * @param beginDate
     * @param endDate
	 * @param dataAuth 
     * @param DateType
     * @return List<InspectInfoPassRateReport>
     * @date 2023-02-09 14:17:04
     */
    private List<InspectInfoPassRateReport> gourbyDateType(List<InspectInfoPassRateReport> srcList,Date beginDate, Date endDate,String dateType, String dataAuth){
    	List<InspectInfoPassRateReport> newDataList = new ArrayList<InspectInfoPassRateReport>();
    	String dataName = getDataAuthNameById(dataAuth);
    	
    	if("day".equals(dateType)) {
			//相差天数
			long betweenDay = DateKit.betweenDay(beginDate, endDate, true);
			for (int i = 0; i <= betweenDay; i++) {
				//yyyy-MM-dd  统计日期
				String statisDate = DateKit.format(DateKit.offsetDay(beginDate, i), "yyyy-MM-dd");
				InspectInfoPassRateReport data = new InspectInfoPassRateReport();
				data.setStatisDate(statisDate);
				//进行日期匹配
				boolean falt = false;
				for (int j = 0; j < srcList.size(); j++) {
					if(srcList.get(j).getStatisDate().equals(statisDate)) {
						data.setDataAuth(dataName);
						data.setTotalCount(srcList.get(j).getTotalCount());
						data.setConcessionCount(srcList.get(j).getConcessionCount());
						data.setPartCount(srcList.get(j).getPartCount());
						data.setRejectCount(srcList.get(j).getRejectCount());
						data.setAcceptCount(srcList.get(j).getAcceptCount());
						data.setPassRate(srcList.get(j).getPassRate());
						//日期匹配成功 标记
						falt = true;
					}
				}
				//没匹配上填空数据
				if(!falt) {
					data.setDataAuth(dataName);
					data.setTotalCount(NumberKit.toBigDecimal(0));
					data.setConcessionCount(NumberKit.toBigDecimal(0));
					data.setPartCount(NumberKit.toBigDecimal(0));
					data.setRejectCount(NumberKit.toBigDecimal(0));
					data.setAcceptCount(NumberKit.toBigDecimal(0));
				}
				
				newDataList.add(data);
			}
		}else if("week".equals(dateType)){
			////相差周数
			long betweenWeek = DateKit.betweenWeek(beginDate, endDate, true) ;
			for (int i = 0; i <=betweenWeek; i++) {
				//时间按周偏移
				Date beginDateTemp = DateKit.offsetWeek(beginDate, i);
				Date statisDateBegin= beginDateTemp;
				Date statisDateEnd;
				//最后一周
				if(i == betweenWeek) {
					statisDateEnd= endDate;
				}else {
					statisDateEnd = DateKit.offsetDay(beginDateTemp, 6);
				}
				//每周数据合并
				InspectInfoPassRateReport data = new InspectInfoPassRateReport();
				data.setDataAuth(dataName);
				data.setStatisDate(DateKit.format(statisDateBegin,"yyyy-MM-dd") + "~" + DateKit.format(statisDateEnd,"yyyy-MM-dd"));
				data.setTotalCount(NumberKit.toBigDecimal(0));
				data.setConcessionCount(NumberKit.toBigDecimal(0));
				data.setPartCount(NumberKit.toBigDecimal(0));
				data.setRejectCount(NumberKit.toBigDecimal(0));
				data.setAcceptCount(NumberKit.toBigDecimal(0));
				for (int j = 0; j < srcList.size(); j++) {
					//判断数据是否在统计区间
					if(DateKit.isIn(DateKit.parse(srcList.get(j).getStatisDate()), statisDateBegin, statisDateEnd)) {
						data.setDataAuth(dataName);
						data.setTotalCount(NumberKit.add(srcList.get(j).getTotalCount(),data.getTotalCount()));
						data.setConcessionCount(NumberKit.add(srcList.get(j).getConcessionCount(),data.getConcessionCount()));
						data.setPartCount(NumberKit.add(srcList.get(j).getPartCount(),data.getPartCount()));
						data.setRejectCount(NumberKit.add(srcList.get(j).getRejectCount(),data.getRejectCount()));
						data.setAcceptCount(NumberKit.add(srcList.get(j).getAcceptCount(),data.getAcceptCount()));
					}
				}
				newDataList.add(data);
			}
		}else {
			////相差周数
			long betweenMonth = DateKit.betweenMonth(beginDate, endDate, true) ;
			for (int i = 0; i <=betweenMonth; i++) {
				//时间按月偏移
				//yyyy-MM  统计月份
				String statisDate = DateKit.format(DateKit.offsetMonth(beginDate, i), "yyyy-MM");
				InspectInfoPassRateReport data = new InspectInfoPassRateReport();
				data.setStatisDate(statisDate);
				//进行日期匹配
				boolean falt = false;
				for (int j = 0; j < srcList.size(); j++) {
					if(srcList.get(j).getStatisDate().equals(statisDate)) {
						data.setDataAuth(dataName);
						data.setTotalCount(srcList.get(j).getTotalCount());
						data.setConcessionCount(srcList.get(j).getConcessionCount());
						data.setPartCount(srcList.get(j).getPartCount());
						data.setRejectCount(srcList.get(j).getRejectCount());
						data.setAcceptCount(srcList.get(j).getAcceptCount());
						data.setPassRate(srcList.get(j).getPassRate());
						//日期匹配成功 标记
						falt = true;
					}
				}
				//没匹配上填空数据
				if(!falt) {
					data.setDataAuth(dataName);
					data.setTotalCount(NumberKit.toBigDecimal(0));
					data.setConcessionCount(NumberKit.toBigDecimal(0));
					data.setPartCount(NumberKit.toBigDecimal(0));
					data.setRejectCount(NumberKit.toBigDecimal(0));
					data.setAcceptCount(NumberKit.toBigDecimal(0));
				}
				newDataList.add(data);
			}
		}
    	return newDataList;
    }
    
    /**
     * 
     * @Title: getDataAuths 
     * @author cgc
     * @date 2023年3月3日下午2:05:35
     * @Description: 获取用户的所有组织机构
     */
	@PostMapping("/getDataAuths")
	@ResponseBody
	public List<Map<String, Object>> getDataAuths() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		List<Map<String, Object>> list = InspectInfoDao.getDataAuths(userId);
		String datas = "";
		for (Map<String, Object> map : list) {
			datas = datas + "'" + map.get("dept_id") + "',";
		}
		datas = datas.substring(0,datas.length()-1);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}
	private String getDataAuthNameById(String id) {
		String sql = "SELECT NAME FROM SY_DEPT WHERE ID = ?";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {id});
		Map<String, Object> convertMapKey = MapKit.convertMapKey(queryForMap, MapKeyCaseEnum.UPPER);
		return (String)convertMapKey.get("NAME");
	}

}


