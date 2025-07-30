package moredev.mesinfo.productionplan.productiontasks.web.handler;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.mesinfo.productionplan.productiontasks.dao.PmMaterialChangeLogDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMaterialChangeLog;

/**
 *
 * @author 方欣元
 * 2023-04-04
 */
@DynamicDeleteHandler(pageCode = "pageMaterialOnline", areaCode = "tableMaterialOnline")
public class DeleteMaterialOnline extends AbstractDeleteHandlerAdapter {
    @Autowired
    private PmMaterialChangeLogDao pmMaterialChangeLogDao;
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
    public List < DeleteForm > dataBind(OpenRequestContext context, String requestBody) throws Exception {
        return super.dataBind(context, requestBody);
    }
    /**
     * 数据转换处理，可以得到由视图对象转化的领域对象
     *
     * @param context  请求上下文
     * @param formList 视图对象
     * @return 领域对象
     * @throws Exception 异常
     */
    @Override
    public List < DeleteFormDomain > convertToDomain(OpenRequestContext context, List < DeleteForm > formList) throws Exception {
        return super.convertToDomain(context, formList);
    }
    /**
     * 数据权限处理
     * <br/> 验证操作的数据模型是否在页面数据源之内
     * <br/> 验证操作的数据是否在行权限范围内
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataPermission(OpenRequestContext context, List < DeleteForm > formList, List < DeleteFormDomain > domainList) throws Exception {
        super.dataPermission(context, formList, domainList);
    }
    /**
     * 数据删除处理
     * <br/> 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @return 结果
     * @throws Exception 异常
     */
    @Override
    public Object delete(OpenRequestContext context, List < DeleteForm > formList, List < DeleteFormDomain > domainList) throws Exception {
        DeleteFormDomain formDomain = domainList.get(0);
		CoMaterialOnline coMaterialOnlines = (CoMaterialOnline) formDomain.getDomain();
		CoMaterialOnline coMaterialOnline = ServiceFacade.getDaoSupport().find(coMaterialOnlines.getId(),
				CoMaterialOnline.class);
        PmMaterialChangeLog pmMaterialChangeLog = new PmMaterialChangeLog();
        pmMaterialChangeLog.setChangeType("3");
        pmMaterialChangeLog.setChanelSn(coMaterialOnline.getChanelSn());
        pmMaterialChangeLog.setDeviceSeq(new BigDecimal(coMaterialOnline.getDeviceSeq()));
        pmMaterialChangeLog.setIsSkip(coMaterialOnline.getIsSkip());
        pmMaterialChangeLog.setIsTray(coMaterialOnline.getIsTray());
        pmMaterialChangeLog.setItemCodeId(coMaterialOnline.getItemCodeId());
        pmMaterialChangeLog.setLoadpoint(coMaterialOnline.getLoadpoint());
        pmMaterialChangeLog.setMtId(coMaterialOnline.getMtId());
        pmMaterialChangeLog.setPointLocation(coMaterialOnline.getPointLocation());
        pmMaterialChangeLog.setPointQty(coMaterialOnline.getPointQty());
        pmMaterialChangeLog.setTableNo(new BigDecimal(coMaterialOnline.getTableNo()));
		pmMaterialChangeLog.setId(coMaterialOnline.getId());
		pmMaterialChangeLog.setDataAuth(coMaterialOnline.getDataAuth());
		pmMaterialChangeLog.setDeptId(coMaterialOnline.getDeptId());
		pmMaterialChangeLog.setCreateUser(context.getUserPrincipal().getUserId());
		pmMaterialChangeLog.setCreateTime(DateKit.currentTime());
        pmMaterialChangeLog.setTrackType(coMaterialOnline.getTrackType());
		ServiceFacade.getDaoSupport().insert(pmMaterialChangeLog);
		return super.delete(context, formList, domainList);
    }
    /**
     * 数据删除完成后处理
     * <br/>在delete方法完成后执行，该方法不在事务内，运行报错不会回滚已删除的数据
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     * @since 4.2.2
     */
    @Override
    public void deleteCompleted(OpenRequestContext context, List < DeleteForm > formList, List < DeleteFormDomain > domainList) throws Exception {
        super.deleteCompleted(context, formList, domainList);
    }
}