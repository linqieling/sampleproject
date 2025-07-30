package moredev.wmsinfo.retrievalmanagement.service.impl;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import moredev.common.cls.command.MultilingualUtil;
import moredev.wmsinfo.retrievalmanagement.dao.ProductionPeriodDao;
import moredev.wmsinfo.retrievalmanagement.service.ProductionPeriodService;

@Service
public class ProductionPeriodServiceImpl implements ProductionPeriodService{

	@Autowired
	private ProductionPeriodDao productionPeriodDao;
	
	@Override
	public Response getWipProductionPeriodList(Map<String, Object> map) {
		// TODO Auto-generated method stub
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String areaId = StrKit.toString(map.get("areaId"));
			String dateTpye = StrKit.toString(map.get("dateTpye"));
			String serachDataAuth=StrKit.toString(map.get("serachDataAuth"));
			String benTime=StrKit.toString(map.get("benTime"));
			String endTime=StrKit.toString(map.get("endTime"));
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			if (StrKit.isNotBlank(benTime)) {
				Long time = Long.valueOf(benTime);
				benTime = sdf.format(time);
			}			
			if (StrKit.isNotBlank(benTime)) {
				Long time = Long.valueOf(endTime);
				endTime = sdf.format(time);
			}			
			int offset = StrKit.toInt(StrKit.toString(map.get("offset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("limit")), 10);
			Pager pager = Pager.byPage(offset, limit);
			PagingResult<Map<String, Object>> list=productionPeriodDao.getWipProductionPeriodList(areaId,dateTpye,serachDataAuth,benTime,endTime,userPrincipal.getDataAuth(),pager);
			return Result.success(list);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("发生异常报错")); 
		}
		
	}

	@Override
	public Response getWipProductionPeriodSubList(Map<String, Object> map) {
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String areaId = StrKit.toString(map.get("areaId"));
			String dateTpye = StrKit.toString(map.get("dateTpye"));
			String serachDataAuth=StrKit.toString(map.get("serachDataAuth"));
			String time=StrKit.toString(map.get("time"));
			List<Map<String, Object>> list =productionPeriodDao.getWipProductionPeriodList(areaId,dateTpye,serachDataAuth,time,userPrincipal);
			return Result.success(list);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("发生异常报错")); 
		}
		
		
	}

}
