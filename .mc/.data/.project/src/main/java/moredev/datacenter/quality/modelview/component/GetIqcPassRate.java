
package moredev.datacenter.quality.modelview.component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.util.db.DBUtil;

import moredev.datacenter.quality.dao.IQCReportDao;
import moredev.datacenter.quality.model.vo.InspectInfoPassRateReport;


/**
 * 
 * @ClassName: GetIqcPassRate
 * @Description: IQC检验批合格率报表	
 * @author wangxiang
 * @date 2023-02-01 17:56:38
 */
public class GetIqcPassRate implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(GetIqcPassRate.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
    	
		HttpServletRequest request = context.getRequest();
		// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}
		//用户id
		String userId = context.getUserPrincipal().getUserId();
		// 物料Ids
		String itemCodeIds = jsonObject.optString("itemCodeIds","");
		// 供应商Ids
		String supplierIds = jsonObject.optString("supplierIds","");
		// 物料分组s
		String itemGenres = jsonObject.optString("itemGenres","");
		//日期类型   日、周、月
		String dateType = jsonObject.optString("dateType");
		//开始时间
		String beginDate = jsonObject.optString("beginDate");
		//结束时间
		String endDate = jsonObject.optString("endDate"); 
		//目标合格率 
		String targetPassRate =  jsonObject.optString("targetPassRate"); 
		
		//组织机构
		String dataAuth =  jsonObject.optString("dataAuth"); 
		
		//筛选时间段为必填
		if(StrKit.isBlank(beginDate)) {
			return (T) Result.fail("筛选时间错误");
		}
		if(StrKit.isBlank(endDate)) {
			return (T) Result.fail("筛选时间错误");
		}
		
		if(StrKit.isBlank(dataAuth)) {
			//当前组织机构
			 dataAuth = context.getUserPrincipal().getDataAuth();
		}
		
		List<InspectInfoPassRateReport> srcList = IQCReportDao.getIqcPassRate(itemCodeIds,supplierIds,itemGenres,dateType,beginDate,endDate,dataAuth);
		
		//数据重组
		List<InspectInfoPassRateReport> newDataList = gourbyDateType(srcList, DateKit.parse(beginDate), DateKit.parse(endDate), dateType);
		
		
		//合格率计算
		for (int i = 0; i < newDataList.size(); i++) {
			InspectInfoPassRateReport data = newDataList.get(i);
			//目标合格率
			data.setTargetPassRate(targetPassRate);
			//合格率计算  
			//检验批次
			BigDecimal totalCount = data.getTotalCount();
			//允许批次
			BigDecimal  acceptCount = data.getAcceptCount();
			//让步批次
			BigDecimal concessionCount = data.getConcessionCount();
			if(totalCount.compareTo(NumberKit.toBigDecimal(0))>0) {
				//让步接收配置
				 List<SysParameterIni> setList = DBUtil.getParameterList("QM009", dataAuth);
				 if(setList.size()>0 &&  "1".equals(setList.get(0).getVrValue())) {
					 data.setPassRate(acceptCount.add(concessionCount).multiply(new BigDecimal(100)).divide(totalCount,2,BigDecimal.ROUND_HALF_UP)+"");
				 }else {
					 
					 data.setPassRate(acceptCount.multiply(new BigDecimal(100)).divide(totalCount,2,BigDecimal.ROUND_HALF_UP)+"");
				 }
			}else {
				data.setPassRate("-");
			}
		}
		
		return (T) Result.success("查询成功", newDataList);
      
    }
    
    
    /**
     * 
     * @MethodName: gourbyDateType
     * @Description: 数据按时间分组
     * @author wangxiang
     * @param srcList
     * @param beginDate
     * @param endDate
     * @param DateType
     * @return List<InspectInfoPassRateReport>
     * @date 2023-02-09 14:17:04
     */
    private List<InspectInfoPassRateReport> gourbyDateType(List<InspectInfoPassRateReport> srcList,Date beginDate, Date endDate,String dateType){
    	List<InspectInfoPassRateReport> newDataList = new ArrayList<InspectInfoPassRateReport>();
    	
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
				data.setStatisDate(DateKit.format(statisDateBegin,"yyyy-MM-dd") + "~" + DateKit.format(statisDateEnd,"yyyy-MM-dd"));
				data.setTotalCount(NumberKit.toBigDecimal(0));
				data.setConcessionCount(NumberKit.toBigDecimal(0));
				data.setPartCount(NumberKit.toBigDecimal(0));
				data.setRejectCount(NumberKit.toBigDecimal(0));
				data.setAcceptCount(NumberKit.toBigDecimal(0));
				for (int j = 0; j < srcList.size(); j++) {
					//判断数据是否在统计区间
					if(DateKit.isIn(DateKit.parse(srcList.get(j).getStatisDate()), statisDateBegin, statisDateEnd)) {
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


}
