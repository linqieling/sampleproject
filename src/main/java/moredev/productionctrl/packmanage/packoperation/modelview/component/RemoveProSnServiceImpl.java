
package moredev.productionctrl.packmanage.packoperation.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.packmanage.packoperation.dao.PackSnInfoDao;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackSnInfo;
import moredev.productionctrl.packmanage.packoperation.model.vo.PackSnInfoVo;
/**
 * 
 * @ClassName: RemoveProSnServiceImpl
 * @Description: 移除容器 
 * @author wangxiang
 * @date 2023-03-01 10:16:15
 * @Description old 299581450e9e42858e5b00df1ed46a9d  new  2ee84d9e03ac4423b634ed947bba6c7d
 */
public class RemoveProSnServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());

    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			Map<String, Object> mapData = DataUtils.getAddData(context);
			if(mapData == null) {
				return (T)Result.fail("必传参数为空");
			}
			String boxSn = DataUtils.getMapString(mapData, "boxSn");// 容器SN
			List<Map<String, Object>> proArr = (List<Map<String, Object>>) mapData.get("proArr");// 产品
			String workStationSn = DataUtils.getMapString(mapData, "workStationSn");// 工作中心
			String workStationId = DataUtils.getMapString(mapData, "workStationId");// 工作中心ID
			String moNumber = DataUtils.getMapString(mapData, "moNumber");// 制令单号
			String tacticsCode = DataUtils.getMapString(mapData, "tacticsCode");// 策略编码
			String docNo = DataUtils.getMapString(mapData, "docNo");// 销售单号
			String packType = DataUtils.getMapString(mapData, "packType");// 包装类型
			String removeType = DataUtils.getMapString(mapData, "removeType");// 类型 1.移除产品SN，2.移除容器SN 3.移入 4.移出容器 5.清除容器-多工序
			String dataAuth = context.getUserPrincipal().getDataAuth();
			String mPackType = "1";// 先默认为1
			String msg = "";
			List<Object> resList = new ArrayList<Object>();
			List<PackContainerInfo> treeList = new ArrayList<PackContainerInfo>();
			Map<String, Object> autoMap = new HashMap<String, Object>();
			List<Object> subList = new ArrayList<Object>();// P板关联集合
			String userId = context.getUserPrincipal().getUserId();
			String loginName = context.getUserPrincipal().getUserDetails().getLoginName();
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			PackSnInfoDao infoDao = new PackSnInfoDao();
			List<PackSnInfo> packList = new ArrayList<PackSnInfo>();
			UserDetail userDetails = context.getUserPrincipal().getUserDetails();
			switch (removeType) {
			case "1":
				if (packType.equals("1")) {
					
					// >1 代表是多工序包装
					List<Map<String, Object>> packLevelList = infoDao.getPackLevelByAreaSnAndMoNumber(workStationId,moNumber);
					if(packLevelList.size() == 1) {
						String packLevel = StrKit.toString(packLevelList.get(0).get("PACK_LEVEL"));
						if (!(StrKit.equals(packLevel, "1"))) {
							int count = infoDao.checkMultiProcess(dataAuth, moNumber, "4");
							if (count > 1) {
								throw new Exception("NG:多工序一级包装以上不支持移除产品");
							}
						}
						
					}
					
				}
				String proSn = "";
				String proQty = "";
				if(proArr == null || proArr.size() == 0) {
					throw new Exception("必传参数为空");
				}
				List<String> list = new ArrayList<String>();
				//根据产品sn获取所有容器SN，为后面判断容器已包装数为0保留数据
				for(Map<String, Object> proMsg : proArr) {
					list.add(DataUtils.getMapString(proMsg, "proSn"));
				}
				packList = infoDao.getContainerSnByProSn(list, dataAuth);
				for (Map<String, Object> proMsg : proArr) {
					proSn = DataUtils.getMapString(proMsg, "proSn");
					proQty = DataUtils.getMapString(proMsg, "proQty");
					if (subList.contains(proSn)) {
						continue;
					}
					// 判断当前移除的SN 是否为多板关联
//					int count = infoDao.checkSnRelationSub(dataAuth, proSn);
//					if (count > 0) {
//						// 获取所有关联的产品SN，存入包装产品表
//						List<Map<String, Object>> snSubList = BussPack.getSnRelationSub(dataAuth, proSn);
//						for (int i = 0; i < snSubList.size(); i++) {
//							subList.add(StringUtils.toString(snSubList.get(i).get("PRO_SN")));
//							if (StringUtils.isNotBlank(moNumber)) {
//								resList = BussPack.handleSnInfo(dataAuth,
//										StringUtils.toString(snSubList.get(i).get("PRO_SN")), "", "2", "", moNumber, "",
//										workStationId, workStationSn, mPackType, proQty, "", "", "");
//								if (StringUtils.toString(resList.get(1)).contains("NG")) {
//									modelService.getConnection().rollback();
//									break end;
//								}
//							} else if (StringUtils.isNotBlank(docNo)) {
//								msg = removeSn(dataAuth, boxSn, StringUtils.toString(snSubList.get(i).get("PRO_SN")),
//										proQty);
//								if (msg.contains("NG")) {
//									break end;
//								}
//								BussPack.updateStockInfo(dataAuth, proSn, "", "", "", "");
//							}
//						}
//					} else {}
					if (StringUtils.isNotBlank(moNumber)) {
						resList = infoDao.handleSnInfo(dataAuth, proSn, "", "2", "", moNumber, "", workStationId,
								workStationSn, mPackType, proQty, "", "", "",loginName,userDetails);
						if (resList.get(1).toString().contains("NG")) {
							throw new Exception(resList.get(1).toString());
						}
					} else if (StringUtils.isNotBlank(docNo)) {
						msg = removeSn(dataAuth, boxSn, proSn, proQty,infoDao);
						if (msg.contains("NG")) {
							throw new Exception(msg);
						}
						//infoDao.updateStockInfo(dataAuth, proSn, "", "", "", "");
					}
				}
				treeList = infoDao.getBoxSnBySub(dataAuth, boxSn);
				for (PackContainerInfo packContainerInfo : treeList) {
					infoDao.setSumPackByBoxSn(dataAuth,packContainerInfo.getContainerSn(),userId);
				}
				break;
			case "2":
				if (packType.equals("1")) {
					// >1 代表是多工序包装
					List<Map<String, Object>> packLevelList = infoDao.getPackLevelByAreaSnAndMoNumber(workStationId,moNumber);
					if(packLevelList.size() == 1) {
						String packLevel = StrKit.toString(packLevelList.get(0).get("PACK_LEVEL"));
						if (!(StrKit.equals(packLevel, "1"))) {
							int count = infoDao.checkMultiProcess(dataAuth, moNumber, "4");
							if (count > 1) {
								throw new Exception("NG:多工序一级包装以上不支持移除容器");
							}
						}
						
					}
				}
				// 移除容器的话，就取不到他的父级容器，所以要先获取父级容器，在执行移除操作
				treeList = infoDao.getBoxSnBySub(dataAuth, boxSn);
				if (StringUtils.isNotBlank(moNumber)) {
					resList = infoDao.handleSnInfo(dataAuth, boxSn, "", "2", "", moNumber, "", workStationId,
							workStationSn, mPackType, "", "", "", "",loginName,userDetails);
				} else if (StringUtils.isNotBlank(docNo)) {
					msg = removeBoxSn(dataAuth, boxSn,infoDao);
					if (msg.contains("NG")) {
						throw new Exception(msg);
					}
					//infoDao.updateStockInfo(dataAuth, boxSn, "", "", "", "");
				}
				for (PackContainerInfo packContainerInfo : treeList) {
					infoDao.setSumPackByBoxSn(dataAuth,packContainerInfo.getContainerSn(),userId);
				}
				break;
			case "3":
				log.info("wwwwwwwwwwww");
				String moveType = DataUtils.getMapString(mapData, "moveType");// 类型 1.移入容器，2.移入产品SN，选择后的 3.移入所有容器SN
				String moveBoxSn = DataUtils.getMapString(mapData, "moveBoxSn");// 移入的容器/产品SN
				if(StringUtils.isBlank(moveType) || StringUtils.isBlank(moveBoxSn)) {
					throw new Exception("必传参数为空");
				}
				treeList = infoDao.getBoxSnBySub(dataAuth, boxSn);
				List<PackContainerInfo> moveTree = new ArrayList<PackContainerInfo>();
				if (moveType.equals("1")) {
					log.info("eeeeeeeeee");
					if (StringUtils.isNotBlank(moNumber)) {
						resList = infoDao.handleSnInfo(dataAuth, moveBoxSn, boxSn, "3", tacticsCode, moNumber, "",
								workStationId, workStationSn, mPackType, "", "", "", "",loginName,userDetails);
					} else if (StringUtils.isNotBlank(docNo)) {
						msg = moveInBoxSn(dataAuth, boxSn, moveBoxSn, tacticsCode,infoDao);
						if (msg.contains("NG")) {
							throw new Exception(msg);
						}
					}
					moveTree = infoDao.getBoxSnBySub(dataAuth, boxSn);
				} else {
					String snQty = DataUtils.getMapString(mapData, "snQty");// 产品SN数量
					int sumQty = Integer.parseInt(DataUtils.getMapString(mapData, "sumQty"));// 移入的容器/产品SN

					PackContainerInfo packContainerInfo = infoDao.getBoxSnCapacity(dataAuth, boxSn,null);

					int capacity = packContainerInfo.getCapacity().intValue();// 容量
					int packQty = packContainerInfo.getPackQty().intValue();// 已包装量
					if (capacity < sumQty + packQty) {
						throw new Exception("容量超过上限");
					}
					String[] allProSn = moveBoxSn.split(",");
					String[] allSnQty = snQty.split(",");
					Map<String, Object> map = infoDao.getBoxSnByPackSn(dataAuth, allProSn[0]);
					moveTree = infoDao.getBoxSnBySub(dataAuth, map.get("CONTAINER_SN").toString());
					log.info("qqqqqqqqqqqqqqqq");
					for (int i = 0; i < allProSn.length; i++) {

						if (subList.contains(allProSn[i])) {
							continue;
						}
						// 判断当前移除的SN 是否为多板关联
//						int count = infoDao.checkSnRelationSub(dataAuth, allProSn[i]);
//						if (count > 0) {
//							sumQty -= Integer.valueOf(allSnQty[i]);
//							// 获取所有关联的产品SN，存入包装产品表
//							List<Map<String, Object>> snSubList = BussPack.getSnRelationSub(dataAuth, allProSn[i]);
//							for (int j = 0; j < snSubList.size(); j++) {
//								sumQty += Integer.valueOf(allSnQty[i]);
//								if (capacity < sumQty + packQty) {
//									modelService.getConnection().rollback();
//									msg = CommMethod.getText("NG:容量超过上限");
//									break end;
//								}
//								subList.add(StringUtils.toString(snSubList.get(j).get("PRO_SN")));
//								if (StringUtils.isNotBlank(moNumber)) {
//									resList = BussPack.handleSnInfo(dataAuth,
//											StringUtils.toString(snSubList.get(j).get("PRO_SN")), boxSn, "3",
//											tacticsCode, moNumber, "", workStationId, workStationSn, mPackType,
//											allSnQty[i], "", "", "");
//									if (StringUtils.toString(resList.get(1)).contains("NG")) {
//										modelService.getConnection().rollback();
//										break;
//									}
//								} else if (StringUtils.isNotBlank(docNo)) {
//									msg = moveInProSn(dataAuth, boxSn,
//											StringUtils.toString(snSubList.get(j).get("PRO_SN")), tacticsCode);
//									if (msg.contains("NG")) {
//										modelService.getConnection().rollback();
//										break end;
//									}
//								}
//							}
//						} else {}
						if (StringUtils.isNotBlank(moNumber)) {
							resList = infoDao.handleSnInfo(dataAuth, allProSn[i], boxSn, "3", tacticsCode,
									moNumber, "", workStationId, workStationSn, mPackType, allSnQty[i], "", "", "",
									loginName,userDetails);
							if (resList.get(1).toString().contains("NG")) {
								throw new Exception(resList.get(1).toString());
							}
						} else if (StringUtils.isNotBlank(docNo)) {
							msg = moveInProSn(dataAuth, boxSn, allProSn[i], tacticsCode,infoDao);
							if (msg.contains("NG")) {
								throw new Exception(msg);
							}
						}
						subList.add(allProSn[i]);
					
					}
				}
				for (PackContainerInfo packContainerInfo : treeList) {
					infoDao.setSumPackByBoxSn(dataAuth,packContainerInfo.getContainerSn(),userId);
				}
				for (PackContainerInfo packContainerInfo : moveTree) {
					infoDao.setSumPackByBoxSn(dataAuth, packContainerInfo.getContainerSn(),userId);
				}
				String autoprint = infoDao.autoprintInfo(dataAuth, boxSn, tacticsCode);
				if (StringUtils.isNotBlank(autoprint)) {
					autoMap = infoDao.isAutoprint(autoprint, dataAuth,context);
				} 
				break;
			case "4":
				Map<String, Object> checkMap = infoDao.checkContIsTop(dataAuth, boxSn);
				if (null != checkMap && !checkMap.isEmpty()) {
					if (checkMap.get("PARENT_SN") == null || StringUtils.isBlank(checkMap.get("PARENT_SN").toString())) {
						throw new Exception("NG:当前容器为顶级容器");
					}
				}
				// 移出容器的话，就取不到他的父级容器，所以要先获取父级容器，在执行移出操作
				treeList = infoDao.getBoxSnBySub(dataAuth, boxSn);
				if (StringUtils.isNotBlank(moNumber)) {
					resList = infoDao.handleSnInfo(dataAuth, boxSn, "", "4", "", moNumber, "", workStationId,
							workStationSn, mPackType, "", "", "", "",loginName,userDetails);
				} else if (StringUtils.isNotBlank(docNo)) {
					msg = shiftOutBoxSn(dataAuth, boxSn,infoDao);
					if (msg.contains("NG")) {
						throw new Exception(msg);
					}
				}
				for (PackContainerInfo packContainerInfo : treeList) {
					infoDao.setSumPackByBoxSn(dataAuth,packContainerInfo.getContainerSn(),userId);
				}
				break;
			case "5":
				if (packType.equals("1")) {
					int count = infoDao.checkMultiProcess(dataAuth, moNumber, "4");
					// >1 代表是多工序包装
					if (count <= 1) {
						throw new Exception("NG:当前包装类型不为多工序包装");
					}
				} else {
					throw new Exception("NG:当前包装类型不为多工序包装");
				}
				List<Map<String, Object>> boxLists = infoDao.getBoxSnBybox(dataAuth, boxSn);
				if (null != boxLists && !boxLists.isEmpty() && boxLists.size() > 1) {
					throw new Exception("NG:当前容器下有子级容器");
				}
				List<PackContainerInfo> boxList = infoDao.getBoxSnBySub(dataAuth, boxSn);
				if (null != boxList && !boxList.isEmpty()) {
					for (PackContainerInfo packContainerInfo : boxList) {
						if (StringUtils.isNotBlank(packContainerInfo.getContainerSn())
								&& packContainerInfo.getContainerSn().equals("1")) {
							throw new Exception("NG:容器/父级容器已关结");
						}
					}
				}
				if (msg.contains("NG")) {
					throw new Exception(msg);
				}
				int count = infoDao.checkExistenceProSn(dataAuth, boxSn);
				if (count > 0) {
					throw new Exception("NG:容器底下存在产品SN");
				}
				PackContainerInfo packContainerInfo = infoDao.getBoxSnCapacity(dataAuth, boxSn,null);
				if (packContainerInfo != null 
						&& StringUtils.isNotBlank(packContainerInfo.getContainerSn())) {
					infoDao.updateBoxQtyByBoxSn(dataAuth, packContainerInfo.getParentSn(), "1");
					infoDao.deleteBoxSn(dataAuth, boxSn);
				} else {
					throw new Exception("NG:未找到容器" + boxSn);
				}
				msg = "OK:清除成功" + boxSn;
				break;
			default:
				break;
			}
			if (StringUtils.isBlank(msg)) {
				msg = resList.get(1).toString();
			}
			String containerSn = "";
			if(StringUtils.isNotBlank(boxSn)) {
				containerSn = "'" + boxSn + "',";
			}
			if(packList != null && packList.size() > 0) {
				for(PackSnInfo packSnInfo : packList) {
					containerSn += "'" + packSnInfo.getContainerSn() + "',";
				}
			}
//			//删除已包装数量为0的容器
//			if(StringUtils.isNotBlank(containerSn)) {
//				containerSn = containerSn.substring(0,containerSn.lastIndexOf(","));
//				infoDao.deletePackContainerInfoByContainerSn(containerSn, dataAuth);
//			} 
			
			Map<String, Object> resultMap = new HashMap<String, Object>();
			resultMap.put("msg", msg);
			resultMap.put("autoMap", autoMap);
			resultMap.put("subList", subList);
			transactionManager.commit(transactionStatus);
			return DataUtils.CommonData(resultMap);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				// 回滚事务
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("移除产品SN失败" + e.getMessage());
		}
	}

	/**
	 * @Description: 移除容器SN-单号
	 * @param dataAuth 组织机构
	 * @param boxSn    容器SN
	 * @return
	 */
	public String removeBoxSn(String dataAuth, String boxSn,PackSnInfoDao infoDao) {
		// 获取目标容器及其所有子容器
		List<Map<String, Object>> boxList = infoDao.getAllBoxSn(dataAuth, boxSn);
		int size = boxList.size();
		for (int i = 0; i < size; i++) {
			// 移除SN产品的附件信息（T_PACK_ENCLOSURE_INFO）
			//infoDao.deleteEnclosureByBox(dataAuth,boxList.get(i).get("CONTAINER_SN").toString());
			// 移除容器中SN产品信息(T_PACK_SN_INFO)
			infoDao.deleteProSnByBoxSn(dataAuth, boxList.get(i).get("CONTAINER_SN").toString());
			// 删除入库物料中间表信息
			//infoDao.deleteMidItemByBoxSn(dataAuth, boxList.get(i).get("CONTAINER_SN").toString());
			// 移除容器信息
			infoDao.deleteBoxSn(dataAuth, boxList.get(i).get("CONTAINER_SN").toString());
			// 父级容器包装数量-1
			infoDao.updateBoxQtyByBoxSn(dataAuth, boxList.get(i).get("PARENT_SN").toString(), "1");
			// 父级容器状态修改为未关结
			infoDao.updateConFlag(dataAuth, boxList.get(i).get("PARENT_SN").toString(), "0");
		}
		return "OK";
	}

	/**
	 * @Description: 移除产品SN-单号
	 * @param dataAuth 组织机构
	 * @param boxSn    容器SN
	 * @param proSn    产品SN
	 * @param proQty   产品数量
	 * @return
	 */
	public String removeSn(String dataAuth, String boxSn, String proSn, String proQty,PackSnInfoDao infoDao) {
		Map<String, Object> map = infoDao.getBoxSnByPackSn(dataAuth, proSn);
		String containerSn = map.get("CONTAINER_SN").toString();
		// 校验容器是否关结
		int count = infoDao.checkContainerFlag(dataAuth, containerSn, "1");
		if (count > 0) {
			return "NG:父级容器中存在已关结记录";
		}
		// 获取产品SN 的父级容器

		// 移除容器中SN产品信息(T_PACK_SN_INFO)
		infoDao.deleteProSnByProSn(dataAuth, proSn);
		// 移除SN产品的附件信息（T_PACK_ENCLOSURE_INFO）
		//infoDao.deleteEnclosure(dataAuth, proSn);
		// 删除入库物料中间信息
		//infoDao.deleteMidItem(dataAuth, proSn);
		// 修改父级容器包装数量-
		infoDao.updateBoxQtyByBoxSn(dataAuth, containerSn, proQty);
		// 父级容器状态修改为未关结
		infoDao.updateConFlag(dataAuth, containerSn, "0");
		return "OK";
	}
	
	

	/**
	 * @Description: 移出容器SN-单号
	 * @param dataAuth 组织机构
	 * @param boxSn    容器SN
	 * @return
	 */
	public String shiftOutBoxSn(String dataAuth, String boxSn,PackSnInfoDao infoDao) {
		// 获取当前容器信息
		PackContainerInfo boxMap = infoDao.getContainerSnInfo(dataAuth, null, boxSn);
		String parentSn = boxMap.getParentSn();
		if (StringUtils.isNotBlank(parentSn) && parentSn.equals("N/A")) {
			return "NG:容器已处于移出状态";
		}
		// 校验容器是否关结
		int count = infoDao.checkContainerFlag(dataAuth, boxSn, "1");
		if (count > 0) {
			return "NG:父级容器中存在已关结记录";
		}
		// 父级容器包装数量-1
		infoDao.updateBoxQtyByBoxSn(dataAuth, parentSn, "1");
		// 修改目标容器原父级状态为未关结
		infoDao.updateContainerFlag(dataAuth, parentSn, "0");
		// 修改容器SN的父级
		infoDao.updateParentSn(dataAuth, boxSn, "N/A");
		return "OK";
	}
	
	
	/**
	 * @Description: 移入容器SN-单号
	 * @param dataAuth    组织机构
	 * @param boxSn       目标容器SN
	 * @param moveInBoxSn 移入容器
	 * @param tacticsCode 策略编码
	 * @return
	 */
	public String moveInBoxSn(String dataAuth, String targetBoxSn, String moveInBoxSn, String tacticsCode,PackSnInfoDao infoDao) {
		// 校验容器SN是否一致
		if (targetBoxSn.equals(moveInBoxSn)) {
			return "NG:移动容器和目标容器不能相同";
		}
		// 获取目标容器信息
		PackContainerInfo targetMap = infoDao.getContainerSnInfo(dataAuth, null, targetBoxSn);
		int capacity = targetMap.getCapacity().intValue();
		int packQty = targetMap.getPackQty().intValue();
		if (capacity <= packQty) {
			return "NG:目标容器已满";
		}
		// 校验目标容器和父级是否关结
		int count = infoDao.checkContainerFlag(dataAuth, targetBoxSn, "1", "1");
		if (count > 0) {
			return "NG:目标容器的父容器已关结";
		}
		// 获取移入容器信息
		PackContainerInfo moveInMap = infoDao.getContainerSnInfo(dataAuth, null, moveInBoxSn);
		String moveInParentSn = moveInMap.getParentSn();
//		if (StringUtils.isBlank(moveInParentSn) || moveInParentSn.equals("N/A")) {
//			return CommMethod.getText("NG:顶级容器无法执行移入操作");
//		}
		// 校验移入容器和父级是否关结
		count = infoDao.checkContainerFlag(dataAuth, moveInBoxSn, "1");
		if (count > 0) {
			return "NG:移动容器的父容器已关结";
		}
		// 目标层级
		String targetLevel = targetMap.getPackLevel().toString();
		String moveInLevel = moveInMap.getPackLevel().toString();
		if (targetLevel.equals(moveInLevel)) {
			return "NG:移动层级异常";
		}
		// 获取移入容器父级层级
		String moveSupLevel = infoDao.getLevel(dataAuth, tacticsCode, moveInLevel, "1");
		if (!targetLevel.equals(moveSupLevel)) {
			return "NG:移动层级异常";
		}
		// 移动容器原父级容器数量-1
		infoDao.updateBoxQtyByBoxSn(dataAuth, moveInParentSn, "1");
		// 修改移动容器原父级状态为未关结
		infoDao.updateContainerFlag(dataAuth, moveInParentSn, "0");
		// 修改移动容器父级容器
		infoDao.updateParentSn(dataAuth, moveInBoxSn, targetBoxSn);
		// 移动容器新父级容器数量+1
		infoDao.updatePackQty(dataAuth, targetBoxSn);
		// 若容器已满自动关结------打印未处理
		infoDao.updateFlag(dataAuth, targetBoxSn, tacticsCode);
		return "OK";
	}

	/**
	 * @Description: 移入容器SN-单号
	 * @param dataAuth    组织机构
	 * @param boxSn       目标容器SN
	 * @param moveInProSn 移入产品SN
	 * @param tacticsCode 策略编码
	 * @return
	 */
	public String moveInProSn(String dataAuth, String targetBoxSn, String moveInProSn, String tacticsCode,
			PackSnInfoDao infoDao) {
		// 获取策略明细
		List<Map<String, Object>> resList = infoDao.getMaxPackLevel(dataAuth, tacticsCode);
		// 最小层级
		String minLevel = resList.get(0).get("PACK_LEVEL").toString();
		// 获取目标容器信息
		PackContainerInfo packContainerInfo = infoDao.getBoxSnCapacity(dataAuth, targetBoxSn,null);
		String boxLevel = packContainerInfo.getPackLevel() + "";
		// 判定目标容器是否为最小包装容器
		if (!boxLevel.equals(minLevel)) {
			return "NG:目标容器不为最小包装容器";
		}
		// 获取移入产品SN信息
		List<PackSnInfoVo> proSnList = infoDao.getPackSnInfo(dataAuth, null, null, moveInProSn);

		String containerSn = proSnList.get(0).getContainerSn();
		// 获取移入容器信息
		PackContainerInfo moveInMap = infoDao.getContainerSnInfo(dataAuth, null, containerSn);
		String containerFlag = moveInMap.getContainerFlag();
		// 判定产品SN的父容器是否已关结
		if (containerFlag.equals("1")) {
			return "NG:产品SN的父级容器已关结";
		}
		// 产品SN的父容器数量-1
		infoDao.updateBoxQtyByBoxSn(dataAuth, containerSn, "1");
		// 修改产品SN的父容器状态为未关结
		infoDao.updateContainerFlag(dataAuth, containerSn, "0");
		// 修改SN父容器
		infoDao.updateBoxSnByProSn(dataAuth, targetBoxSn, moveInProSn);

		String packFirst = "";// 一级容器
		String packSecond = "";// 二级容器
		String packThird = "";// 三级容器
		String packFourth = "";// 四级容器
		// 修改物料SN中间表中的容器层级关系 --获取容器信息（若容器层级大于4级，则只取到4级）
		List<Map<String, Object>> boxList = infoDao.getContainerInfo(dataAuth, containerSn);
		for (int j = 0; j < boxList.size(); j++) {
			if (j == 0) {
				packFirst = boxList.get(j).get("CONTAINER_SN").toString();
			} else if (j == 1) {
				packSecond = boxList.get(j).get("CONTAINER_SN").toString();
			} else if (j == 2) {
				packThird = boxList.get(j).get("CONTAINER_SN").toString();
			} else {
				packFourth = boxList.get(j).get("CONTAINER_SN").toString();
			}
		}
		// 修改物料SN中间表中的容器层级关系
		infoDao.updateMidItemInfo(dataAuth, moveInProSn, packFirst, packSecond, packThird, packFourth);
		// 当前父级容器数量+1
		infoDao.updatePackQty(dataAuth, targetBoxSn);
		// 若容器已满自动关结------打印未处理
		infoDao.updateFlag(dataAuth, targetBoxSn, tacticsCode);
		return "OK";
	}

}
