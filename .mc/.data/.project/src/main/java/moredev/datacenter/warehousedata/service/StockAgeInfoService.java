package moredev.datacenter.warehousedata.service;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.hutool.core.convert.Convert;
import moredev.datacenter.warehousedata.dao.StockAgeInfoDao;
import moredev.datacenter.warehousedata.web.vo.StockAgeInfoVo;
import net.bytebuddy.asm.Advice.This;

/**
 * @Title 库龄分析报表
 * @Description 库龄分析报表类
 * @ClassName StockAgeInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-6 zwn 创建类 
 */
public class StockAgeInfoService {
	
	private Logger logging = LoggerFactory.getLogger(This.class);

	
	
	/**
	 * 获取库龄 分组后的统计情况 进行条件查询
	 * @param whCode  仓库
	 * @param itemAttr  生产类别
	 * @param itemCode  物料料号
	 * @param itemGenre   物料分组
	 * @param itemType    存货类别
	 * @param instockTime  入库时间
	 * @return
	 */
	public  List<StockAgeInfoVo> censusStockAgeInfo(String whCode,String  itemAttr,String itemCode,
			String itemGenre,String itemType,String[]  instockTime, String dataAuth){
		
		StockAgeInfoDao  stockagDao= new StockAgeInfoDao();

		  List<StockAgeInfoVo> stockeinfoList = stockagDao.stockeinfoList(whCode, itemAttr, itemCode, itemGenre, itemType, instockTime,dataAuth);
		
		//总和
		Double sum=Double.parseDouble(stockagDao.totalStockAgeInfo( whCode, itemAttr, itemCode, itemGenre, itemType, instockTime,dataAuth));
		BigDecimal sumBD = new BigDecimal(sum);
		for (StockAgeInfoVo stockAgeInfoVo : stockeinfoList) {
			
		}
		//计算 库龄比例
		for (StockAgeInfoVo stockAgeInfoVo : stockeinfoList) {
			//每个分组总和
			if(new BigDecimal(sum).compareTo(BigDecimal.ZERO) == 0) {
				stockAgeInfoVo.setMonthValue("0%");
			}else {
				BigDecimal qtyBD= new BigDecimal(Double.parseDouble(stockAgeInfoVo.getItemQty()));
				
				BigDecimal ratio= qtyBD.divide(sumBD,4,BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100)).setScale(2,BigDecimal.ROUND_HALF_UP);
				stockAgeInfoVo.setMonthValue( ratio.toString()+"%");
			}
			
		}
		
		for (StockAgeInfoVo stockAgeInfoVo : stockeinfoList)  {
			//2023-09-27 mkc修改：达梦数据库查出来的数字会变成小数，所以无法使用toString后判断，同时新增10-12的分支判断
			int num = Convert.toInt(stockAgeInfoVo.getMonthCount(),0);
			switch(num) {
			case 1:
				stockAgeInfoVo.setMonthCount( "小于一个月");
				break;

			case 2:
				stockAgeInfoVo.setMonthCount( "大于等于一个月，小于两个月");
				break;

			case 3:
				stockAgeInfoVo.setMonthCount( "大于等于两个月，小于三个月");
				break;

			case 4:
				stockAgeInfoVo.setMonthCount( "大于等于三个月，小于四个月");
				break;

			case 5:
				stockAgeInfoVo.setMonthCount( "大于等于四个月，小于五个月");
				break;

			case 6:
				stockAgeInfoVo.setMonthCount( "大于等于五个月，小于六个月");
				break;

			case 7:
				stockAgeInfoVo.setMonthCount( "大于等于六个月，小于七个月");
				break;

			case 8:
				stockAgeInfoVo.setMonthCount( "大于等于七个月，小于八个月");
				break;

			case 9:
				stockAgeInfoVo.setMonthCount( "大于等于八个月，小于九个月");
				break;

			case 10:
				stockAgeInfoVo.setMonthCount( "大于等于九个月，小于十个月");
				break;

			case 11:
				stockAgeInfoVo.setMonthCount( "大于等于十个月，小于十一个月");
				break;

			case 12:
				stockAgeInfoVo.setMonthCount( "大于等于十一个月，小于一年");
				break;

			default:
				stockAgeInfoVo.setMonthCount( "大于等于一年");
			break;
			}
		}
		
		
	
		return stockeinfoList;
	}
}
