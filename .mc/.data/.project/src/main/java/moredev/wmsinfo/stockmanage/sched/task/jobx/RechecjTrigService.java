package moredev.wmsinfo.stockmanage.sched.task.jobx;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
 * @ClassName  库存复检触发器业务类
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月15日下午1:48:29
 */
public class RechecjTrigService {
	BussRecheckTrigInfo bussRecheckTrigInfo=new BussRecheckTrigInfo();
	/**@Description: TODO 查询库存信息
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午9:26:12
	 */
	public List<Map<String, Object>> getRecheckItemList() {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussRecheckTrigInfo.getRecheckItemList();
		
		
		return list;
	}
	/**@Description: TODO 查询参数配置信息
	 * @param dataAuth
	 * @return
	 * @return Map<String,Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午9:26:31
	 */
	public Map<String, Object> getUser(String dataAuthStr) {
		// TODO Auto-generated method stub
		Map<String, Object> map =bussRecheckTrigInfo.getUser(dataAuthStr);
		return map;
	}
	/**@Description: TODO 调用生成检验批的存储过程
	 * @param dataAuth 组织机构
	 * @param itemCode 物料code
	 * @param itemSn  物料SN
	 * @param itemQty   物料数量
	 * @param docNo    复检单据号
	 * @param testStep  检验阶别
	 * @param whcode 仓库编号
	 * @param deptId  部门id
	 * @param loginName 登录名
	 * @param languages 语言
	 * @return
	 * @return List<Object>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午9:27:03
	 */
	public Object[] saveBatch(String dataAuth, String itemCode, String itemCodeId,String itemSn, String itemQty, String docNo,
			String testStep, String whcode,String deptId,String loginName,String languages) {
		// TODO Auto-generated method stub
		String proc = "P_QM_SAVE_BATCH"; //存储过程名
		//输入参数  inArgIndexValueMap
		Map<Integer, Object> inArgIndexValueMap = new HashMap<>();
		inArgIndexValueMap.put(1, testStep); 
		inArgIndexValueMap.put(2, deptId);  
		inArgIndexValueMap.put(3, itemCode);
		inArgIndexValueMap.put(4, itemCodeId);
		inArgIndexValueMap.put(5, itemSn); 
		inArgIndexValueMap.put(6, itemQty); 
		inArgIndexValueMap.put(7, docNo); 
		inArgIndexValueMap.put(8, loginName); 
		inArgIndexValueMap.put(9, dataAuth); 
		inArgIndexValueMap.put(10, whcode); 
		inArgIndexValueMap.put(11, "1"); 
		inArgIndexValueMap.put(12, "3"); 
		inArgIndexValueMap.put(13, languages); 
		//输出参数outIndexTypeMap
		Map<Integer, Integer> outIndexTypeMap = new HashMap<>();
		outIndexTypeMap.put(14,Types.VARCHAR);
		outIndexTypeMap.put(15,Types.VARCHAR);
		Object[] res=ServiceFacade.getDaoSupport().executeProcedure(proc,inArgIndexValueMap,outIndexTypeMap);
		return res;
	}
	/**@Description: TODO 保存检验母本信息
	 * @param uuid  主键
	 * @param iqcDoc  检验单号
	 * @param itemSn 物料sn
	 * @param qty   物料数量
	 * @param userPrincipal 登录信息
	 * @param dataAuthStr  组织机构
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午11:10:27
	 */
	public void saveInspectParentInfo(String uuid, String iqcDoc, String itemSn, String qty, String userId,String dept,
			String dataAuthStr) {
			QmInspectParentInfo qmInspectParentInfo=new QmInspectParentInfo();
			qmInspectParentInfo.setId(uuid);
			qmInspectParentInfo.setDocId(iqcDoc); //检验单号
			qmInspectParentInfo.setItemSn(itemSn); //物料号
			qmInspectParentInfo.setItemQty(new BigDecimal(qty)); //物料数量
			qmInspectParentInfo.setCreateTime(DateKit.currentTime()); //创建时间
			qmInspectParentInfo.setCreateUser(userId); //创建人
			qmInspectParentInfo.setDeptId(dept);
			qmInspectParentInfo.setDataAuth(dataAuthStr);
			ServiceFacade.getDaoSupport().insert(qmInspectParentInfo);

		
	}
	/**@Description: TODO 保存库存复检单物料详情
	 * @param uuid  主键
	 * @param poDocId 检验单号
	 * @param itemSn 物料sn
	 * @param qty    物料数量
	 * @param dataAuthStr 组织机构
	 * @param itemLot  物料批次号
	 * @param whCodeStr 仓库编号
	 * @param isInspect  是否送检
	 * @param qcStatus  品质状态
	 * @param districtCode  库区编码
	 * @param storageCode  库位编码
	 * @param userPrincipal 登录信息
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 上午11:54:11
	 */
	public void saverecheckDocDetail(String uuid, String poDocId, String itemSn, String qty, String dataAuthStr,
			String itemLot, String whCodeStr, String isInspect, String qcStatus, String districtCode,
			String storageCode, String userId,String dept) {
		RecheckDetail recheckDetail =new RecheckDetail();
		recheckDetail.setId(uuid);
		recheckDetail.setDocId(poDocId);
		recheckDetail.setItemQty(new BigDecimal(qty));
		recheckDetail.setDataAuth(dataAuthStr);
		recheckDetail.setItemSn(itemSn);
		recheckDetail.setItemLot(itemLot);
		recheckDetail.setWhId(whCodeStr);
		recheckDetail.setIsInspect(isInspect);
		recheckDetail.setQcStatus(qcStatus);
		recheckDetail.setDistrictId(districtCode);
		recheckDetail.setStorageId(storageCode);
		recheckDetail.setCreateTime(DateKit.currentTime());
		recheckDetail.setCreateUser(userId);
		recheckDetail.setDeptId(dept);
		ServiceFacade.getDaoSupport().insert(recheckDetail);				
	}
	/**@Description: TODO 根据物料sn修改库存状态
	 * @param status 状态
	 * @param itemSn 物料sn
	 * @param dataAuthStr 组织机构
	 * @param userPrincipal 登录信息
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 下午2:04:03
	 */
	public void editItemSn(String status, String itemSn, String dataAuthStr, String userId) {
		
		bussRecheckTrigInfo.editItemSn(status,itemSn,dataAuthStr,userId);
	}
	/**@Description: TODO methods
	 * @param poDocId 复检单id
	 * @param poDoc   复检单据号 
	 * @param iqcDoc  检验单号
	 * @param testStep 检验阶别
	 * @param itemCode  物料料号
	 * @param sumQty   物料数量
	 * @param docSource 单据来源
	 * @param userPrincipal 登录信息
	 * @param dataAuthStr 组织机构
	 * @param itemId 物料ID
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月27日 下午2:41:43
	 */
	public void saveRecheckDoc(String poDocId, String poDoc, String iqcDoc, String testStep, String itemCode,
			int sumQty, String docSource, String userId,String dept,String dataAuthStr,String itemId) {
		// TODO Auto-generated method stub
		RecheckDoc recheckDoc =new RecheckDoc();
		recheckDoc.setId(poDocId);
		recheckDoc.setDocNo(poDoc);
		recheckDoc.setTestDoc(iqcDoc);
		recheckDoc.setTestStep(testStep);
		//recheckDoc.setItemCode(itemCode);
		recheckDoc.setItemQty(new BigDecimal(sumQty));
		recheckDoc.setDocSource(docSource);
		recheckDoc.setDataAuth(dataAuthStr);
		recheckDoc.setCreateTime(DateKit.currentTime());
		recheckDoc.setCreateUser(userId);
		recheckDoc.setItemCodeId(itemId);
		recheckDoc.setMemo("库存复检触发器生成的");
		recheckDoc.setDeptId(dept);
		ServiceFacade.getDaoSupport().insert(recheckDoc);		
	}

}
