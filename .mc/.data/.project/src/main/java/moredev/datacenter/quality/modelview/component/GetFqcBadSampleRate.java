package moredev.datacenter.quality.modelview.component;
import com.martiansoftware.jsap.ParseException;
import com.more.fw.api.buss.service.FuncService;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import moredev.datacenter.quality.dao.FqcInspectionReportDao;
/**
 *
 * @author 陈国琛
 * 2023-05-23
 */
public class GetFqcBadSampleRate implements FuncService
{
	private static final Logger log = LoggerFactory.getLogger(GetFqcBadSampleRate.class);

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
		// 线别
		String areaSn = jsonObject.optString("areaSn","");
		// 物料Id
		String itemCodeId = jsonObject.optString("itemCodeId","");
		// 机型
		String itemModel = jsonObject.optString("itemModel","");
		// 客户ID
		String custId = jsonObject.optString("custId","");
		//日期类型   日、周、月
		String flag = jsonObject.optString("flag");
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
		List<Map<String, Object>> srcList = null;
		
		try {
			srcList = FqcInspectionReportDao.getFqcBadSampleRateData(areaSn,itemCodeId,itemModel,custId,flag,beginDate,endDate,dataAuth,userId,targetPassRate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return (T) Result.success("查询成功", srcList);
      
    }
}
