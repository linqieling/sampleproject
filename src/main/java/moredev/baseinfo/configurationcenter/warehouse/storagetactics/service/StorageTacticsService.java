package moredev.baseinfo.configurationcenter.warehouse.storagetactics.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.warehouse.storagetactics.dao.StorageTacticsDao;
import moredev.baseinfo.configurationcenter.warehouse.storagetactics.model.entity.WmsStorageTactics;
import moredev.baseinfo.configurationcenter.warehouse.storagetactics.model.entity.WmsStorageTacticsDetail;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;

/**
 * @Description:仓库存储策略服务类
 * @version 1.0
 * @author hqj
 * @date 2022年10月12日 上午9:11:01
 */
public class StorageTacticsService {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	 * 
	 * @Description:判断仓库存储策略中是否存在相同管控类型、存储位置的有效管控策略
	 * @author hqj
	 * @date 2022年10月12日 下午2:53:23
	 * @param controlType
	 * @param areaSn
	 * @param dataAuth
	 * @return
	 */
	public boolean isStorageTacticsExist(String controlType, String areaId, String dataAuth) {
		StorageTacticsDao storageTacticsDao = new StorageTacticsDao();
		boolean result = storageTacticsDao.isStorageTacticsExist(controlType, areaId, dataAuth);

		return result;
	}

	/**
	 * 
	 * @Description:将指定 管控类型、存储位置 的数据更新为无效状态
	 * @author hqj
	 * @date 2022年10月14日 上午11:27:47
	 * @param controlType
	 * @param areaSn
	 * @param dataAuth
	 */
	public void updateValidWithControlTypeAndAreaId(String controlType, String areaId, String dataAuth) {
		StorageTacticsDao storageTacticsDao = new StorageTacticsDao();
		storageTacticsDao.updateValidWithControlTypeAndAreaId(controlType, areaId, dataAuth);
	}

	/**
	 * 
	 * @Description:将除传入的主键数据外 指定 管控类型、存储位置的数据更新为无效状态
	 * @author hqj
	 * @date 2022年10月14日 上午11:27:53
	 * @param controlType
	 * @param areaSn
	 * @param storageTacticsId
	 * @param dataAuth
	 */
	public void updateValidWithControlTypeAndAreaSn(String controlType, String areaSn, String storageTacticsId,
			String dataAuth) {
		StorageTacticsDao storageTacticsDao = new StorageTacticsDao();
		storageTacticsDao.updateValidWithControlTypeAndAreaSn(controlType, areaSn, storageTacticsId, dataAuth);
	}

	/**
	 * 
	 * @Description: 判断除指定数据外其余指定 管控类型、存储位置的仓库存储策略是否存在有效
	 * @author hqj
	 * @date 2022年10月14日 上午11:27:57
	 * @param controlType
	 * @param areaSn
	 * @param storageTacticsId
	 * @param dataAuth
	 * @return
	 */
	public boolean isStorageTacticsExist(String controlType, String areaSn, String storageTacticsId,
			String dataAuth) {
		StorageTacticsDao storageTacticsDao = new StorageTacticsDao();
		boolean result = storageTacticsDao.isStorageTacticsExist(controlType, areaSn, storageTacticsId, dataAuth);
		return result;
	}

	public void dataAddValidateParent(WmsStorageTactics wmsStorageTactics, List<WmsStorageTacticsDetail> children) {
		String areaId = wmsStorageTactics.getAreaId();
		WmsArea wmsArea = daoSupport.find(areaId, WmsArea.class);
		if (null == wmsArea) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("对应仓库/库区/库位无法查询", "default_module"));
		}
		// 类别为仓库时无父级，无需校验
		if ("1".equals(wmsArea.getAreaType())) {
			return;
		}
		IWrapper<WmsStorageTactics> qWrapper = WrapperBuilder.create(WmsStorageTactics.class);
		qWrapper.eq(WmsStorageTactics::getAreaId, wmsArea.getSuperiorId()).eq(WmsStorageTactics::getIsValid, "Y");
		List<WmsStorageTactics> parentList = daoSupport.findAll(qWrapper);
		// 不存在子级仓库存储策略
		if (null == parentList || parentList.size() == 0) {
			return;
		}
		IWrapper<WmsStorageTacticsDetail> dtQWrapper = WrapperBuilder.create(WmsStorageTacticsDetail.class);

		for (WmsStorageTactics parentWmsStorageTactics : parentList) {
			dtQWrapper.clear();
			dtQWrapper.eq(WmsStorageTacticsDetail::getTaciticsId, parentWmsStorageTactics.getId());
			List<WmsStorageTacticsDetail> parentDts = daoSupport.findAll(dtQWrapper);
			dataValidate(parentWmsStorageTactics, parentDts, wmsStorageTactics, children, "2");
		}

	}

	public void dataAddValidateChildren(WmsStorageTactics wmsStorageTactics,
			List<WmsStorageTacticsDetail> children) {
		String areaId = wmsStorageTactics.getAreaId();
		WmsArea wmsArea = daoSupport.find(areaId, WmsArea.class);
		if (null == wmsArea) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("对应仓库/库区/库位无法查询", "default_module"));
		}
		// 类别为库位时无子级，无需校验
		if ("3".equals(wmsArea.getAreaType())) {
			return;
		}
		List<String> chidrendId = new ArrayList<String>();
		String selectChlrendSql = "SELECT ID FROM T_WMS_AREA T WHERE T.SUPERIOR_ID = ?";
		List<Map<String, Object>> chilrendMaps = daoSupport.queryForMapList(selectChlrendSql, new Object[] { areaId });
		// 无子数据则直接返回
		if(null == chilrendMaps || chilrendMaps.size() == 0) {
			return;
		}
		for (Map<String, Object> map : chilrendMaps) {
			chidrendId.add(StrKit.toString(map.get("ID")));
		}
		IWrapper<WmsStorageTactics> qWrapper = WrapperBuilder.create(WmsStorageTactics.class);
		qWrapper.in(WmsStorageTactics::getAreaId, chidrendId).eq(WmsStorageTactics::getIsValid, "Y");
		List<WmsStorageTactics> chilrendrenList = daoSupport.findAll(qWrapper);
		// 不存在子级仓库存储策略
		if (null == chilrendrenList || chilrendrenList.size() == 0) {
			return;
		}
		IWrapper<WmsStorageTacticsDetail> dtQWrapper = WrapperBuilder.create(WmsStorageTacticsDetail.class);
		
		for (WmsStorageTactics childrenStorageTactic : chilrendrenList) {
			dtQWrapper.clear();
			dtQWrapper.eq(WmsStorageTacticsDetail::getTaciticsId, childrenStorageTactic.getId());
			List<WmsStorageTacticsDetail> childrendDts = daoSupport.findAll(dtQWrapper);
			dataValidate(wmsStorageTactics, children, childrenStorageTactic, childrendDts, "1");
		}
	}

	/**
	 * 
	 * @Description:TODO
	 * @author hqj
	 * @date 2023年9月8日 上午11:49:47
	 * @param parent
	 * @param parentDt
	 * @param childrend
	 * @param childrendDt
	 * @param type        1: 当前为父级 校验抛出子级存在不匹配规则异常 其它 ：当前为子级 校验抛出父级存在不匹配规则异常
	 */
	private void dataValidate(WmsStorageTactics parent, List<WmsStorageTacticsDetail> parentDt,
			WmsStorageTactics childrend, List<WmsStorageTacticsDetail> childrendDt, String type) {
		if (null == parentDt || null == childrendDt || parentDt.size() == 0 || childrendDt.size() == 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("存在父级/子级管控值列表为空", "default_module"));
		}
		String msg = "";
		if ("1".equals(type)) {
			msg = "当前为父级";
		} else {
			msg = "当前为子级";
		}
		// 控制类型
		String controlType = parent.getControlType();
		String childrendControlType = childrend.getControlType();
		String controlFieldStr = "";
		String childFieldStr = "";
		List<String> parentControlValueList = getControlValueList(parentDt);
		List<String> childrendControlValueList = getControlValueList(childrendDt);
		if ("1".equals(controlType) || "5".equals(controlType)) {
			// 父类控制类型为物料分组 或 父类控制类型为产品机型
			if (!"2".equals(childrendControlType)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource()
								.getPlatText(msg + ": 子级存在控制类型与父级控制类型相违背，父级控制类型为物料分组或产品机型时，子级只允许选择物料/产品料号。父级区域编码:"
										+ parent.getAreaSn() + ";子级区域编码:" + childrend.getAreaSn()));
			} else {
				childFieldStr = "ITEM_ID";
				if ("1".equals(controlType)) {
					// 父类控制类型为物料分组，子类的控制值需要属于父类分组
					controlFieldStr = "ITEM_GENRE";
				} else {
					controlFieldStr = "ITEM_MODEL";
				}
			}
		} else if ("2".equals(controlType)) {
			// 父类控制类型为物料/产品料号
			if (!"2".equals(childrendControlType)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource()
								.getPlatText(msg + ": 子级存在控制类型与父级控制类型相违背，父级控制类型为物料/产品料号时，子级只允许选择物料/产品料号。父级区域编码:"
										+ parent.getAreaSn() + ";子级区域编码:" + childrend.getAreaSn()));
			} else {
				childFieldStr = "ITEM_ID";
				controlFieldStr = "ITEM_ID";
			}

		} else if ("3".equals(controlType)) {
			// 父类控制类型为供应商
			if (!"1".equals(childrendControlType) && !"2".equals(childrendControlType)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource()
								.getPlatText(msg + ": 子级存在控制类型与父级控制类型相违背，父级控制类型为供应商时，子级只允许选择物料分组或物料/产品料号。父级区域编码:"
										+ parent.getAreaSn() + ";子级区域编码:" + childrend.getAreaSn()));
			} else {
				controlFieldStr = "SUPPLIER_ID";
				if ("1".equals(childrendControlType)) {
					// 物料分组
					childFieldStr = "ITEM_GENRE";
				} else {
					// 物料料号
					childFieldStr = "ITEM_ID";
				}
			}

		} else if ("4".equals(controlType)) {
			// 父类控制类型为客户
			if (!"2".equals(childrendControlType) && !"5".equals(childrendControlType)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource()
								.getPlatText(msg + ": 子级存在控制类型与父级控制类型相违背，父级控制类型为客户时，子级只允许选择产品机型或物料/产品料号。父级区域编码:"
										+ parent.getAreaSn() + ";子级区域编码:" + childrend.getAreaSn()));
			} else {
				controlFieldStr = "CUST_ID";
				if ("5".equals(childrendControlType)) {
					childFieldStr = "ITEM_MODEL";
				} else {
					// 物料料号
					childFieldStr = "ITEM_ID";
				}
			}
		}
		String selectSql = "SELECT 1 FROM  T_CO_ITEM_EXTEND T " + "WHERE T." + controlFieldStr + " IN ('"
				+ StrKit.join("','", parentControlValueList) + "') " + "AND T." + childFieldStr + " IN ('"
				+ StrKit.join("','", childrendControlValueList) + "')";
		List<Map<String, Object>> resMap = daoSupport.queryForMapList(selectSql);
		if (null == resMap || resMap.size() == 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getPlatText(
					msg + ": 当前父子级存储策略冲突;父级区域编码:" + parent.getAreaSn() + ";子级区域编码:" + childrend.getAreaSn()));
		}
		if ("2".equals(controlType) && resMap.size() != childrendControlValueList.size()) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getPlatText(
					msg + ": 当前父子级存储策略冲突:子级存储策略物料料号应被父级存储策略物料料号全包含;父级区域编码:" + parent.getAreaSn() + ";子级区域编码:"
							+ childrend.getAreaSn()));
		}

	}

	private List<String> getControlValueList(List<WmsStorageTacticsDetail> wmsStorageTacticsDetailList) {
		if (null == wmsStorageTacticsDetailList) {
			return null;
		}
		List<String> res = new ArrayList<String>(wmsStorageTacticsDetailList.size());
		for (WmsStorageTacticsDetail wmsStorageTacticsDetail : wmsStorageTacticsDetailList) {
			res.add(wmsStorageTacticsDetail.getControlValue());
		}
		return res;
	}

	public List<Object> getIdListByParentId(List<Object> parentId) {
		List<Object> res = new ArrayList<Object>();
		for (int i = 0; i < parentId.size(); i += 500) {
			List<Object> tmpList = parentId.subList(i, ((i + 500) > parentId.size()) ? (parentId.size()) : (i + 500));
			String selectSql = "SELECT ID FROM T_WMS_AREA T WHERE T.SUPERIOR_ID IN('"
					+ StrKit.join("','", tmpList.toArray()) + "') ";
			List<Map<String, Object>> resMap = daoSupport.queryForMapList(selectSql);
			for (Map<String, Object> map : resMap) {
				String id = StrKit.toString(map.get("ID"));
				res.add(id);
			}
		}
		if (res != null && res.size() > 0) {
			List<Object> tmpRes = getIdListByParentId(res);
			if (null != tmpRes && tmpRes.size() > 0) {
				res.addAll(tmpRes);
			}
		}
		return res;
	}

//	public List<Object> getIdListByParentId(List<Object> parentIds) {
//		List<Object> res = new ArrayList<Object>();
//		String selectSql = "SELECT ID FROM T_WMS_AREA T WHERE T.SUPERIOR_ID = ?";
//		List<Map<String, Object>> resMap = daoSupport.queryForMapList(selectSql, new Object[] { parentId });
//		for (Map<String, Object> map : resMap) {
//			String id = StrKit.toString(map.get("ID"));
//			res.add(id);
//			List<Object> tmpRes = getIdListByParentId(id);
//			if (null != tmpRes && tmpRes.size() > 0) {
//				res.addAll(tmpRes);
//			}
//		}
//		return res;
//	}

	public static void main(String[] args) {
		List<String> aList = new ArrayList<String>();
		aList.add("1");
		aList.add("2");
		aList.add("3");
		for (int i = 0; i < aList.size(); i+= 500) {
			List<String> subList = aList.subList(i, (i + 500) > aList.size() ? aList.size() : i + 500);
			System.out.println("1111");
		}

		}
}

