
package moredev.baseinfo.systemtask.sched.task.jobx;

import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.common.vo.SyDeptVo;

import com.more.mes.common.Initialization;

import moredev.common.cls.commonmode.CommonDao;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
/**
 *
 * @author 王毅
 * 2023-07-18
 */
public class ConfigurationInitialization  implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
	//通过部门表sy_dept 搜索主部门的id
	  
	  String deptSql="SELECT ID FROM SY_DEPT  WHERE IS_AUTH=?";
	  List<SyDeptVo> deptIdList = daoSupport.queryForBeanList(deptSql, new Object[] {"1"},SyDeptVo.class);
   List<String> deptIds = deptIdList.stream().map(SyDeptVo::getId).collect(Collectors.toList());
	  //所有部门进行参数配置初始化
	  List<List<SysParameterIni>>parameterList =new ArrayList<List<SysParameterIni>>();
	  //所有部门进行单据类型配置初始化
	  List<List<WmsDocType>>WmsDocTypeList =new ArrayList<List<WmsDocType>>();
	  deptIds.forEach(id->{
		  List<SysParameterIni> addParameter = Initialization.addParameter(id);
		  parameterList.add(addParameter);
		  List<WmsDocType> addDocType = Initialization.addDocType(id);
		  WmsDocTypeList.add(addDocType);
		  
	  });
	  //如果单据类型配置已存在就不在初始化范围内,去除
	  for (Iterator<List<WmsDocType>> iterator = WmsDocTypeList.iterator(); iterator.hasNext();) {
		    List<WmsDocType> wmsDocTypes = iterator.next();
		    for (Iterator<WmsDocType> wmsIterator = wmsDocTypes.iterator(); wmsIterator.hasNext();) {
		    	WmsDocType wmsDocType = wmsIterator.next();
		        if (!isExitPDocTypeSame(wmsDocType)) {
		        	wmsIterator.remove();
		            
		        }
		        
		    }
		    
		}
	  {{}}
	  //如果参数配置 已存在就不在初始化范围内,去除
	  for (Iterator<List<SysParameterIni>> iterator = parameterList.iterator(); iterator.hasNext();) {
		    List<SysParameterIni> parameterInis = iterator.next();
		    for (Iterator<SysParameterIni> sysIterator = parameterInis.iterator(); sysIterator.hasNext();) {
		        SysParameterIni sysParameter = sysIterator.next();
		        if (!isExitParameterSame(sysParameter)) {
		            sysIterator.remove();
		            
		        }
		        
		    }
		    
		}
	  //批量插入,进行参数配置初始化
	  CommonDao commonDao = new CommonDao();
	  parameterList.forEach(parameters->{
		  
		 // daoSupport.insert(parameters.toArray());
		  
			
			daoSupport.insertBatch(parameters);		
			
		
	
		  
		  
	  });
	  //批量插入
	  WmsDocTypeList.forEach(wmsDocTypes->{
		 // daoSupport.insert(wmsDocTypes.toArray());
		 
				 
					daoSupport.insertBatch(wmsDocTypes);			
			
		  
	  });
	  

  }
  //初始化前判断参数配置是否存在
  public static boolean isExitPDocTypeSame(WmsDocType wmsDocType) {
	  DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	  String parameterSql="SELECT COUNT(1)FROM T_WMS_DOC_TYPE WHERE DATA_AUTH=? AND TYPE_SN=?";
	   long count= daoSupport.queryForLong(parameterSql,new Object[] {wmsDocType.getDataAuth(),wmsDocType.getTypeSn()});
	  if(count>0) {
		  return false;
	  }
	  return true;
	
	
}
  //初始化前判断单据类型是否存在
  public static boolean isExitParameterSame(SysParameterIni sysParameterIni) {
	  DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	  String parameterSql="SELECT COUNT(1)FROM T_SYS_PARAMETER_INI WHERE DATA_AUTH=? AND VR_CLASS=?";
	   long count= daoSupport.queryForLong(parameterSql,new Object[] {sysParameterIni.getDataAuth(),sysParameterIni.getVrClass()});
	  if(count>0) {
		  return false;
	  }
	  return true;
	
	
}
}
