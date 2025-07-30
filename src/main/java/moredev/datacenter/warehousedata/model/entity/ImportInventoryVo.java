package moredev.datacenter.warehousedata.model.entity;

import java.util.ArrayList;
import java.util.List;


public class ImportInventoryVo {
	 private String pageId;
	 private Filter filter;
	 private ArrayList<String> summaryMethod;
		
	

	    // Getters and setters

	    public ArrayList<String> getSummaryMethod() {
		return summaryMethod;
	}

	public void setSummaryMethod(ArrayList<String> summaryMethod) {
		this.summaryMethod = summaryMethod;
	}

		public String getPageId() {
		return pageId;
	}

	public void setPageId(String pageId) {
		this.pageId = pageId;
	}

	public Filter getFilter() {
		return filter;
	}

	public void setFilter(Filter filter) {
		this.filter = filter;
	}

		public static class Filter {
	        private TimeFilterItem instockTime;
	      
	        private FilterItem status;
	        private FilterItem itemGenre1;
	        private FilterItem itemType1;
	        private FilterItem abcType1;
	        private FilterItem itemAttr1;
	        private FilterItem isFreeze;
	        private FilterItem itemCode;
	        private FilterItem whName;
	        private FilterItem districtName;
	        private FilterItem storageName;
	        private FilterItem supplierName;
	        private FilterItem itemName;
	        private FilterItem itemSpec;
	        private FilterItem custName;
	        private FilterItem itemSn;
	        private FilterItem outDoc;
	        private FilterItem packFirst;
	        private FilterItem lightDoc;
	        private FilterItem inDoc;
	        private FilterItem itemModel;
	        private FilterItem itemLot;
	        


			public FilterItem getStatus() {
				return status;
			}

			public void setStatus(FilterItem status) {
				this.status = status;
			}

			public FilterItem getItemGenre1() {
				return itemGenre1;
			}

			public void setItemGenre1(FilterItem itemGenre1) {
				this.itemGenre1 = itemGenre1;
			}

			public FilterItem getItemType1() {
				return itemType1;
			}

			public void setItemType1(FilterItem itemType1) {
				this.itemType1 = itemType1;
			}

			public FilterItem getAbcType1() {
				return abcType1;
			}

			public void setAbcType1(FilterItem abcType1) {
				this.abcType1 = abcType1;
			}

			public FilterItem getItemAttr1() {
				return itemAttr1;
			}

			public void setItemAttr1(FilterItem itemAttr1) {
				this.itemAttr1 = itemAttr1;
			}

			public FilterItem getIsFreeze() {
				return isFreeze;
			}

			public void setIsFreeze(FilterItem isFreeze) {
				this.isFreeze = isFreeze;
			}

			public FilterItem getItemCode() {
				return itemCode;
			}

			public void setItemCode(FilterItem itemCode) {
				this.itemCode = itemCode;
			}

			public FilterItem getWhName() {
				return whName;
			}

			public void setWhName(FilterItem whName) {
				this.whName = whName;
			}

			public FilterItem getDistrictName() {
				return districtName;
			}

			public void setDistrictName(FilterItem districtName) {
				this.districtName = districtName;
			}

			public FilterItem getStorageName() {
				return storageName;
			}

			public void setStorageName(FilterItem storageName) {
				this.storageName = storageName;
			}

			public FilterItem getSupplierName() {
				return supplierName;
			}

			public void setSupplierName(FilterItem supplierName) {
				this.supplierName = supplierName;
			}

			public FilterItem getItemName() {
				return itemName;
			}

			public void setItemName(FilterItem itemName) {
				this.itemName = itemName;
			}

			public FilterItem getItemSpec() {
				return itemSpec;
			}

			public void setItemSpec(FilterItem itemSpec) {
				this.itemSpec = itemSpec;
			}

			public FilterItem getCustName() {
				return custName;
			}

			public void setCustName(FilterItem custName) {
				this.custName = custName;
			}

			public FilterItem getItemSn() {
				return itemSn;
			}

			public void setItemSn(FilterItem itemSn) {
				this.itemSn = itemSn;
			}

			public FilterItem getOutDoc() {
				return outDoc;
			}

			public void setOutDoc(FilterItem outDoc) {
				this.outDoc = outDoc;
			}

			public FilterItem getPackFirst() {
				return packFirst;
			}

			public void setPackFirst(FilterItem packFirst) {
				this.packFirst = packFirst;
			}

			public FilterItem getLightDoc() {
				return lightDoc;
			}

			public void setLightDoc(FilterItem lightDoc) {
				this.lightDoc = lightDoc;
			}

			public FilterItem getInDoc() {
				return inDoc;
			}

			public void setInDoc(FilterItem inDoc) {
				this.inDoc = inDoc;
			}

			public FilterItem getItemModel() {
				return itemModel;
			}

			public void setItemModel(FilterItem itemModel) {
				this.itemModel = itemModel;
			}

			public FilterItem getItemLot() {
				return itemLot;
			}

			public void setItemLot(FilterItem itemLot) {
				this.itemLot = itemLot;
			}

			public String get__data_auth() {
				return __data_auth;
			}

			public void set__data_auth(String __data_auth) {
				this.__data_auth = __data_auth;
			}

			private String __data_auth;

			public TimeFilterItem getInstockTime() {
				return instockTime;
			}

			public void setInstockTime(TimeFilterItem instockTime) {
				this.instockTime = instockTime;
			}
// Getters and setters

	        public static class FilterItem {
	            private String op;
	            private Object value;
				public String getOp() {
					return op;
				}
				public void setOp(String op) {
					this.op = op;
				}
				public Object getValue() {
					return value;
				}
				public void setValue(Object value) {
					this.value = value;
				}
	            // Getters and setters
	        }

	        public  static  class TimeFilterItem{
				private String andOr;
				private List<FilterItem > items;
				public String getAndOr() {
					return andOr;
				}

				public void setAndOr(String andOr) {
					this.andOr = andOr;
				}

				public List<FilterItem> getItems() {
					return items;
				}

				public void setItems(List<FilterItem> items) {
					this.items = items;
				}


			}
		}
   

   
   

   
   
   
   

   
   
   

   
   
   

   
   
   

   
   
   
}
