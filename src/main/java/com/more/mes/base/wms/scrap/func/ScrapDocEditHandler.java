package com.more.mes.base.wms.scrap.func;

import java.util.ArrayList;
import java.util.List;

import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.buss.db.wms.scrap.ScrapDoc;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.wms.scrap.BussScrap;

/**
 * 
 * @ClassName: ScrapDocEditHandler
 * @Description: 报废管理——修改handler
 * @author wangxiang
 * @date 2023-01-04 09:45:27
 */
@DynamicUpdateHandler(pageCode = "pageEditScrapdoc", areaCode = "clockEditScrapdoc")
public class ScrapDocEditHandler extends AbstractUpdateHandlerAdapter {
    /**
     * 数据接收处理,可以得到浏览器提交的body参数
     * <br/>可以做一些Http的头部校验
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
    public List < UpdateForm > dataBind(OpenRequestContext context, String requestBody) throws Exception {

//         // 支持多表单提交
//         List < UpdateForm > formList = super.dataBind(context, requestBody);
//         UpdateForm form = formList.get(0);
//         // 获取子表数据
//         List < InsertForm > list = form.getChildren();
        // if (CollKit.isEmpty(list)) {
        // 	form.setItemValue("docStatus", "1");//无物料：单据状态开立
        // }else {
        // 	form.setItemValue("docStatus", "2");//有物料：单据状态操作中
        // }
        // return formList;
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
    public List < UpdateFormDomain > convertToDomain(OpenRequestContext context, List < UpdateForm > formList) throws Exception {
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
    public void dataValidate(OpenRequestContext context, List < UpdateForm > formList, List < UpdateFormDomain > domainList) throws Exception {
        super.dataValidate(context, formList, domainList);
    }
    /**
     * 数据权限处理
     * <br/> 验证操作的数据模型是否在页面数据源之内
     * <br/> 验证操作的字段是否在列权限范围内
     * <br/> 验证操作的数据是否在行权限范围内
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataPermission(OpenRequestContext context, List < UpdateForm > formList, List < UpdateFormDomain > domainList) throws Exception {
        super.dataPermission(context, formList, domainList);
    }
    /**
     * 数据修改处理
     * <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @return 成功返回200，不返回对象
     * @throws Exception 异常
     */
    @Override
    public Object update(OpenRequestContext context, List < UpdateForm > formList, List < UpdateFormDomain > domainList) throws Exception {
    	BussScrap bussScrap = new BussScrap();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		for (UpdateFormDomain updateFormDomain : domainList) {
			ScrapDoc scrapDoc = (ScrapDoc) updateFormDomain.getDomain();
			String dataAuth = updateFormDomain.getDomain().getDataAuth();
			// 删除的明细数据
			List<String> delItemSnList = new ArrayList<String>();
			// 其余明细数据
			List<String> otherItemSnList = new ArrayList<String>();
			List<? extends UpdateFormDomain> children = updateFormDomain.getChildren();
			for (int i = 0; i < children.size(); i++) {
				UpdateFormDomain childrenDomain = children.get(i);
				BaseDomain domain = childrenDomain.getDomain();
				if(domain instanceof ScrapDetail) {
				String sysAction = childrenDomain.getSysAction();
				if ("delete".equals(sysAction)) {
					ScrapDetail scrapDetail = bussScrap.getScrapDetailById(childrenDomain.getDomain().getId());
					delItemSnList.add(scrapDetail.getItemSn());
				}else {
						ScrapDetail scrapDetail = (ScrapDetail) domain;
						otherItemSnList.add(scrapDetail.getItemSn());
				}
				}
			}
			if (otherItemSnList.size() == 0) {
				scrapDoc.setDocStatus("1");
			} else {
				scrapDoc.setDocStatus("2");
			}

			// 被删除的库存物料数据状态更新为2 在库
			bussScrap.updateScrapDtStatus(delItemSnList, dataAuth, "2");
			// 更新MSD信息的状态为密封
			bussScrap.updateMsdInfoStatus(delItemSnList, scrapDoc, userPrincipal, "2");
			// 其余库存物料数据状态更新为 10 待报废
			bussScrap.updateScrapDtStatus(otherItemSnList, dataAuth, "10");
			bussScrap.updateMsdInfoStatus(otherItemSnList, scrapDoc, userPrincipal, "5");
		}
		return super.update(context, formList, domainList);
    }
}