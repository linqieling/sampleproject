package moredev.mesinfo.productionplan.productiontasks.web.handler;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.BooleanKit;
import com.more.fw.common.tools.StrKit;

import moredev.mesinfo.productionplan.productiontasks.dao.MaterialOnlineDao;
import moredev.mesinfo.productionplan.productiontasks.dao.PmDeviceOnlineDao;
import moredev.mesinfo.productionplan.productiontasks.dao.PmMaterialChangeLogDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.CoMaterialOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMaterialChangeLog;
import moredev.productionctrl.technology.materialconfiguration.dao.CoMaterialTableDao;

/**
 * @author 方欣元
 * 2023-04-04
 */
@DynamicInsertHandler(pageCode = "pageAddMaterialOnline", areaCode = "28xoirzbjl5")
public class AddMaterialOnlineHandler extends AbstractInsertHandlerAdapter {
    @Autowired
    private PmMaterialChangeLogDao pmMaterialChangeLogDao;
    @Autowired
    private PmDeviceOnlineDao pmDeviceOnlineDao;
    @Autowired
    private MaterialOnlineDao materialOnlineDao;
    @Autowired
    private CoMaterialTableDao coMaterialTableDao;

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
        InsertFormDomain domain = domainList.get(0);
        BaseDomain baseDomain = domain.getDomain();
        CoMaterialOnline coMaterialOnline = (CoMaterialOnline) baseDomain;
        //2024.4.24 hesh 修复bug 38526
        UserPrincipal userPrincipal = context.getUserPrincipal();
        //校验table是否存在
        int count = pmDeviceOnlineDao.checkDeviceTable(coMaterialOnline.getAreaId(), coMaterialOnline.getDeviceSeq(), coMaterialOnline.getTableNo(), userPrincipal.getDataAuth());
        if (count == 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), context.getMessageSource().getBussText("该线别以及设备序号下的TABLE不存在", "default_module"));
        }
        //校验料站是否存在
        //2024.4.24 hesh 修复bug 38704 在线料表保存失败
        List<Map<String, Object>> loadPointList = pmDeviceOnlineDao.checkLoadPoint(
                coMaterialOnline.getAreaId(), coMaterialOnline.getDeviceSeq(), coMaterialOnline.getTableNo(), coMaterialOnline.getLoadpoint(), userPrincipal.getDataAuth());
        if (CollectionUtils.isEmpty(loadPointList)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), context.getMessageSource().getBussText("该线别以及设备序号以及TABLE下的料站不存在", "default_module"));
        }
        String track = StrKit.toString(loadPointList.get(0).get("TRACK_TYPE"));
        //校验是否有重复数据
        count = materialOnlineDao.checkTableOnline(coMaterialOnline.getAreaId(), coMaterialOnline.getDeviceSeq(),
                coMaterialOnline.getTableNo(), coMaterialOnline.getLoadpoint(), coMaterialOnline.getChanelSn(), userPrincipal.getDataAuth());
        if (count > 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), context.getMessageSource().getBussText("设备序号和Table和料站和通道不能同时相同", "default_module"));
        }
        Map<String, Object> mtMap = coMaterialTableDao.getMtId(coMaterialOnline.getAreaId(), track, userPrincipal.getDataAuth());
        if (MapUtils.isEmpty(mtMap)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), context.getMessageSource().getBussText("料站主表数据获取错误", "default_module"));
        }
        String mtId = StrKit.toString(mtMap.get("ID")); //料站主表ID
        coMaterialOnline.setMtId(mtId);
        //获取制令单信息
        Map<String, Object> numberMap = pmDeviceOnlineDao.getMoNumberInfo(coMaterialOnline.getAreaId(), coMaterialOnline.getDeviceSeq(), userPrincipal.getDataAuth());
        if (MapUtils.isEmpty(numberMap)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), context.getMessageSource().getBussText("该线别以及设备序号下的制令单不存在", "default_module"));
        }
        String moNumber = StrKit.toString(numberMap.get("MO_NUMBER"));
        String projectId = StrKit.toString(numberMap.get("PROJECT_ID"));
        String modelCodeId = StrKit.toString(numberMap.get("MODEL_CODE_ID"));
        String productSide = StrKit.toString(numberMap.get("PRODUCT_SIDE"));
        coMaterialOnline.setMoNumber(moNumber);
        coMaterialOnline.setProjectId(projectId);
        coMaterialOnline.setModelCodeId(modelCodeId);
        coMaterialOnline.setProductSide(productSide);
        coMaterialOnline.setIsLoad("N");
        coMaterialOnline.setIsQcTest("N");
        // 获取贴片机类型
        String deviceType = pmDeviceOnlineDao.getDeviceType(coMaterialOnline.getAreaId(), coMaterialOnline.getDeviceSeq(), userPrincipal.getDataAuth());
        coMaterialOnline.setDeviceType(deviceType);
        //校验点位是否已经存在
        count = materialOnlineDao.checkPointLocation(coMaterialOnline.getPointLocation(), userPrincipal.getDataAuth(),
                coMaterialOnline.getItemCodeId(), coMaterialOnline.getAreaId(), coMaterialOnline.getMoNumber());
        if (count > 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), context.getMessageSource().getBussText("同线别且同制令单,同一个点位只能对应一个物料料号", "default_module"));
        }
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
        Object result = super.save(context, formList, domainList);

        if (BooleanKit.isTrue((Boolean) result)) {
            InsertFormDomain formDomain = domainList.get(0);
            CoMaterialOnline coMaterialOnline = (CoMaterialOnline) formDomain.getDomain();
            PmMaterialChangeLog pmMaterialChangeLog = new PmMaterialChangeLog();
            pmMaterialChangeLog.setChangeType("1");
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
            pmMaterialChangeLog.setTrackType(coMaterialOnline.getTrackType());
            pmMaterialChangeLog.setTcmoId(coMaterialOnline.getId());
            pmMaterialChangeLogDao.save(pmMaterialChangeLog);
        }
        return result;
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
