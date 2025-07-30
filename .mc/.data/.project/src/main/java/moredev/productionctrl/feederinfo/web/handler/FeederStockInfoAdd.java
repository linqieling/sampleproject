package moredev.productionctrl.feederinfo.web.handler;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.barcode.GetSnService;

import moredev.common.cls.BussTemplate;
import moredev.common.cls.command.MultilingualUtil;
import moredev.common.cls.print.SaveReprintCodeInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederChanelInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederSnLog;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.service.IFeederStockInfoService;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.bouncycastle.jcajce.provider.digest.Skein;
import org.springframework.beans.factory.annotation.Autowired;
/**
*	FEEDER库存信息
* @author 林桂辉
* 2023-05-29
*/
@DynamicInsertHandler(pageCode = "pageFeederStockInfoAdd",areaCode = "blockFeederStockInfoAdd")
public class FeederStockInfoAdd extends AbstractInsertHandlerAdapter{
	@Autowired
	private IFeederStockInfoService iFeederStockInfoService;
	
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
		InsertFormDomain insertFormDomain = domainList.get(0);
		FeederStockInfo feederStockInfo = (FeederStockInfo)insertFormDomain.getDomain();
		String addType = feederStockInfo.getAddType();
		String feederSn = feederStockInfo.getFeederSn();
		String feederIdInfo = feederStockInfo.getFeederId();
		String templateId = feederStockInfo.getTemplateId();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		feederStockInfo.setStatus("1");
		//个体
		if (StrKit.equals("1", addType)) {
			//feederSn 唯一性校验
			int feederSnCount=iFeederStockInfoService.getFeederStockInfoByFeederSn(feederSn,userPrincipal.getDataAuth());
			if(feederSnCount>0) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("该FeederSn已存在"));
			}
			if(StrKit.isNotBlank(feederIdInfo)) {
				int feederIdCount=iFeederStockInfoService.getFeederStockInfoByFeederId(feederSn,userPrincipal.getDataAuth());
				if(feederIdCount>0) {
				   return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("该FeederId已存在"));
				}
			}		
			List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
			for (int i = 0; i < children.size(); i++) {
				FeederChanelInfo feederChanelInfo =(FeederChanelInfo) children.get(i).getDomain();
				String chanelCode = feederChanelInfo.getChanelCode();
				String feederSn2 = feederChanelInfo.getFeederSn();
				feederChanelInfo.setChanelCode(feederSn2+chanelCode);
				
				//打印
				if (StrKit.isNotBlank(templateId)) {
					SaveReprintCodeInfo printInfo = new SaveReprintCodeInfo();
					printInfo.getLabelDetailInfo(templateId, null, feederSn2+chanelCode, userPrincipal.getDataAuth(), 
							userPrincipal.getUserId(), userPrincipal.getLoginName(), "1","3",feederSn2,"1");
					BussTemplate bussTemplateDao = new BussTemplate();
					Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(templateId, 
							feederSn2+chanelCode, userPrincipal.getDataAuth(), "3",userPrincipal.getLoginName());
					if(labelDetailInfo.containsKey("MSG")) {
						return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("标签模板未配置数据源，请配置数据源后重试!"));
		            }
					
				}
			}
			//添加T_FEEDER_SN_LOG 数据
			String feederSnLogId = IdKit.getSortedID();
			FeederSnLog feederSnLog = new FeederSnLog();   
			feederSnLog.setId(feederSnLogId);
			feederSnLog.setDataAuth(userPrincipal.getDataAuth());
			feederSnLog.setDeptId(userPrincipal.getDeptId());
			feederSnLog.setCreateTime(DateKit.currentTime());
			feederSnLog.setCreateUser(userPrincipal.getUserId());
			feederSnLog.setFeederSn(feederSn);
			feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
			feederSnLog.setFeederType(feederStockInfo.getFeederType());
			feederSnLog.setOperateType("新增");
			feederSnLog.setStatus("1");
			feederSnLog.setEmpName(userPrincipal.getLoginName());
			iFeederStockInfoService.addFeederSnLog(feederSnLog);
			return super.save(context, formList, domainList);
		}else {
			// 批量 feederSn 批次数量 
			if(StrKit.isNotBlank(feederSn)) {
				//判断是否是数字 如果不是返回提示信息
				boolean matches = feederSn.matches("[0-9]+$");			
				if (matches) {
					GetSnService snService = new GetSnService();
					String snForFeederSNs = snService.getSnForFeederSNs("","","",userPrincipal.getUserId(),userPrincipal.getDataAuth(),Integer.valueOf(feederSn));
					if (snForFeederSNs != null && snForFeederSNs.indexOf("NG") != -1) {
						return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage(snForFeederSNs));
					}
					String[] itemSns = snForFeederSNs.split(",");
					for (int i = 0; i < itemSns.length; i++) {
						String feederChanelId = IdKit.getSortedID();
						String feederStockId = IdKit.getSortedID();
						FeederChanelInfo feederChanelInfo=new FeederChanelInfo();
						feederChanelInfo.setId(feederChanelId);
						feederChanelInfo.setDeptId(userPrincipal.getDeptId());
						feederChanelInfo.setDataAuth(userPrincipal.getDataAuth());
						feederChanelInfo.setCreateUser(userPrincipal.getUserId());
						feederChanelInfo.setCreateTime(DateKit.currentTime());
						List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
						for (int j = 0; j < children.size(); j++) {
							//FEEDER 通道信息
							FeederChanelInfo feederChanelInfo2 =(FeederChanelInfo) children.get(j).getDomain();
							String chanelCode = feederChanelInfo2.getChanelCode();
							String chanelSn = feederChanelInfo2.getChanelSn();
							feederChanelInfo.setChanelCode(itemSns[i]+chanelCode);
							feederChanelInfo.setFeederSn(itemSns[i]);
							feederChanelInfo.setFeederId(feederStockId);
							feederChanelInfo.setChanelSn(chanelSn); 
							//新增FEEDER通道信息
							iFeederStockInfoService.addFeederChanelInfo(feederChanelInfo);
							
							//打印
							if (StrKit.isNotBlank(templateId)) {
								SaveReprintCodeInfo printInfo = new SaveReprintCodeInfo();
								printInfo.getLabelDetailInfo(templateId, null, itemSns[i]+chanelCode, userPrincipal.getDataAuth(), 
										userPrincipal.getUserId(), userPrincipal.getLoginName(), "1","3",itemSns[i],"1");
								BussTemplate bussTemplateDao = new BussTemplate();
								Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(templateId, 
										itemSns[i]+chanelCode, userPrincipal.getDataAuth(), "3",userPrincipal.getLoginName());
								if(labelDetailInfo.containsKey("MSG")) {
									return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("标签模板未配置数据源，请配置数据源后重试!"));
					            }
								
							}
						}
						//FEEDER库存信息
						feederStockInfo.setFeederSn(itemSns[i]);
						feederStockInfo.setId(feederStockId);
						feederStockInfo.setStatus("1");
						//新增FEEDER库存信息
						iFeederStockInfoService.addFeederStockInfo(feederStockInfo);						
						//添加T_FEEDER_SN_LOG 数据
						String feederSnLogId = IdKit.getSortedID();
						FeederSnLog feederSnLog = new FeederSnLog();   
						feederSnLog.setId(feederSnLogId);
						feederSnLog.setDataAuth(userPrincipal.getDataAuth());
						feederSnLog.setDeptId(userPrincipal.getDeptId());
						feederSnLog.setCreateTime(DateKit.currentTime());
						feederSnLog.setCreateUser(userPrincipal.getUserId());
						feederSnLog.setFeederSn(itemSns[i]);
						feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
						feederSnLog.setFeederType(feederStockInfo.getFeederType());
						feederSnLog.setOperateType("新增");
						feederSnLog.setStatus("1");
						feederSnLog.setEmpName(userPrincipal.getLoginName());
						iFeederStockInfoService.addFeederSnLog(feederSnLog);
					}
				}else {
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("批次数量请输入整数"));
				}
			} 
			
		}
		return null;
		
		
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
