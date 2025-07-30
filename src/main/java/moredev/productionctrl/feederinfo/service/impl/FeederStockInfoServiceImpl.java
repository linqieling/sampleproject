package moredev.productionctrl.feederinfo.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.more.fw.api.buss.wisform.core.query.SqlFilter;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.file.model.UploadFile;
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
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.fw.sdk.sql.SqlFilterBuilder;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.util.log.TableOperateLoger;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.common.cls.BussTemplate;
import moredev.common.cls.command.MultilingualUtil;
import moredev.common.cls.print.SaveReprintCodeInfo;
import moredev.productionctrl.feederinfo.dao.IFeederStockInfoDao;
import moredev.productionctrl.feederinfo.model.entity.*;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceInfoDTO;
import moredev.productionctrl.feederinfo.service.IFeederStockInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FeederStockInfoServiceImpl extends BaseServiceImpl<FeederStockInfo> implements IFeederStockInfoService {
	private static final Logger LOGGER = LoggerFactory.getLogger(FeederStockInfoServiceImpl.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Autowired
	private IFeederStockInfoDao feederStockInfoDao;

	@Override
	public List<FeederStockInfo> getList() {
		// TODO Auto-generated method stub
		List<FeederStockInfo> dataList = feederStockInfoDao.findAll();

		SqlFilter sqlFilter = SqlFilterBuilder.create();

		IWrapper<Object> qw = WrapperBuilder.create(null);

		return dataList;
	}

	@Override
	public MaintenanceInfoDTO getMaintenanceInfoDTO(String id) {
		// TODO Auto-generated method stub
		MaintenanceInfoDTO maintenanceInfoDTO = feederStockInfoDao.getMaintenanceInfoDTO(id);
		
		if (BeanUtil.isEmpty(maintenanceInfoDTO, null)) {
			throw new RuntimeException("数据库查询异常！");
		}

		return maintenanceInfoDTO;
	}

	@Override
	public int getFeederStockInfoByFeederSn(String feederSn, String dataAuth) {
		// TODO Auto-generated method stub
		int count=feederStockInfoDao.getFeederStockInfoByFeederSn(feederSn,dataAuth);
		return count;
	}

	@Override
	public int getFeederStockInfoByFeederId(String feederId, String dataAuth) {
		// TODO Auto-generated method stub
		int count=feederStockInfoDao.getFeederStockInfoByFeederId(feederId,dataAuth);
		return count;
	}
	
	/**
	 * 判断feeder是否存在
	 * @param feederId
	 * @param dataAuth
	 * @param id
	 * @return
	 * @author mkc
	 * @since 2023年8月11日 下午4:57:58
	 */
	public int getFeederStockInfoByFeederIdEdit(String feederId, String dataAuth, String id) {
		int count=feederStockInfoDao.getFeederStockInfoByFeederIdEdit(feederId,dataAuth,id);
		return count;
	}
	
	@Override
	public void addFeederChanelInfo(FeederChanelInfo feederChanelInfo) {
		// TODO Auto-generated method stub
		feederStockInfoDao.addFeederChanelInfo(feederChanelInfo);
	}

	@Override
	public void addFeederStockInfo(FeederStockInfo feederStockInfo) {
		// TODO Auto-generated method stub
		feederStockInfoDao.addFeederStockInfo(feederStockInfo);
	}

	@Override
	public void updateFeederChanelInfo(FeederChanelInfo feederChanelInfo) {
		// TODO Auto-generated method stub
		feederStockInfoDao.updateFeederChanelInfo(feederChanelInfo);
	}

	@Override
	public Response scrapFeederInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			//报废原因
			String scrapReson  =StrKit.toString(map.get("scrapReson"));
			//报废类型
			String scrapType  =StrKit.toString(map.get("scrapType"));
			String[] ids = StrKit.toString(map.get("ids")).split(",");
			for (int i = 0; i < ids.length; i++) {			
			   FeederStockInfo feederStockInfo= feederStockInfoDao.getFeederStockById(ids[i]);
			   //添加报废记录
			   FeederScrapInfo feederScrapInfo = new FeederScrapInfo(); 
			   feederScrapInfo.setId(IdKit.fastUUID());
			   feederScrapInfo.setDataAuth(userPrincipal.getDataAuth());
			   feederScrapInfo.setDeptId(userPrincipal.getDeptId());
			   feederScrapInfo.setCreateTime(DateKit.currentTime());
			   feederScrapInfo.setCreateUser(userPrincipal.getUserId());
			   feederScrapInfo.setFeederSn(feederStockInfo.getFeederSn());
			   feederScrapInfo.setScrapReason(scrapReson);
			   feederScrapInfo.setScrapType(scrapType);
			   feederStockInfoDao.addFeederScrapInfo(feederScrapInfo);
			   FeederStockInfo feederStockInfo2=new FeederStockInfo();
			   feederStockInfo2.setId(ids[i]);
			   feederStockInfo2.setStatus("3");
			   feederStockInfoDao.updateFeederStockInfo(feederStockInfo2);	
			   
			   
			   	//添加T_FEEDER_SN_LOG 数据
				String feederSnLogId = IdKit.getSortedID();
				FeederSnLog feederSnLog = new FeederSnLog();   
				feederSnLog.setId(feederSnLogId);
				feederSnLog.setDataAuth(userPrincipal.getDataAuth());
				feederSnLog.setDeptId(userPrincipal.getDeptId());
				feederSnLog.setCreateTime(DateKit.currentTime());
				feederSnLog.setCreateUser(userPrincipal.getUserId());
				feederSnLog.setFeederSn(feederStockInfo.getFeederSn());
				feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
				feederSnLog.setFeederType(feederStockInfo.getFeederType());
				feederSnLog.setOperateType("报废");
				feederSnLog.setStatus("3");
				feederSnLog.setEmpName(userPrincipal.getLoginName());
				feederStockInfoDao.addFeederSnLog(feederSnLog);
			   
			   
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("报废失败"));
		   
		}catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("报废失败"));
		   
		}
		return Result.success(MultilingualUtil.handleLanguage("报废成功"));
	}

	@Override
	public Response getFeederStockInfoById(Map<String, Object> map) {
		// TODO Auto-generated method stub
		try {
			List<FeederStockInfo> list = new ArrayList<FeederStockInfo>();
			String id = StrKit.toString(map.get("id"));
			FeederStockInfo feederStock = feederStockInfoDao.getFeederStockById(id);	
			list.add(feederStock);
			return Result.success(list);
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("查询失败"));
		   
		}catch (Throwable e) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("查询失败"));
		   
		}
		
	}

	@Override
	public Response addfeederReport(Map<String, Object> map) {
		String id = StrKit.toString(map.get("id"));
		FeederStockInfo feederStockInfo = feederStockInfoDao.getFeederStockById(id);
		String status = feederStockInfo.getStatus();
		if (!"0".equals(status) && !"1".equals(status)) {
			return Response.fail(ResponseCode.SERVER_ERROR.getCode(),
					ServiceFacade.getMessageSource().getProText("仅正常/禁用状态下能够进行报修", "default_module"));
		}
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			String reporReason = StrKit.toString(map.get("reporReason"));
			String errorCode = StrKit.toString(map.get("errorCode"));
			FeederRepairInfo feederRepairInfo = new FeederRepairInfo();
			feederRepairInfo.setId(IdKit.getSortedID());
			feederRepairInfo.setDataAuth(feederStockInfo.getDataAuth());
			feederRepairInfo.setDeptId(userPrincipal.getDeptId());
			feederRepairInfo.setCreateTime(DateKit.currentTime());
			feederRepairInfo.setCreateUser(userPrincipal.getUserId());
			feederRepairInfo.setReportUser(userPrincipal.getUserId());
			feederRepairInfo.setReportTime(DateKit.currentTime());
			feederRepairInfo.setRepairTime(DateKit.currentTime());
			feederRepairInfo.setReportReason(reporReason);
			feederRepairInfo.setFeederSn(feederStockInfo.getFeederSn());
			feederRepairInfo.setErrorCode(errorCode);
			feederStockInfoDao.addFeederRepairInfo(feederRepairInfo);
			FeederStockInfo feederStockInfo2=new FeederStockInfo();
		    feederStockInfo2.setId(id);
		    feederStockInfo2.setStatus("4");
		    feederStockInfoDao.updateFeederStockInfo(feederStockInfo2);	
		    
		    //添加T_FEEDER_SN_LOG 数据
			String feederSnLogId = IdKit.getSortedID();
			FeederSnLog feederSnLog = new FeederSnLog();   
			feederSnLog.setId(feederSnLogId);
			feederSnLog.setDataAuth(userPrincipal.getDataAuth());
			feederSnLog.setDeptId(userPrincipal.getDeptId());
			feederSnLog.setCreateTime(DateKit.currentTime());
			feederSnLog.setCreateUser(userPrincipal.getUserId());
			feederSnLog.setFeederSn(feederStockInfo.getFeederSn());
			feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
			feederSnLog.setFeederType(feederStockInfo.getFeederType());
			feederSnLog.setOperateType("故障");
			feederSnLog.setStatus("4");
			feederSnLog.setEmpName(userPrincipal.getLoginName());
			feederStockInfoDao.addFeederSnLog(feederSnLog);
			transactionManager.commit(transactionStatus);
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),MultilingualUtil.handleLanguage("报修失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("报修成功"));
	}

	@Override
	public void addFeederSnLog(FeederSnLog feederSnLog) {
		// TODO Auto-generated method stub
		feederStockInfoDao.addFeederSnLog(feederSnLog);
	}

	/**
	 * 保存FEEDER库存信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月11日 上午10:34:39
	 */
	@Override
	public Map<String, Object> addFeederInfo(Map<String, Object> paramMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		String userName = userPrincipal.getPersonName();
		String loginName = userPrincipal.getLoginName();
		Map<String, Object> isMap = new HashMap<>();
		Map<String, Object> tempalteInfoMap = new HashMap<>();
		String isFlag = "success";
		try {
			String feederSn = Convert.toStr(paramMap.get("feederSn"),"");
			String feederSpec = Convert.toStr(paramMap.get("feederSpec"),"");
			String feederType = Convert.toStr(paramMap.get("feederType"),"");
			String feederId = Convert.toStr(paramMap.get("feederId"),"");
			String productDate = Convert.toStr(paramMap.get("productDate"),"");

			String remainQty = Convert.toStr(paramMap.get("remainQty"),"");
			String maxUseDay = Convert.toStr(paramMap.get("maxUseDay"),"");
			String maintainDay = Convert.toStr(paramMap.get("maintainDay"),"");
			String remainDay = Convert.toStr(paramMap.get("remainDay"),"");
			String memo = Convert.toStr(paramMap.get("memo"),"");
			String maintainTime = Convert.toStr(paramMap.get("maintainTime"),"");
			String maintainUser = Convert.toStr(paramMap.get("maintainUser"),"");
			String templateId = Convert.toStr(paramMap.get("templateId"),"");
			String currentuseQty = Convert.toStr(paramMap.get("currentuseQty"),"");
			String totaluseQty = Convert.toStr(paramMap.get("totaluseQty"),"");
			String maxuseQty = Convert.toStr(paramMap.get("maxuseQty"),"");
			String maintainQty = Convert.toStr(paramMap.get("maintainQty"),"");
			String addType = Convert.toStr(paramMap.get("addType"),"");
			String addNum = Convert.toStr(paramMap.get("addNum"),"");
			String isPrint = Convert.toStr(paramMap.get("isPrint"), "N");
			if (StrKit.isNotBlank(templateId)) {
				isPrint = "Y";
			} else {
				isPrint = "N";
			}
			// 单通道
			String baone = Convert.toStr(paramMap.get("baone"), "");
			// 左通道
			String batwo1 = Convert.toStr(paramMap.get("batwo1"), "");
			// 右通道
			String batwo2 = Convert.toStr(paramMap.get("batwo2"), "");
			// 中通道
			String bathe = Convert.toStr(paramMap.get("bathe"), "");

			SaveReprintCodeInfo printInfo = new SaveReprintCodeInfo();
			List<Map<String, Object>> labelList = new ArrayList<>();
			List<String> feederSnList = new ArrayList<>(); 
			// 新增方式
			// 个体
			if ("1".equals(addType)) {
				// 唯一性校验
				// feederSN唯一性校验
				if (StrKit.isNotBlank(feederSn)) {
					int count = getFeederStockInfoByFeederSn(feederSn, dataAuth);
					if (count > 0) {
						isFlag = "同一组织机构，FeederSn不能相同";
						isMap.put("msg", isFlag);
						isMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						return isMap;
					}
				}
				// feederId唯一性校验
				if (StrKit.isNotBlank(feederId)) {
					int count = getFeederStockInfoByFeederId(feederId, dataAuth);
					if (count > 0) {
						isFlag = "同一组织机构，FeederId不能相同";
						isMap.put("msg", isFlag);
						isMap.put("code", ResponseCode.SERVER_ERROR.getCode());
						return isMap;
					}
				}
				// feeder
				String id = IdKit.simpleUUID();
				FeederChanelInfo feederChanelInfo = new FeederChanelInfo();
				// 通道
				String id1 = IdKit.simpleUUID();
				feederChanelInfo.setId(id1);
				feederChanelInfo.setCreateUser(userId);
				feederChanelInfo.setFeederId(id);
				feederChanelInfo.setFeederSn(feederSn);
				feederChanelInfo.setDataAuth(dataAuth);

				feederSnList.add(feederSn);
				// 单通道
				if ("1".equals(feederType)) {
					feederChanelInfo.setChanelSn("1");
					feederChanelInfo.setChanelCode(feederSn + baone);
					daoSupport.insert(feederChanelInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName,"1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(),"1");

					if ("Y".equals(isPrint)) {
						Map<String, Object> feedermap = new HashMap<>();
						feedermap.put("FeederSn", feederSn);
						// labelVal 打印内容
						printInfo.getLabelDetailInfo(templateId, null, feederSn + baone, dataAuth, userId, userName,
								"1", "3", JsonKit.toJson(feedermap), "1");
						tempalteInfoMap = BussTemplate.getLabelDetailInfo(templateId, feederSn + baone, dataAuth, "3", userName);
						if (tempalteInfoMap.containsKey("msg")) {
							isFlag = "标签模板未配置数据源，请配置数据源后重试!";
							isMap.put("msg", isFlag);
							isMap.put("code", ResponseCode.SERVER_ERROR.getCode());
							return isMap;
						}
						/*Map<String, Object> labelMap = PrintInfoById.getPrintInfo("1", templateId, feederSn + baone,
								dataAuth, null, "2");
						if (null != labelMap && !labelMap.isEmpty()) {
							labelList.add(labelMap);
						}*/
					}
				} else if ("2".equals(feederType)) {
					// 双通道
					feederChanelInfo.setId(id1);
					feederChanelInfo.setChanelCode(feederSn + batwo1);
					feederChanelInfo.setChanelSn("1");
					daoSupport.insert(feederChanelInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");

					// 通道
					id1 = IdKit.simpleUUID();
					feederChanelInfo.setId(id1);
					feederChanelInfo.setChanelCode(feederSn + batwo2);
					feederChanelInfo.setChanelSn("3");
					daoSupport.insert(feederChanelInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");

					if ("Y".equals(isPrint)) {
						Map<String, Object> feedermap = new HashMap<String, Object>();
						feedermap.put("FeederSn", feederSn);
						// labelVal 打印内容
						printInfo.getLabelDetailInfo(templateId, null, feederSn + batwo1, dataAuth, userId, userName,
								"1", "3", JsonKit.toJson(feedermap), "1");
						/*Map<String, Object> labelMap = PrintInfoById.getPrintInfo("1", templateId, feederSn + batwo1,
								dataAuth, null, "2");*/

						printInfo.getLabelDetailInfo(templateId, null, feederSn + batwo2, dataAuth, userId, userName,
								"1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容

						/*Map<String, Object> labelMap1 = PrintInfoById.getPrintInfo("1", templateId, feederSn + batwo2,
								dataAuth, null, "2");
						if (null != labelMap && !labelMap.isEmpty()) {
							labelList.add(labelMap);
						}
						if (null != labelMap1 && !labelMap1.isEmpty()) {
							labelList.add(labelMap1);
						}*/
					}
				} else if ("3".equals(feederType)) {
					// 三通道
					feederChanelInfo.setId(id1);
					feederChanelInfo.setChanelCode(feederSn + batwo1);
					feederChanelInfo.setChanelSn("1");
					daoSupport.insert(feederChanelInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
					// 通道
					id1 = IdKit.simpleUUID();
					feederChanelInfo.setId(id1);
					feederChanelInfo.setChanelCode(feederSn + batwo2);
					feederChanelInfo.setChanelSn("3");
					daoSupport.insert(feederChanelInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");

					// 通道
					id1 = IdKit.simpleUUID();
					feederChanelInfo.setId(id1);
					feederChanelInfo.setChanelCode(feederSn + bathe);
					feederChanelInfo.setChanelSn("2");
					daoSupport.insert(feederChanelInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");


//					if ("Y".equals(isPrint)) {
//						Map<String, Object> feedermap = new HashMap<>();
//						feedermap.put("chanelSn", feederSn);
//
//						printInfo.getLabelDetailInfo(templateId, null, feederSn + batwo1, dataAuth, userId, userName,
//								"1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容
//						/*Map<String, Object> labelMap = PrintInfoById.getPrintInfo("1", templateId, feederSn + batwo1,
//								dataAuth, null, "2");*/
//
//						printInfo.getLabelDetailInfo(templateId, null, feederSn + batwo2, dataAuth, userId, userName,
//								"1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容
//						/*Map<String, Object> labelMap1 = PrintInfoById.getPrintInfo("1", templateId, feederSn + batwo2,
//								dataAuth, null, "2");*/
//						printInfo.getLabelDetailInfo(templateId, null, feederSn + bathe, dataAuth, userId, userName,
//								"1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容
//						/*Map<String, Object> labelMap2 = PrintInfoById.getPrintInfo("1", templateId, feederSn + bathe,
//								dataAuth, null, "2");
//						// 打印内容
//						if (null != labelMap && !labelMap.isEmpty()) {
//							labelList.add(labelMap);
//						}
//						if (null != labelMap1 && !labelMap1.isEmpty()) {
//							labelList.add(labelMap1);
//						}
//						if (null != labelMap2 && !labelMap2.isEmpty()) {
//							labelList.add(labelMap2);
//						}*/
//					}
				}

				FeederStockInfo feederStockInfo = new FeederStockInfo();
				feederStockInfo.setId(id);
				feederStockInfo.setDataAuth(dataAuth);
				feederStockInfo.setFeederSn(feederSn);
				feederStockInfo.setFeederType(feederType);
				feederStockInfo.setFeederSpec(feederSpec);
				feederStockInfo.setStatus("1");
				feederStockInfo.setFeederId(feederId);
				if (StrKit.isNotBlank(productDate)) {
					feederStockInfo.setProductDate(new Date(Long.parseLong(productDate)));
					//feederStockInfo.setProductDate(DateKit.parse(productDate, "yyyy-MM-dd HH:mm:ss"));
				}
				if (StrKit.isNotBlank(maintainTime)) {
					feederStockInfo.setMaintainTime(new Date(Long.parseLong(maintainTime)));
					//feederStockInfo.setMaintainTime(DateKit.parse(maintainTime, "yyyy-MM-dd HH:mm:ss"));
				}
				feederStockInfo.setMaintainUser(maintainUser);
				feederStockInfo.setTemplateId(templateId);
				feederStockInfo.setCurrentUseQty(Convert.toBigDecimal(currentuseQty));
				feederStockInfo.setTotalUseQty(Convert.toBigDecimal(totaluseQty));
				feederStockInfo.setMaxUseQty(Convert.toBigDecimal(maxuseQty));
				feederStockInfo.setMaintainQty(Convert.toBigDecimal(maintainQty));
				feederStockInfo.setRemainQty(Convert.toBigDecimal(remainQty));
				feederStockInfo.setMaxUseDay(Convert.toBigDecimal(maxUseDay));
				feederStockInfo.setMaintainDay(Convert.toBigDecimal(maintainDay));
				feederStockInfo.setRemainDay(Convert.toBigDecimal(remainDay));
				feederStockInfo.setMemo(memo);
				feederStockInfo.setCreateUser(userId);
				daoSupport.insert(feederStockInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
				//添加T_FEEDER_SN_LOG 数据
				String feederSnLogId = IdKit.getSortedID();
				FeederSnLog feederSnLog = new FeederSnLog();
				feederSnLog.setId(feederSnLogId);
				feederSnLog.setDataAuth(userPrincipal.getDataAuth());
				feederSnLog.setDeptId(userPrincipal.getDeptId());
				feederSnLog.setCreateTime(DateKit.currentTime());
				feederSnLog.setCreateUser(userPrincipal.getUserId());
				feederSnLog.setFeederSn(feederSn);
				feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
				feederSnLog.setFeederType(feederStockInfo.getFeederType());
				feederSnLog.setOperateType("新增");
				feederSnLog.setStatus("1");
				feederSnLog.setEmpName(userPrincipal.getLoginName());
				daoSupport.insert(feederSnLog);
			} else if ("2".equals(addType)) {
				// 批量
				int addnum = Integer.parseInt(addNum);
				GetSnService snService = new GetSnService();
				String feederSnAll = snService.getSnForFeederSNs("", "", "", userId, dataAuth, addnum);// 生成feederSN
				if (feederSnAll != null && feederSnAll.startsWith("NG")) {
					isFlag = feederSnAll;
					isMap.put("msg", isFlag);
					isMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					return isMap;
				}
				String[] itemSns = feederSnAll.split(",");
				addnum = itemSns.length;
				List<String> chanelCodesList = new ArrayList<String>();
				for (int i = 0; i < addnum; i++) {
					String id = IdKit.simpleUUID();
					String feederSns = itemSns[i];

					feederSnList.add(feederSns);

					FeederChanelInfo feederChanelInfo = new FeederChanelInfo();
					String id1 = IdKit.simpleUUID();// 通道
					feederChanelInfo.setDataAuth(dataAuth);
					feederChanelInfo.setCreateUser(userId);
					feederChanelInfo.setFeederId(id);
					feederChanelInfo.setFeederSn(feederSns);
					if ("1".equals(feederType)) {
						// 单通道
						feederChanelInfo.setId(id1);
						feederChanelInfo.setChanelSn("1");
						feederChanelInfo.setChanelCode(feederSns + baone);
						chanelCodesList.add(feederChanelInfo.getChanelCode());
						daoSupport.insert(feederChanelInfo);
						TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
								"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");


//						if ("Y".equals(isPrint)) {
//							Map<String, Object> feedermap = new HashMap<>();
//							feedermap.put("feederSn", feederSns);
//							// labelVal 打印内容
//							printInfo.getLabelDetailInfo(templateId, null, feederSn + baone, dataAuth, userId, userName,
//									"1", "3", JsonKit.toJson(feedermap), "1");
//
//							/*Map<String, Object> labelMap = PrintInfoById.getPrintInfo("1", templateId, feederSn + baone,
//									dataAuth, null, "2");
//							if (null != labelMap && !labelMap.isEmpty()) {
//								labelList.add(labelMap);
//							}*/
//						}
					} else if ("2".equals(feederType)) {// 双通道

						feederChanelInfo.setId(id1);
						feederChanelInfo.setChanelCode(feederSns + batwo1);
						feederChanelInfo.setChanelSn("1");
						chanelCodesList.add(feederChanelInfo.getChanelCode());
						daoSupport.insert(feederChanelInfo);
						TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
								"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");

						id1 = IdKit.simpleUUID();// 通道
						feederChanelInfo.setId(id1);
						feederChanelInfo.setChanelCode(feederSns + batwo2);
						chanelCodesList.add(feederChanelInfo.getChanelCode());
						feederChanelInfo.setChanelSn("3");
						daoSupport.insert(feederChanelInfo);
						TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
								"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");


//						if ("Y".equals(isPrint)) {
//							Map<String, Object> feedermap = new HashMap<>();
//							feedermap.put("feederSn", feederSns);
//							// labelVal 打印内容
//							printInfo.getLabelDetailInfo(templateId, null, feederSns + batwo1, dataAuth, userId,
//									userName, "1", "3", JsonKit.toJson(feedermap), "1");
//
//							// labelVal 打印内容
//							printInfo.getLabelDetailInfo(templateId, null, feederSns + batwo2, dataAuth, userId,
//									userName, "1", "3", JsonKit.toJson(feedermap), "1");
//							/*Map<String, Object> labelMap = PrintInfoById.getPrintInfo("1", templateId,
//									feederSn + batwo1, dataAuth, null, "2");
//							Map<String, Object> labelMap1 = PrintInfoById.getPrintInfo("1", templateId,
//									feederSn + batwo2, dataAuth, null, "2");
//							if (null != labelMap && !labelMap.isEmpty()) {
//								labelList.add(labelMap);
//							}
//							if (null != labelMap1 && !labelMap1.isEmpty()) {
//								labelList.add(labelMap1);
//							}*/
//						}
					} else if ("3".equals(feederType)) {
						// 三通道
						feederChanelInfo.setId(id1);
						feederChanelInfo.setChanelCode(feederSns + batwo1);
						chanelCodesList.add(feederChanelInfo.getChanelCode());
						feederChanelInfo.setChanelSn("1");
						daoSupport.insert(feederChanelInfo);
						TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
								"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");

						// 通道
						id1 = IdKit.simpleUUID();
						feederChanelInfo.setId(id1);
						feederChanelInfo.setChanelCode(feederSns + batwo2);
						chanelCodesList.add(feederChanelInfo.getChanelCode());
						feederChanelInfo.setChanelSn("3");
						daoSupport.insert(feederChanelInfo);
						TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
								"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");

						// 通道
						id1 = IdKit.simpleUUID();
						feederChanelInfo.setId(id1);
						feederChanelInfo.setChanelCode(feederSns + bathe);
						chanelCodesList.add(feederChanelInfo.getChanelCode());
						feederChanelInfo.setChanelSn("2");
						daoSupport.insert(feederChanelInfo);
						TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
								"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");


//						if ("Y".equals(isPrint)) {
//							Map<String, Object> feedermap = new HashMap<>();
//							feedermap.put("chanelSnL", feederSns + batwo1);
//							feedermap.put("chanelSnR", feederSns + batwo2);
//							feedermap.put("chanelSnM", feederSns + bathe);
//							printInfo.getLabelDetailInfo(templateId, null, feederSns + batwo1, dataAuth, userId,
//									userName, "1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容
//
//							printInfo.getLabelDetailInfo(templateId, null, feederSns + batwo2, dataAuth, userId,
//									userName, "1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容
//							printInfo.getLabelDetailInfo(templateId, null, feederSns + bathe, dataAuth, userId,
//									userName, "1", "3", JsonKit.toJson(feedermap), "1");// labelVal 打印内容
//
//							/*Map<String, Object> labelMap = PrintInfoById.getPrintInfo("1", templateId,
//
//									feederSn + batwo1, dataAuth, null, "2");
//							Map<String, Object> labelMap1 = PrintInfoById.getPrintInfo("1", templateId,
//									feederSn + batwo2, dataAuth, null, "2");
//
//							Map<String, Object> labelMap2 = PrintInfoById.getPrintInfo("1", templateId,
//									feederSn + bathe, dataAuth, null, "2");
//							if (null != labelMap && !labelMap.isEmpty()) {
//								labelList.add(labelMap);
//							}
//							if (null != labelMap1 && !labelMap1.isEmpty()) {
//								labelList.add(labelMap1);
//							}
//							if (null != labelMap2 && !labelMap2.isEmpty()) {
//								labelList.add(labelMap2);
//							}*/
//						}
					}

					FeederStockInfo feederStockInfo = new FeederStockInfo();
					feederStockInfo.setId(id);
					feederStockInfo.setDataAuth(dataAuth);
					feederStockInfo.setFeederSn(feederSns);
					feederStockInfo.setFeederType(feederType);
					feederStockInfo.setFeederSpec(feederSpec);
					feederStockInfo.setStatus("1");
					feederStockInfo.setFeederId(null);
					if (StrKit.isNotBlank(productDate)) {
						feederStockInfo.setProductDate(new Date(Long.parseLong(productDate)));
						//feederStockInfo.setProductDate(DateKit.parse(productDate, "yyyy-MM-dd HH:mm:ss"));
					}
					if (StrKit.isNotBlank(maintainTime)) {
						feederStockInfo.setMaintainTime(new Date(Long.parseLong(maintainTime)));
						//feederStockInfo.setMaintainTime(DateKit.parse(maintainTime, "yyyy-MM-dd HH:mm:ss"));
					}
					feederStockInfo.setMaintainUser(maintainUser);
					feederStockInfo.setTemplateId(templateId);
					feederStockInfo.setCurrentUseQty(Convert.toBigDecimal(currentuseQty));
					feederStockInfo.setTotalUseQty(Convert.toBigDecimal(totaluseQty));
					feederStockInfo.setMaxUseQty(Convert.toBigDecimal(maxuseQty));
					feederStockInfo.setMaintainQty(Convert.toBigDecimal(maintainQty));
					feederStockInfo.setRemainQty(Convert.toBigDecimal(remainQty));
					feederStockInfo.setMaxUseDay(Convert.toBigDecimal(maxUseDay));
					feederStockInfo.setMaintainDay(Convert.toBigDecimal(maintainDay));
					feederStockInfo.setRemainDay(Convert.toBigDecimal(remainDay));
					feederStockInfo.setMemo(memo);
					feederStockInfo.setCreateUser(userId);
					daoSupport.insert(feederStockInfo);
					TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
							"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
					//添加T_FEEDER_SN_LOG 数据
					String feederSnLogId = IdKit.getSortedID();
					FeederSnLog feederSnLog = new FeederSnLog();
					feederSnLog.setId(feederSnLogId);
					feederSnLog.setDataAuth(userPrincipal.getDataAuth());
					feederSnLog.setDeptId(userPrincipal.getDeptId());
					feederSnLog.setCreateTime(DateKit.currentTime());
					feederSnLog.setCreateUser(userPrincipal.getUserId());
					feederSnLog.setFeederSn(feederSn);
					feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
					feederSnLog.setFeederType(feederStockInfo.getFeederType());
					feederSnLog.setOperateType("新增");
					feederSnLog.setStatus("1");
					feederSnLog.setEmpName(userPrincipal.getLoginName());
					daoSupport.insert(feederSnLog);

				}
				isMap.put("printList", chanelCodesList.toArray());
			}

//			if ("Y".equals(isPrint)) {
//				// 若打印标签标志不为空 则调用SaveReprintCodeInfo getLabelDetailInfo
//				// JSONArray jsonArray = new JSONArray(itemSns);
//
//				isFlag = "success";
//				isMap.put("labelList", labelList);
//				
//			}
			String alertMsg1 = "新增成功";
			isMap.put("alertMsg", CommonMethod.msgPopData(alertMsg1).get("alertMsg"));
			isMap.put("title", CommonMethod.msgPopData(alertMsg1).get("title"));
			isMap.put("width", CommonMethod.msgPopData(alertMsg1).get("width"));
			isMap.put("height", CommonMethod.msgPopData(alertMsg1).get("height"));
			isMap.put("time", CommonMethod.msgPopData(alertMsg1).get("time"));
			isMap.put("feederSnList", feederSnList);
			isFlag = "success";

		} catch (Exception e) {
			LOGGER.error("新增失败:",e);
			isMap.put("msg", "新增失败");
			isMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			return isMap;
		}
		isMap.put("msg", isFlag);
		isMap.put("code", ResponseCode.SUCCESS.getCode());
		return isMap;
	}

	/**
	 * 修改FEEDER库存信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月11日 下午4:31:49
	 */
	@Override
	public Map<String, Object> editFeederInfo(Map<String, Object> paramMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		String loginName = userPrincipal.getLoginName();
		Map<String, Object> resMap = new HashMap<>();
		try {	
			String feederSpec = Convert.toStr(paramMap.get("feederSpec"),"");
			String feederSn = Convert.toStr(paramMap.get("feederSn"),"");
			String feederType = Convert.toStr(paramMap.get("feederType"),"");
			String feederId = Convert.toStr(paramMap.get("feederId"),"");
			String productDate = Convert.toStr(paramMap.get("productDate"),"");

			String remainQty = Convert.toStr(paramMap.get("remainQty"),"");
			String maxUseDay = Convert.toStr(paramMap.get("maxUseDay"),"");
			String maintainDay = Convert.toStr(paramMap.get("maintainDay"),"");
			String remainDay = Convert.toStr(paramMap.get("remainDay"),"");
			String memo = Convert.toStr(paramMap.get("memo"),"");
			String maintainTime = Convert.toStr(paramMap.get("maintainTime"),"");
			String maintainUser = Convert.toStr(paramMap.get("maintainUser"),"");
			String templateId = Convert.toStr(paramMap.get("templateId"),"");
			String currentuseQty = Convert.toStr(paramMap.get("currentuseQty"),"");
			String totaluseQty = Convert.toStr(paramMap.get("totaluseQty"),"");
			String maxuseQty = Convert.toStr(paramMap.get("maxuseQty"),"");
			String maintainQty = Convert.toStr(paramMap.get("maintainQty"),"");
			String id =  Convert.toStr(paramMap.get("id"),"");
			// 单通道
			String baone = Convert.toStr(paramMap.get("baone"), "");
			// 左通道
			String batwo1 = Convert.toStr(paramMap.get("batwo1"), "");
			// 右通道
			String batwo2 = Convert.toStr(paramMap.get("batwo2"), "");
			// 中通道
			String bathe = Convert.toStr(paramMap.get("bathe"), "");
			// 唯一性校验
			// feederId唯一性校验
			if (StrKit.isNotBlank(feederId)) {
				int count = getFeederStockInfoByFeederIdEdit(feederId, dataAuth, id);
				if (count > 0) {
					resMap.put("msg", "同一组织机构，FeederId不能相同");
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					return resMap;
				}
			}
			IWrapper<FeederChanelInfo> feederChanelInfoWrapper = WrapperBuilder.create(FeederChanelInfo.class);
			feederChanelInfoWrapper.eq(FeederChanelInfo::getFeederId, id);
			daoSupport.delete(feederChanelInfoWrapper);
			TableOperateLoger.SaveTablerOperateLog("T_FEEDER_CHANEL_INFO", dataAuth, userId, loginName, "1", id,
					"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", id, "1");
			
			FeederChanelInfo feederChanelInfo = new FeederChanelInfo();
			// 通道
			String id1 = IdKit.simpleUUID();
			feederChanelInfo.setId(id1);
			feederChanelInfo.setCreateUser(userId);
			feederChanelInfo.setFeederId(id);
			feederChanelInfo.setFeederSn(feederSn);
			feederChanelInfo.setDataAuth(dataAuth);
			
			if (feederType.equals("1")) {
				// 单通道
				feederChanelInfo.setChanelSn("1");
				feederChanelInfo.setChanelCode(feederSn + baone);
				daoSupport.insert(feederChanelInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
			
			} else if (feederType.equals("2")) {
				// 双通道
				feederChanelInfo.setId(id1);
				feederChanelInfo.setChanelCode(feederSn + batwo1);
				feederChanelInfo.setChanelSn("1");
				daoSupport.insert(feederChanelInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
				// 通道
				id1 = IdKit.simpleUUID();
				feederChanelInfo.setId(id1);
				feederChanelInfo.setChanelCode(feederSn + batwo2);
				feederChanelInfo.setChanelSn("3");
				daoSupport.insert(feederChanelInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
			} else if (feederType.equals("3")) {
				// 三通道
				feederChanelInfo.setId(id1);
				feederChanelInfo.setChanelCode(feederSn + batwo1);
				feederChanelInfo.setChanelSn("1");
				daoSupport.insert(feederChanelInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
				// 通道
				id1 = IdKit.simpleUUID();
				feederChanelInfo.setId(id1);
				feederChanelInfo.setChanelCode(feederSn + batwo2);
				feederChanelInfo.setChanelSn("3");
				daoSupport.insert(feederChanelInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
				// 通道
				id1 = IdKit.simpleUUID();
				feederChanelInfo.setId(id1);
				feederChanelInfo.setChanelCode(feederSn + bathe);
				feederChanelInfo.setChanelSn("2");
				daoSupport.insert(feederChanelInfo);
				TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
						"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
			}
			FeederStockInfo feederStockInfo = new FeederStockInfo();
			feederStockInfo.setId(id);
			feederStockInfo.setDataAuth(dataAuth);
			feederStockInfo.setFeederType(feederType);
			feederStockInfo.setFeederSpec(feederSpec);
			feederStockInfo.setFeederId(feederId);
			if (StrKit.isNotBlank(productDate)) {
				feederStockInfo.setProductDate(new Date(Long.parseLong(productDate)));
				//feederStockInfo.setProductDate(DateKit.parse(productDate, "yyyy-MM-dd HH:mm:ss"));
			}
			if (StrKit.isNotBlank(maintainTime)) {
				feederStockInfo.setMaintainTime(new Date(Long.parseLong(maintainTime)));
				//feederStockInfo.setMaintainTime(DateKit.parse(maintainTime, "yyyy-MM-dd HH:mm:ss"));
			}
			feederStockInfo.setMaintainUser(maintainUser);
			feederStockInfo.setTemplateId(templateId);
			feederStockInfo.setCurrentUseQty(Convert.toBigDecimal(currentuseQty));
			feederStockInfo.setTotalUseQty(Convert.toBigDecimal(totaluseQty));
			feederStockInfo.setMaxUseQty(Convert.toBigDecimal(maxuseQty));
			feederStockInfo.setMaintainQty(Convert.toBigDecimal(maintainQty));
			feederStockInfo.setRemainQty(Convert.toBigDecimal(remainQty));
			feederStockInfo.setMaxUseDay(Convert.toBigDecimal(maxUseDay));
			feederStockInfo.setMaintainDay(Convert.toBigDecimal(maintainDay));
			feederStockInfo.setRemainDay(Convert.toBigDecimal(remainDay));
			feederStockInfo.setMemo(memo);
			feederStockInfo.setCreateUser(userId);
			daoSupport.update(feederStockInfo);
			TableOperateLoger.SaveTablerOperateLog("T_SYS_TABLE_CHANGE_LOG", dataAuth, userId, loginName, "1", JsonKit.toJson(feederChanelInfo),
					"moredev.productionctrl.feederinfo.web.controller.FeederStockInfoCtl", feederChanelInfo.getId(), "1");
			//添加T_FEEDER_SN_LOG 数据
			String feederSnLogId = IdKit.getSortedID();
			FeederSnLog feederSnLog = new FeederSnLog();
			feederSnLog.setId(feederSnLogId);
			feederSnLog.setDataAuth(userPrincipal.getDataAuth());
			feederSnLog.setDeptId(userPrincipal.getDeptId());
			feederSnLog.setCreateTime(DateKit.currentTime());
			feederSnLog.setCreateUser(userPrincipal.getUserId());
			feederSnLog.setFeederSn(feederSn);
			feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
			feederSnLog.setFeederType(feederStockInfo.getFeederType());
			feederSnLog.setOperateType("新增");
			feederSnLog.setStatus("1");
			feederSnLog.setEmpName(userPrincipal.getLoginName());
			daoSupport.insert(feederSnLog);
		} catch (Exception e) {
			LOGGER.error("修改失败:",e);
			resMap.put("msg", "修改失败");
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			return resMap;
		}
		resMap.put("msg", "修改成功");
		resMap.put("code", ResponseCode.SUCCESS.getCode());
		return resMap;
	}

	/**
	 * 获取FEEDER维修确认信息
	 *
	 * @param paramMap
	 * @return
	 * @author mkc
	 * @since 2023年8月15日 上午10:51:49
	 */
	@Override
	public Map<String, Object> getFeederRepairMap(Map<String, Object> paramMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		Map<String, Object> resMap = new HashMap<>();

		String areasn = Convert.toStr(paramMap.get("areasn"));
		String status = Convert.toStr(paramMap.get("status"));
		//1 保养
		String isType = Convert.toStr(paramMap.get("isType"));
		List<Map<String, Object>> feederList = new ArrayList<>();
		List<Map<String, Object>> feederList1 = new ArrayList<>();
		try {
			if (StrKit.isNotBlank(areasn)) {
				String[] snarr = areasn.split(",");
                for (String feederSn : snarr) {
                    if (StrKit.isNotBlank(isType) && "1".equals(isType)) {
                        feederList = feederStockInfoDao.getFeederInfo(dataAuth, feederSn, status);
                    } else {
                        feederList = feederStockInfoDao.getFeederRepairInfo(dataAuth, feederSn, status);
                    }
                    if (StrKit.equals("5", status)||StrKit.equals("4", status)) {
                    	 if (feederList != null && !feederList.isEmpty()) {
                             feederList1.add(feederList.get(0));
                         }
					}else {
						 if (feederList != null && !feederList.isEmpty()) {
                             feederList1=feederList;
                         }
					}
                   

                }
			} else {
				feederList1 = feederStockInfoDao.getFeederRepairInfo(dataAuth, null, status);
			}
			feederList1 = MapKeyToUpperCase.upperCaseMapList(feederList1);
			for(Map<String,Object> feederMap : feederList1) {
				String fileInfo = Convert.toStr(feederMap.get("FILE_INFO"));
				String imageInfo = Convert.toStr(feederMap.get("IMAGE_INFO"));
				if(StrKit.isNotBlank(fileInfo)) {
					List<UploadFile> fileList = ServiceFacade.getFileService().getUploadFilesByGroupId(fileInfo);
					feederMap.put("FILE_INFO", fileList);
				}
				if(StrKit.isNotBlank(imageInfo)) {
					List<UploadFile> imageList = ServiceFacade.getFileService().getUploadFilesByGroupId(imageInfo);
					feederMap.put("IMAGE_INFO", imageList);
				}
			}
			resMap.put("msg", "获取成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("data", feederList1);
			return resMap;
		} catch (Exception e) {
			LOGGER.error("获取失败:", e);
			resMap.put("msg", "获取失败");
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
			return resMap;
		}
	}

}
