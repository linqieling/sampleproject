package moredev.datacenter.kbcode.receivecode.dao;

import java.util.List;

import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocItemQty;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocPutawayInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocSlow;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocStatus;


public interface ReceiveKbDao {

	/**
	 * 收料看板_采购入库单信息
	 * 
	 * @param areaId     仓库ID
	 * @param kbDataAuth 组织机构
	 */
	List<KbReceiveDocInfo> getReceiveDocInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**收料看板_添加采购入库单信息
	 * @param kbReceiveDocInfos
	 */
	void addReceiveDocInfo(List<KbReceiveDocInfo> kbReceiveDocInfos);

	/**
	 * 收料看板_删除采购入库单信息
	 */
	void deleteReceiveDocInfo(List<KbReceiveDocInfo> kbReceiveDocInfos);
	
	/**查询收料看板_采购入库单信息
	 * @return
	 */
	List<KbReceiveDocInfo> getKbReceiveDocInfo();

	/**收料看板_当天单据的状态占比
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbReceiveDocStatus> getReceiveDocStatusByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**收料看板_删除当天单据的状态占比
	 * @param kbReceiveDocInfos
	 */
	void deleteReceiveDocStatus(List<KbReceiveDocStatus> kbReceiveDocInfos);

	/**收料看板_添加当天单据的状态占比
	 * @param kbReceiveDocInfos
	 */
	void addReceiveDocStatus(List<KbReceiveDocStatus> kbReceiveDocInfos);
	
	/**查询 收料看板_当天单据的状态占比
	 * @return
	 */
	List<KbReceiveDocStatus> getKbReceiveDocStatus();

	/**收料看板_当天收料物料的数量TOP5
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbReceiveDocItemQty> getReceiveDocItemQtyByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**收料看板_删除当天收料物料的数量TOP5
	 * @param kbReceiveDocItemQties
	 */
	void deleteReceiveDocItemQty(List<KbReceiveDocItemQty> kbReceiveDocItemQties);

	/**收料看板_新增当天收料物料的数量TOP5
	 * @param kbReceiveDocItemQties
	 */
	void addReceiveDocItemQty(List<KbReceiveDocItemQty> kbReceiveDocItemQties);
	
	/**查询所有 收料看板_删除当天收料物料的数量TOP5
	 * @return
	 */
	List<KbReceiveDocItemQty> getKbReceiveDocItemQty();

	/**收料看板_当天单据收料耗时TOP5H
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbReceiveDocSlow> getReceiveDocSlowByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**收料看板_删除当天单据收料耗时TOP5H
	 * @param keDocSlows
	 */
	void deleteReceiveDocSlow(List<KbReceiveDocSlow> keDocSlows);

	/**收料看板_新增当天单据收料耗时TOP5H
	 * @param keDocSlows
	 */
	void addReceiveDocSlow(List<KbReceiveDocSlow> keDocSlows);
	
	/**收料看板_查询所有当天单据收料耗时TOP5H
	 * @return
	 */
	List<KbReceiveDocSlow> getKbReceiveDocSlow();


	/**收料看板_当天待上架清单
	 * @param areaId
	 * @param kbDataAuth
	 * @return
	 */
	List<KbReceiveDocPutawayInfo> getReceiveDocPutawayInfoByAreaIdAndDataAuth(String areaId, String kbDataAuth);

	/**收料看板_删除当天待上架清单
	 * @param kbReceiveDocPutawayInfos
	 */
	void deleteReceiveDocPutawayInfo(List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfos);

	/**收料看板_新增当天待上架清单
	 * @param kbReceiveDocPutawayInfos
	 */
	void addReceiveDocPutawayInfo(List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfos);

	/**
	 * 收料看板_查询所有当天待上架清单
	 * @return
	 */
	List<KbReceiveDocPutawayInfo> getKbReceiveDocPutawayInfo();


	





}
