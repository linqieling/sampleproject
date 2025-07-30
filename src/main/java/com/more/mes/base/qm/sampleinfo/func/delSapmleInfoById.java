package com.more.mes.base.qm.sampleinfo.func;
/**
 * 
 * @MethodName: selectSapleInfoById
 * @Description: 检验项目删除功能
 * @author lgh
 * @param id,dataAuth
 * @return list
 * @date 2022-10-14 13:57:25
 */
import java.util.List;
import java.util.Map;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.sampleinfo.QmTestItem;
import com.more.buss.db.samplemod.QmTestItemTemplate;
import com.more.buss.db.samplemod.QmTestItemTemplateSub;
import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import springfox.documentation.swagger.web.SwaggerApiListingReader;

@RestController
@RequestMapping("/webmvc/api/qm")
public class delSapmleInfoById {
	
	/**
	 * 
	 * @MethodName: selectSapleInfoById
	 * @Description: 查询检验项目模板
	 * @author lgh
	 * @param id,dataAuth
	 * @return list
	 * @date 2022-10-14 13:57:25
	 */
	@PostMapping("/selectSapleInfoById")
	@ResponseBody
	public String selectSapleInfoById(@RequestBody Map<String, Object> map) {
			try {
				String[] ids=StrKit.toString(map.get("ids")).split(",");
				 UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal(); //获取登录信息
				 List<Map<String, Object>> relist = null;
				 List<Map<String, Object>> relist1=null;
				 ItemCheck itemCheck=new ItemCheck(); 
				 for (int i = 0; i < ids.length; i++) {
					 System.out.println(ids[i]);
					  relist=itemCheck.getModIdbyItemId(ids[i],userPrincipal.getDataAuth()); //查询模板数据
					  relist1=itemCheck.getConfigbyItemId(ids[i],userPrincipal.getDataAuth()); //查询检验设置数据
					  if(relist.size()>0||relist1.size()>0) {
						  if(relist.size()>0&&relist1.size()>0) {
							  return "检验模板中与检验项目设置中存在检验项目，是否删除";
						  }else if(relist.size()>0) {
							  return "检验模板中存在检验项目，是否删除";
						  }else if(relist1.size()>0) {
							  return "检验项目设置中存在检验项目，是否删除";
						  }
					  }
				  }
			} catch (Exception e) {
				// TODO: handle exception
				throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),ServiceFacade.getMessageSource().getProText("库存复检方案查询失败", "default_module"));
			}
		return null;
	}
	/**
	 * 
	 * @MethodName: delSapmleById
	 * @Description: 删除模板功能   
	 * @author lgh
	 * @param id,dataAuth
	 * @return list
	 * @date 2022-10-14 13:57:25
	 */
	@PostMapping("/delSapmleById")
	@ResponseBody
	public void delSapmleById(@RequestBody Map<String, Object> map) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String[] ids=StrKit.toString(map.get("ids")).split(",");
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal(); //获取登录信息
			ItemCheck itemCheck=new ItemCheck();
			List<Map<String, Object>> relist = null; //查询模版数据
			List<Map<String, Object>> relist1=null; //查询检验设置数据
			for (int i = 0; i < ids.length; i++) {
				relist=itemCheck.getModIdbyItemId(ids[i],userPrincipal.getDataAuth());
			    relist1=itemCheck.getConfigbyItemId(ids[i],userPrincipal.getDataAuth());		    
			    if(relist.size()>0) {
					for (int j = 0; j < relist.size(); j++) {
					   String modId=(String)relist.get(j).get("TEMPLATE_ID");
					   int modCount=itemCheck.getModItemCount(modId,userPrincipal.getDataAuth());
					   
					   if(modCount==1) {  //判读检验模板是否唯一
						   QmTestItemTemplate qmTestItemTemplate=new QmTestItemTemplate();					   
						   qmTestItemTemplate.setId(modId);
						   qmTestItemTemplate.setDataAuth(userPrincipal.getDataAuth());
						   ServiceFacade.getDaoSupport().delete(qmTestItemTemplate); //删除模板表数据		   				   
						  }
						   QmTestItemTemplateSub qmTestItemTemplateSub=itemCheck.selectQmTestItemSub(ids[i], modId);
						   if(! qmTestItemTemplateSub.getId().isEmpty()) {
							   ServiceFacade.getDaoSupport().delete(qmTestItemTemplateSub);//删除模板关系表数据
						   }
						  
					   }
					}
				   if(relist1.size()>0) { 
					   for (int j = 0; j < relist1.size(); j++) {					   
						   String configId= (String)relist1.get(j).get("ID"); //设置详情ID
						   String item_sn= (String)relist1.get(j).get("TEST_ITEM_SN");//关系表项目代码
						   String item_setting_id= (String)relist1.get(j).get("ITEM_SETTING_ID");//设置ID					   
						   int itemCount=itemCheck.getConfigItemCount(item_setting_id,userPrincipal.getDataAuth());
						   if(itemCount ==1) { //判断检验设置是否唯一
							   QmTestItemSetting qmTestItemSetting=new QmTestItemSetting();
							   qmTestItemSetting.setId(item_setting_id);
							   ServiceFacade.getDaoSupport().delete(qmTestItemSetting); //删除模板设置表
						   }
						   QmTestItemSettingSub qmTestItemSettingSub=itemCheck.selectQmTestItemSettingSub(configId, item_sn); //删除模板设置关系表
						   ServiceFacade.getDaoSupport().delete(qmTestItemSettingSub);					   
					   }
					   
				   }
				   QmTestItem qmTestItem=new QmTestItem();
				   qmTestItem.setId(ids[i]);
				   qmTestItem.setDataAuth(userPrincipal.getDataAuth()); 
				   ServiceFacade.getDaoSupport().delete(qmTestItem);	//删除样本信息数据     
				}
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),ServiceFacade.getMessageSource().getProText("删除失败", "default_module"));
		}
	
	}
	
}
