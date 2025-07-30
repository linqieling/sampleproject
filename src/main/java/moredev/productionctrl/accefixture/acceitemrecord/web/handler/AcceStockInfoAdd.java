package moredev.productionctrl.accefixture.acceitemrecord.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.CommonMethod;

import moredev.common.cls.command.MultilingualUtil;
import moredev.common.cls.print.SaveReprintCodeInfo;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;
import moredev.productionctrl.accefixture.acceitemrecord.service.AcceInfoService;
import moredev.productionctrl.accefixture.acceitemrecord.service.BarcodeGenerator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
/**
*	辅料信息新增
* @author 林桂辉
* 2023-03-08
*/
@DynamicInsertHandler(pageCode = "pageAcceStockInfoAdd",areaCode = "blockAcceStockInfoAdd")
public class AcceStockInfoAdd extends AbstractInsertHandlerAdapter{
	@Autowired
	AcceInfoService acceInfoService;
	/**
	* 数据接收处理,可以得到浏览器提交的body参数 <br/>
	* 可以做一些Http的头部校验
	*
	* @param context 请求上下文
	* @return requestBody请求体
	* @throws Exception 异常
	*/
	@Override
	public String dataAccept(OpenRequestContext context) throws Exception {
		return super.dataAccept(context);
	}
	/**
	* 数据绑定处理，可以得到由body参数转化的视图对象
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求体
	* @return 视图对象
	* @throws Exception 异常
	*/
	@Override
	public List<InsertForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	* <br/>可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据有效性校验处理
	* <br/>验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
	* <br/>可以调整需要跳过的验证的字段，不需要xss验证的字段
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataValidate(context, formList, domainList);
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据保存处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回添加对象
	* @throws Exception 异常
	*/
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		InsertFormDomain insertFormDomain=domainList.get(0);
		AcceStockInfo acceStockInfo = (AcceStockInfo)insertFormDomain.getDomain();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth=userPrincipal.getDataAuth();//组织机构
		String storageId = acceStockInfo.getStorageId();//库位
		String itemCodeId = acceStockInfo.getItemCodeId(); //辅料信息ID
		String productLot = acceStockInfo.getProductLot();//生产批次号
		String instockType = acceStockInfo.getInstockType();//入库方式
		String poDetailId = acceStockInfo.getPoDetailId();
		BigDecimal weight = acceStockInfo.getWeight();
		String isPrint = acceStockInfo.getIsPrint();
		String templateId = acceStockInfo.getTemplateId();
		String isMixing = acceStockInfo.getIsMixing();
		//回温
		BigDecimal thawingMin = Optional.ofNullable(acceStockInfo.getThawingMin())
				.orElse(BigDecimal.ZERO);
		BigDecimal thawingMax =  Optional.ofNullable(acceStockInfo.getThawingMax())
				.orElse(BigDecimal.ZERO);
		// 搅拌
		BigDecimal mixingMin = Optional.ofNullable(acceStockInfo.getMixingMin())
				.orElse(BigDecimal.ZERO);
		BigDecimal mixingMax = Optional.ofNullable(acceStockInfo.getMixingMax())
				.orElse(BigDecimal.ZERO);
		Map<String,Object> storageCodeMap=null;
		List<Map<String, Object>> ingredients=null;
		String itemSn = acceStockInfo.getItemSn(); 
		String checkSnRule = "";
		String res = "";
		String[] itemSns = null;
		int itemSnNum = 1;
		String snGenRule = "";
		Map<String,Object> stockInfo=null;
		String isFlag = "success";
		Map<String, Object> isControl=acceInfoService.getIsControl(dataAuth);
		if (thawingMin.compareTo(thawingMax)>0){
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("回温时长下限不能大于回温时长上限", "default_module"));
		}
		if ("Y".equals(isMixing) && mixingMin.compareTo(mixingMax)>0){
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("搅拌时长下限不能大于搅拌时长上限", "default_module"));
		}
		if (isControl.get("CNUM").toString().equals("1")) {
//			if (null == storageId || storageId.equals("")) {
//				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请先选择库位"));
//			}
			//wy 2024.3.18
			if(StrKit.isEmpty(storageId)){
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("启用冰箱存放辅料开关时,请关联库位"));
			}
		}	
		if (StrKit.isNotBlank(storageId)) {
			storageCodeMap = acceInfoService.getStorageCode(storageId,dataAuth);
				//校验库位是否有数据
				if (Integer.valueOf(String.valueOf(storageCodeMap.get("CON")))>=1) {
					//2021-09-18 cxp   SMT004管控
					ingredients = CommonMethod.getParameterInfo("SMT004",dataAuth);
					if ("1".equals(String.valueOf(ingredients.get(0).get("VR_VALUE")))) {
						stockInfo = acceInfoService.getStockInfo(itemCodeId,productLot,storageId,dataAuth);
						if (Integer.valueOf(String.valueOf(stockInfo.get("CNUM")))<1) {
							return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("同个冰箱、同库位只能放置同料号且同个批次的辅料"));
						}
					}else {
						stockInfo = acceInfoService.getStockInfo(itemCodeId,storageId,dataAuth);
						if (Integer.valueOf(String.valueOf(stockInfo.get("CNUM")))<1) {
							return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("同一库位只能存放同一料号辅料"));
						}
					}
				}
				
		}
		Map<String,Object> itemCodeMap = acceInfoService.getAcceItemByCode(itemCodeId, dataAuth);
		// 根据辅料料号获取条码检验和生成规则
		List<Map<String, Object>> list1 = CommonMethod.getParameterInfo("SMT003", dataAuth);
		String vrvalue = (String) list1.get(0).get("VR_VALUE");
		//wy采购单不做校验
//		if (vrvalue.equals("1")) {
//			if ("".equals(poDetailId)) {
//				//return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("PO_EXISTS_ERROR"));
//				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("辅料入库必须关联采购单开启，请选择采购单！"));
//			}
//		}		
		if ("1".equals(instockType)) {
			// 个体
			if (itemCodeMap != null && !itemCodeMap.isEmpty()) {
				if (itemCodeMap.get("SN_CHECK_RULE") != null) {
					checkSnRule = itemCodeMap.get("SN_CHECK_RULE").toString();
				}
			}
			// 校验条码规则
			if ("".equals(checkSnRule)) {
				Map<String,Object> tempMap = acceInfoService.getDefaultCheckRule(dataAuth);
				if (tempMap == null || tempMap.isEmpty()) {				
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("注: 辅料料号条码校验规则为空"));
				} else {
					checkSnRule = tempMap.get("ID").toString();
				}
			}
			res = acceInfoService.checkSnByProcedure(dataAuth, itemSn, checkSnRule);
			if (!"OK".equals(res)) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage(res));
			}
			// 判断物料SN是否已存在
			String tempItemSn = "'" + itemSn + "'";
			Map<String,Object> tempMap = acceInfoService.getAcceStockInfoByItemSn(tempItemSn, dataAuth);
			if (tempMap != null && !tempMap.isEmpty()) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("注：物料SN已存在"));			}			
			itemSns =  new String[] { itemSn };		
			// 若采购单不为空 则修改采购单接收数量
//			if (!"".equals(poDetailId)) {
//				int planNum = 0;
//				int receiveNum = 0;
//				List<Map<String, Object>> tempList = acceInfoService.getPoNum(poDetailId, itemCodeId, dataAuth);
//				if (tempList != null && !tempList.isEmpty()) {
//					planNum = Integer.parseInt(tempList.get(0).get("PLAN_NUM").toString());
//					receiveNum = Integer.parseInt(tempList.get(0).get("RECEIVE_NUM").toString());
//				} else {
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("注:辅料料号不属于所选采购单，请更换"));
//				}
//				if (receiveNum + itemSnNum > planNum) {
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("注:接收数量+批量数量超出计划数量"));
//				}
//				acceInfoService.editPodetailNew(itemSns.length, poDetailId, itemCodeId, dataAuth,userPrincipal.getUserId());
//			}
		} else if ("2".equals(instockType)) {
			// 批量
			if (itemCodeMap != null && !itemCodeMap.isEmpty()) {
				if (itemCodeMap.get("SN_GEN_RULE") != null) {
					snGenRule = itemCodeMap.get("SN_GEN_RULE").toString();
				}
			}
		// 批量生成条码	
			int tempNum = 1;
			if (itemSn != null && !"".equals(itemSn)) {
				tempNum = Integer.parseInt(itemSn);
			}

			
			if ("".equals(snGenRule)) {
				// 获取“辅料制具料号”默认的条码规则
				String tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='2' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
				List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(tempSql,dataAuth);
				if (null!= list && !list.isEmpty()) {
					snGenRule = StrKit.toString(list.get(0).get("CREATE_RULE"));
				} 
			}
			String params = "M_ITEM_CODE:'" + itemCodeMap.get("ITEM_CODE") + "';M_ITEM_TYPE:'" + "" + "';M_EMP:'" + userPrincipal.getUserId()
					+ "';M_DATA_AUTH:'" + dataAuth + "'";
			Map<String, Object> ruleMap = new BarcodeGenerator(snGenRule, dataAuth, userPrincipal.getUserId())
					.genrateSn(params,tempNum);
			if (!StrKit.toBoolean(StrKit.toString(ruleMap.get("res")))) {				
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage(StrKit.toString(ruleMap.get("errmsg"))));
			}
			List<String> rulelist = new ArrayList<String>();
			rulelist = (List) ruleMap.get("list");
			itemSns =  rulelist.toArray(new String[] {});
			
			
			//itemSns="DJ25"+"-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
			String tempItemSn = "'" + StrKit.join("','", (Object)itemSns) + "'";
			// 判断生成的SN是否已存在
			try {
				Map<String,Object> tempMap = acceInfoService.getAcceStockInfoByItemSn(tempItemSn, dataAuth);
				if (tempMap != null && !tempMap.isEmpty()) {
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("物料SN已存在"));
				}	
			}catch(Exception e){
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("物料SN已存在"));
			}		
			itemSnNum = tempNum;
			
			isFlag = "success";
//            List<Map<String, Object>> list1 = CommonMethod.getParameterInfo("SMT003", dataAuth);
//			String vrvalue = (String) list1.get(0).get("VR_VALUE");
//			if (vrvalue.equals("1")) {
//				if ("".equals(poDetailId)) {
//					//return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("PO_EXISTS_ERROR"));
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("辅料入库必须关联采购单开启，请选择采购单！"));
//				}
//				
//			}
			
			// 若采购单不为空 则修改采购单接收数量
//			if (!"".equals(poDetailId)) {
//				int planNum = 0;
//				int receiveNum = 0;
//				List<Map<String, Object>> tempList = acceInfoService.getPoNum(poDetailId, itemCodeId, dataAuth);
//				if (tempList != null && !tempList.isEmpty()) {
//					planNum = Integer.parseInt(tempList.get(0).get("PLAN_NUM").toString());
//					receiveNum = Integer.parseInt(tempList.get(0).get("RECEIVE_NUM").toString());
//				} else {
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("注:辅料料号不属于所选采购单，请更换"));
//				}
//				if (receiveNum + itemSnNum > planNum) {
//					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("注:接收数量+批量数量超出计划数量"));
//				}
//				acceInfoService.editPodetailNew(itemSns.length, poDetailId, itemCodeId, dataAuth,userPrincipal.getUserId());
//			}
			
			String splitSource = "1";
			if ("Y".equals(isPrint)) {
				// 若打印标签标志不为空 则调用SaveReprintCodeInfo getLabelDetailInfo
				// JSONArray jsonArray = new JSONArray(itemSns);
				SaveReprintCodeInfo printInfo = new SaveReprintCodeInfo();
				List<Map<String, Object>> labelList = new ArrayList<Map<String, Object>>();
				for (int i = 0; i < itemSns.length; i++) {
					 printInfo.getLabelDetailInfo(templateId,StrKit.toString(itemCodeMap.get("ITEM_CODE")) , itemSns[i],
								dataAuth, userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), "1", "3", itemSns[i], splitSource);// labelVal 打印内容
						// Map<String, Object> labelMap =new PackSnInfoDao().getPrintInfo("1", templateId, itemSns[i], dataAuth, null, "2");
						//labelList.add(labelMap);
				}
				//isFlag = "success";
				//isMap.put("labelList", labelList);
			}
		}
		for (int i = 0; i < itemSns.length; i++) {
			//创建辅料信息并插入PM_辅料库存信息表
			AcceStockInfo acceStockInfoTmp= (AcceStockInfo)insertFormDomain.getDomain();
			acceStockInfoTmp.setItemSn(itemSns[i]);
			acceStockInfoTmp.setId(IdKit.fastSimpleUUID());
			acceStockInfoTmp.setStatus("1");
			acceStockInfoTmp.setInstockEmp(userPrincipal.getUserId());
			acceStockInfoTmp.setInstockTime(DateKit.currentTime());
			ServiceFacade.getDaoSupport().insert(acceStockInfoTmp);
			
			acceStockInfo.setStatus("1");
			acceStockInfo.setInstockEmp(userPrincipal.getUserId());
			acceStockInfo.setInstockTime(DateKit.currentTime());
			AcceSnLog acceSnLog=new AcceSnLog();
			acceSnLog.setId(IdKit.getSortedID());
			acceSnLog.setCreateTime(DateKit.currentTime());
			acceSnLog.setCreateUser(userPrincipal.getUserId());
			acceSnLog.setDeptId(userPrincipal.getDeptId());
			acceSnLog.setDataAuth(dataAuth);
			acceSnLog.setItemSn(itemSns[i]);
			acceSnLog.setItemTypeDesc(itemCodeMap.get("ITEM_TYPE").toString());
			acceSnLog.setWeight(weight);
			acceSnLog.setItemCodeId(itemCodeId);
			acceSnLog.setOperateType("辅料入库");
			acceSnLog.setStatus("1");
			acceSnLog.setEmpName(userPrincipal.getUserDetails().getName());
			acceSnLog.setOperateWay("2");
			acceInfoService.saveAcceSnLog(acceSnLog);
		}		
		return itemSns;
	}
	/**
	* 数据保存完成后处理
	* <br/>在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void saveCompleted(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		
		super.saveCompleted(context, formList, domainList);
	}
}
