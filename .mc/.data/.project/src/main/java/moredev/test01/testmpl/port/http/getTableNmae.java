
package moredev.test01.testmpl.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import java.util.ArrayList;
import java.util.*;
import java.util.Map;
import java.math.BigDecimal;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.*;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 王晓阳 SY_,MS_,T_MS_,BIN$,ACT_,MS_ACT,T_COMMAND_,T_AT,T_ALM,T_DMP,T_SYS_LANGUAGE
 * 2023-09-12
 */
public class getTableNmae implements IHttpService<Response> {
  
    private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public Response exeFunc(IHttpServiceContext context) {
        String sql= "select table_name as tabname, comments as comments from user_tab_comments where 1=1 and table_type='TABLE' and table_name not in (select table_name from ms_orm_model)  " 
          +" and table_name not like 'T_MS_%' and table_name not like '%BIN$%' and table_name not like 'ACT_%' and table_name not like 'MS_ACT%' and table_name not like '%BAK%' and table_name not like '%copy%' "
          +" and table_name not like '%MS_LOCK%' and table_name not like '%MS_LOG_TRIGGER%' and table_name not like '%MS_THIRDPARTH_APP%' and table_name not like '%QRTZ_%' and table_name not like '%SY_UPDATE_LOCK%'   "
          +" and table_name not like 'T_COMM%' and table_name not like '%PDA%' "
          +" and INSTR(table_name,'T_COMMAND%') != 1 and table_name not like 'T_AT%' and table_name not like 'T_DMP%'  and table_name not like '%MS_UI_SCHEMAS%'  and table_name not like '%MS_APP_INTERFACE%'  ";
        List<String> reStr = new ArrayList();
        List<Map<String, Object>> re = ServiceFacade.getDaoSupport().queryForMapList(sql);
        for(Object obj : re){
          Map map= (Map)obj;
          
          String tabname = StrKit.toString(map.get("tabname"));
          String comments = StrKit.toString(map.get("comments"));
           log.info("tabname =="+ tabname);
           String sqlTa= "select * from "+ tabname +" where create_time is null or create_user is null   ";
           try{
             List<Map<String, Object>> reTa = ServiceFacade.getDaoSupport().queryForMapList(sqlTa);
             if(reTa!=null && reTa.size()>0){
               reStr.add(tabname);
                log.info("tabname is null"+ tabname);
             }
            }catch(Throwable e){
             
             
           }
        }
      
      
		return Result.success(reStr);
	}

}
