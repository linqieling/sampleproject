
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

import cn.hutool.core.bean.BeanUtil;
import moredev.productionctrl.technologymanagement.processflow.dao.CoTechnicsRouteGroupDao;
import moredev.productionctrl.technologymanagement.processflow.dao.TechnicsDao;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsModel;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRoute;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteCount;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteLog;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteParam;
import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsRouteGroupVo;
import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsRouteParamVo;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 更新工艺流程信息
 *
 * @author 黄琦杰 2023-01-18
 */
public class UpdateTenchnicsInfo implements FuncService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UpdateTenchnicsInfo.class);

    
    private TechnicsService technicService = new TechnicsService();

    /**
     * 操作功能类源码
     *
     * @return T
     * @context 业务模型相关请求上下文
     */
    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        String requestPostData = context.getRequestPostData();
        UserPrincipal userPrincipal = context.getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        JSONObject requestData = new JSONObject(requestPostData);
        AppToolService appToolService = context.getAppToolService();
        String accesssUrl = "";
        try {
            CoTechnics coTechnics = JsonKit.fromJson(requestData.optString("technicsInfo"), CoTechnics.class);
            if (coTechnics.getId().equals(coTechnics.getPreposeTech())) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("前置工艺与当前工艺不能相同", "default_module"));
            }
            TechnicsDao technicsDao = new TechnicsDao();
            CoTechnics coTech = technicsDao.getTechniceInfoById(coTechnics.getId());
            String routJsonImage = coTechnics.getTechnicsImg();

            accesssUrl = technicsDao.saveFileInfo(routJsonImage, coTech.getTechnicsImg());
            coTechnics.setTechnicsImg(accesssUrl);
            // 获取已有节点，建立字典集
            Map<String, String> dictMap = technicService.initRouteGroupDataDict(coTechnics.getId());
            // 主键列表
            List<String> pkList = new ArrayList<String>();
            List<CoTechnicsRouteGroup> coTechnicsRouteGroups = new ArrayList<CoTechnicsRouteGroup>();
            List<CoTechnicsRouteControl> coTechnicsRouteControls = new ArrayList<CoTechnicsRouteControl>();
            List<CoTechnicsModel> coTechnicsModels = new ArrayList<CoTechnicsModel>();
            List<CoTechnicsRouteCount> coTechnicsRouteCounts = new ArrayList<CoTechnicsRouteCount>();
            List<CoTechnicsRouteParam> coTechnicsRouteParamList = new ArrayList<CoTechnicsRouteParam>();
            String technicsCode = coTechnics.getTechnicsCode();
            String productStep = coTechnics.getProductStep();
            String productSide = coTechnics.getProductSide();
            String defaultFlag = coTechnics.getDefaultFlag();
            String validFlag = coTechnics.getValidFlag();
//			JSONArray routeJa = requestData.optJSONArray("routeJson");// 流程JSON节点信息
            if (StrKit.isBlank(defaultFlag)) {
                defaultFlag = "N";
            }
            if (StrKit.isBlank(validFlag)) {
                validFlag = "N";
            }
            coTechnics.setDefaultFlag(defaultFlag);
            coTechnics.setValidFlag(validFlag);
//			coTechnics.setId(IdKit.simpleUUID());
            technicService.validateTechniceCode(technicsCode, dataAuth, coTechnics.getId());
            if ("Y".equals(defaultFlag)) {
                technicService.validateStepAndSide(productStep, productSide, dataAuth, coTechnics.getId());
            }
            JSONObject technicsRouteInfo = requestData.getJSONObject("technicsRouteInfo");
            JSONArray routeJa = technicsRouteInfo.getJSONArray("routeJson");
            //增加删除分支半成品
            JSONArray branchList = technicsRouteInfo.getJSONArray("branchList");
            JSONArray virtualLinesInfo = technicsRouteInfo.getJSONArray("virtualLines");
            technicsRouteInfo.remove("routeJson");
            CoTechnicsRoute coTechnicsRoute = JsonKit.fromJson(technicsRouteInfo.toString(), CoTechnicsRoute.class);
            JSONArray coTechnicsRouteGroupList = technicsRouteInfo.getJSONArray("dataJson");

            //校验回流工序原工序是否存在
            technicService.validateReflowGroup(coTechnicsRouteGroupList);

            JSONArray newRoutJa = new JSONArray();
            for (int i = 0; i < routeJa.length(); i++) {
                JSONObject tempJsonObject = routeJa.getJSONObject(i);
                if (tempJsonObject.has("children")) {
                    JSONArray childrenJa = tempJsonObject.getJSONArray("children");
                    JSONArray newChildrenJa = new JSONArray();
                    for (int j = 0; j < childrenJa.length(); j++) {
                        String tempChildren = childrenJa.getString(j);
                        newChildrenJa.put(idFormat(tempChildren, dictMap));
                    }
                    tempJsonObject.put("children", newChildrenJa);

                }
                // 前端组件类型 custom-rect 为工序 customEdge为连线 rect为父节点
                String shape = tempJsonObject.optString("shape");
                JSONObject data = tempJsonObject.optJSONObject("data");
                String parent = tempJsonObject.optString("parent");
                if (null == data) {
                    data = new JSONObject();
                }
                data.put("techId", coTechnics.getId());

                if ("custom-rect".equals(shape) || "rect".equals(shape)) {
                    if (StrKit.isNotBlank(parent)) {
                        data.put("parentGroupId", idFormat(parent, dictMap));
                        tempJsonObject.put("parent", idFormat(parent, dictMap));
                    }
                    data.put("id", idFormat(data.optString("id"), dictMap));
                    if (data.optString("reflowGroup").equals("false")
                            || (data.has("isParent") && data.getBoolean("isParent"))) {
                        CoTechnicsRouteGroupVo coTechnicsRouteGroupVo = JsonKit.fromJson(data.toString(),
                                CoTechnicsRouteGroupVo.class);
                        CoTechnicsRouteGroup coTechnicsRouteGroup = new CoTechnicsRouteGroup();
                        BeanUtil.copyProperties(coTechnicsRouteGroupVo, coTechnicsRouteGroup);
                        coTechnicsRouteGroup.setGroupType(coTechnicsRouteGroupVo.getProcessType());
                        appToolService.addSysDefCol(coTechnicsRouteGroup, userPrincipal);
                        pkList.add(coTechnicsRouteGroup.getId());
                        coTechnicsRouteGroup.setTechId(coTechnics.getId());
                        coTechnicsRouteGroup.setMultiBranch(reverseFlag(coTechnicsRouteGroup.getMultiBranch()));
                        coTechnicsRouteGroup.setStartFlag(reverseFlag(coTechnicsRouteGroup.getStartFlag()));
                        coTechnicsRouteGroup.setEndFlag(reverseFlag(coTechnicsRouteGroup.getEndFlag()));
                        coTechnicsRouteGroup.setControlFlag(reverseFlag(coTechnicsRouteGroup.getControlFlag()));
                        coTechnicsRouteGroup.setFaiFlag(reverseFlag(coTechnicsRouteGroup.getFaiFlag()));
                        coTechnicsRouteGroup.setSelfFlag(reverseFlag(coTechnicsRouteGroup.getSelfFlag()));
                        coTechnicsRouteGroup.setSpecialFlag(reverseFlag(coTechnicsRouteGroup.getSpecialFlag()));
                        coTechnicsRouteGroup.setIsParent(reverseFlag(coTechnicsRouteGroup.getIsParent()));
                        //增加分支工序
                        coTechnicsRouteGroup.setBranchProcess("true".equals(coTechnicsRouteGroup.getBranchProcess()) ? "Y" : "N");
                        //增加汇合工序
                        coTechnicsRouteGroup.setCombineProcess(reverseFlag(coTechnicsRouteGroup.getCombineProcess()));
                        //增加是否存在半成品
                        coTechnicsRouteGroup.setHasBranchCoItem(
                                "true".equals(coTechnicsRouteGroup.getHasBranchCoItem()) ? "Y" : "N"
                        );
                        coTechnicsRouteGroups.add(coTechnicsRouteGroup);
                        //增加判断是否需要删除
                        if ("Y".equals(coTechnicsRouteGroup.getStartFlag())) {
                            coTechnicsRoute.setStartGroupId(coTechnicsRouteGroup.getGroupId());
                        }
                        if ("Y".equals(coTechnicsRouteGroup.getEndFlag())) {
                            coTechnicsRoute.setEndGroupId(coTechnicsRouteGroup.getGroupId());
                        }
                    }
                } else if ("customEdge".equals(shape) || "edge".equals(shape)) {
                    JSONObject sourceJson = tempJsonObject.getJSONObject("source");
                    JSONObject targetJson = tempJsonObject.getJSONObject("target");
                    String routeObjId = "";
                    String targetId = "";
                    boolean multiBranch = false;
                    a:
                    for (int j = 0; j < coTechnicsRouteGroupList.length(); j++) {
                        JSONObject routeObj = coTechnicsRouteGroupList.getJSONObject(j);
                        if (routeObj.optString("id").equals(sourceJson.optString("cell"))) {
                            for (int k = 0; k < coTechnicsRouteGroupList.length(); k++) {
                                JSONObject routeObjs = coTechnicsRouteGroupList.getJSONObject(k);
                                if (routeObjs.has("isParent") && routeObjs.getBoolean("isParent")) {
                                    routeObjId = idFormat(routeObjs.optString("id"), dictMap);
                                    continue;
                                }
								if (routeObj.optString("groupId").equals(routeObjs.optString("groupId"))
										&& routeObjs.optString("id").equals(sourceJson.optString("cell"))) {
                                    routeObjId = idFormat(routeObjs.optString("id"), dictMap);
                                    break a;
                                }
                            }
                        }
                    }
                    b:
                    for (int j = 0; j < coTechnicsRouteGroupList.length(); j++) {
                        JSONObject routeObj = coTechnicsRouteGroupList.getJSONObject(j);
						if (routeObj.optString("id").equals(targetJson.optString("cell"))
								&& routeObj.optString("groupType").equals("3")) {
							for (int k = 0; k < coTechnicsRouteGroupList.length(); k++) {
								JSONObject routeObjs = coTechnicsRouteGroupList.getJSONObject(k);
								if (routeObjs.has("isParent") && routeObjs.getBoolean("isParent")) {
									targetId = idFormat(routeObjs.optString("id"), dictMap);
									continue;
								}
								if (routeObj.optString("id").equals(routeObjs.optString("id"))
										&& routeObjs.optString("reflowGroup").equals("false")) {
									targetId = idFormat(routeObjs.optString("id"), dictMap);
									break b;
								}
							}
						} else if (routeObj.optString("id").equals(targetJson.optString("cell"))) {
                            for (int k = 0; k < coTechnicsRouteGroupList.length(); k++) {
                                JSONObject routeObjs = coTechnicsRouteGroupList.getJSONObject(k);
                                if (routeObjs.has("isParent") && routeObjs.getBoolean("isParent")) {
                                    targetId = idFormat(routeObjs.optString("id"), dictMap);
                                    continue;
                                }
								if (routeObj.optString("groupId").equals(routeObjs.optString("groupId"))
										&& routeObjs.optString("reflowGroup").equals("false")) {
                                    targetId = idFormat(routeObjs.optString("id"), dictMap);
                                    break b;
                                }
                            }
                        }
                    }
                    sourceJson.put("cell", idFormat(sourceJson.optString("cell"), dictMap));
                    targetJson.put("cell", idFormat(targetJson.optString("cell"), dictMap));
					data.put("sourceId", routeObjId);
					data.put("targetId", targetId);
                    tempJsonObject.put("source", sourceJson);
                    tempJsonObject.put("target", targetJson);
                    CoTechnicsRouteControl coTechnicsRouteControl = JsonKit.fromJson(data.toString(),
                            CoTechnicsRouteControl.class);
                    appToolService.addSysDefCol(coTechnicsRouteControl, userPrincipal);
                    // 多分支工序的状态结果默认1
                    if (multiBranch) {
                        coTechnicsRouteControl.setPassResult("1");
                    } else {
                        coTechnicsRouteControl.setPassResult(reversePassResult(coTechnicsRouteControl.getPassResult()));
                    }
                    coTechnicsRouteControl.setRealLinkId(idFormat(coTechnicsRouteControl.getRealLinkId(), dictMap));
                    coTechnicsRouteControls.add(coTechnicsRouteControl);

                    // 新增工艺流程管控参数信息
                    if (multiBranch && data.has("paramList")) {
                        JSONArray paramListJsonArray = data.getJSONArray("paramList");
                        List<CoTechnicsRouteParamVo> coTechnicsRouteParamVoList = JsonKit
                                .parseJson(paramListJsonArray.toString(), CoTechnicsRouteParamVo.class);
                        if (CollKit.isNotEmpty(coTechnicsRouteParamVoList)) {
                            for (CoTechnicsRouteParamVo coTechnicsRouteParamVo : coTechnicsRouteParamVoList) {
                                CoTechnicsRouteParam coTechnicsRouteParam = new CoTechnicsRouteParam();
                                String id = coTechnicsRouteParamVo.getId();
                                if (StrKit.isNotBlank(id)) {
                                    pkList.add(id);
                                } else {
                                    id = IdKit.simpleUUID();
                                }
                                coTechnicsRouteParamVo.setId(id);
                                appToolService.addSysDefCol(coTechnicsRouteParamVo, userPrincipal);
                                coTechnicsRouteParamVo.setRgId(coTechnicsRouteControl.getRealLinkId());
                                coTechnicsRouteParamVo.setTechId(coTechnicsRouteControl.getTechId());
                                BeanUtil.copyProperties(coTechnicsRouteParamVo, coTechnicsRouteParam);
                                coTechnicsRouteParamList.add(coTechnicsRouteParam);
                            }
                        }
                    }
                }
                tempJsonObject.put("id", idFormat(tempJsonObject.optString("id"), dictMap));
                newRoutJa.put(tempJsonObject);
            }

            for (int i = 0; i < virtualLinesInfo.length(); i++) {
                JSONObject tempJsonObject = virtualLinesInfo.getJSONObject(i);
                String sourceId = idFormat(tempJsonObject.optString("sourceId"), dictMap);
                String targetId = idFormat(tempJsonObject.optString("targetId"), dictMap);
                CoTechnicsRouteControl coTechnicsRouteControl = new CoTechnicsRouteControl();
                coTechnicsRouteControl.setSourceId(sourceId);
                coTechnicsRouteControl.setTargetId(targetId);
                coTechnicsRouteControl.setVirtualFlag("Y");
                coTechnicsRouteControl.setPassResult("1");
                coTechnicsRouteControl.setTechId(coTechnics.getId());
                appToolService.addSysDefCol(coTechnicsRouteControl, userPrincipal);
                coTechnicsRouteControls.add(coTechnicsRouteControl);

            }

            coTechnicsRoute.setRouteJson(newRoutJa.toString());
            // id转换，前端传入后端的id有 - 需将id的 - 数据去除
            coTechnicsRoute.setItemConnectId(idFormat(coTechnicsRoute.getItemConnectId(), dictMap));
            coTechnicsRoute.setMoInputId(idFormat(coTechnicsRoute.getMoInputId(), dictMap));
            coTechnicsRoute.setMoOutputId(idFormat(coTechnicsRoute.getMoOutputId(), dictMap));
            coTechnicsRoute.setPoInputId(idFormat(coTechnicsRoute.getPoInputId(), dictMap));
            coTechnicsRoute.setPoOutputId(idFormat(coTechnicsRoute.getPoOutputId(), dictMap));
//			coTechnicsRoute.setStartGroupId(idFormat(coTechnicsRoute.getStartGroupId(), dictMap));
//			coTechnicsRoute.setEndGroupId(idFormat(coTechnicsRoute.getEndGroupId(), dictMap));
            coTechnicsRoute.setAgingStart(idFormat(coTechnicsRoute.getAgingStart(), dictMap));
            coTechnicsRoute.setAgingEnd(idFormat(coTechnicsRoute.getAgingEnd(), dictMap));
            coTechnicsRoute.setPrinterGroup(idFormat(coTechnicsRoute.getPrinterGroup(), dictMap));
            coTechnicsRoute.setReflowStart(idFormat(coTechnicsRoute.getReflowStart(), dictMap));
            coTechnicsRoute.setTechId(coTechnics.getId());

            String isFlowChange = requestData.optString("isFlowChange");
            // 流程图改变 保存流程图历史
            if ("Y".equals(isFlowChange)) {
                CoTechnicsRoute tempCoTechnicsRoute = technicService.getCoTechnicsRouteByTechId(coTechnics.getId());
                CoTechnicsRouteLog coTechnicsRouteLog = new CoTechnicsRouteLog();
                BeanUtil.copyProperties(tempCoTechnicsRoute, coTechnicsRouteLog);
                coTechnicsRouteLog.setId(IdKit.simpleUUID());
                appToolService.editSysDefCol(coTechnicsRouteLog, userPrincipal);
                technicService.save(coTechnicsRouteLog);
            }
            JSONArray itemInfoJa = requestData.optJSONArray("itemInfo");
            LOGGER.error("itemInfoJa==="+itemInfoJa);
            for (int i = 0; i < itemInfoJa.length(); i++) {
                JSONObject itemInfo = itemInfoJa.optJSONObject(i);
                String modelCodeId = itemInfo.optString("modelCodeId");
                LOGGER.error("modelCodeId"+i+"====="+modelCodeId);
                String id = itemInfo.optString("id");
               // technicService.deleteCoTechnicsModelByModelCodeId(modelCodeId);
                technicService.deleteCoTechnicsModel(modelCodeId, productSide, productStep);
				
                String memo = itemInfo.optString("memo");
                CoTechnicsModel coTechnicsModel = new CoTechnicsModel();

                if (StrKit.isNotBlank(id)) {
                    pkList.add(id);
                    appToolService.editSysDefCol(coTechnicsModel, userPrincipal);
                } else {
                    id = IdKit.simpleUUID();
                    appToolService.addSysDefCol(coTechnicsModel, userPrincipal);
                }
                coTechnicsModel.setId(id);
                coTechnicsModel.setModelCodeId(modelCodeId);
                LOGGER.error("modelCodeI===="+modelCodeId);
                coTechnicsModel.setMemo(memo);
                coTechnicsModel.setTechId(coTechnics.getId());
                coTechnicsModels.add(coTechnicsModel);
            }
            JSONArray technicsRouteCountInfoJa = requestData.optJSONArray("technicsRouteCountInfo");
            for (int i = 0; i < technicsRouteCountInfoJa.length(); i++) {
                JSONObject technicsRouteCountInfo = technicsRouteCountInfoJa.optJSONObject(i);
                technicsRouteCountInfo.put("startGroupId",
                        idFormat(technicsRouteCountInfo.optString("startGroupId"), dictMap));
                technicsRouteCountInfo.put("endGroupId",
                        idFormat(technicsRouteCountInfo.optString("endGroupId"), dictMap));
                CoTechnicsRouteCount coTechnicsRouteCount = JsonKit.fromJson(technicsRouteCountInfo.toString(),
                        CoTechnicsRouteCount.class);
                String id = coTechnicsRouteCount.getId();
                if (StrKit.isNotBlank(id)) {
                    pkList.add(id);
                    appToolService.editSysDefCol(coTechnicsRouteCount, userPrincipal);
                } else {
                    id = IdKit.simpleUUID();
                    appToolService.addSysDefCol(coTechnicsRouteCount, userPrincipal);
                }
                coTechnicsRouteCount.setId(id);
                coTechnicsRouteCount.setTechId(coTechnics.getId());
                coTechnicsRouteCounts.add(coTechnicsRouteCount);
            }
            //增加级联删除分支半成品
            technicService.deleteByGroupIdAndTechId(jsonArrayToArray(branchList), coTechnics.getId());
            technicService.deleteTechnicsInfoNotInPkList(pkList, coTechnics.getId());
            technicService.saveOrUpdate(coTechnics);
//            technicService.saveOrUpdate(coTechnicsRoute);
            //2023年8月16日--值为null也触发更新
            ServiceFacade.getDaoSupport().insertOrUpdate(coTechnicsRoute, false);
            technicService.saveOrUpdate(coTechnicsRouteGroups);
            technicService.saveOrUpdate(coTechnicsModels);
            technicService.saveOrUpdate(coTechnicsRouteControls);
            technicService.saveOrUpdate(coTechnicsRouteCounts);
            technicService.saveOrUpdate(coTechnicsRouteParamList);
        } catch (Exception e) {
        	e.printStackTrace();
            BussLogger.productError(this.getClass(), e);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    ServiceFacade.getMessageSource().getProText("修改失败:", "default_module") + e.getMessage());
        }
        return (T) Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
    }

    private String[] jsonArrayToArray(JSONArray branchList) {
        String[] stringArray = new String[branchList.length()];
        for (int i = 0; i < branchList.length(); i++) {
            stringArray[i] = branchList.getString(i);
        }
        return stringArray;
    }

    private String reversePassResult(String passResult) {
        if (StrKit.isBlank(passResult)) {
            return passResult;
        }
        String result = passResult;
        if ("OK".equals(passResult)) {
            result = "1";
        } else if ("NG".equals(passResult)) {
            result = "0";
        }
        return result;
    }

    private String reverseFlag(String flag) {
        if (StrKit.isBlank(flag)) {
            return flag;
        }
        if ("true".equals(flag)) {
            return "Y";
        } else {
            return "N";
        }
    }

    private static String idFormat(String idArr, Map<String, String> dictMap) {
        if (StrKit.isBlank(idArr)) {
            return idArr;
        }
        String result = "";
        String[] ids = idArr.split(",");
        if (ids.length > 1) {
            String[] results = new String[ids.length];
            for (int i = 0; i < ids.length; i++) {
                String id = ids[i];
                if (StrKit.isNotBlank(id) && dictMap.containsKey(id)) {
                    results[i] = dictMap.get(id);
                } else {
                    results[i] = IdKit.simpleUUID();
                    dictMap.put(id, results[i]);
                }
            }
            result = StrKit.join(",", (Object) results);
        } else {
            if (StrKit.isNotBlank(idArr) && dictMap.containsKey(idArr)) {
                result = dictMap.get(idArr);
            } else {
                result = IdKit.simpleUUID();
                dictMap.put(idArr, result);
            }
        }
        return result;
    }

    private String[] getStringArray(List<String> list) {
        String[] array = new String[list.size()];
        list.toArray(array);
        return array;
    }
}
