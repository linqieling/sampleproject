package moredev.productionctrl.technology.productconfiguration.service;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;

import moredev.productionctrl.technology.productconfiguration.dao.ProductParameterDao;

@Service
public class ProductParameterService {
	
	@Resource
	private ProductParameterDao parameterDao;
	
	/**  
	* @Description: 获取生产工序及工序参数信息
	* @param @param id
	* @param @param dataAuth
	* @param @return    参数  
	* @return List<Map<String,Object>>    返回类型  
	* @author chs
	* @date 2023年4月24日 
	*/  
	public List<Map<String, Object>> getGroupInfo(String id, String dataAuth) {
		// TODO Auto-generated method stub
		return parameterDao.getGroupInfo(id,dataAuth);
	}

	/**  
	* @Description: 新增产品料号的唯一校验  
	* @param @param bomId
	* @param @param dataAuth    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2023年4月25日 
	*/  
	public int getItemInfo(String bomId, String dataAuth) {
		// TODO Auto-generated method stub
		ProductParameterDao productParameterDao = new ProductParameterDao();
		return productParameterDao.getItemInfo(bomId,dataAuth);
	}

	/**  
	* @Description: 唯一性校验
	* @param @param bomId
	* @param @param groupId
	* @param @param productSide
	* @param @param dataAuth
	* @param @return    参数  
	* @return int    返回类型  
	* @author chs
	* @date 2023年5月5日 
	*/  
	public int getProdparamInfo(String bomId, String groupId, String productSide, String dataAuth) {
		// TODO Auto-generated method stub
		ProductParameterDao productParameterDao = new ProductParameterDao();
		return productParameterDao.getProdparamInfo(bomId,groupId,productSide,dataAuth);
	}

	/**  
	* @Description:获取工艺名称
	* @param @param groupParamId
	* @param @param dataAuth
	* @param @return    参数  
	* @return String    返回类型  
	* @author chs
	* @date 2023年5月5日 
	*/  
	public String getParamCode(String groupParamId, String dataAuth) {
		ProductParameterDao productParameterDao = new ProductParameterDao();
		return productParameterDao.getParamCode(groupParamId,dataAuth);
	}

	/**  
	* @Description: 修改时唯一性校验
	* @param @param bomId
	* @param @param dataAuth
	* @param @param id
	* @param @return    参数  
	* @return int    返回类型  
	* @author chs
	* @date 2023年5月5日 
	*/  
	public int getEditItemInfo(String bomId, String dataAuth, String id) {
		// TODO Auto-generated method stub
		ProductParameterDao productParameterDao = new ProductParameterDao();
		return productParameterDao.getEditItemInfo(bomId,dataAuth,id);
	}
}
