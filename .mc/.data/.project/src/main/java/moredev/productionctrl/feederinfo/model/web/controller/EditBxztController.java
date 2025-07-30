package moredev.productionctrl.feederinfo.model.web.controller;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import moredev.productionctrl.feederinfo.model.entity.FeederRepairInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.model.entity.form.FeederStockInfoForm;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceConfirmationFo;


/**   
* 
* @ClassName: EditBxztController
* @Author: lcz
* @Date: 2023年3月10日 下午3:00:00 
* @Version: v1.0.0
* @Description: TODO
* 
*/
@RestController
@RequestMapping("/webmvc/api/editRepairState")
public class EditBxztController {

	private static final Logger LOGGER = LoggerFactory.getLogger(EditBxztController.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();


	/**   
	* 
	* @FunctionName: updataBX
	* @Author: lcz
	* @Date: 2023年3月10日 下午3:01:47 
	* @Return：Response
	* @Param: 
	* @Throws：
	* @Description: TODO
	*
	*/
	@PutMapping("/updataBX")
	public Response updataBX(@RequestBody FeederStockInfoForm formInfo) {

		LOGGER.info("参数对象:{}", formInfo);
		if (Objects.isNull(formInfo)) {
			throw new RuntimeException("非法参数异常！");
		}
		String feederSN = formInfo.getfeederSN();
		String reportReason = formInfo.getReasonForRepair();
		// 构造条件
		IWrapper<FeederStockInfo> wp = WrapperBuilder.create(FeederStockInfo.class);
		wp.eq(FeederStockInfo::getFeederSn, feederSN);

		FeederStockInfo feederStockInfo = daoSupport.queryForBean(wp);
		if (Objects.isNull(feederStockInfo)) {
			return Result.fail("sql查询异常！");
		}

		if ("3".equals(feederStockInfo.getStatus())) {
			return Result.fail("报废状态无法报修！");
		}

		feederStockInfo.setStatus("4");
		daoSupport.update(feederStockInfo);

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		FeederRepairInfo feederRepairInfo = new FeederRepairInfo();
		String loginName = userPrincipal.getLoginName();
		feederRepairInfo.setFeederSn(feederSN);
		feederRepairInfo.setReportReason(reportReason);
		feederRepairInfo.setReportUser(loginName);
		DateTime date = DateUtil.date();
		feederRepairInfo.setReportTime(date);

		daoSupport.insert(feederRepairInfo);

		return Result.success("报修成功!");
	}


	/**   
	* 
	* @Function: updataRepair
	* @Author: lcz
	* @Date: 2023年3月10日 下午2:58:34 
	* @Param:描述1描述
	* @Return：Response
	* @Throws：异常描述
	* @Description: TODO
	*
	*/
	@PutMapping("/updataRepair")
	@Transactional
	public Response updataRepair(@RequestBody FeederRepairInfo feederRepairInfoFo) {

		if (Objects.isNull(feederRepairInfoFo)) {
			throw new RuntimeException("参数异常");
		}
		String feederSn = feederRepairInfoFo.getFeederSn();
		// 不良代码，故障原因，维修方法
		String errorCode = feederRepairInfoFo.getErrorCode();
		String errorResaon = feederRepairInfoFo.getErrorResaon();
		String repairWay = feederRepairInfoFo.getRepairWay();

		FeederStockInfo feederStockInfo = this.getFeederStockInfo(feederSn);

		if (Objects.isNull(feederRepairInfoFo)) {
			return Result.fail("sql查询异常！");
		}

		if (!"4".equals(feederStockInfo.getStatus())) {
			return Result.fail("非故障状态无法报修！");
		}

		feederStockInfo.setStatus("5");
		daoSupport.update(feederStockInfo);
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		
		FeederRepairInfo feederRepairInfo = new  FeederRepairInfo();
		feederRepairInfo.setErrorCode(errorCode);
		feederRepairInfo.setErrorResaon(errorResaon);
		feederRepairInfo.setRepairWay(repairWay);
		DateTime date = DateUtil.date();
		feederRepairInfo.setRepairTime(date);
		String loginName = userPrincipal.getLoginName();
		feederRepairInfo.setRepairUser(loginName);

		daoSupport.insert(feederRepairInfo);
		return Result.success("维修成功!");
	}

	/**   
	* 
	* @FunctionName: maintenanceConfirmation
	* @Author: lcz
	* @Date: 2023年3月10日 下午3:02:15 
	* @Return：Response
	* @Param: 
	* @Throws：
	* @Description: TODO
	*
	*/
	@PutMapping("/maintenanceConfirmation")
	public Response maintenanceConfirmation(@RequestBody MaintenanceConfirmationFo MCFo) {
		
		//确认结果
		String confirmationResults = MCFo.getConfirmationResults();
		String wxConfirm = MCFo.getWxConfirm();
		String feederSn = MCFo.getFeederSn();
		//状态
		String state = MCFo.getState();
		
		if (!"5".equals(state)) {
			return Result.fail("非维修待确认状态不可进行维修确认！");
		}
			
		
		FeederRepairInfo feederRepairInfo = new  FeederRepairInfo();
		feederRepairInfo.setRepairCheck(wxConfirm);
		feederRepairInfo.setFeederSn(feederSn);
		daoSupport.insert(feederRepairInfo);
		
		FeederStockInfo feederStockInfo = this.getFeederStockInfo(feederSn);
		
		if ("NG".equals(confirmationResults)) {			
			feederStockInfo.setStatus("4");		
			daoSupport.update(feederStockInfo);
			return Result.success("维修确认成功!");
		}
				
		feederStockInfo.setStatus("1");
		daoSupport.update(feederStockInfo);
											
		return Result.success("维修确认成功!");
		
	}

	/**   
	* 
	* @Function: getFeederStockInfo
	* @Author: lcz
	* @Date: 2023年3月10日 下午2:53:52 
	* @Param:描述1描述
	* @Return：返回结果描述
	* @Throws：异常描述
	* @Description: 
	*/
	public FeederStockInfo getFeederStockInfo(String feederSn) {
		IWrapper<FeederStockInfo> wp = WrapperBuilder.create(FeederStockInfo.class);
		wp.eq(FeederStockInfo::getFeederSn, feederSn);
		FeederStockInfo feederStockInfo = daoSupport.queryForBean(wp);
		return feederStockInfo;
	}

}
