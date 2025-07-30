package moredev.productionctrl.technology.ecnchangemanage.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnInfo;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnItem;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnProduct;

public interface IECNChangeManagDao extends BaseDao<CoEcnInfo>{
	
	/**
	 * @Description: 获取工单物料信息
	 * @param modelId 产品bomId
	 * @param projectNo 工单号
	 * @param itemCode 物料料号
	 * @param dataAuth 组织机构
	 * @param pager 分页
	 * @return
	 */
	PagingResult<Map<String, Object>> getProjectDetails(String modelId,String projectNo,String itemCode,String dataAuth,Pager pager);

	/**
	 * @Description: 新增ECN主表信息
	 * @param coEcnInfo
	 */
	void insertEcnInfo(CoEcnInfo coEcnInfo);
	
	/**
	 * @Description: 新增ECN物料信息
	 * @param coEcnItem
	 */
	void insertEcnItem(CoEcnItem coEcnItem);
	
	/**
	 * @Description: 新增ECN产品处理方式
	 * @param coEcnProduct
	 */
	void insertEcnProduct(CoEcnProduct coEcnProduct);
	
	/**
	 * @Description: 获取ECN物料信息
	 * @param ecnId
	 * @param changeType
	 * @return
	 */
	List<Map<String,Object>> getEcnItem(String ecnId,String changeType);
	
	/**
	 * @Description: 修改ECN主表信息
	 * @param coEcnInfo
	 */
	void editEcnInfo(CoEcnInfo coEcnInfo);
	
	/**
	 * @Description: 删除ECN物料信息
	 * @param ecnId
	 */
	void deleteEcnItem(String ecnId);
	
	/**
	 * @Description: 删除ECN产品处理方式
	 * @param ecnId
	 */
	void deleteEcnProduct(String ecnId);
	
	/**
	 * 
	 * @MethodName: updateFileGroupId
	 * @Description:自定义页面,上传附件的时候,调用.设置文件关联关系
	 * @param fileGroupId 文件分组id
	 * @param fileId  文件id
	 */
	void updateFileGroupId(String fileGroupId,String fileId);
	
	/**
	 * 
	 * @param ecnId
	 * @return
	 */
	Map<String,Object> getFileGroupId(String ecnId);
	
	/**
	 * @Description: 获取文件路径
	 * @param fileGroupId
	 * @return
	 */
	List<Map<String,Object>> getFilePath(String fileGroupId);
	
	/**
	 * @Description: 删除ecn主表信息
	 * @param ecnId
	 */
	void deleteEcnInfo(String ecnId);
	
	/**
	 * @Description: 删除ecn主表信息
	 * @param ecnId
	 */
	void updateEcnState(String ecnId,String ecnState);
	
	
	Object getStockInfo(String modelCode, String dataAuth);

	Object getProQty(String modelCode, String dataAuth);

	Object getOutInfo(String modelCode, String dataAuth);
}
