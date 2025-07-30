package moredev.productionctrl.feederinfo.model.web.controller;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import moredev.common.cls.command.MultilingualUtil;
import moredev.productionctrl.feederinfo.dao.IFeederStockInfoDao;
import moredev.productionctrl.feederinfo.model.entity.FeederRepairInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederScrapInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederSnLog;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.model.entity.form.FeederStockInfoForm;
import moredev.productionctrl.feederinfo.service.IFeederStockInfoService;

/**
 * @author lcz smt库存信息，状态修改,  0 禁用，1 正常，2 使用中，3 报废，4 故障，5 维修待确认
 */
@RestController
@RequestMapping("/webmvc/api/StockInfoStateEdit")
public class StockInfoStateEdit {

	private static final Logger LOGGER = LoggerFactory.getLogger(StockInfoStateEdit.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	
	
	@Autowired
	IFeederStockInfoService iFeederStockInfoService;
	
	@Autowired
	IFeederStockInfoDao  iFeederStockInfoDao;
	/**
	 * @param feederStockInfo
	 * @return 禁用 0
	 */
	@PutMapping("/disable")
	public Response disable(@RequestBody FeederStockInfo feederStockInfo) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		LOGGER.info("参数对象=>{}", feederStockInfo);
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String status = feederStockInfo.getStatus();
			String feederSn = feederStockInfo.getFeederSn();
			String id = feederStockInfo.getId();
			FeederStockInfo feederStockInfo2 = iFeederStockInfoDao.getFeederStockById(id);
			feederStockInfo2.setStatus("0");
		    iFeederStockInfoDao.updateFeederStockInfo(feederStockInfo2);
			
			//添加T_FEEDER_SN_LOG 数据
			String feederSnLogId = IdKit.getSortedID();
			FeederSnLog feederSnLog = new FeederSnLog();   
			feederSnLog.setId(feederSnLogId);
			feederSnLog.setDataAuth(userPrincipal.getDataAuth());
			feederSnLog.setDeptId(userPrincipal.getDeptId());
			feederSnLog.setCreateTime(DateKit.currentTime());
			feederSnLog.setCreateUser(userPrincipal.getUserId());
			feederSnLog.setFeederSn(feederStockInfo2.getFeederSn());
			feederSnLog.setFeederSpec(feederStockInfo2.getFeederSpec());
			feederSnLog.setFeederType(feederStockInfo2.getFeederType());
			feederSnLog.setOperateType("禁用");
			feederSnLog.setStatus(feederStockInfo2.getStatus());
			feederSnLog.setEmpName(userPrincipal.getLoginName());
			iFeederStockInfoService.addFeederSnLog(feederSnLog);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("异常=>{}", e);
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("禁用失败"));
		}catch (Throwable e) {
			// TODO: handle exception
			LOGGER.error("异常=>{}", e);
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("禁用失败"));
		}

		return Result.success("禁用成功!");
	}

	/**
	 * @return 解禁 1
	 */
	@PutMapping("/liftBan")
	public Response liftBan(@RequestBody FeederStockInfo feederStockInfo) {
		LOGGER.info("参数对象=>{}", feederStockInfo);
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			String status = feederStockInfo.getStatus();
			String feederSn = feederStockInfo.getFeederSn();
			String id = feederStockInfo.getId();
			FeederStockInfo feederStockInfo2 = iFeederStockInfoDao.getFeederStockById(id);
			feederStockInfo2.setStatus("1");
		    iFeederStockInfoDao.updateFeederStockInfo(feederStockInfo2);	
			//添加T_FEEDER_SN_LOG 数据
			String feederSnLogId = IdKit.getSortedID();
			FeederSnLog feederSnLog = new FeederSnLog();   
			feederSnLog.setId(feederSnLogId);
			feederSnLog.setDataAuth(userPrincipal.getDataAuth());
			feederSnLog.setDeptId(userPrincipal.getDeptId());
			feederSnLog.setCreateTime(DateKit.currentTime());
			feederSnLog.setCreateUser(userPrincipal.getUserId());
			feederSnLog.setFeederSn(feederStockInfo2.getFeederSn());
			feederSnLog.setFeederSpec(feederStockInfo2.getFeederSpec());
			feederSnLog.setFeederType(feederStockInfo2.getFeederType());
			feederSnLog.setOperateType("解禁");
			feederSnLog.setStatus(feederStockInfo2.getStatus());
			feederSnLog.setEmpName(userPrincipal.getLoginName());
			iFeederStockInfoService.addFeederSnLog(feederSnLog);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("异常=>{}", e);
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("解禁失败"));
		}catch (Throwable e) {
			// TODO: handle exception
			LOGGER.error("异常=>{}", e);
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("解禁失败"));
		}

		return Result.success("解禁成功!");
	}

	/**
	 * @return 报废 3 报废状态不能报废
	 */
	@PutMapping("/scrap")
	@Transactional
	public Response scrap(@RequestBody FeederScrapInfo feederScrapFo) {

		if (Objects.isNull(feederScrapFo)) {
			throw new RuntimeException(" 参数异常！");
		}

		try {
			String scrapReason = feederScrapFo.getScrapReason();// 报废原因
			String scrapType = feederScrapFo.getScrapType();// 报废类型
			String feederSn = feederScrapFo.getFeederSn();

			// 构造条件
			IWrapper<FeederStockInfo> wp = WrapperBuilder.create(FeederStockInfo.class);
			wp.eq(FeederStockInfo::getFeederSn, feederSn);

			FeederStockInfo feederStockInfo = daoSupport.queryForBean(wp);
			if (Objects.isNull(feederStockInfo)) {
				return Result.fail("sql查询异常！");
			}

			if ("3".equals(feederStockInfo.getStatus())) {
				return Result.fail("报废状态无法报废！");
			}

			feederStockInfo.setStatus("3");
			daoSupport.update(feederStockInfo);

			daoSupport.insert(feederScrapFo);

		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("异常=>", e.toString());
		}

		return Result.success("报废成功!");
	}

	/**
	 * @return 报修 4 报废状态不能报修
	 */
	@PutMapping("/repair")
	public Response repair(@RequestBody FeederStockInfoForm formInfo) {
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

}
