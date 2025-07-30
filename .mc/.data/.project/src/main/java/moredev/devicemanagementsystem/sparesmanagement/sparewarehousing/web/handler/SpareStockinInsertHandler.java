package moredev.devicemanagementsystem.sparesmanagement.sparewarehousing.web.handler;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareBuy;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareBuyDetail;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareInfo;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareStockin;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareTotal;

import java.math.BigDecimal;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@DynamicInsertHandler(pageCode = "pageSpareStockinAdd", areaCode = "blockSpareStockinInfo")
public class SpareStockinInsertHandler extends AbstractInsertHandlerAdapter {
	private static final Logger LOGGER = LoggerFactory.getLogger(SpareStockinInsertHandler.class);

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
	 * <br/>
	 * 可以对请求的数据做些处理，比如根据一些条件进行增减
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
	 * <br/>
	 * 可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	 *
	 * @param context  请求上下文
	 * @param formList 视图对象
	 * @return 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList)
			throws Exception {
		return super.convertToDomain(context, formList);
	}

	/**
	 * 数据有效性校验处理
	 * <br/>
	 * 验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
	 * <br/>
	 * 可以调整需要跳过的验证的字段，不需要xss验证的字段
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.dataValidate(context, formList, domainList);
	}

	/**
	 * 数据权限处理
	 * <br/>
	 * 验证操作的数据模型是否在页面数据源之内
	 * <br/>
	 * 验证操作的字段是否在列权限范围内
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	 * 数据保存处理
	 * <br/>
	 * 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @return 成功返回添加对象
	 * @throws Exception 异常
	 */
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {

		UserPrincipal userPrincipal = context.getUserPrincipal();
		SpareStockin spareStockin = (SpareStockin) domainList.get(0).getDomain();
		context.getUserPrincipal();
		spareStockin.setStockinPeople(userPrincipal.getUserId());
		spareStockin.setStockinTime(DateKit.currentTime());
		DaoSupport daoSupport = context.getDaoSupport();
		// 判断入库类型
		if ("1".equals(spareStockin.getStockinType())) {

			int count = daoSupport.queryForInt(
					"SELECT COUNT(1) FROM T_SPARE_INFO WHERE DATA_AUTH = ? AND ITEM_SN = ?",
					userPrincipal.getDataAuth(), spareStockin.getSpareSn());
			// 判断备件编号是否存在
			if (count != 0) {
				return Response.fail("备件编号已存在");
			}

			SpareInfo spareInfo = new SpareInfo();
			spareInfo.setId(IdKit.getSortedID());
			// 创建人
			spareInfo.setCreateUser(spareStockin.getCreateUser());
			// 创建时间，即生产日期
			spareInfo.setCreateTime(spareStockin.getCreateTime());
			// 组织机构
			spareInfo.setDataAuth(spareStockin.getDataAuth());
			// 部门id
			spareInfo.setDeptId(spareStockin.getDeptId());
			// 备件编号，即物料sn
			spareInfo.setItemSn(spareStockin.getSpareSn());
			// 入库操作员，即入库人员
			spareInfo.setReceiveEmp(spareStockin.getStockinPeople());
			// 入库时间
			spareInfo.setReceiveTime(spareStockin.getStockinTime());
			// 物料数量，即入库数量
			spareInfo.setItemNum(new BigDecimal(spareStockin.getStockinNum()));
			// 物料名称，即入库的备件名称
			spareInfo.setItemName(spareStockin.getSpareName());
			// 物料id
			spareInfo.setItemCodeId(spareStockin.getItemCodeId());
			// 物料规格，即备件规格
			spareInfo.setItemSpec(spareStockin.getSpareSpec());
			// 物料料号，即备件料号
			spareInfo.setItemCode(spareStockin.getSpareCode());
			// 库位sn，即库位
			spareInfo.setStockSn(spareStockin.getStockPlace());
			// 库区
			spareInfo.setStockArea(spareStockin.getStockArea());
			// 仓库
			spareInfo.setWhCode(spareStockin.getStockSn());
			// 供应商
			spareInfo.setSupplier(spareStockin.getSupplier());
			if (spareStockin.getProduceDay() != null) {
				// 生产日期
				spareInfo.setProduceDate(spareStockin.getProduceDay());

			}
			daoSupport.insert(spareInfo);

			// 个体
			SpareTotal result = ServiceFacade.getDaoSupport().queryForBean(
					"SELECT ID,STOCK_NUM, COALESCE(SINGLE_NUM, 0) SINGLE_NUM FROM T_SPARE_TOTAL WHERE ITEM_CODE_ID=? AND DATA_AUTH=?",
					new Object[] { spareStockin.getItemCodeId(), userPrincipal.getDataAuth() }, SpareTotal.class);
			// 是否存在库存
			if (result != null) {
				// 修改同一料号所有库存
				result.setStockNum(result.getStockNum().add(new BigDecimal(spareStockin.getStockinNum())));
				// 修改同一料号个体库存
				result.setSingleNum(result.getSingleNum().add(new BigDecimal(spareStockin.getStockinNum())));
				daoSupport.update(result, true);
			} else {
				// 新增该料号的总备件信息
				SpareTotal spareTotal = new SpareTotal();
				spareTotal.setId(IdKit.getSortedID());
				spareTotal.setItemCode(spareStockin.getSpareCode());
				spareTotal.setCreateUser(spareStockin.getCreateUser());
				spareTotal.setCreateTime(spareStockin.getCreateTime());
				spareTotal.setDataAuth(spareStockin.getDataAuth());
				spareTotal.setDeptId(spareStockin.getDeptId());
				spareTotal.setSingleNum(new BigDecimal(spareStockin.getStockinNum()));
				spareTotal.setStockNum(new BigDecimal(spareStockin.getStockinNum()));
				spareTotal.setReceiveEmp(spareStockin.getStockinPeople());
				spareTotal.setItemCodeId(spareStockin.getItemCodeId());
				spareTotal.setReceiveTime(DateKit.currentTime());
				// spareInfo.setStockSn(spareStockin.getStockPlace());
				// spareInfo.setStockArea(spareStockin.getStockArea());
				// spareInfo.setWhCode(spareStockin.getStockSn());
				// spareInfo.setSupplier(spareStockin.getSupplier());
				if (spareStockin.getProduceDay() != null) {

					spareTotal.setProduceDate(spareStockin.getProduceDay());

				}
				daoSupport.insert(spareTotal);

			}

		} else if ("2".equals(spareStockin.getStockinType())) {
			SpareInfo spareInfo = daoSupport.queryForBean(
					"SELECT ID,ITEM_NUM FROM T_SPARE_INFO WHERE ITEM_CODE_ID=? AND DATA_AUTH=? AND WH_CODE=? AND STOCK_SN=? AND ITEM_SN IS NULL ",
					new Object[] { spareStockin.getItemCodeId(), userPrincipal.getDataAuth(), spareStockin.getStockSn(),
							spareStockin.getStockPlace() },
					SpareInfo.class);

			if (spareInfo != null) {

				spareInfo.setItemNum(spareInfo.getItemNum().add(new BigDecimal(spareStockin.getStockinNum())));
				daoSupport.update(spareInfo, true);

			} else {

				SpareInfo info = new SpareInfo();
				info.setId(IdKit.getSortedID());
				info.setItemCode(spareStockin.getSpareCode());
				info.setCreateUser(spareStockin.getCreateUser());
				info.setCreateTime(spareStockin.getCreateTime());
				info.setDataAuth(spareStockin.getDataAuth());
				info.setDeptId(spareStockin.getDeptId());
				info.setReceiveEmp(spareStockin.getStockinPeople());
				info.setReceiveTime(spareStockin.getStockinTime());
				info.setItemNum(new BigDecimal(spareStockin.getStockinNum()));
				info.setItemName(spareStockin.getSpareName());
				info.setItemSpec(spareStockin.getSpareSpec());
				info.setItemCode(spareStockin.getSpareCode());
				info.setItemCodeId(spareStockin.getItemCodeId());
				// String a=spareStockin.getStockPlace();
				info.setStockSn(spareStockin.getStockPlace());
				info.setStockArea(spareStockin.getStockArea());
				info.setWhCode(spareStockin.getStockSn());
				info.setSupplier(spareStockin.getSupplier());
				if (spareStockin.getProduceDay() != null) {
					info.setProduceDate(spareStockin.getProduceDay());
				}
				daoSupport.insert(info);

			}

			// 批量
			SpareTotal result = ServiceFacade.getDaoSupport().queryForBean(
					"SELECT ID,STOCK_NUM, COALESCE(LOT_NUM, 0) LOT_NUM FROM T_SPARE_TOTAL WHERE ITEM_CODE_ID=? AND DATA_AUTH=?",
					new Object[] { spareStockin.getItemCodeId(), userPrincipal.getDataAuth() }, SpareTotal.class);

			// 是否存在库存
			if (result != null && !result.getId().isEmpty()) {

				// 修改同一料号所有库存
				result.setStockNum(result.getStockNum().add(new BigDecimal(spareStockin.getStockinNum())));
				// 修改同一料号批量库存
				result.setLotNum(result.getLotNum().add(new BigDecimal(spareStockin.getStockinNum())));

				daoSupport.update(result, true);

			} else {

				// 新增该料号的总备件信息
				SpareTotal spareTotal = new SpareTotal();
				String id = IdKit.getSortedID();
				spareTotal.setId(id);

				spareTotal.setItemCode(spareStockin.getSpareCode());
				spareTotal.setItemCodeId(spareStockin.getItemCodeId());
				spareTotal.setCreateUser(spareStockin.getCreateUser());
				spareTotal.setCreateTime(spareStockin.getCreateTime());
				spareTotal.setDataAuth(spareStockin.getDataAuth());
				spareTotal.setDeptId(spareStockin.getDeptId());
				spareTotal.setLotNum(new BigDecimal(spareStockin.getStockinNum()));
				spareTotal.setStockNum(new BigDecimal(spareStockin.getStockinNum()));
				spareTotal.setReceiveEmp(spareStockin.getStockinPeople());
				spareTotal.setReceiveTime(spareStockin.getStockinTime());
				if (spareStockin.getProduceDay() != null) {

					spareTotal.setProduceDate(spareStockin.getProduceDay());

				}
				daoSupport.insert(spareTotal);

			}
 
		}
		SpareBuyDetail spareBuyDetail = daoSupport.queryForBean(
				"select id,DECLARE_NUM,CHECK_NUM,SPARE_ID from T_SPARE_BUY_DETAIL where WSB_ID=? and SPARE_ID=? and DATA_AUTH=?",
				new Object[] { spareStockin.getBuyOrder(), spareStockin.getItemCodeId(), spareStockin.getDataAuth() },
				SpareBuyDetail.class);
		if (spareBuyDetail.getCheckNum() == null) {
			spareBuyDetail.setCheckNum(new BigDecimal(0));
		}
		if (spareBuyDetail.getCheckNum().add(new BigDecimal(spareStockin.getStockinNum()))
				.compareTo(spareBuyDetail.getDeclareNum()) > 0) {
			return Response.fail("入库总数不能大于采购数量,请仔细核对");
		}
		spareBuyDetail.setCheckNum(spareBuyDetail.getCheckNum().add(new BigDecimal(spareStockin.getStockinNum())));
		daoSupport.update(spareBuyDetail);

		List<SpareBuyDetail> spareBuyDetailList = daoSupport.queryForBeanList(
				"select id,DECLARE_NUM,CHECK_NUM,SPARE_ID from T_SPARE_BUY_DETAIL where WSB_ID=? and DATA_AUTH=?",
				new Object[] { spareStockin.getBuyOrder(), spareStockin.getDataAuth() }, SpareBuyDetail.class);
		boolean statusCheck = true;
		for (int i = 0; i < spareBuyDetailList.size(); i++) {
			SpareBuyDetail spareBuyDetailOne = spareBuyDetailList.get(i);
			if (!spareBuyDetailOne.getDeclareNum().equals(spareBuyDetailOne.getCheckNum())) {
				statusCheck = false;
			}

		}
		SpareBuy spareBuy = daoSupport.find(spareStockin.getBuyOrder(), SpareBuy.class);
		if (statusCheck == false) {
			spareBuy.setStatus("2");
		} else {
			spareBuy.setStatus("3");
		}
		daoSupport.update(spareBuy);
		return super.save(context, formList, domainList);
	}
}
