
package com.more.mes.base.qm.sample.qmsamplecode.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.qm.sample.qmsamplecode.dao.SampleCodeDao;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 保存样本大小字码数据
 * @Description 保存样本大小字码数据
 * @ClassName SaveSampleCodeServiceImpl   fb0cfd421e2946ce9df8ee41fb18dce0
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-18 yuqian 创建类
 */
public class SaveSampleCodeServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	try {
			Map<String, Object> dataMap = DataUtils.getAddData(context);
			UserPrincipal userPrincipal = context.getUserPrincipal();
			String dataAuth = DataUtils.getMapString(dataMap, "dataAuth");
			if(StringUtils.isBlank(dataAuth)) {
				dataAuth = userPrincipal.getDataAuth();
			}
			String testStep = DataUtils.getMapString(dataMap, "testStep");//检验阶别
			String sampleScheme = DataUtils.getMapString(dataMap,"sampleScheme");//抽样标准
			String isDel = DataUtils.getMapString(dataMap,"isDel");//删除标识
			if(dataMap == null || dataMap.size() == 0 || dataMap.get("sampleArr") == null) {
				return (T)Result.fail("参数为空");
			}
			List<Map<String, Object>> dataList = (List<Map<String, Object>>) dataMap.get("sampleArr");
			if(StringUtils.isAnyBlank(testStep,sampleScheme) || 
					(dataList == null || dataList.size() == 0)) {
				return (T)Result.fail("必传参数为空");
			}
			SampleCodeDao sampleCodeDao = new SampleCodeDao();
			sampleCodeDao.delSampleCode(testStep, sampleScheme, dataAuth);
			if(StringUtils.isNotBlank(isDel)) {
				return (T)Result.success("删除成功");
			}
			String userId = userPrincipal.getUserId();
			String deptId = userPrincipal.getDeptId();
			Map<String, String> resultMap = sampleCodeDao.batchSaveSampleCode(dataAuth, userId, new Date(), 
					deptId, dataList,testStep,sampleScheme);
			String msg = DataUtils.getString(resultMap, "msg");
			if(!msg.equals("1")) {
				return (T)Result.fail("操作失败，失败原因为：" + msg);
			}
			return (T)Result.success("操作成功");
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("操作失败，失败原因为：" + e.getMessage());
		}
	}
}
