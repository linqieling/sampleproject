package com.more.mes.base.qm.mrb.info.func;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.base.qm.mrb.info.BussMrbInfo;
import com.more.mes.base.qm.mrb.info.vo.QmInspectItemInfoVo;
import com.more.mes.base.qm.mrb.info.vo.QmMrbInfoVo;
import com.more.mes.base.wms.receive.BussInitPrint;
import moredev.common.cls.BussTemplate;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbAuditInfo;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbInfo;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:48:12
 * @description
 */
@RestController
@RequestMapping("/webmvc/api/qm/mrb")
public class MrbInfoController {
	private static Logger logging = LoggerFactory.getLogger(This.class);
	/**
	 * 
	 * @Title: queryEerrorInfoList 
	 * @author cgc
	 * @date 2022年11月2日下午4:41:24
	 * @Description:获取检验不良 
	 */
	@GetMapping("/errorlist/{docId}")
	@ResponseBody
    public List<QmInspectItemInfoVo> qmInspectItemInfoVo(@PathVariable("docId") String docId) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		BussMrbInfo buss = new BussMrbInfo();
        return buss.queryEerrorInfoList(docId,dataAuth);
	}
	
	/**
	 * 
	 * @Title: queryMrbList 
	 * @author cgc
	 * @date 2022年11月16日上午10:56:26
	 * @Description:获取已有的MRB信息列表中的检验单号,用于检验单号过滤
	 */
	@PostMapping("/mrblist")
	@ResponseBody
    public List<SelectorDataSourceVo> queryMrbList() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		BussMrbInfo buss = new BussMrbInfo();
		List<SelectorDataSourceVo> selectorDataSourceVos = buss.queryMrbList(dataAuth);
		return selectorDataSourceVos;
	}
	
	/**
	 * 
	 * @Title: doReview 
	 * @author cgc
	 * @date 2022年11月10日下午2:09:19
	 * @Description: 审核保存
	 */
	@PutMapping("/doReview")
	@ResponseBody
	public Object doReview(@RequestBody QmMrbInfo qmMrbInfo ) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			QmMrbInfo qmInfo = BussMrbInfo.showQmMrbInfoById(qmMrbInfo.getId(),userPrincipal.getDataAuth());
			qmInfo.setReviewResult(qmMrbInfo.getReviewResult());
			qmInfo.setAuditComment(qmMrbInfo.getAuditComment());
			
			qmInfo.setAuditFileName(qmMrbInfo.getAuditFileName());
			qmInfo.setAuditFilePath(qmMrbInfo.getAuditFilePath());
			
			qmInfo.setAuditTime(new Date());
			qmInfo.setAuditUser(userPrincipal.getUserId());
			qmInfo.setStatus("2");
			BussMrbInfo.updateForDoReview(qmInfo);
            BussMrbInfo.editInspectionReviewStatus(qmInfo.getDocId(), qmInfo.getReviewResult());
			if (qmMrbInfo.getReviewResult().equals("1")) {
				BussMrbInfo.editInspectionparent(qmInfo.getDocId(), qmInfo.getDataAuth(), "1",userPrincipal.getUserId());
				InspectionDao.editParentHandleWithRBJS(qmInfo.getDocId(), qmInfo.getDataAuth());
			}
			transactionManager.commit(transactionStatus);
			// 事务提交
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("评审成功", "default_module"));
	}
	
	/**
	 * 
	 * @Title: qmMrbInfo 
	 * @author cgc
	 * @date 2022年11月10日下午2:03:19
	 * @Description:
	 */
	@GetMapping("/info/{MRBId}")
	@ResponseBody
    public QmMrbInfoVo qmMrbInfo(@PathVariable("MRBId") String mrbId) {
        return BussMrbInfo.queryQmMrbInfoById(mrbId);
	}
	
	/**
	 * 
	 * @Title: qmMrbAuditInfo 
	 * @author cgc
	 * @date 2022年11月10日下午1:31:23
	 * @Description:获取评审信息列表
	 */
	
	@GetMapping("/auditinfo/{MRBId}")
	@ResponseBody
    public List<QmMrbAuditInfo> qmMrbAuditInfo(@PathVariable("MRBId") String mrbId) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<QmMrbAuditInfo> qmMrbAuditUsers = BussMrbInfo.queryQmMrbAuditInfoById(mrbId, dataAuth);
		return qmMrbAuditUsers;
	}
	
	/**
	 * 
	 * @Title: qmMrbAuditInfoOne 
	 * @author cgc
	 * @date 2022年11月16日上午10:57:14
	 * @Description:查询MRBId对应的评审信息数据
	 */
	@GetMapping("/auditone/{MRBId}")
	@ResponseBody
    public QmMrbAuditInfo qmMrbAuditInfoOne(@PathVariable("MRBId") String mrbId) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		QmMrbAuditInfo qmMrbAuditUser = BussMrbInfo.showQmMrbAuditInfoById(mrbId, userId);
		return qmMrbAuditUser;
	}
	
	/**
	 * 
	 * @Title: isReviwer 
	 * @author cgc
	 * @date 2022年11月16日上午11:00:34
	 * @Description:部门审核是否为评审人校验
	 */
	@GetMapping("/isReviwer/{Id}")
	@ResponseBody
    public Boolean isReviwer(@PathVariable("Id") String id) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		String deptId = userPrincipal.getDeptId();
		Boolean bool = BussMrbInfo.checkIsReviewer(id, dataAuth , userId, deptId);
		return bool;
	}
	
	/**
	 * 
	 * @Title: doDeptReview 
	 * @author cgc
	 * @date 2022年11月10日上午10:01:56
	 * @Description:部门审核保存
	 */
	@PutMapping("/doDeptReview")
	@ResponseBody
	public Object doDeptReview(@RequestBody QmMrbAuditInfo qmMrbAuditInfo ) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		String dateAuth = userPrincipal.getDataAuth();
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			QmMrbAuditInfo qmInfo = BussMrbInfo.showQmMrbAuditInfoById(qmMrbAuditInfo.getMrbId(),
					userPrincipal.getUserId());
			qmInfo.setReviewResult(qmMrbAuditInfo.getReviewResult());
			qmInfo.setAuditComment(qmMrbAuditInfo.getAuditComment());
			qmInfo.setAuditTime(new Date());
			qmInfo.setReviewDeptId(userPrincipal.getDeptId());
			qmInfo.setUserId(userPrincipal.getUserId());
			BussMrbInfo.updateForDoDeptReview(qmInfo);

			QmMrbInfo qmMrbInfo = BussMrbInfo.showQmMrbInfoById(qmMrbAuditInfo.getMrbId(), dateAuth);
			if (BussMrbInfo.checkMrbAuditInfoOver(qmMrbAuditInfo.getMrbId(), userPrincipal.getDataAuth()) == false) {
				qmMrbInfo.setStatus("3");
			} else {
				qmMrbInfo.setStatus("1");
			}
			BussMrbInfo.updateForDoReview(qmMrbInfo);
			// String sql = " update T_QM_MRB_INFO set ids='1' where id='1' ";
			// ServiceFacade.getDaoSupport().executeSQL(sql);
			transactionManager.commit(transactionStatus);
			// 事务提交
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("部门评审成功", "default_module"));
	}
	
	
	@GetMapping("/initPrint/{docType}/{dataAuth}")
	@ResponseBody
	public Object initPrint(@PathVariable("docType") String docType,@PathVariable("dataAuth") String dataAuth) {
	String houseType = "";
	String tempId = "";
	String imgSrc = "";
	try {
		Map<String, Object> infoMap = null;
		if (StrKit.isNotBlank(docType)) {
			infoMap = BussTemplate.getTemplateByName(docType, dataAuth);
		}
		if (null != infoMap && infoMap.size() > 0) {
			// 模板id
			tempId = StrKit.toString(infoMap.get("ID"));
			// 缩略图
			imgSrc = StrKit.toString(infoMap.get("SAMPLE_MAP"));
			return Result.success("模板已存在");
		}
		// 如果模板id为空，自动生成一个当前单据类型的模板，模板名称为单据类型
		if (StrKit.isBlank(tempId)) {
			tempId = IdKit.fastSimpleUUID();
			Map<String, Object> sqlMap = BussInitPrint.getSqlTextForMRB(docType);
			String sqlText = (String) sqlMap.get("sqlText");
			Pattern p = Pattern.compile("\"(.*?)\"");
			Matcher m = p.matcher(sqlText);
			List<Map<String,Object>> dataItemsMapList = new ArrayList<Map<String,Object>>();
			while(m.find()){
				//dataItems里 的map对象
				Map<String,Object> tempMap = new HashMap<String, Object>();
				
				String dataItemsKey = m.group().replace("\"", "");
				if("单据明细".equals(dataItemsKey)) {
					//dataItems里 的itemInfo里的map对象
					List<Map<String,Object>> dataItemsList = new ArrayList<Map<String,Object>>();
					List<String> sqlItemListList = new ArrayList<String>();
					List<String> list = new ArrayList<String>();
					tempMap.put("name",m.group().replace("\"", ""));
					tempMap.put("item",m.group().replace("\"", ""));
					tempMap.put("sourceFlag","Y");
//					tempMap.put("displayWay",subSqlText);
//					while(subSqlTextM.find()) {
//						Map<String,Object> tMap = new HashMap<String, Object>();
//						String t = subSqlTextM.group();
//						tMap.put("controlValue",subSqlTextM.group().replace("\"", ""));
//						tMap.put("columnData",subSqlTextM.group().replace("\"", ""));
//						tMap.put("id","");
//						tMap.put("delId",list);
//						tMap.put("displayWay",subSqlText);
//						tMap.put("key",IdKit.fastSimpleUUID());
//						sqlItemListList.add(subSqlTextM.group().replace("\"", ""));
//						dataItemsList.add(tMap);
//					}
					tempMap.put("sqlItemList", sqlItemListList);
					tempMap.put("itemInfo", dataItemsList);
					tempMap.put("key",IdKit.fastSimpleUUID());
				}else {
					tempMap.put("name",m.group().replace("\"", ""));
					tempMap.put("item",m.group().replace("\"", ""));
					tempMap.put("sourceFlag","N");
					Map<String,Object> blankMap = new HashMap<String, Object>();
					tempMap.put("itemInfo",blankMap);
					tempMap.put("key",IdKit.fastSimpleUUID());
				}
				dataItemsMapList.add(tempMap);
	        }
			//模板信息
			Map<String,Object> map = new HashMap<String, Object>();
			map.put("isDocFlag", "Y");
			map.put("labelName",docType);
			map.put("labelSort","1");
			map.put("sql",sqlText);
			map.put("dataItems", dataItemsMapList);
			BussInitPrint.addTempl(map,tempId,dataAuth);
		}
		
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("初始化打印失败:", "default_module") + e.getMessage());
	}
	return Result.success("初始化模板成功");
}

	/**
	 * @Title: automaticAuditWithMrb
	 * @author lj #39247
	 * @date 2024年7月29日
	 * @Description: 生成其他出库单  
	 */
	@PutMapping("/automaticAuditWithMrb")
	@ResponseBody
	public Object automaticAuditWithMrb(@RequestBody QmMrbInfo qmMrbInfo) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		String reviewResult = qmMrbInfo.getReviewResult();
		String docNo = qmMrbInfo.getDocNo();
		// 查询检验单信息
		String docId = qmMrbInfo.getDocId();
		Map<String, Object> inspectionMap = BussMrbInfo.getInspectionId(docId, dataAuth);
		inspectionMap = ServiceFacade.getDaoSupport().convertMapKey(inspectionMap, MapKeyCaseType.UPPER);
		String testStep = null != inspectionMap.get("TEST_STEP") ? inspectionMap.get("TEST_STEP").toString() : "";
		if (!"1".equals(testStep) && !"2".equals(testStep)) { 
			return Result.success(ServiceFacade.getMessageSource().getProText("不生成其他出库单", "default_module"));
		}
		// 判断是否已开立其他出库单
		if (InspectionDao.checkReviewLog(docNo, dataAuth)) { 
			return Result.success(ServiceFacade.getMessageSource().getProText("原已生成其他出库单", "default_module"));
		}
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();

			if (reviewResult.equals("1") || reviewResult.equals("2")) {// 让步接收或部分接收 :生成其他出库单
				InspectionDao.automaticAuditwhithMrb(docNo, dataAuth, userId, null, docId);
			}
			transactionManager.commit(transactionStatus);
			// 事务提交
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}

		return Result.success(ServiceFacade.getMessageSource().getProText("生成其他出库单成功", "default_module"));
	}
	
}
