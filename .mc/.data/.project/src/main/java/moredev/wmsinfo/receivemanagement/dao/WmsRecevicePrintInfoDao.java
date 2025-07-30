package moredev.wmsinfo.receivemanagement.dao;

import java.util.List;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;
import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintInfo;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintLog;

/**
 * 描述：打印SN信息表接口服务DAO类
 * 
 * @author yjh 2023-11-23
 */
public interface WmsRecevicePrintInfoDao extends BaseDao<WmsReceivePrintInfo>{
	
	/**
	 * 获取物料拓展表的信息以及最小包装数
	 * @author yjh
	 * @param itemCodeId
	 * @return
	 */
	public CoItemExtend getItemExtendInfoByItemCodeId(String itemCodeId,String dataAuth);
	
	/**
	 * 获取超收发信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public WmsMateriaexcessreceivepic getExcessInfo(String abcType, String dataAuth);
	
	/**
	 * 根据条码类型获取默认的条码规则
	 * @author yjh
	 * @param itemCodeId
	 * @return
	 */
	public String getSnGenRuleIdByType(String type,String dataAuth);
	
	/**
	 * 批量保存打印信息
	 * @author yjh
	 * @param reveivePrintInfoList
	 * @param reveivePrintLogList
	 * @param midItemList
	 * @return
	 */
	public void saveBatchPrintInfo(List<WmsReceivePrintInfo> reveivePrintInfoList,List<WmsReceivePrintLog> reveivePrintLogList,List<WmsMidItem> midItemList);
	
	/**
	 *  根据打印单据的单据类型获取是否超收发信息
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public WmsDocType getExcessInfoByDocType(String docType, String dataAuth);
	
	/**
	 * 根据物料ID和入库单号，获取该物料在入库单中的已打印总数量和计划总数量
	 * @author yjh
	 * @param docNo
	 * @param ItemCodeId
	 * @param dataAuth
	 * @return
	 */
	public WmsReceiveItem getReceiveItemGroupByDocNoAndItemCodeID(String docNo, String ItemCodeId, String dataAuth);
	
	/**
	 * 批量更新采购入库单内，相同的物料的已打印数量
	 * 该方法会动态的计算已打印数量
	 * @author yjh
	 * @param receiveItem
	 * @return
	 */
	public void updateBatchReceiveItemPrintQty(WmsReceiveItem receiveItem);
	
	/**
	 * 根据采购入库单和物料料号id，获取物料的项次
	 * 该方法会动态的计算已打印数量
	 * @author yjh
	 * @param int
	 * @return
	 */
	public long getItemSeqNumByDocNo(String docNo,String itemCodeId, String dataAuth);
	
	/**
	 *  根据传入的物料SN集合更新打印时间
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public void updatePrintTimeBySnList(List snList, String dataAuth);
}
