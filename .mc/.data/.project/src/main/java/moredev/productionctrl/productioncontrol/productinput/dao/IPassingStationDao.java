package moredev.productionctrl.productioncontrol.productinput.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItem;
import moredev.productionctrl.productioncontrol.model.entity.WipDcItemInfo;
import moredev.productionctrl.productioncontrol.productinput.model.vo.PassStationVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

public interface IPassingStationDao extends BaseDao<WipTracking> {

	/**
	 * @Description: 获取在制信息
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Author: WZY
	 * @ChangeLog: 2023-4-7 WZY 创建方法
	 */
	PassStationVo getTrackIngInfo(String proSn, String dataAuth);

	int getPassProductt(String moNumer, String groupCode);

	int getLastNum(String scanSn);
	

	/**
	 * @Description: 获取数采信息
	 * @Param: modelCodeId 产品Id
	 * @Param: groupId 工序ID
	 * @Author: WZY
	 * @ChangeLog: 2023-4-07 WZY 创建方法
	 */
	CoTechDcItem getCoTechDcItem(String modelCodeId, String groupId);

	/**
	 * @param groupId
	 * @Description: 获取产品数采信息
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-4-10 WZY 创建方法
	 */
	List<WipDcItemInfo> getWipDcItemInfo(String proSn, String dataAuth, String groupId);

	/**
	 * @Description: 校验数采项目是否填写完毕
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-4-10 WZY 创建方法
	 */
	List<WipDcItemInfo> checkWipDcItemInfo(String proSn, String dataAuth);

	/**
	 * @Description: 获取明细数采信息
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Author: WZY
	 * @ChangeLog: 2023-4-10 WZY 创建方法
	 */
	List<WipDcItemInfo> getDcItemSubInfo(String tiId);

	/**
	 * @Description: 新增产品数采信息
	 * @Param: itemInfos 产品数采信息
	 * @Author: WZY
	 * @ChangeLog: 2023-4-10 WZY 创建方法
	 */
	void insertWipDcItemInfo(WipDcItemInfo[] itemInfos);

	/**
	 * @Description: 产品过站
	 * @Param: dataAuth 组织机构
	 * @Param: proSn 产品SN
	 * @Param: workStationId 工作中心ID
	 * @Param: workStationSn 工作中心SN
	 * @Param: loginName 登录名
	 * @Param: locale 语种
	 * @Param: moNumber 制令单
	 * @Param: isInput 是否投入
	 * @Param: nextGroupId 下个工序ID
	 * @Author: WZY
	 * @ChangeLog: 2023-4-10 WZY 创建方法
	 */
	String passSaveSnAct(String dataAuth, String proSn, String workStationId, String workStationSn, String loginName,
			String locale, String moNumber, String isInput, String nextGroupId);

	/**
	 * @Description: 校验不良代码
	 * @Param: dataAuth 组织机构
	 * @Param: workStationId 工作中心id
	 * @Param: workStationSn 工作中心SN
	 * @Param: proSn 产品SN
	 * @Param: loginName 登录名
	 * @Param: errorCode 不良代码
	 * @Param: local 语种
	 * @Return: List
	 * @Author: wzy
	 * @ChangeLog: 2023-05-08 hys 创建方法
	 * 
	 */
	Map<String, Object> scCheckEcAct(String dataAuth, String workStationId, String workStationSn, String proSn,
			String loginName, String errorCode, String local);

	String passSaveSnAct(String dataAuth, String proSn, String workStationId, String workStationSn, String loginName,
			String locale, String moNumber, String isInput, String nextGroupId, String errorCode);

	BigDecimal getPassStationNum(String groupId, String dataAuth);

}
