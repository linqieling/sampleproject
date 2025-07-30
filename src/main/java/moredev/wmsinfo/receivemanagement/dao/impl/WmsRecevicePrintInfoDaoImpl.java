package moredev.wmsinfo.receivemanagement.dao.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.wms.materiaexcessreceivepic.WmsMateriaexcessreceivepic;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.wmsinfo.receivemanagement.dao.WmsRecevicePrintInfoDao;
import moredev.wmsinfo.receivemanagement.model.entity.WmsMidItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintInfo;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceivePrintLog;

/**
 * 描述：打印SN信息表接口服务DAO实现类
 * 
 * @author yjh 2023-11-23
 */
@Repository
public class WmsRecevicePrintInfoDaoImpl extends BaseDaoImpl<WmsReceivePrintInfo> implements WmsRecevicePrintInfoDao {

	/**
	 * 获取物料拓展表的信息以及最小包装数
	 * 
	 * @author yjh
	 * @param itemCodeId
	 * @return
	 */
	@Override
	public CoItemExtend getItemExtendInfoByItemCodeId(String itemCodeId, String dataAuth) {
		IWrapper<CoItemExtend> queryWrapper = WrapperBuilder.create(CoItemExtend.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(CoItemExtend::getItemId, itemCodeId).eq(CoItemExtend::getDataAuth, dataAuth);
		return daoSupport.find(queryWrapper);
	}

	/**
	 * 获取超收发信息
	 * 
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	public WmsMateriaexcessreceivepic getExcessInfo(String abcType, String dataAuth) {
		IWrapper<WmsMateriaexcessreceivepic> queryWrapper = WrapperBuilder.create(WmsMateriaexcessreceivepic.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsMateriaexcessreceivepic::getAbcType, abcType).eq(WmsMateriaexcessreceivepic::getDataAuth,
				dataAuth);
		return daoSupport.find(queryWrapper);
	}

	/**
	 * 根据条码类型获取默认的条码规则
	 * 
	 * @author yjh
	 * @param itemCodeId
	 * @return
	 */
	@Override
	public String getSnGenRuleIdByType(String type, String dataAuth) {
		String tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='7' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(tempSql, dataAuth);
		String snGenRuleId = "";// 条码打印规则Id
		if (null != list && !list.isEmpty()) {
			snGenRuleId = StrKit.toString(list.get(0).get("CREATE_RULE"));// 获取条码打印规则Id
		}
		return snGenRuleId;
	}

	/**
	 * 批量保存打印信息
	 * 
	 * @author yjh
	 * @param reveivePrintInfoList
	 * @param reveivePrintLogList
	 * @param midItemList
	 * @return
	 */
	@Override
	public void saveBatchPrintInfo(List<WmsReceivePrintInfo> receivePrintInfoList,
			List<WmsReceivePrintLog> receivePrintLogList, List<WmsMidItem> midItemList) {
		ServiceFacade.getDaoSupport().insertBatch(receivePrintInfoList);
		ServiceFacade.getDaoSupport().insertBatch(receivePrintLogList);
		ServiceFacade.getDaoSupport().insertBatch(midItemList);
	}

	/**
	 * 根据打印单据的单据类型获取超收发信息
	 * 
	 * @author yjh
	 * @param docType
	 * @param dataAuth
	 * @return
	 */
	@Override
	public WmsDocType getExcessInfoByDocType(String docType, String dataAuth) {
		IWrapper<WmsDocType> queryWrapper = WrapperBuilder.create(WmsDocType.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsDocType::getTypeSn, docType).eq(WmsDocType::getDataAuth, dataAuth);
		return daoSupport.find(queryWrapper);
	}

	/**
	 * 根据物料ID和入库单号，获取该物料在入库单中的已打印总数量和计划总数量
	 * 
	 * @author yjh
	 * @param docNo
	 * @param ItemCodeId
	 * @param dataAuth
	 * @return
	 */
	public WmsReceiveItem getReceiveItemGroupByDocNoAndItemCodeID(String docNo, String ItemCodeId, String dataAuth) {
		WmsReceiveItem receiveItem = null;
		List<WmsReceiveItem> receiveItemList = null;
		// 设置查询条件
		IWrapper<WmsReceiveItem> queryWrapper = WrapperBuilder.create(WmsReceiveItem.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsReceiveItem::getDocNo, docNo).eq(WmsReceiveItem::getItemCodeId, ItemCodeId)
				.eq(WmsReceiveItem::getDataAuth, dataAuth);
		// 获取该物料在入库单中的集合
		receiveItemList = daoSupport.findAll(queryWrapper);
		// 对集合进行累加操作，获取其已打印总数量和计划总数量
		for (int i = 0; i < receiveItemList.size(); i++) {
			if (!"".equals(receiveItem) && receiveItem != null) {
				receiveItem.setPlanQty(receiveItem.getPlanQty().add(receiveItemList.get(i).getPlanQty()));
				if ("".equals(receiveItem.getPrintQty()) || receiveItem.getPrintQty() == null) {
					receiveItem.setPrintQty(new BigDecimal(0));
				}
				if (!"".equals(receiveItemList.get(i).getPrintQty()) && receiveItemList.get(i).getPrintQty() != null)
					receiveItem.setPrintQty(receiveItem.getPrintQty().add(receiveItemList.get(i).getPrintQty()));
			} else {
				receiveItem = receiveItemList.get(i);
			}
		}

		return receiveItem;
	}

	/**
	 * 批量更新采购入库单内，相同的物料的已打印数量
	 * 
	 * @author yjh
	 * @param receiveItem
	 * @return
	 */
	public void updateBatchReceiveItemPrintQty(WmsReceiveItem receiveItem) {
		String docNo = receiveItem.getDocNo();// 入库单号
		String itemCodeId = receiveItem.getItemCodeId();// 获取物料料号ID
		String dataAuth = receiveItem.getDataAuth();// 组织权限

		// 先根据上述信息获取，需要更新的入库单集合
		List<WmsReceiveItem> receiveItemList = null;
		// 设置查询条件
		IWrapper<WmsReceiveItem> queryWrapper = WrapperBuilder.create(WmsReceiveItem.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsReceiveItem::getDocNo, docNo).eq(WmsReceiveItem::getItemCodeId, itemCodeId)
				.eq(WmsReceiveItem::getDataAuth, dataAuth).orderBy("ITEM_SEQ").orderBy("PRINT_QTY");
		// 获取该物料在入库单中的集合
		receiveItemList = daoSupport.findAll(queryWrapper);

		// 参数中获取的是 入库单的已打印数量实际上是总数
		BigDecimal totalPrintQTY = receiveItem.getPrintQty();
		// 然后根据计划内部计划数量与已打印的数量，已经物料行号（ITEM_SEQ）进行更新
		// 该列表是根据 物料行号（ITEM_SEQ）ASC 和 打印数量 DESC 排序的，所以打印数量的最大值一定在前面
		for (int i = 0; i < receiveItemList.size(); i++) {
			WmsReceiveItem wmsReceiveItem = receiveItemList.get(i);
			// 更新入库单的打印数量有2种情况

			if (!"".equals(wmsReceiveItem.getPrintQty()) && wmsReceiveItem.getPrintQty() != null) {
				// 1.不为空，或者为0
				// 1.1判断不为空的物料是否满足，先判断 是否有下一个数据，不存在就全加到上面
				// 判断是否有下一个数据
				if (i == receiveItemList.size() - 1) {
					// 如果已经是最后一条数据了，则把totalPrintQTY，全加到上面去,然后直接推出循环
					wmsReceiveItem.setPrintQty(wmsReceiveItem.getPrintQty().add(totalPrintQTY));
					break;
				} else {
					// 1.2判断 计划数量=已打印数量
					// 如果满足，则跳过，直接对下一个行号的物料进行更新
					// 如果不满足，则根据物料在采购入库单的行号进行更新，直到该行号的物料的计划数量=已打印数量，对下一个行号的物料进行更新
					// 如果已经相同了，且有下一条数据，就直接跳过
					if (wmsReceiveItem.getPlanQty().compareTo(wmsReceiveItem.getPrintQty()) == 0) {
						continue;// 直接进入下一次循环
					} else if (wmsReceiveItem.getPrintQty().compareTo(wmsReceiveItem.getPlanQty()) == 1) {
						// 1.3物料的打印数量都不为空,且存在超出情况
						// 理论上按照上面的逻辑，应该有存在一个超发的可能，及 原本打印的数量>计划数量
						// 业务上我们是允许超发的情况，这个时候要对之前超发的数量进行重新分配
						// 然后再次进去下一个循环
						totalPrintQTY = totalPrintQTY
								.add(wmsReceiveItem.getPrintQty().subtract(wmsReceiveItem.getPlanQty()));
						wmsReceiveItem.setPrintQty(wmsReceiveItem.getPlanQty());
						receiveItemList.set(i, wmsReceiveItem);
						continue;// 直接进入下一次循环
					} else {
						// 1.4如果上述情况都不发生，存在下一条数据，原本打印数量 < 计划数量
						// 已打印总数量 <= 然后在判断计划数量-原本已打印数量
						if (totalPrintQTY
								.compareTo(wmsReceiveItem.getPlanQty().subtract(wmsReceiveItem.getPrintQty())) < 1) {
							wmsReceiveItem.setPrintQty(totalPrintQTY.add(wmsReceiveItem.getPrintQty()));
							receiveItemList.set(i, wmsReceiveItem);
							totalPrintQTY = BigDecimal.valueOf(0);
							break;
						} else {// 已打印总数量 > 计划数量-原本已打印数量
							totalPrintQTY = totalPrintQTY
									.subtract(wmsReceiveItem.getPlanQty().subtract(wmsReceiveItem.getPrintQty()));
							wmsReceiveItem.setPrintQty(wmsReceiveItem.getPlanQty());
							receiveItemList.set(i, wmsReceiveItem);
							continue;// 直接进入下一次循环
						}
					}
				}
			} else {
				// 2.入库单已打印数量为空
				// 2.1如果已经是最后一条数据，且还是空的，则把totalPrintQTY，全加到上面去,然后直接推出循环
				if (i == receiveItemList.size() - 1) {
					wmsReceiveItem.setPrintQty(totalPrintQTY);
					break;
				} else {
					// 2.2不是最后一条数据，则根据物料在采购入库单的行号进行更新，直到该行号的物料的计划数量=已打印数量，对下一个行号的物料进行更新
					if (totalPrintQTY.compareTo(wmsReceiveItem.getPlanQty()) < 1) {
						// 2.1.1如果 已打印总数量 <= 当前采购单内该的计划数量，直接进行修改，并退出循环
						wmsReceiveItem.setPrintQty(totalPrintQTY);
						receiveItemList.set(i, wmsReceiveItem);
						break;
					} else {
						// 2.1.2如果 已打印总数量 > 当前采购单内该的计划数量，则先填满，然后总数量-去计划数量，然后继续循环
						totalPrintQTY = totalPrintQTY.subtract(wmsReceiveItem.getPlanQty());
						wmsReceiveItem.setPrintQty(wmsReceiveItem.getPlanQty());
						receiveItemList.set(i, wmsReceiveItem);
						continue;// 直接进入下一次循环
					}
				}

			}
		}
		if (!"".equals(receiveItemList) && receiveItemList != null)
			// 直接进行批量更新
			daoSupport.updateBatch(receiveItemList);
	}
	
	/**
	 * 根据采购入库单和物料料号，获取物料的项次数量
	 * 该方法会动态的计算已打印数量
	 * @author yjh
	 * @param int
	 * @return
	 */
	@Override
	public long getItemSeqNumByDocNo(String docNo,String itemCodeId, String dataAuth) {
		IWrapper<WmsReceiveItem> queryWrapper = WrapperBuilder.create(WmsReceiveItem.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsReceiveItem::getDocNo, docNo).eq(WmsReceiveItem::getItemCodeId, itemCodeId)
				.eq(WmsReceiveItem::getDataAuth, dataAuth);
		long ItemSeqNum = daoSupport.count(queryWrapper);
		return ItemSeqNum;
	}

	/**
	 *  根据传入的物料SN集合更新打印时间
	 * @author yjh
	 * @param resMap
	 * @return
	 */
	@Override
	public void updatePrintTimeBySnList(List snList, String dataAuth) {
		IWrapper<WmsReceivePrintInfo> receivePrintInfoQueryWrapper = WrapperBuilder.create(WmsReceivePrintInfo.class);
		IWrapper<WmsReceivePrintLog> receivePrintLogQueryWrapper = WrapperBuilder.create(WmsReceivePrintLog.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		WmsReceivePrintInfo receivePrintInfo = null;//临时打印信息对象
		WmsReceivePrintLog receivePrintLog = null;//临时打印日志对象
		List<WmsReceivePrintInfo> receivePrintInfoList = new ArrayList<WmsReceivePrintInfo>();//打印信息集合
		List<WmsReceivePrintLog> receivePrintLogList = new ArrayList<WmsReceivePrintLog>();//打印日志集合
		
		Date nowPrintTime = new Date();//创建一个统一的时间
		
		//根据SnList动态设置查询条件，并将找到的数据批量更新时间
		for(int i = 0; i < snList.size(); i++) {
			//打印信息表
			receivePrintInfoQueryWrapper.eq(WmsReceivePrintInfo::getItemSn, snList.get(i)).eq(WmsReceivePrintInfo::getDataAuth, dataAuth);
			receivePrintInfo = daoSupport.find(receivePrintInfoQueryWrapper);
			receivePrintInfo.setPrintTime(nowPrintTime);
			receivePrintInfoList.add(receivePrintInfo);
		}
		
		daoSupport.updateBatch(receivePrintInfoList);
	}
}
