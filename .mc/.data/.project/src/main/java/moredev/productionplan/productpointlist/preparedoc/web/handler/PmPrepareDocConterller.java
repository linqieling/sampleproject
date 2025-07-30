package moredev.productionplan.productpointlist.preparedoc.web.handler;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.productionplan.productpointlist.preparedoc.service.PmPrepareDocService;

/**
 * @ClassName	产前确认单公共类
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年1月9日下午2:01:58
 */
@RestController
@RequestMapping("/webmvc/api/pmpreparedoc")
public class PmPrepareDocConterller {
	
	private Logger log = LoggerFactory.getLogger(this.getClass());
	
	PmPrepareDocService pmPrepareDocService=new PmPrepareDocService();
	
	
	public Object getPrepareModelSubInfoList() {
		return "";
		
	}
	

	
	
	
	/**@Description: 是否确认人
	 * @param id
	 * @return
	 * @return Boolean
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月11日 
	 */
	@GetMapping("/isCheckUser/{Id}")
	@ResponseBody
    public Object isCheckUser(@PathVariable("Id") String id) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		return pmPrepareDocService.isCheckUser(id,userId);
	}
	
	/**@Description: 是否审核人
	 * @param id
	 * @return
	 * @return Boolean
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月11日 
	 */
	@GetMapping("/isAuditUser/{Id}")
	@ResponseBody
    public Object isAuditUser(@PathVariable("Id") String id) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		return pmPrepareDocService.isAuditUser(id,userId);
	}
	
	
	/**@Description: 获取部门审核 指示单明细数据
	 * @param id
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月16日 
	 */
	
	@RequestMapping(value = "/getByTepmIdpmPrepareItemList",method= RequestMethod.POST)
	@ResponseBody
	public Object getPmPrepareDocList(@RequestBody Map<String, Object> map) {
		String id =StrKit.toString(map.get("ID"));
		List<Map<String, Object>> list =pmPrepareDocService.getPmPrepareDocList(id);
		return list;
		
	}
	
	
	/**@Description: TODO 审核
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月17日 
	 */
	@RequestMapping(value = "/updateTepmIdpmPrepareItemAudit",method= RequestMethod.POST)
	@ResponseBody
	public Object updateTepmIdpmPrepareItemAudit(@RequestBody Map<String, Object> map) {		
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		Integer alreadyAuditNum=0;
		try {
			transactionStatus = transactionManager.getTransaction();
			String id =StrKit.toString(map.get("id"));
			List<Map<String, Object>> children=(List<Map<String, Object>>) map.get("children");
			boolean flag=false;
			if (children.size() ==1) {
				String status=StrKit.toString(children.get(0).get("status"));
				String idSub=StrKit.toString(children.get(0).get("id"));
				String memoSub=StrKit.toString(children.get(0).get("auditMemo"));
				if("3".equals(status)) {
					alreadyAuditNum++;
					pmPrepareDocService.updatePrepareDocSubAudit(status,idSub,memoSub);
					flag=true;
				}			
			}else {
				for (int i = 0; i < children.size(); i++) {
					String status=StrKit.toString(children.get(i).get("status"));
					String idSub=StrKit.toString(children.get(i).get("id"));
					String memo=StrKit.toString(children.get(i).get("auditMemo"));
					if("3".equals(status)) {
						pmPrepareDocService.updatePrepareDocSubAudit(status,idSub,memo);
						alreadyAuditNum++;
						flag= true;
					}else {
						flag= false;
					}
				}
			}
			if (alreadyAuditNum==0) {
				pmPrepareDocService.updatePrepareDocAudit(id,"3");	
			}else if(alreadyAuditNum==children.size()){
				pmPrepareDocService.updatePrepareDocAudit(id,"4");
			}else if(alreadyAuditNum>=1 && alreadyAuditNum<children.size()) {
				pmPrepareDocService.updatePrepareDocAudit(id,"5");
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("审批失败", "default_module"));
		}
		if(alreadyAuditNum==0) {
			return Result.fail(ResponseCode.SUCCESS.getCode(), "未审批项目");
		}else {
			return Result.fail(ResponseCode.SUCCESS.getCode(), "审批成功");
		}
		
		
	}
	
	
	/**@Description: TODO 确认
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author gyx
	 * @date 2023年10月19日 
	 */
	@RequestMapping(value = "/updateTepmIdpmPrepareItemSure",method= RequestMethod.POST)
	@ResponseBody
	public Object updateTepmIdpmPrepareItemSure(@RequestBody Map<String, Object> map) {		
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String id =StrKit.toString(map.get("id"));
			String isOpen =StrKit.toString(map.get("isOpen"));
			String memo1 =StrKit.toString(map.get("memo"));
			List<Map<String, Object>> children=(List<Map<String, Object>>) map.get("children");
			boolean flag=false;
			//已确认明细项目数量
			Integer alreadySureNum=0;
			if (children.size() ==1) {
				String status=StrKit.toString(children.get(0).get("status"));
				String idSub=StrKit.toString(children.get(0).get("id"));
				String memoSub=StrKit.toString(children.get(0).get("changeMemo"));
				if("2".equals(status)) {
					alreadySureNum++;
					pmPrepareDocService.updatePrepareDocSubChange(status,idSub,memoSub);
					flag=true;
				}			
			}else {
				for (int i = 0; i < children.size(); i++) {
					String status=StrKit.toString(children.get(i).get("status"));
					String idSub=StrKit.toString(children.get(i).get("id"));
					String memo=StrKit.toString(children.get(i).get("changeMemo"));
					if("2".equals(status)) {
						alreadySureNum++;
						pmPrepareDocService.updatePrepareDocSubChange(status,idSub,memo);
						flag= true;
					}else {
						flag= false;
					}
				}
			}
			//已确认明细项目数量为0，修改生产指示单状态为待确认
			if (alreadySureNum==0) {
				pmPrepareDocService.updatePrepareDocChange(id,"6",isOpen,memo1);	
			//已确认明细项目数量等于明细项目总数，修改生产指示单状态为确认完成
			}else if(alreadySureNum==children.size()){
				pmPrepareDocService.updatePrepareDocChange(id,"3",isOpen,memo1);
			//已确认明细项目数量大于等于1,且小于明细项目总数，则修改生产指示单状态为确认中
			}else if(alreadySureNum>=1 && alreadySureNum<children.size()){
				pmPrepareDocService.updatePrepareDocChange(id,"2",isOpen,memo1);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("updateTepmIdpmPrepareItemChange.error: {}", e);
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("确认失败", "default_module"));
		}		
		return Result.fail(ResponseCode.SUCCESS.getCode(), "确认成功");
		
	}
	
	
	
	
	/**@Description: TODO 变更
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月17日 
	 */
	@RequestMapping(value = "/updateTepmIdpmPrepareItemChange",method= RequestMethod.POST)
	@ResponseBody
	public Object updateTepmIdpmPrepareItemChange(@RequestBody Map<String, Object> map) {		
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String id =StrKit.toString(map.get("id"));
			String isOpen =StrKit.toString(map.get("isOpen"));
			String memo1 =StrKit.toString(map.get("memo"));
			List<Map<String, Object>> children=(List<Map<String, Object>>) map.get("children");
			boolean flag=false;
			//已确认明细项目数量
			Integer alreadySureNum=0;
			if (children.size() ==1) {
				String status=StrKit.toString(children.get(0).get("status"));
				String idSub=StrKit.toString(children.get(0).get("id"));
				String memoSub=StrKit.toString(children.get(0).get("changeMemo"));
				if("4".equals(status)) {
					pmPrepareDocService.updatePrepareDocSubChange(status,idSub,memoSub);
					flag=true;
				}			
			}else {
				for (int i = 0; i < children.size(); i++) {
					String status=StrKit.toString(children.get(i).get("status"));
					String idSub=StrKit.toString(children.get(i).get("id"));
					String memo=StrKit.toString(children.get(i).get("changeMemo"));
					if("4".equals(status)) {
						pmPrepareDocService.updatePrepareDocSubChange(status,idSub,memo);
						flag= true;
					}else {
						alreadySureNum++;
						flag= false;
					}
				}
			}
			//已确认明细项目数量为0，修改生产指示单状态为待确认
			if (alreadySureNum==0) {
				pmPrepareDocService.updatePrepareDocChange(id,"6",isOpen,memo1);	
			//已确认明细项目数量等于明细项目总数，修改生产指示单状态为确认完成
			}else if(alreadySureNum==children.size()){
				pmPrepareDocService.updatePrepareDocChange(id,"3",isOpen,memo1);
			//已确认明细项目数量大于等于1,且小于明细项目总数，则修改生产指示单状态为确认中
			}else if(alreadySureNum>=1 && alreadySureNum<children.size()){
				pmPrepareDocService.updatePrepareDocChange(id,"2",isOpen,memo1);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("updateTepmIdpmPrepareItemChange.error: {}", e);
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("变更失败", "default_module"));
		}		
		return Result.fail(ResponseCode.SUCCESS.getCode(), "变更成功");
		
	}
	@RequestMapping(value = "/getPmPrepareDocByItemCodeId",method= RequestMethod.POST)
	@ResponseBody
	public Object getPmPrepareDocByItemCodeId(@RequestBody Map<String, Object> map) {	
		try {
			String modelCodeId = StrKit.toString(map.get("modelCodeId"));
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> list=pmPrepareDocService.getPmPrepareDocByItemCodeId(modelCodeId,userPrincipal.getDataAuth());
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("查询失败", "default_module"));
		}
	}
	
	
	
	
	
	

}
