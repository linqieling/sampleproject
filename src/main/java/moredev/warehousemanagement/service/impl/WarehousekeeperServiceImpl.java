package moredev.warehousemanagement.service.impl;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.more.buss.db.wms.storekeeperitem.ItemControl;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.warehousemanagement.entity.WarehouseKeeper;
import moredev.warehousemanagement.service.IWarehouseKeeperService;

@Service
public class WarehousekeeperServiceImpl extends BaseServiceImpl<WarehouseKeeper> implements IWarehouseKeeperService{

	@Override
	public Response importVerify(String excelFilePath, UserPrincipal userPrincipal) throws StorageException {
		InputStream openPublicInputStream = 
				ServiceFacade.getStorageService()
							 .openPublicInputStream(excelFilePath);
		//读取文件,获取出列表
		List<ItemControl> readExcel = readExcel(openPublicInputStream);
		//列表判重
		Set<ItemControl> fensiSet = new TreeSet<>(Comparator.comparing(ItemControl::getStoreEmp));
		fensiSet.addAll(readExcel);
		int size = fensiSet.size();
		if (size != readExcel.size()) {
			return Result.fail("导入文件中存在重复! ");
		}
		//数据库判重
		String sql="SELECT STORE_EMP FROM T_WMS_ITEM_CONTROL";
		List<ItemControl> queryForBeanList = ServiceFacade.getDaoSupport().queryForBeanList(sql, ItemControl.class);
		Set<ItemControl> removeSet = new TreeSet<ItemControl>(Comparator.comparing(ItemControl::getStoreEmp));
		removeSet.addAll(queryForBeanList);
		fensiSet.removeAll(removeSet);
		if (fensiSet.size() == size) {
			fensiSet.stream().map(item -> {
				item.setDeptId(userPrincipal.getDeptId());
				item.setCreateUser(userPrincipal.getUserId());
				item.setCreateTime(new Date());
				item.setDataAuth(userPrincipal.getDataAuth());
				String id = ServiceFacade.getDaoSupport().queryForObject(
						"SELECT ID FROM SY_USER WHERE NAME = ?", 
						new Object[] {item.getStoreEmp()}, 
						String.class);
				item.setStoreEmp(id);
				return item;
			}).collect(Collectors.toList());
			//执行事务
			TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
			JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
			JdbcTransactionStatus status = null;
			try {
				status = transactionManager.getTransaction();
				ServiceFacade.getDaoSupport().insert(fensiSet.toArray());
				transactionManager.commit(status);
			} catch (Throwable e) {
				transactionManager.rollback(status);
				return Result.fail("导入出现错误! ");
			}
			//删除临时文件
			ServiceFacade.getStorageService().deleteProtectFile(excelFilePath);
			return Result.success(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " 导入Excel数据成功!共"+ fensiSet.size() +"条 ");
		}
		return Result.fail("导入文件的数据与现存数据已存在重复! ");
	}
	
	private List<ItemControl> readExcel(InputStream openPublicInputStream) {
		List<ItemControl> itemControlList = new ArrayList<ItemControl>();
		// 读取excel内容
        EasyExcel.read(openPublicInputStream).sheet(0).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invoke(Map<Integer, String> data, AnalysisContext context) {
                // 读取行数据
            	ItemControl itemControl = new ItemControl();
            	itemControl.setStoreEmp(data.get(0));
            	itemControl.setIsSuper(data.get(1));
            	itemControl.setMemo(data.get(2));
//                // 操作数据库
//                DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//                daoSupport.insert(orderLys);
            	itemControlList.add(itemControl);
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {

            }
        }).doRead();
        return itemControlList;
	}

}
