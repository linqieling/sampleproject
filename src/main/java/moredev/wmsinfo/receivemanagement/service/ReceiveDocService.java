package moredev.wmsinfo.receivemanagement.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.receivemanagement.dao.ReceiveDocDao;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年12月9日 下午2:01:12
 */
public abstract class ReceiveDocService {

	private ReceiveDocDao receiveDocDao = new ReceiveDocDao();

	/**
	 * 
	 * @Description:1. 变更入库单状态为3（关结），更新关结时间，关结人字段 2.
	 *                 更新T_WMS_RECEIVE_ITEM中RECEIVE_DOC_ID为id的字段的数据状态为3（关结）
	 * @author hqj
	 * @date 2022年9月19日 下午2:27:41
	 * @param id
	 * @param userPrincipal
	 * @param userid
	 * @param dataAuth
	 */
	public void closeReceiveDocById(String id, UserPrincipal userPrincipal) {
		// 将单据关结
		receiveDocDao.closeDefectiveProductsReceiveById(id, userPrincipal);
		// 将单据中的物料行关结
		receiveDocDao.closeDefectiveProductsReceiveItemByDocId(id, userPrincipal);
		// 更新物料库存状态
		// receiveDocDao.updateReceiveSocInfoStatus(userPrincipal, id, "2");
	}

	/**
	 * 
	 * @Description:新增页面校验行号项次
	 * @author hqj
	 * @date 2022年11月3日 下午2:36:20
	 * @param children
	 */
	public void checkItemSeq(List<? extends InsertFormDomain> children) {
		Map<BigDecimal, List<String>> dictMap = new HashMap<BigDecimal, List<String>>();
		for (InsertFormDomain insertFormDomain : children) {
			BaseDomain domain = insertFormDomain.getDomain();
			if (domain instanceof WmsReceiveItem) {
				WmsReceiveItem receiveItem = (WmsReceiveItem) domain;
				BigDecimal itemSeq = receiveItem.getItemSeq();
				String itemCodeId = getItemCodeId(receiveItem);
				if (dictMap.containsKey(itemSeq)) { // 存在对应项次
					List<String> list = dictMap.get(itemSeq);
					if (list.contains(itemCodeId)) { // 对应项次中存在对应料号
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("存在相同项次的物料料号", "default_module"));
					} else {
						list.add(itemCodeId);
					}
				} else {
					List<String> itemCodeList = new ArrayList<String>();
					itemCodeList.add(itemCodeId);
					dictMap.put(itemSeq, itemCodeList);
				}
			}
		}
	}

	abstract public String getItemCodeId(WmsReceiveItem receiveItem);

	/**
	 * 
	 * @Description:修改页面校验项次
	 * @author hqj
	 * @date 2022年11月3日 下午2:41:56
	 * @param children
	 */
	public void checkUpdateItemSeq(List<? extends UpdateFormDomain> children) {
		Map<BigDecimal, List<String>> dictMap = new HashMap<BigDecimal, List<String>>();
		for (UpdateFormDomain updateFormDomain : children) {
			if(!updateFormDomain.getSysAction().equals("delete")) {
				BaseDomain domain = updateFormDomain.getDomain();
				if (domain instanceof WmsReceiveItem) {
					WmsReceiveItem receiveItem = (WmsReceiveItem) domain;
					BigDecimal itemSeq = receiveItem.getItemSeq();
					String itemCodeId = getItemCodeId(receiveItem);
					if (dictMap.containsKey(itemSeq)) { // 存在对应项次
						List<String> list = dictMap.get(itemSeq);
						if (list.contains(itemCodeId)) { // 对应项次中存在对应料号
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("存在相同项次的物料料号", "default_module"));
						} else { // 不存在料号向列表中添加该料号
							list.add(itemCodeId);
						}
					} else { // 新增对应项次的map
						List<String> itemCodeList = new ArrayList<String>();
						itemCodeList.add(itemCodeId);
						dictMap.put(itemSeq, itemCodeList);
					}
				}
			}
		}
	}

	/**
	 * 
	 * @Description:对数据进行校验判断交接是否完成
	 * @author hqj
	 * @date 2022年9月19日 下午2:31:31
	 * @param id
	 * @param dataAuth
	 * @return
	 */
	public boolean dataValidate(String id, String dataAuth) {
		boolean result = true;
		WmsReceiveDoc wmsReceiveDoc = receiveDocDao.find(id, WmsReceiveDoc.class);
		String dispatchSn = wmsReceiveDoc.getDispatchSn();
		String docType = wmsReceiveDoc.getDocType();
		String isHandOver = "N";
		if (StrKit.isNotBlank(dispatchSn)) { // 有收发类型 根据收发类型获取是否交接
			isHandOver = receiveDocDao.getIsHandOver(dispatchSn, dataAuth);
		} else {
			isHandOver = receiveDocDao.getDocIsHandOver(docType, dataAuth);
		}
		if ("Y".equals(isHandOver)) {
			int count = receiveDocDao.checkQTY(id, dataAuth);
			// 检验交接是否完成
			if (count > 0) {
				result = false;
			}
		}
		return result;
	}
}

