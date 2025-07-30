package moredev.test01.code.web.handler;

import java.util.Timer;
import java.util.TimerTask;

import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;

public class TestTransaction {
	public static String name() {
//		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
//		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
//		JdbcTransactionStatus status = null;
//		try {
//			status = transactionManager.getTransaction();
			// 保存员工信息
//			Timer timer = new Timer();
//			timer.schedule(new MyTask(), 2000); // 延迟2秒执行
		
		//
		PurchaseOrder purchaseOrder = new PurchaseOrder();
		purchaseOrder.setMemo(DateKit.currentTime().toString());
		ServiceFacade.getDaoSupport().insert(purchaseOrder);

			// 抛异常
			if (true) {
				throw new RuntimeException("测试异常");
			}

//			transactionManager.commit(status);
//		} catch (Throwable e) {
//			// 请注意catch一定要捕获Throwable，而不是Exception或者其子类
//			transactionManager.rollback(status);
//			return "1111";
////			throw e;
//		}
		return "wy";
	}

	static class MyTask extends TimerTask {
		@Override
		public void run() {
			PurchaseOrder purchaseOrder = new PurchaseOrder();
			purchaseOrder.setMemo(DateKit.currentTime().toString());
			ServiceFacade.getDaoSupport().insert(purchaseOrder);
//			// 抛异常
//			if (true) {
//				throw new RuntimeException("测试异常");
//			}
		}
	}
}