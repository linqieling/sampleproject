
package moredev.datacenter.warehousedata.service;

import com.more.fw.api.buss.service.FuncService;
import org.springframework.ui.Model;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;

import moredev.datacenter.warehousedata.dao.StockTurnoverDao;

public class StockTurnoverService implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public Object exeFunc(ModelRequestContext context) {
    	//获取到对应的库存周转率dao对象
    	StockTurnoverDao stockTurnoverDao = new StockTurnoverDao();
    	//需要从上下文中拿到的对象
    	String itemCode = null;
    	String[] whCode= null;
    	String[] timeArr = null ; 
    	String dataAuth="";
    	String dataAuthParam="";
    	String flag=""; 
    	String targetRatio  ="";
    	
    	HttpServletRequest request = context.getRequest();
    	itemCode = request.getParameter("itemCode");
    	whCode = request.getParameterValues("whCode");
    	timeArr = request.getParameterValues("timeArr");
    	dataAuth = request.getParameter("dataAuth");
    	dataAuthParam = request.getParameter("dataAuthParam");
    	flag = request.getParameter("flag");
    	targetRatio = request.getParameter("targetRatio");	
    	
    	List statisDatasNew = new ArrayList<Object>();
    	
    	try {
    		statisDatasNew =stockTurnoverDao.getStatisDatasNew(itemCode, whCode, timeArr, dataAuth, dataAuthParam, flag, targetRatio);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return Result.fail(e.toString());
		}

		return Result.success(statisDatasNew);
	}
}
