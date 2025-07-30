
package com.more.mes.base.emp.func;

import com.more.buss.db.prduct.model.EmpSkillInfo;
import com.more.fw.api.buss.service.FuncService;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import net.bytebuddy.asm.Advice.This;
import sync.SyncItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * 员工技能管理---新增
 * @author 罗青寒
 *@date 2022-11-16
 */
public class EmpSkillInfoAdd implements FuncService
{

	private static final Logger LOGGER = LoggerFactory.getLogger(SyncItem.class);
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	private final Log log = LogFactory.getLog(This.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	//获取信息
    	HttpServletRequest request = context.getRequest();
    	String requestPostData = context.getRequestPostData(request);
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	String userId = context.getUserPrincipal().getUserId();
    	JSONObject jsonStr = null;
    	if(StrKit.isNotEmpty(requestPostData)) {
    		jsonStr = new JSONObject(requestPostData);
	    }else {
			return (T) Result.fail("参数不能为空");
		}
    	DaoSupport daoSupport = context.getDaoSupport();
    	try {
    		//获取员工技能信息
        	String empId = jsonStr.optString("empId");
        	String empSkillInfoStr = jsonStr.optString("empSkillInfo");
        	List<Map<String, Object>> empSkillInfoMap =(List<Map<String, Object>>)JsonKit.fromJson(empSkillInfoStr, Object.class);
        	if(CollectionUtils.isEmpty(empSkillInfoMap)) {
        		return (T) Result.fail("请至少添加一条明细信息");
        	}
        	//判断该员工是否已经添加技能管理
        	// Editer: YJH | 2023/12/18 | 任务【4913】 员工技能管理调整为wisfomr模式 | 员工技能要绑定组织机构
        	String sql = "SELECT * FROM T_EMP_SKILL_INFO WHERE EMP_ID=? AND DATA_AUTH = ? ";
        	List<EmpSkillInfo> queryForBeanList = daoSupport.queryForBeanList(sql, new Object[] {empId, dataAuth},EmpSkillInfo.class);
        	if(queryForBeanList.size() != 0) {
        		return (T)Result.fail("该人员员工技能信息已存在");
        	}
			// 创建日期格式化对象
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        	for (Map<String, Object> map : empSkillInfoMap) {
				EmpSkillInfo empSkillInfo = new EmpSkillInfo();
				// 判断工序列表内是否有相同的工序
				String groupCode = StrKit.toString(map.get("groupCode"));
				List<String> listG = Arrays.asList(groupCode);
				Set<String> stringGroup = new HashSet<>(listG);
				if (listG.size() != stringGroup.size()) {
					return (T)Result.fail("重复提交相同的工序");
				}
				//获取工序信息(wx 2022-12-20 填坑补录信息) ,正常情况下获取到一个工序，一个组织机构一个工序编号
				List<CoGroup> group = daoSupport.queryForBeanList(" SELECT * FROM T_CO_GROUP WHERE GROUP_CODE = ? AND DATA_AUTH = ? ",new Object[] {groupCode,dataAuth}, CoGroup.class);
				if( group.size() != 1) {
					return (T)Result.fail("当前组织机构根据工序编码获取到多个工序");
				}
				
				String idString = IdKit.randomUUID().replaceAll("-", "");
				empSkillInfo.setId(idString);
				empSkillInfo.setDataAuth(dataAuth);
				empSkillInfo.setCreateUser(userId);
				empSkillInfo.setCreateTime(new Date());
				empSkillInfo.setGroupCode(groupCode);
				//wx begin

				empSkillInfo.setGroupId(group.get(0).getId());
				empSkillInfo.setGroupName(group.get(0).getGroupName());
				empSkillInfo.setProductStep(group.get(0).getProductStep());
				String startingTimeStr = StrKit.toString(map.get("startingTime"));
				String expirationTimeStr = StrKit.toString(map.get("expirationTime"));
				empSkillInfo.setStartingTime(sdf.parse(startingTimeStr));
				empSkillInfo.setExpirationTime(sdf.parse(expirationTimeStr));

				LOGGER.info("[员 工技能] 进入接口，参数信息 ---------------》111111111111111111111111111111");
				LOGGER.info("上岗时间：{}", startingTimeStr);
				LOGGER.info("[员工技能] 进入接口，参数信息 ---------------》2222222222222222222222222222222");
				//end
				empSkillInfo.setEmpId(empId);
				empSkillInfo.setSkillLevel(StrKit.toString(map.get("skillLevel")));
				empSkillInfo.setMemo(StrKit.toString(map.get("memo")));
				daoSupport.insert(empSkillInfo);
			}
        	return (T)Result.success("保存成功");
		} catch (Exception e) {
			// TODO: handle exception
			log.error("保存失败"+e.getMessage());
			return (T)Result.fail("保存失败"+e.getMessage());
		}
	}
}
