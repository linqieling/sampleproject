package moredev.devicemanagementsystem.sparesmanagement.sparescarp.web.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.sdk.ServiceFacade;

import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareInfo;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareTotal;
import moredev.devicemanagementsystem.sparesmanagement.spareout.model.entity.SpareOutDetail;
import moredev.devicemanagementsystem.sparesmanagement.spareout.model.entity.SpareOutDoc;
import moredev.devicemanagementsystem.sparesmanagement.sparescarp.model.entity.SpareScarpInfo;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.util.List;

@RestController
@RequestMapping("/webmvc/api/sparescarp")
public class SpareScarpController {
	private static final Logger LOGGER = LoggerFactory.getLogger(SpareScarpController.class);
	/**
	 * 
		 * 
		 * @ClassName: scrap
		 * @Description:根据物料SN查询数据传至报废页面
		 * @author wangtianhao
		 * @date 2023年1月4日 上午9:52:59
	 */
	@PostMapping("/scrap/{itemSn}")
	public Object scrap(@PathVariable("itemSn") String itemSn) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		itemSn = URLDecoder.decode(itemSn);
		SpareInfo spareInfo = daoSupport.queryForBean("SELECT ITEM_CODE_ID,ITEM_CODE,ITEM_NAME,ITEM_SPEC,WH_CODE,STOCK_SN FROM T_SPARE_INFO WHERE ITEM_SN=?", new Object[] {itemSn}, SpareInfo.class);
		
		if (spareInfo != null) {
			return spareInfo;
		} else {			
			return Response.fail("物料SN不存在,请更换");
		}
		
	}
	
	
	@PostMapping("/scrap/spareScarpModify")
	public Response spareScarpModify(@RequestBody SpareScarpInfo scarpInfo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			daoSupport.update(scarpInfo);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("修改失败："+e.getMessage());
			return Response.fail("修改失败");
		}
		return Response.success("修改成功");
	}
	
	
	@PostMapping("/scrap/searchItemWhCode")
	public Object searchItemWhCodeAnd(@RequestBody SpareScarpInfo scarpInfo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<SpareInfo> spareInfoList = daoSupport.queryForBeanList("SELECT ID,WH_CODE,STOCK_SN FROM T_SPARE_INFO WHERE WH_CODE is NOT NULL and STOCK_SN is NOT NULL  and ITEM_SN is null and ITEM_CODE_ID=? and DATA_AUTH=?", new Object[] {scarpInfo.getItemCodeId(),scarpInfo.getDataAuth()}, SpareInfo.class);
		
		if (spareInfoList.size() != 0) {
			return spareInfoList;
		} else {			
			return Response.fail("该物料无仓库库位信息");
		}
	
	}
	
	
	@PostMapping("/scrap/verifyPass")
	public Response verifyPass(@RequestBody SpareScarpInfo spareScarpInfo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		BigDecimal itemNum = spareScarpInfo.getItemNum();
		
		try {
			transactionStatus = transactionManager.getTransaction();
			if ("1".equals(spareScarpInfo.getScrapType())) { //个体
				SpareInfo spareInfo = daoSupport.queryForBean("SELECT ID,ITEM_NUM,RECEIVE_EMP,RECEIVE_TIME,PRODUCE_DATE FROM T_SPARE_INFO WHERE ITEM_SN=? and data_auth=?",
						new Object[] {
								spareScarpInfo.getItemSn(),spareScarpInfo.getDataAuth()
						}, SpareInfo.class);
				if (itemNum.compareTo(spareInfo.getItemNum()) == -1) {
					spareInfo.setItemNum(spareInfo.getItemNum().subtract(itemNum));
					daoSupport.update(spareInfo, true);
					
				}else {

					boolean flag = true;

					List < SpareOutDetail > list = daoSupport.queryForBeanList("SELECT SPARE_OUT_ID FROM T_SPARE_OUT_DETAIL WHERE ITEM_SN=? AND ISBACK_NUM=0",
							new Object[] {
									spareScarpInfo.getItemSn()
							}, SpareOutDetail.class);

					if (list != null && list.size() > 0) {

						for (int i = 0; i < list.size(); i++) {

							SpareOutDoc doc = daoSupport.find(list.get(i).getSpareOutId(), SpareOutDoc.class);
							if ("3".equals(doc.getStatus())) {
								flag = false;
								break;
							}

						}

					}

					if (flag) {
						daoSupport.delete(spareInfo);
					} else {
						spareInfo.setItemNum(new BigDecimal(0));
						daoSupport.update(spareInfo, true);
					}

				}
//
//				spareScarpInfo.setAddType(spareScarpInfo.getScrapType());
				spareScarpInfo.setReceiveEmp(spareInfo.getReceiveEmp());
				spareScarpInfo.setReceiveTime(spareInfo.getReceiveTime());
				spareScarpInfo.setProduceDate(spareInfo.getProduceDate());
				spareScarpInfo.setStatus("4");
				daoSupport.update(spareScarpInfo);

				SpareTotal total = daoSupport.queryForBean("SELECT ID,SINGLE_NUM,STOCK_NUM FROM T_SPARE_TOTAL WHERE ITEM_CODE_ID=? AND data_auth = ?",
						new Object[] {
								spareScarpInfo.getItemCodeId(), spareScarpInfo.getDataAuth()
						}, SpareTotal.class);
				total.setSingleNum(total.getSingleNum().subtract(itemNum));
				total.setStockNum(total.getStockNum().subtract(itemNum));
				daoSupport.update(total, true);
			}
			else {
				SpareInfo spareInfo = daoSupport.queryForBean("SELECT ID,ITEM_NUM,RECEIVE_EMP,RECEIVE_TIME," +
						"PRODUCE_DATE FROM T_SPARE_INFO WHERE ITEM_SN IS NULL AND ITEM_CODE_ID=? AND STOCK_SN = ? AND WH_CODE=? AND data_auth=?",
				new Object[] {
						spareScarpInfo.getItemCodeId(), spareScarpInfo.getStockSn(),spareScarpInfo.getWhCode(),spareScarpInfo.getDataAuth()
				}, SpareInfo.class);
				
				if (itemNum.compareTo(spareInfo.getItemNum()) == -1) {
					spareInfo.setItemNum(spareInfo.getItemNum().subtract(itemNum));
					daoSupport.update(spareInfo, true);
					
				}
				else{
					boolean flag = true;
					List < SpareOutDetail > list = daoSupport.queryForBeanList("SELECT SPARE_OUT_ID FROM 	T_SPARE_OUT_DETAIL	 WHERE ITEM_SN IS NULL AND ISBACK_NUM=0 AND SPARE_NAME=? AND SPARE_SPEC=? AND data_auth=? AND ITEM_CODE_ID=?",
						new Object[] {spareScarpInfo.getItemName(), spareScarpInfo.getItemSpec(),spareScarpInfo.getDataAuth(),spareScarpInfo.getItemCodeId()}, 
						SpareOutDetail.class);
					if (list != null && list.size() > 0) {
						for (int i = 0; i < list.size(); i++) {
							SpareOutDoc doc = daoSupport.find(list.get(i).getSpareOutId(), SpareOutDoc.class);
							if ("3".equals(doc.getStatus())) {
								flag = false;
								break;
							}
					
						}
					
					}
					
					if (flag) {
						daoSupport.delete(spareInfo);
					} else {
							spareInfo.setItemNum(new BigDecimal(0));
							daoSupport.update(spareInfo, true);
					}
					
				}
//				spareScarpInfo.setAddType(spareScarpInfo.getScrapType());
				spareScarpInfo.setReceiveEmp(spareInfo.getReceiveEmp());
				spareScarpInfo.setReceiveTime(spareInfo.getReceiveTime());
				spareScarpInfo.setProduceDate(spareInfo.getProduceDate());
				spareScarpInfo.setStatus("4");
				daoSupport.update(spareScarpInfo);
				SpareTotal total = daoSupport.queryForBean("SELECT ID,LOT_NUM,STOCK_NUM FROM T_SPARE_TOTAL WHERE ITEM_CODE_ID=? AND data_auth = ?",
					new Object[] {spareScarpInfo.getItemCodeId(), spareScarpInfo.getDataAuth()}, SpareTotal.class);
				total.setLotNum(total.getLotNum().subtract(itemNum));
				total.setStockNum(total.getStockNum().subtract(itemNum));
				daoSupport.update(total, true);
			}
			transactionManager.commit(transactionStatus);

			
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("审核通过失败："+e.getMessage());
			return Response.fail("审核通过失败");
		}
		return Response.success("审核通过成功");
		
	}
	
	@PostMapping("/scrap/verifyRefuse")
	public Response verifyRefuse(@RequestBody SpareScarpInfo scarpInfo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			scarpInfo.setStatus("3");
			daoSupport.update(scarpInfo);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			LOGGER.info("审核拒绝失败："+e.getMessage());
			return Response.fail("审核拒绝失败");
			// TODO: handle exception
		}
		return Response.success("审核拒绝成功");
		
	}
	
	
//	StockSn
	@PostMapping("/scrap/searchStockSn")
	public Object searchStockSn(@RequestBody SpareScarpInfo scarpInfo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<SpareInfo> spareInfoList = daoSupport.queryForBeanList("SELECT ID,WH_CODE,STOCK_SN FROM T_SPARE_INFO WHERE WH_CODE =?  and ITEM_SN is null and ITEM_CODE_ID=? and DATA_AUTH=?", new Object[] {scarpInfo.getWhCode(),scarpInfo.getItemCodeId(),scarpInfo.getDataAuth()}, SpareInfo.class);
		
		if (spareInfoList.size() != 0) {
			return spareInfoList;
		} else {			
			return Response.fail("该物料无库位信息");
		}
		
	}
	
	@GetMapping("/scrap/reVerify/{id}")
	public Response reVerify(@PathVariable("id") String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			SpareScarpInfo scarpInfo=daoSupport.find(id, SpareScarpInfo.class);
			scarpInfo.setStatus("2");
			daoSupport.update(scarpInfo);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("重新发起审核失败："+e.getMessage());
			return Response.fail("重新发起审核失败");
		}
		return Response.success("重新发起审核成功");
	}

}
