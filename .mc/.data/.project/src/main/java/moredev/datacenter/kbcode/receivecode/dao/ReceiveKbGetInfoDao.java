package moredev.datacenter.kbcode.receivecode.dao;

import java.util.List;

import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocItemQty;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocPutawayInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocSlow;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocStatus;


public interface ReceiveKbGetInfoDao {

	/**查询收料看板_采购入库单信息
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbReceiveDocInfo> getKbReceiveDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**收料看板_当天单据的状态占比
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbReceiveDocStatus> getkbReceiveDocStatuByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**收料看板_当天收料物料的数量TOP5
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbReceiveDocItemQty> getkbReceiveDocSlowByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**收料看板_当天单据收料耗时TOP5H
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbReceiveDocSlow> getKbReceiveDocSlowsByAreaIdAndDataAuth(String areaId, String dataAuth);

	/**收料看板_当天待上架清单
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	List<KbReceiveDocPutawayInfo> getKbReceiveDocPutawayInfosByAreaIdAndDataAuth(String areaId, String dataAuth);

}
