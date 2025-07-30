
package moredev.mesinfo.sheduleinterface.port.http;

import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

/**
 *
 * IHttpService<T> 根据车间建模编码或名称（模糊查询）获取车间建模信息
 * @author SunShine
 * 2023-05-16
 */
public class  GetWarhouseModel implements IHttpService<Object> 
{
	@Override
	public Object exeFunc(IHttpServiceContext context) 
	{
		String codeOrName = context.getRequest().getParameter("codeOrName");//编码或者名称模糊查询
		String pageIndex = context.getRequest().getParameter("pageIndex");//分页查询获取参数
		String pageSize = context.getRequest().getParameter("pageSize");
		String sqlWarhouse = "select * from T_CO_AREA where AREA_SN like '%" + codeOrName + "%' or AREA_NAME like '%" + codeOrName + "%'";
//      HashMap<String, Object> map = new HashMap<String, Object>();
//		map.put("codeOrName", codeOrName);
//		List<Map<String, Object>> result = ServiceFacade.getDaoSupport().queryForMapList(sqlWarhouse, map);//Map集合查询

        DaoSupport daoSupport = ServiceFacade.getDaoSupport();//分页查询
        Pager pager = Pager.byLimit(Integer.parseInt(pageIndex), Integer.parseInt(pageSize));
        PagingResult<Map<String, Object>> result = daoSupport.pageForMapList(sqlWarhouse, pager);
        return Result.success(result);
	}

}
