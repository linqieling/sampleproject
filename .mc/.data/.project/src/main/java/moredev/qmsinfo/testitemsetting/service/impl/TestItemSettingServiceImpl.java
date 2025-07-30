package moredev.qmsinfo.testitemsetting.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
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

import moredev.common.cls.command.MultilingualUtil;
import moredev.qmsinfo.testitemsetting.dao.TestItemSettingDao;
import moredev.qmsinfo.testitemsetting.service.TestItemSettingService;

/**
 * @ClassName 检验项目设置 -业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年10月11日
 */

@Service
public class TestItemSettingServiceImpl implements TestItemSettingService{
	
	@Autowired
	TestItemSettingDao testItemSettingDao;

	@Override
	public Response qmInspectTempletCopy(Map<String, Object> map) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			//获取基础信息
			String deptId = userPrincipal.getDeptId();
			String dataAuth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			//检验想项目设置id
			String settingId = IdKit.getSortedID();	
			String settingType = StrKit.toString(map.get("settingType"));		
			String settingName = StrKit.toString(map.get("settingName"));
			int count =testItemSettingDao.queryItemSettingName(settingName,dataAuth);
			if (count >0) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						MultilingualUtil.handleLanguage("设置名称已存在，请重新填写"));
			}
			String testStep = StrKit.toString(map.get("testStep"));
			String itemCodeId = StrKit.toString(map.get("itemCodeId"));			
			String itemGenre = StrKit.toString(map.get("itemGenre"));		
			String custId = StrKit.toString(map.get("custId"));			
			String itemModel = StrKit.toString(map.get("itemModel"));		
			String supplierId = StrKit.toString(map.get("supplierId"));
			String groupCode = StrKit.toString(map.get("groupCode"));	
			List<Map<String, Object>> testSettingSubList=(List<Map<String, Object>>)map.get("tableTestItemDetail");
			for (int i = 0; i < testSettingSubList.size(); i++) {
				QmTestItemSettingSub qmTestItemSettingSub = JsonKit.fromJsonI18n(JsonKit.toJson(testSettingSubList.get(i)),QmTestItemSettingSub.class);
				qmTestItemSettingSub.setId(IdKit.getSortedID());
				qmTestItemSettingSub.setDeptId(deptId);
				qmTestItemSettingSub.setDataAuth(dataAuth);
				qmTestItemSettingSub.setCreateTime(DateKit.currentTime());
				qmTestItemSettingSub.setCreateUser(userId);
				qmTestItemSettingSub.setItemSettingId(settingId);
				testItemSettingDao.addQmTestItemSettingSub(qmTestItemSettingSub);
				
			}
			
			QmTestItemSetting qmTestItemSetting =new QmTestItemSetting();
			qmTestItemSetting.setId(settingId);
			qmTestItemSetting.setDeptId(deptId);
			qmTestItemSetting.setDataAuth(dataAuth);
			qmTestItemSetting.setCreateTime(DateKit.currentTime());
			qmTestItemSetting.setCreateUser(userId);
			qmTestItemSetting.setSettingType(settingType);
			qmTestItemSetting.setSettingName(settingName);
			qmTestItemSetting.setTestStep(testStep);
			qmTestItemSetting.setItemCodeId(itemCodeId);
			qmTestItemSetting.setItemGenre(itemGenre);
			qmTestItemSetting.setCustId(custId);
			qmTestItemSetting.setItemModel(itemModel);
			qmTestItemSetting.setSupplierId(supplierId);
			qmTestItemSetting.setGroupCode(groupCode);
			testItemSettingDao.addQmTestItemSetting(qmTestItemSetting);
			transactionManager.commit(transactionStatus);
			// 事务提交
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("复制成功", "default_module"));

	}

}
