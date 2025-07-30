package moredev.configinfo.productbom.web.handler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.configinfo.productbom.dao.BussBom;
import moredev.configinfo.productbom.model.entity.CoBomItemPosition;



/**  
* @ClassName: ProductXYInfoCommonCtroller  
* @Description: 产品物料坐标ctoller接口 
* @author chs
* @date 2023年1月4日  
*    
*/  
@RestController
@RequestMapping("/webmvc/api/productXYInfo")
public class ProductXYInfoCommonCtroller {
	
	/**  
	* @Description: 新增产品物料坐标  
	* @param @param map
	* @param @return    参数  
	* @return Object    返回类型  
	* @author chs
	* @date 2023年1月4日 
	*/  
	@RequestMapping("/addProductXYInfo")
	public Object addProductXYInfo(@RequestBody HashMap<String, Object> map) {
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
			String productSide = (String) map.get("productSide");
			String modelCodeId = (String) map.get("modelId");
			String modelVersion = (String) map.get("modelVersion");
			List<Map> childrens = (List<Map>) map.get("children");
			// 校验产品和面别唯一性
			if (StrKit.isNotBlank(BussBom.checkProductSideIsOnly(modelCodeId, modelVersion, productSide, userPrincipal.getDataAuth()))) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("已存在此产品料号+面别", "default_module"));
			}
			List<CoBomItemPosition> coBomItemPositions = new ArrayList<CoBomItemPosition>();
			Map<String,String> tempMap = new HashMap<String, String>();
			List<String> pointLocations = new ArrayList<String>();
			List<String> xyLocations = new ArrayList<String>();
			for(int i = 0; i < childrens.size(); i ++) {
				tempMap = childrens.get(i);
				if(i == 0) {
					pointLocations.add(tempMap.get("POINT_LOCATION"));
					String xyLocation = tempMap.get("POINT_X") + ":" + tempMap.get("POINT_Y");
					xyLocations.add(xyLocation);
				}else {
					if(pointLocations.contains(tempMap.get("POINT_LOCATION"))) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("点位出现重复,请检查物料坐标数据", "default_module"));
					}else {
						pointLocations.add(tempMap.get("POINT_LOCATION"));
					}
					String xyLocation = tempMap.get("POINT_X") + ":" + tempMap.get("POINT_Y");
					if(xyLocations.contains(xyLocation)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("X坐标+Y坐标出现重复,请检查物料坐标数据", "default_module"));
					}else {
						xyLocations.add(xyLocation);
					}
				}
				CoBomItemPosition coBomItemPosition = new CoBomItemPosition();
				coBomItemPosition.setItemCodeId(tempMap.get("ITEM_CODE_ID"));
				coBomItemPosition.setPointLocation(tempMap.get("POINT_LOCATION"));
				coBomItemPosition.setItemCode(tempMap.get("ITEM_CODE"));
				coBomItemPosition.setPointX(tempMap.get("POINT_X"));
				coBomItemPosition.setPointY(tempMap.get("POINT_Y"));
				coBomItemPosition.setCreateUser(userPrincipal.getUserId());
				coBomItemPosition.setDataAuth(userPrincipal.getDataAuth());
				coBomItemPosition.setCreateTime(DateKit.currentTime());
				coBomItemPosition.setDeptId(userPrincipal.getDeptId());
				coBomItemPosition.setId(IdKit.fastSimpleUUID());
				coBomItemPosition.setProductSide(productSide);
				coBomItemPosition.setModelCodeId(modelCodeId);
				coBomItemPosition.setModelVer(modelVersion);
				coBomItemPositions.add(coBomItemPosition);
			}
			ServiceFacade.getDaoSupport().insert(coBomItemPositions.toArray());
		}catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
		}
		return  Result.success(ServiceFacade.getMessageSource().getProText("新增成功", "default_module")); 
	}
	
	/**  
	* @Description: 产品物料坐标表格数据回显  
	* @param @param map
	* @param @return    参数  
	* @return Object    返回类型  
	* @author chs
	* @date 2023年1月4日 
	*/  
	@RequestMapping("/getTableInfo")
	public Object getTableInfo(@RequestBody HashMap<String, Object> map) {
		List<Map<String, Object>> resMap =  BussBom.getTableInfo(map);
		resMap = MapKeyToUpperCase.upperCaseMapList(resMap);
		return resMap;
	}
	
	
	/**  
	* @Description: 修改产品物料坐标 
	* @param @param map
	* @param @return    参数  
	* @return Object    返回类型  
	* @author chs
	* @date 2023年1月4日 
	*/  
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@RequestMapping("/editProductXYInfo")
	public Object editProductXYInfo(@RequestBody HashMap<String, Object> map) {
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
			String productSide =  (String) map.get("productSide");
			String modelCodeId = (String) map.get("modelId");
			String modelVersion = (String) map.get("modelVersion");
			String userId = (String) map.get("createUser");
			Long createTime = Long.valueOf((String) map.get("createTime")) ;
			List<Map> childrens = (List<Map>) map.get("children");
			
			Date createDate = new Date(createTime);
			List<CoBomItemPosition> coBomItemPositions = new ArrayList<CoBomItemPosition>();
			Map<String,String> tempMap = new HashMap<String, String>();
			List<String> pointLocations = new ArrayList<String>();
			List<String> xyLocations = new ArrayList<String>();
			for(int i = 0; i < childrens.size(); i ++) {
				tempMap = childrens.get(i);
				if(i == 0) {
					pointLocations.add(tempMap.get("POINT_LOCATION"));
					String xyLocation = tempMap.get("POINT_X") + ":" + tempMap.get("POINT_Y");
					xyLocations.add(xyLocation);
				}else {
					if(pointLocations.contains(tempMap.get("POINT_LOCATION"))) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("点位出现重复,请检查物料坐标数据", "default_module"));
					}else {
						pointLocations.add(tempMap.get("POINT_LOCATION"));
					}
					String xyLocation = tempMap.get("POINT_X") + ":" + tempMap.get("POINT_Y");
					if(xyLocations.contains(xyLocation)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("X坐标+Y坐标出现重复,请检查物料坐标数据", "default_module"));
					}else {
						xyLocations.add(xyLocation);
					}
				}
				CoBomItemPosition coBomItemPosition = new CoBomItemPosition();
				coBomItemPosition.setItemCodeId(tempMap.get("ITEM_CODE_ID"));
				coBomItemPosition.setPointLocation(tempMap.get("POINT_LOCATION"));
				coBomItemPosition.setItemCode(tempMap.get("ITEM_CODE"));
				coBomItemPosition.setPointX(tempMap.get("POINT_X"));
				coBomItemPosition.setPointY(tempMap.get("POINT_Y"));
				coBomItemPosition.setCreateUser(userId);
				coBomItemPosition.setDataAuth(userPrincipal.getDataAuth());
				coBomItemPosition.setCreateTime(createDate);
				coBomItemPosition.setEditTime(DateKit.currentTime());
				coBomItemPosition.setEditUser(userPrincipal.getUserId());
				coBomItemPosition.setDeptId(userPrincipal.getDeptId());
				coBomItemPosition.setId(IdKit.fastSimpleUUID());
				coBomItemPosition.setProductSide(productSide);
				coBomItemPosition.setModelCodeId(modelCodeId);
				coBomItemPosition.setModelVer(modelVersion);
				coBomItemPositions.add(coBomItemPosition);
			}
			//需要删除的物料信息
			BussBom.delProductXYInfo(productSide,modelCodeId,modelVersion,userPrincipal.getDataAuth());
			ServiceFacade.getDaoSupport().insert(coBomItemPositions.toArray());
		}catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage()); 
		}
		return  Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module")); 
	}
}
