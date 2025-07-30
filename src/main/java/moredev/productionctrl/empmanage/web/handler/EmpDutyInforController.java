package moredev.productionctrl.empmanage.web.handler;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.model.entity.EmpDutyInfo;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfoLog;



/**
 * @Title 离岗功能
 * @Description 离岗功能
 * @ClassName TopOfDullInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-1 zwn 创建类 
 */
@RestController
@RequestMapping("/webmvc/api/empDutyInfo")
public class EmpDutyInforController {
		
		@PostMapping("/off")
		public  Object off(@RequestBody Map<String,Object> param ) {
			//主键id
			String id =StrKit.toString(param.get("id"));
			//备注
			String memo =StrKit.toString(param.get("memo"));
			//操作人的信息
			UserPrincipal user = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//数据库事务
			JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
			JdbcTransactionStatus transactionStatus = null;
			//在岗信息
			EmpDutyInfo empDutyInfo = ServiceFacade.getDaoSupport().find(id, EmpDutyInfo.class);
			try {
				transactionStatus = transactionManager.getTransaction();
				
				if(empDutyInfo==null) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("员工在岗情况获取异常", "default_module")); 
				}
				//只有在岗的才可以离岗
				if(!"1".equals(empDutyInfo.getStatus())) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("当前不可离岗状态", "default_module")); 
				}
				empDutyInfo.setEditTime(DateKit.currentTime());
				empDutyInfo.setEditUser(user.getUserId());
				empDutyInfo.setStatus("2");//离岗状态
				empDutyInfo.setOffTime(DateKit.currentTime());
				empDutyInfo.setMemo(memo);
				//ServiceFacade.getDaoSupport().update(empDutyInfo);
				//添加一条在岗情况历史表记录
				EmpDutyInfoLog empDutyInfoLog = new EmpDutyInfoLog();
				empDutyInfoLog.setId(IdKit.simpleUUID());
				empDutyInfoLog.setDataAuth(user.getDataAuth());
				empDutyInfoLog.setDeptId(user.getDeptId());
				empDutyInfoLog.setCreateTime(DateKit.currentTime());
				empDutyInfoLog.setCreateUser(user.getUserId());
				empDutyInfoLog.setDutyId(id);
				empDutyInfoLog.setOperateSource("离岗");
				empDutyInfoLog.setOperateTime(DateKit.currentTime());
				empDutyInfoLog.setStatus("2");
				empDutyInfoLog.setMoNumber(empDutyInfo.getMoNumber());//制令单号
				empDutyInfoLog.setAreaSn(empDutyInfo.getAreaSn());//线别
				empDutyInfoLog.setWorkstationSn(empDutyInfo.getWorkstationSn());//工作中心
				empDutyInfoLog.setMemo(memo);//备注
				//工作时长统计totalTime:离岗时间-上岗时间
				long totalTime =   DateKit.between(empDutyInfo.getOnTime(), DateKit.currentTime(), cn.hutool.core.date.DateUnit.HOUR);
				empDutyInfoLog.setTotalTime(NumberKit.toBigDecimal(totalTime));
				ServiceFacade.getDaoSupport().insert(empDutyInfoLog);
				empDutyInfo.setWorkTime(NumberKit.toBigDecimal(totalTime));
				ServiceFacade.getDaoSupport().update(empDutyInfo);
				//事务提交
				transactionManager.commit(transactionStatus);
			} catch (Exception e) {
				//事务回滚
				transactionManager.rollback(transactionStatus);
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
			}
			return Result.success(ServiceFacade.getMessageSource().getProText("离岗操作成功", "default_module")); 
		}

}

