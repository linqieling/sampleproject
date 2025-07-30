package moredev.baseinfo.homepage.conterller;

import java.util.Map;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Response;

import moredev.baseinfo.homepage.service.HomePageService;

@RestController
@RequestMapping("/webmvc/api/homepage")
public class HomePageContreller {

	@Autowired
	private HomePageService homePageService;
	
	@PostMapping("/getUpperPartData")
	public Response getUpperPartData(@RequestBody Map<String, Object> map) {

		return homePageService.getUpperPartData(map);
	}
	
	
	@PostMapping("/getPlannedReceipt")
	public Response getPlannedReceipt(@RequestBody Map<String, Object> map) {

		return homePageService.getPlannedReceipt(map);
	}
	
	
	@PostMapping("/getPlannedReceiptCountCard")
	public Response getPlannedReceiptCountCard(@RequestBody Map<String, Object> map) {

		return homePageService.getPlannedReceiptCountCard(map);
	}
	
	
	@PostMapping("/getSalesInvoiceCard")
	public Response getSalesInvoiceCard(@RequestBody Map<String, Object> map) {

		return homePageService.getSalesInvoice(map);
	}
	
	@PostMapping("/getSalesInvoiceCountCard")
	public Response getSalesInvoiceCountCard(@RequestBody Map<String, Object> map) {

		return homePageService.getSalesInvoiceCount(map);
	}
	
	
	@PostMapping("/getWareReceiptAndDelivery")
	public Response getWareReceiptAndDelivery(@RequestBody Map<String, Object> map) {

		return homePageService.getWareReceiptAndDelivery(map);
	}
	
	
	@PostMapping("/getAreaNumReceiptPie")
	public Response getAreaNumReceiptPie(@RequestBody Map<String, Object> map) {

		return homePageService.getAreaNumReceiptPie(map);
	}
	
	@PostMapping("/getAreaNumOutPie")
	public Response getAreaNumOutPie(@RequestBody Map<String, Object> map) {

		return homePageService.getAreaNumOutPie(map);
	}
}
