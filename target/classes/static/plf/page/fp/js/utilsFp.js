/**
 * MC版本：v1.0.12 （初始）--test
 * 
 * 前台JS工具类
 * by:hxh 2017-01-20
 * **/
function closePopIcoFp(tempPopupDivId,thisObj,isFocus){
	$("#"+tempPopupDivId).parent().remove();
	// top.$("#"+tempPopupDivId).parent().remove();
	if(parentConst){
		parentConst.$("#"+tempPopupDivId).parent().remove();
	}
	$("#"+tempPopupDivId).parent().remove();
	if(isFocus=="1"){
		$("#"+thisObj).focus().select();
	}
		//$("#"+shadowPopupDivId).remove();
	}
	
// var topDocument=top.document;
var topDocument=document;
var UtilsDivFor=0;

var parentConst = null;
// try {
// 	parentConst = parent;
// 	var doc = parent.document;
// }catch (e) {
// 	parentConst = null;
// }
//定义全局变量用于存储消息
var helpMsgObj = {};		

function UtilsFp() {
	
	/**
	 * MC版本：v3.0.1 
	 * 
	 * 取contextPath，如/mes */
	this.getContextPath = function () {
		var contextPath = document.location.pathname;
		if ("/" == contextPath.substr(0, 1)) {
			index = contextPath.substr(1).indexOf("/");
		} else {
			contextPath = "/" + contextPath;
		}
		var index = contextPath.substr(1).indexOf("/");
		contextPath = contextPath.substr(0, index + 1);
		return contextPath;
	};
	
	/**
	 * MC版本：v1.0.12 （初始）
	 * 
	 * 弹出确认窗口，入参：(回调函数，要显示的字符串，回调参数) */
	this.confirm = function(callBackFun, msg,paramObj){
		UtilsDivFor++;//cjd 2017-12-11 16:14 
		if (null == msg || "" == msg) {
			msg = "\u786E\u8BA4\u6267\u884C\u64CD\u4F5C";//确认执行操作
			util.initLangMap('["确认执行操作"]');
			msg = util.getLangShow("确认执行操作");
		}
		var zcount = 1000;
		var divStr = "<div class=\"dialog dialog-s2\" id=\"confirmId0\" style=\"z-index:"+(zcount+1)+";display:block;top:33%;left:50%\">\n"
						+"<b class=\"top\"></b>\n"
						+"<b class=\"bottom\"></b>\n"
						+"<div class=\"dialog-in\">\n"
						+"<div class=\"text\">"+msg+"?</div>\n"
						+"<div class=\"btn-box\">"
						+"<button class=\"btn-add\" id=\"confirmOkBtn0\">"+_GLO_VALIDATE_OK+"</button>"//确定
                		+"<button class=\"btn-cancel\" id=\"confirmCancelBtn0\">"+_GLO_VALIDATE_CANCEL+"</button>"//取消
                		+"</div>"
						+"</div>"
						+"</div>";
						//+"<div class=\"dialog-mask\" id=\"maskId0\" style=\"display:block;\"></div>";
		if($("#shadowConfirmId0").length == 0){
			divStr += "<div class=\"dialog-mask\" id=\"shadowConfirmId0\" style=\"z-index:"+zcount+";\"></div>";
			zcount++;
		}
		
		var tmpDiv = topDocument.createElement("div");
			tmpDiv.innerHTML = divStr;
		var body = topDocument.getElementsByTagName("body")[0];
			body.appendChild(tmpDiv);
			// top.$(".dialog-mask#shadowConfirmId0").show();
			// top.$("#confirmId0").draggable();
			$(".dialog-mask#shadowConfirmId0").show();
			$("#confirmId0").draggable();
			
			var confirmId0 = topDocument.getElementById("confirmId0");
			var confirmOkBtn0 = topDocument.getElementById("confirmOkBtn0");
			//var maskId0 = topDocument.getElementById(".dialog-mask"); 
			
			confirmOkBtn0.focus();//默认选中确定按钮
			
			confirmOkBtn0.onclick = function () {
				//confirmId0.style.display = "none";
				//maskId0.style.display = "none";
				callBackFun(paramObj);
				$(confirmId0).remove();
				//$(maskId0).remove();
				// top.$(".dialog-mask#shadowConfirmId0").hide();
				// top.$(".dialog-mask#shadowConfirmId0").remove();
				$(".dialog-mask#shadowConfirmId0").hide();
				$(".dialog-mask#shadowConfirmId0").remove();
			};
			topDocument.getElementById("confirmCancelBtn0").onclick = function () {
				//confirmId0.style.display = "none";
				//maskId0.style.display = "none";
				$(confirmId0).remove();
				// top.$(".dialog-mask#shadowConfirmId0").hide();
				// top.$(".dialog-mask#shadowConfirmId0").remove();
				$(".dialog-mask#shadowConfirmId0").hide();
				$(".dialog-mask#shadowConfirmId0").remove();
				//$(maskId0).remove();
			};
			
			$("#confirmId0").keyup(function (event) {
	            // 获取键值
				var keyEvent = event || window.event;
				var key = keyEvent.keyCode;
	            //获得当前对象
				var input_blur = $(this);
				switch (key) {
				  case 27://按下esc键，取消
						$(confirmId0).remove();
						// top.$(".dialog-mask#shadowConfirmId0").hide();
						// top.$(".dialog-mask#shadowConfirmId0").remove();
						  $(".dialog-mask#shadowConfirmId0").hide();
						  $(".dialog-mask#shadowConfirmId0").remove();
					break;
				}
			});
	}
	
	/**
	 * MC版本：v1.0.12 （初始）
	 * 
	 * 根据提示信息的长度动态设置弹出框宽高  */
	function setWidthAndHeight(msgLength,param){
		if(msgLength>20 &&msgLength<=56 ){
			param+=50;
		}else if(msgLength>56 && msgLength<=86){
			param+=100;
		}else if(msgLength>86 && msgLength<=116){
			param+=150;
		}else if(msgLength>116 && msgLength<=146){
			param+=200;
		}else if(msgLength>146 && msgLength<=176){
			param+=250;
		}
		return param;
	}
	
	/**
	 * MC版本：v1.0.13
	 * 
	 * 跨站点特殊字符替换*/
	this.replaceLikeVal=function(comp){  
        if (comp.value.indexOf("'") != -1 ||comp.value.indexOf("\"") != -1||comp.value.indexOf("<") != -1||comp.value.indexOf(">") != -1
        		||comp.value.indexOf("{") != -1||comp.value.indexOf("}") != -1||comp.value.indexOf("[") != -1||comp.value.indexOf("]") != -1
        		||comp.value.indexOf("(") != -1||comp.value.indexOf(")") != -1||comp.value.indexOf("/") != -1) {  
            comp.value = comp.value.replace(/\'/g,"").replace(/\"/g,"").replace(/</g,"").replace(/>/g,"")
            .replace(/{/g,"").replace(/\(/g,"").replace(/\)/g,"").replace(/\[/g,"").replace(/\]/g,"").replace(/\}/g,"").replace(/\//g,"");
			util.initLangMap('["不能输入单引号双引号<>{}()[]/"]');
			var langStr = util.getLangShow("不能输入单引号双引号<>{}()[]/");
            _alertValMsg(comp,langStr);
        }  
    }  
	
	/**
	 * MC版本：v1.0.13
	 * 
	 *单双 引号 转义*/
	this.escapeHTML=function (str) {
		if(str!=null&&str.length>0) 
		{
			 return str.replace(/"/g, "&quot;").replace(/'/g, "&apos;");  
		}else
		{
			return str;
		}
   
	}  	
	
	/**
	 * MC版本：v1.0.12 （初始）
	 * 
	 * 带图标的弹出确认窗口，入参：(弹窗类型（1：警告；2：成功；3：失败；4：疑问；5：锁定）,提示窗标题，回调函数，回调函数参数，要显示的字符串，是否显示取消按钮，为1时显示) ，宽度，高度，页面组件对象，是否回设焦点并选中内容传1为是*/
	this.confirmIcon = function(type,title,callBackFun,callBackFunPara, msg,showCancel,widthPara,heightPara,thisObj,isFocus,callBackClFun,clFunPara){
		this.mcConfirmIcon({type:type,title:title, msg:msg, showCancel:showCancel,thisObj:thisObj, isFocus:0, callBackFun:callBackFun, callBackFunPara:callBackFunPara,callBackClFun:callBackClFun,clFunPara:clFunPara });
		return; //所有进入的方法都调用新方法  tangws 20181130
		
		//var title = "<dict:lang value="摩尔提示"/>";//"%{getText('摩尔提示')}";
		if (null == title || "" == title) {
			title = _GLO_CONFIRM_ICON_TITLE;
		}
		UtilsDivFor++;//cjd 2017-12-11 16:14 
		var divId = "confirmIconId0"+UtilsDivFor;
		    var msgLength = msg.length;
			var tempPopupDivId = divId+"pop";
			var shadowPopupDivId = divId+"shadow";
			// var temp = top.document;
			var temp = document;
			var height = 155;
			var width = 360;
			if(widthPara != null && widthPara != "" && widthPara != undefined){
				width = setWidthAndHeight(msgLength,parseInt(widthPara));
			}
			
			if(heightPara != null && heightPara != "" && heightPara != undefined){
				height = setWidthAndHeight(msgLength,parseInt(heightPara));
			}
			
			if(height>$(temp).height()){
				height=$(temp).height();
			}
			if(width>$(temp).width()){
				width=$(temp).width();
			}
			var iTop=($(temp).height()-height)/2-20;
			var iLeft=($(temp).width()-width)/2;
			
			var marginLeft = 5;
			
			//两个按钮
			if(showCancel == 1 || showCancel == "1"){
				if(width > 210){
					marginLeft = (width - 210)/2;
				}
				
			}else{
				if(width > 93){
					marginLeft = (width - 93)/2;
				}
			}
			
			var iconType = " ico-warning";
			
			if(type == "2" || type == 2){
				iconType = " ico-success";
			}else if(type == "3" || type == 3){
				iconType = " ico-error";
			}else if(type == "4" || type == 4){
				iconType = " ico-question";
			}else if(type == "5" || type == 5){
				iconType = " ico-lock";
			}
			
			
			
			//alert("screenWidth"+window.screen.availWidth+"screenHeight"+window.screen.availHeight+"docWidth:"+$(temp).width()+"docHeight:"+$(temp).height()+"iTop"+iTop
			//		+"iLeft:"+iLeft+"height:"+height+"width:"+width);
			var divStr = "<div class=\"dialog dialog-s1\" id=\""+tempPopupDivId+"\" style=\"z-index:"+(zcount+UtilsDivFor)+";display:block;margin-left:0px;left:"+iLeft+"px;top:"+iTop+"px;width:"+width+"px;height:"+height+"px;\" >"
						+"   <div class=\"dialog-hd\">"
						+"		            <h3 class=\"tit\">"+title+"</h3>"
						+"		        </div>"
						+"		        <a class=\"dialog-close\" href=\"javascript:void(0);\" id=\"closeTop\" ></a>"
						+"		        <div class=\"dialog-bd\" style=\"width:100%;height:"+(height-30)+"px;\">"
						+"				   <i class=\"ico-confirm "+iconType+"\" style='top:60px;'></i>"
						+"					<div style=\"position: absolute;left: 70px; top: 67px;margin-right:23px;\">"+_GLO_CONFIRM_ICON_NOTICE+"："
						+	msg 	
						+"		       		 </div>"
						+"					<div class=\"btn-box btn-box-alert\" style=\"left:"+marginLeft+"px;\">"
		                +"						<button class=\"btn-add confirmIcoOkBtn\" id=\"confirmIcoOkBtn0\" >"+_GLO_VALIDATE_OK+"</button>";
		                if(showCancel == 1 || showCancel == "1"){
		                	                            //cjd 2017-12-11 16:26
		                	divStr +="					<button class=\"btn-cancel\"  id=\"confirmIcoCancelBtn0\">"+_GLO_VALIDATE_CANCEL+"</button>";		                	
		                }
		                divStr +="					</div>"
						+"		        </div>"
						+"		    </div>";
						//+"<div class=\"dialog-mask\" id=\"maskId0\" style=\"display:block;\"></div>";
			//if($(".dialog-mask").length == 0){
				divStr += "<div class=\"dialog-mask\" id=\""+shadowPopupDivId+"\" style=\"z-index:"+zcount+"\"></div>";
				zcount++;
			//}
			var tmpDiv = temp.createElement("div");
				tmpDiv.innerHTML = divStr;

			var body = temp.getElementsByTagName("body")[0];
				body.appendChild(tmpDiv);
				// top.$("#"+shadowPopupDivId).show();
				// top.$("#"+tempPopupDivId).draggable();
				$("#"+shadowPopupDivId).show();
				$("#"+tempPopupDivId).draggable();
				
				
				
				var confirmId0 = topDocument.getElementById(tempPopupDivId);
				/*var confirmOkBtn0 = topDocument.getElementById("confirmIcoOkBtn0");
				//var maskId0 = topDocument.getElementById(".dialog-mask"); 
				confirmOkBtn0.focus();
				confirmOkBtn0.onclick = function () {
					closePopIcoFp(""+tempPopupDivId+"");
					if(callBackFun != null &&　callBackFun != "" && callBackFun != undefined){
						window[callBackFun](callBackFunPara);
					}
					
				};*/
				// top.$(".confirmIcoOkBtn").each(function(i,e){
				// 	this.focus();
				// 	this.onclick = function() {
				// 		closePopIcoFp(tempPopupDivId,thisObj,isFocus);
				// 		if(callBackFun != null && callBackFun != "" && callBackFun != undefined){
				// 			window[callBackFun](callBackFunPara);
				// 		}
				//
				// 	}
				// });
				//
				// top.$("#confirmIcoCancelBtn0").click(function(){
				// 	closePopIcoFp(tempPopupDivId,thisObj,isFocus);
				// })
				//
				// top.$("#closeTop").click(function(){
				// 	closePopIcoFp(tempPopupDivId,thisObj,isFocus);
				// })
				$(".confirmIcoOkBtn").each(function(i,e){
					this.focus();
					this.onclick = function() {
						closePopIcoFp(tempPopupDivId,thisObj,isFocus);
						if(callBackFun != null && callBackFun != "" && callBackFun != undefined){
							window[callBackFun](callBackFunPara);
						}
						
					}
				});
				
				$("#confirmIcoCancelBtn0").click(function(){
					closePopIcoFp(tempPopupDivId,thisObj,isFocus);
				})
				
				$("#closeTop").click(function(){
					closePopIcoFp(tempPopupDivId,thisObj,isFocus);
				})
				  //cjd 2017-12-11 16:26  begin
//				top.$("#confirmIcoCancelBtn0").click(function () {
//					closePopIcoFp(""+tempPopupDivId+"");
//				});
				  //cjd 2017-12-11 16:26  end
				$("#"+tempPopupDivId+"").keyup(function (event) {
		            // 获取键值
					var keyEvent = event || window.event;
					var key = keyEvent.keyCode;
		            //获得当前对象
					var input_blur = $(this);
					switch (key) {
					  case 27://按下esc键，取消
						  closePopIcoFp(""+tempPopupDivId+"");
						break;
					}
				});	
				
				
}
	
	/**
	 * MC版本：v2.1.0
	 * 
	 * 带图标的弹出确认窗口改造
	 * by tangws 20181120
	 * @argument type  - 1：警告；2：成功；3：失败；4：疑问；5：锁定
	 * @argument title - 提示窗标题
	 * @argument msg   - 显示的提示内容
	 * @argument showCancel - 是否显示取消按钮 1： 表显示/ 0或者任意值不显示(默认值) 
	 * @argument isFocus    - 是否显示回显焦点 1： 表要回显/ 0或者任意值不显示(默认值)
	 * @argument thisObj    - 回显示聚焦的目标对象 null(默认值) 注意和isFocus参数配合使用。
	 * @argument callBackFun        - 点击确定执行的回调函数名称
	 * @argument callBackFunPara    - 回调函数参数 
	 * {type:1/2/3/4/5,title:"", msg:"",showCancel:1/...,thisObj:null, isFocus:0/1, callBackFun:null, callBackFunPara:null  }
	 */
	 this._mcConfirmIcon = function(obj){
		 
		var originStr = ""; //用于保存弹窗obj.msg去左右两边空格后的字符串。
		if (null == obj.title || "" == obj.title) {
			//平台客户定制化功能
			//obj.title = _GLO_CONFIRM_ICON_TITLE;
			if(obj.showCancel == 1 || obj.showCancel == "1"){
				obj.title = _GLO_CONFIRM_ICON_TITLE_CONFIRM;
			}else{
				obj.title = _GLO_CONFIRM_ICON_TITLE_TIP;
			}
			if(obj.title ==null || obj.title ==''){
				obj.title =_GLO_CONFIRM_ICON_TITLE;
			}
			
		}
		//UtilsDivFor++;//cjd 2017-12-11 16:14 
		UtilsDivFor+=zcount;
		var divId = "confirmIconId0"+UtilsDivFor;
		    //var msgLength = obj.msg.length;
			var tempPopupDivId = divId+"pop";
			var shadowPopupDivId = divId+"shadow";
			// var temp = top.document;
		 	var temp = document;
			
			/**
			 * 暂不支持宽高自定义，默认宽度是300px,高度是200px,用户点击详情以后，宽度变为600px,高度变为400px;
			 * 
			 */
			obj.height = 230;
			obj.width = 300;
			/* 
			if(widthPara != null &&　widthPara != "" && widthPara != undefined){
				width = 300;
			}
			if(heightPara != null &&　heightPara != "" && heightPara != undefined){
				height = setWidthAndHeight(msgLength,parseInt(heightPara));
				if(parseInt(height) < 200) {
					height = 200;
				}
			}
			*/
			if(obj.height>$(temp).height()){
				obj.height=$(temp).height();
			}
			if(obj.width>$(temp).width()){
				obj.width=$(temp).width();
			}
			
			var iTop=($(temp).height()-obj.height)/2-20;
			var iLeft=($(temp).width()-obj.width)/2;
			
			var marginLeft = 5;
			
			//两个按钮
			/*
			if(obj.showCancel == 1 || obj.showCancel == "1"){
				if(obj.width > 210){
					marginLeft = (obj.width - 210)/2;
				}
				
			}else{
				if(obj.width > 93){
					marginLeft = (obj.width - 93)/2;
				}
			}
			*/
			
			var iconType = " ico-warning";
			
			if(obj.type == "2" || obj.type == 2){
				iconType = " ico-success";
			}else if(obj.type == "3" || obj.type == 3){
				iconType = " ico-error";
			}else if(obj.type == "4" || obj.type == 4){
				iconType = " ico-question";
			}else if(obj.type == "5" || obj.type == 5){
				iconType = " ico-lock";
			}
			
			var divStr = "<div class=\"dialog dialog-s1 mc-dialog\" id=\""+tempPopupDivId+"\" style=\"z-index:"+(zcount+UtilsDivFor+1)+";display:block;border-radius:8px;margin-left:0px;left:"+iLeft+"px;top:"+iTop+"px;width:"+obj.width+"px;height:"+obj.height+"px;\" >"
						+"    <div class=\"dialog-hd\">"
						+"        <h3 class=\"tit\">"+obj.title+"</h3>"
						+"    </div>"
						+"	  <a class=\"dialog-close\" href=\"javascript:void(0);\" id=\"closeTop\"  onclick=\"closePopIcoFp('"+tempPopupDivId+"','"+obj.thisObj+"','"+obj.isFocus+"')\"></a>"
						+"    <div class=\"dialog-bd\">"
						+"	      <i class=\"ico-confirm "+iconType+"\"></i>"
						+"		  <div class=\"dialog-content\"><span class=\"dialog-txt\">"+_GLO_CONFIRM_ICON_NOTICE+"："
						+	          obj.msg 	
						+"		  </span></div>"
						+"    </div>"
						+"    <a class=\"dialog-more\"> </a>"
						+"	  <div class=\"btn-box btn-box-alert\">"
		                +"	      <button class=\"btn-add confirmIcoOkBtn\" id=\"confirmIcoOkBtn0\" >"+_GLO_VALIDATE_OK+"</button>";
		                if(obj.showCancel == 1 || obj.showCancel == "1"){
		                	                            //cjd 2017-12-11 16:26
		                	divStr +="<button class=\"btn-cancel\"  id=\"confirmIcoCancelBtn0\">"+_GLO_VALIDATE_CANCEL+"</button>";		                	
		                }
		                divStr +="</div>"
						//+"		        </div>"
						+"</div>";
						//+"<div class=\"dialog-mask\" id=\"maskId0\" style=\"display:block;\"></div>";
			//if($(".dialog-mask").length == 0){
				divStr += "<div class=\"dialog-mask\" id=\""+shadowPopupDivId+"\" style=\"z-index:"+(zcount+UtilsDivFor)+"\"></div>";
				zcount++;
				//top.zcount+=1000; //by tangws
			//}
			var tmpDiv = temp.createElement("div");
			tmpDiv.innerHTML = divStr;

			var body = temp.getElementsByTagName("body")[0];
			body.appendChild(tmpDiv);
			
			//插入以后判断
			// var spanHeight = top.$(".mc-dialog .dialog-txt").height();
		 	var spanHeight = $(".mc-dialog .dialog-txt").height();
			if(spanHeight > 40) {
				// originStr =top.$(".mc-dialog .dialog-txt").text();
				// var result = this.returnStr(originStr,22);
				// top.$(".mc-dialog .dialog-txt").html(result+"...");
				// top.$(".dialog-more").show();
				originStr =$(".mc-dialog .dialog-txt").text();
				var result = this.returnStr(originStr,22);
				$(".mc-dialog .dialog-txt").html(result+"...");
				$(".dialog-more").show();
			}
			
			//显示提示窗
			// top.$("#"+shadowPopupDivId).show();
			// top.$("#"+tempPopupDivId).draggable({ cancel: "div.dialog-content" });
			$("#"+shadowPopupDivId).show();
			$("#"+tempPopupDivId).draggable({ cancel: "div.dialog-content" });
			
			
			var confirmId0 = topDocument.getElementById(tempPopupDivId);
			// top.$(".confirmIcoOkBtn").each(function(i,e){
			// 	this.focus();
			// 	this.onclick = function() {
			// 		closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// 		if(obj.callBackFun != null && obj.callBackFun != "" && obj.callBackFun != undefined){
			// 			window[obj.callBackFun](obj.callBackFunPara);
			// 		}
			//
			// 	}
			// });
			//
			// top.$("#confirmIcoCancelBtn0").click(function(){
			// 	closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// })
			 $(".confirmIcoOkBtn").each(function(i,e){
				 this.focus();
				 this.onclick = function() {
					 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
					 if(obj.callBackFun != null && obj.callBackFun != "" && obj.callBackFun != undefined){
						 window[obj.callBackFun](obj.callBackFunPara);
					 }

				 }
			 });

			 $("#confirmIcoCancelBtn0").click(function(){
				 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			 })
			
			/*top.$("#closeTop").click(function(){
				closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			})*/

			 // top.$("#"+tempPopupDivId).find(".dialog-close").each(function(){
				//  $(this).on("click",function(){
				// 	 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
				//  })
			 // })
			 // top.$("#"+tempPopupDivId).keyup(function (event) {
				//  // 获取键值
				//  var keyEvent = event || window.event;
				//  var key = keyEvent.keyCode;
				//  //获得当前对象
				//  var input_blur = $(this);
				//  switch (key) {
				// 	 case 27://按下esc键，取消
				// 		 closePopIcoFp(""+tempPopupDivId+"");
				// 		 break;
				//  }
			 // });
			 //
			 // //详情绑定click
			 // top.$(".dialog-more").one("click",function(){
				//  top.$(".mc-dialog").css({"width":"600px","height":"400px"});
				//  top.$(".dialog-content").css("max-width","380px");
				//  top.$(".ico-confirm").css("vertical-align","top");
				//  top.$(".dialog .dialog-txt").html(originStr);
				//  //mc-dialog
				//  var _top = parseInt(top.$(".mc-dialog").css("top"));
				//  var _left = parseInt(top.$(".mc-dialog").css("left"));
				//  top.$(".mc-dialog").css("top",_top-100+"px" );
				//  top.$(".mc-dialog").css("left",_left-150+"px" );
				//  //隐藏详情
				//  $(this).hide();
			 // })
			 //
			 // //滚动条
			 // top.$(".mc-dialog .dialog-content").mCustomScrollbar({
				// 	 axis:"y",
				// 	 snapAmount:80,
				// 	 theme:"minimal-dark",
				// 	 autoExpandScrollbar:true,//鼠标移到滚动条的位置，滚动条的宽度变为原来的2倍
				//  }
			 // );
			 //
			 // //
			 // top.$(".dialog-txt").on("click",function(){
				//  top.$("#"+tempPopupDivId)
			 // })

			$("#"+tempPopupDivId).find(".dialog-close").each(function(){
					$(this).on("click",function(){
						closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
					})
			})
			$("#"+tempPopupDivId).keyup(function (event) {
	            // 获取键值
				var keyEvent = event || window.event;
				var key = keyEvent.keyCode;
	            //获得当前对象
				var input_blur = $(this);
				switch (key) {
				  case 27://按下esc键，取消
					  closePopIcoFp(""+tempPopupDivId+"");
					break;
				}
			});	
			
			//详情绑定click
			$(".dialog-more").one("click",function(){
	        	$(".mc-dialog").css({"width":"600px","height":"400px"});
	        	$(".dialog-content").css("max-width","380px");
	        	$(".ico-confirm").css("vertical-align","top");
	        	$(".dialog .dialog-txt").html(originStr);
	        	//mc-dialog
	        	var _top = parseInt($(".mc-dialog").css("top"));
	        	var _left = parseInt($(".mc-dialog").css("left"));
	        	$(".mc-dialog").css("top",_top-100+"px" );
	        	$(".mc-dialog").css("left",_left-150+"px" );
	        	//隐藏详情
	        	$(this).hide();
	        })
	        
	        //滚动条
	        $(".mc-dialog .dialog-content").mCustomScrollbar({
				    axis:"y",
					snapAmount:80,
					theme:"minimal-dark",
					autoExpandScrollbar:true,//鼠标移到滚动条的位置，滚动条的宽度变为原来的2倍
				}
			);
			
			//
			$(".dialog-txt").on("click",function(){
				$("#"+tempPopupDivId)
			})
				
}
	 
	/**
	 * MC版本：v3.1.0
	 *  
	 * 新弹窗下的优化 和 function _mcConfirmIcon 方法一样功能 by tangws
	 */
	 this.mcConfirmIcon = function(obj){
		 
		var originStr = ""; //用于保存弹窗obj.msg去左右两边空格后的字符串。
		if (null == obj.title || "" == obj.title) {
			//平台客户定制化功能
			//obj.title = _GLO_CONFIRM_ICON_TITLE;
			if(obj.showCancel == 1 || obj.showCancel == "1"){
				obj.title = _GLO_CONFIRM_ICON_TITLE_CONFIRM;
			}else{
				obj.title = _GLO_CONFIRM_ICON_TITLE_TIP;
			}
			if(obj.title ==null || obj.title ==''){
				obj.title =_GLO_CONFIRM_ICON_TITLE;
			}
			
		}

		var divId = "confirmIconId0"+UtilsDivFor;
		    //var msgLength = obj.msg.length;
			var tempPopupDivId = divId+"pop";
			var shadowPopupDivId = divId+"shadow";
			// var temp = top.document;
		 	var temp = parentConst?parentConst.document:document;
			
			/**
			 * 暂不支持宽高自定义，默认宽度是300px,高度是200px,用户点击详情以后，宽度变为600px,高度变为400px;
			 * 
			 */
			obj.height = 230;
			obj.width = 300;
			/* 
			if(widthPara != null &&　widthPara != "" && widthPara != undefined){
				width = 300;
			}
			if(heightPara != null &&　heightPara != "" && heightPara != undefined){
				height = setWidthAndHeight(msgLength,parseInt(heightPara));
				if(parseInt(height) < 200) {
					height = 200;
				}
			}
			*/
			if(obj.height>$(temp).height()){
				obj.height=$(temp).height();
			}
			if(obj.width>$(temp).width()){
				obj.width=$(temp).width();
			}
			
			var iTop=($(temp).height()-obj.height)/2-20;
			var iLeft=($(temp).width()-obj.width)/2;
			
			var marginLeft = 5;
			
			//两个按钮
			/*
			if(obj.showCancel == 1 || obj.showCancel == "1"){
				if(obj.width > 210){
					marginLeft = (obj.width - 210)/2;
				}
				
			}else{
				if(obj.width > 93){
					marginLeft = (obj.width - 93)/2;
				}
			}
			*/
			
			var iconType = " ico-warning";
			
			if(obj.type == "2" || obj.type == 2){
				iconType = " ico-success";
			}else if(obj.type == "3" || obj.type == 3){
				iconType = " ico-error";
			}else if(obj.type == "4" || obj.type == 4){
				iconType = " ico-question";
			}else if(obj.type == "5" || obj.type == 5){
				iconType = " ico-lock";
			}
			var divStr = "";
			divStr += "<div class=\"dialog-mask\" id=\""+shadowPopupDivId+"\" style=\"z-index:"+getIframePopZIndex('main-top')+"\"></div>";
			divStr += "<div class=\"dialog dialog-s1 mc-dialog\" id=\""+tempPopupDivId+"\" style=\"z-index:"+getIframePopZIndex('main-top')+";display:block;margin-left:0px;left:"+iLeft+"px;top:"+iTop+"px;width:"+obj.width+"px;height:"+obj.height+"px;\" >"
						+"    <div class=\"dialog-hd\">"
						+"        <h3 class=\"tit\">"+obj.title+"</h3>"
						+"    </div>"
						+"	  <a class=\"dialog-close\" href=\"javascript:void(0);\" id=\"closeTop\"  onclick=\"closePopIcoFp('"+tempPopupDivId+"','"+obj.thisObj+"','"+obj.isFocus+"')\"><span role=\"img\" aria-label=\"close\" class=\"modal-close-icon\"><svg viewBox=\"64 64 896 896\" focusable=\"false\" data-icon=\"close\" width=\"1em\" height=\"1em\" fill=\"currentColor\" aria-hidden=\"true\"><path d=\"M563.8 512l262.5-312.9c4.4-5.2.7-13.1-6.1-13.1h-79.8c-4.7 0-9.2 2.1-12.3 5.7L511.6 449.8 295.1 191.7c-3-3.6-7.5-5.7-12.3-5.7H203c-6.8 0-10.5 7.9-6.1 13.1L459.4 512 196.9 824.9A7.95 7.95 0 00203 838h79.8c4.7 0 9.2-2.1 12.3-5.7l216.5-258.1 216.5 258.1c3 3.6 7.5 5.7 12.3 5.7h79.8c6.8 0 10.5-7.9 6.1-13.1L563.8 512z\"></path></svg></span></a>"
						+"    <div class=\"dialog-bd\">"
						+"	      <i class=\"ico-confirm "+iconType+"\"></i>"
						+"		  <div class=\"dialog-content\"><span class=\"dialog-txt\">"+_GLO_CONFIRM_ICON_NOTICE+"："
						+	          obj.msg 	
						+"		  </span></div>"
						+"    </div>"
						+"    <a class=\"dialog-more\"> </a>"
						+"	  <div class=\"btn-box btn-box-alert\">"
		                +"	      <button class=\"btn-add confirmIcoOkBtn\" id=\"confirmIcoOkBtn0\" >"+_GLO_VALIDATE_OK+"</button>";
		                if(obj.showCancel == 1 || obj.showCancel == "1"){
		                	                            //cjd 2017-12-11 16:26
		                	divStr +="<button class=\"btn-cancel\"  id=\"confirmIcoCancelBtn0\">"+_GLO_VALIDATE_CANCEL+"</button>";		                	
		                }
		                divStr +="</div>"
						+"</div>";

			var tmpDiv = temp.createElement("div");
			tmpDiv.innerHTML = divStr;

			var body = temp.getElementsByTagName("body")[0];
			body.appendChild(tmpDiv);
			
			//插入以后判断
			// var spanHeight = top.$(".mc-dialog .dialog-txt").height();
			// if(spanHeight > 40) {
			// 	originStr =top.$(".mc-dialog .dialog-txt").text();
			// 	var result = this.returnStr(originStr,22);
			// 	top.$(".mc-dialog .dialog-txt").html(result+"...");
			// 	top.$(".dialog-more").show();
			// }
			 var spanHeight = parentConst?parentConst.$(".mc-dialog .dialog-txt").height():$(".mc-dialog .dialog-txt").height();
			 if(spanHeight > 40) {
				 originStr =parentConst?parentConst.$(".mc-dialog .dialog-txt").text():$(".mc-dialog .dialog-txt").text();
				 var result = this.returnStr(originStr,22);
				 if(parentConst){
					 parentConst.$(".mc-dialog .dialog-txt").html(result+"...");
					 parentConst.$(".dialog-more").show();
				 }else{
					 $(".mc-dialog .dialog-txt").html(result+"...");
					 $(".dialog-more").show();
				 }
			 }
			
			//显示提示窗
			// top.$("#"+shadowPopupDivId).show();
			// top.$("#"+tempPopupDivId).draggable({ cancel: "div.dialog-content" });
			 if(parentConst){
				 parentConst.$("#"+shadowPopupDivId).show();
				 parentConst.$("#"+tempPopupDivId).draggable({ cancel: "div.dialog-content" });
			 }else{
				 $("#"+shadowPopupDivId).show();
				 $("#"+tempPopupDivId).draggable({ cancel: "div.dialog-content" });
			 }
			
			
			var confirmId0 = topDocument.getElementById(tempPopupDivId);
			// top.$(".confirmIcoOkBtn").each(function(i,e){
			// 	this.focus();
			// 	this.onclick = function() {
			// 		closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// 		if(obj.callBackFun != null && obj.callBackFun != "" && obj.callBackFun != undefined){
			// 			window[obj.callBackFun](obj.callBackFunPara);
			// 		}
			//
			// 	}
			// });



		 if(parentConst){
			 parentConst.$(".confirmIcoOkBtn").each(function(i,e){
				 this.focus();
				 this.onclick = function() {
					 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
					 if(obj.callBackFun != null && obj.callBackFun != "" && obj.callBackFun != undefined){
						 window[obj.callBackFun](obj.callBackFunPara);
					 }

				 }
			 });

			 parentConst.$("#confirmIcoCancelBtn0").click(function(){
				 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
				 if(obj.callBackClFun != null && obj.callBackClFun != "" && obj.callBackClFun != undefined){
					 window[obj.callBackClFun](obj.clFunPara);
				 }
			 })

			 parentConst.$("#"+tempPopupDivId).find(".dialog-close").each(function(){
				 $(this).on("click",function(){
					 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
				 })
			 })
			 parentConst.$("#"+tempPopupDivId).keyup(function (event) {
				 // 获取键值
				 var keyEvent = event || window.event;
				 var key = keyEvent.keyCode;
				 //获得当前对象
				 var input_blur = $(this);
				 switch (key) {
					 case 27://按下esc键，取消
						 closePopIcoFp(""+tempPopupDivId+"");
						 break;
				 }
			 });

			 //详情绑定click
			 parentConst.$(".dialog-more").one("click",function(){
				 parentConst.$(".mc-dialog").css({"width":"600px","height":"400px"});
				 parentConst.$(".dialog-content").css("max-width","380px");
				 parentConst.$(".ico-confirm").css("vertical-align","top");
				 parentConst.$(".dialog .dialog-txt").html(originStr);
				 //mc-dialog
				 var _top = parseInt(parentConst.$(".mc-dialog").css("top"));
				 var _left = parseInt(parentConst.$(".mc-dialog").css("left"));
				 parentConst.$(".mc-dialog").css("top",_top-100+"px" );
				 parentConst.$(".mc-dialog").css("left",_left-150+"px" );
				 //隐藏详情
				 $(this).hide();
			 })

			 //滚动条
			 parentConst.$(".mc-dialog .dialog-content").mCustomScrollbar({
					 axis:"y",
					 snapAmount:80,
					 theme:"minimal-dark",
					 autoExpandScrollbar:true,//鼠标移到滚动条的位置，滚动条的宽度变为原来的2倍
				 }
			 );

			 //
			 parentConst.$(".dialog-txt").on("click",function(){
				 parentConst.$("#"+tempPopupDivId)
			 })
		 }else{
			 $(".confirmIcoOkBtn").each(function(i,e){
				 this.focus();
				 this.onclick = function() {
					 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
					 if(obj.callBackFun != null && obj.callBackFun != "" && obj.callBackFun != undefined){
						 window[obj.callBackFun](obj.callBackFunPara);
					 }

				 }
			 });

			 $("#confirmIcoCancelBtn0").click(function(){
				 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
				 if(obj.callBackClFun != null && obj.callBackClFun != "" && obj.callBackClFun != undefined){
					 window[obj.callBackClFun](obj.clFunPara);
				 }
			 })

			 $("#"+tempPopupDivId).find(".dialog-close").each(function(){
				 $(this).on("click",function(){
					 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
				 })
			 })
			 $("#"+tempPopupDivId).keyup(function (event) {
				 // 获取键值
				 var keyEvent = event || window.event;
				 var key = keyEvent.keyCode;
				 //获得当前对象
				 var input_blur = $(this);
				 switch (key) {
					 case 27://按下esc键，取消
						 closePopIcoFp(""+tempPopupDivId+"");
						 break;
				 }
			 });

			 //详情绑定click
			 $(".dialog-more").one("click",function(){
				 $(".mc-dialog").css({"width":"600px","height":"400px"});
				 $(".dialog-content").css("max-width","380px");
				 $(".ico-confirm").css("vertical-align","top");
				 $(".dialog .dialog-txt").html(originStr);
				 //mc-dialog
				 var _top = parseInt($(".mc-dialog").css("top"));
				 var _left = parseInt($(".mc-dialog").css("left"));
				 $(".mc-dialog").css("top",_top-100+"px" );
				 $(".mc-dialog").css("left",_left-150+"px" );
				 //隐藏详情
				 $(this).hide();
			 })

			 //滚动条
			 $(".mc-dialog .dialog-content").mCustomScrollbar({
					 axis:"y",
					 snapAmount:80,
					 theme:"minimal-dark",
					 autoExpandScrollbar:true,//鼠标移到滚动条的位置，滚动条的宽度变为原来的2倍
				 }
			 );

			 //
			 $(".dialog-txt").on("click",function(){
				 $("#"+tempPopupDivId)
			 })
		 }

		 	// parent.$(".confirmIcoOkBtn").each(function(i,e){
			// 	 this.focus();
			// 	 this.onclick = function() {
			// 		 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// 		 if(obj.callBackFun != null && obj.callBackFun != "" && obj.callBackFun != undefined){
			// 			 window[obj.callBackFun](obj.callBackFunPara);
			// 		 }
			//
			// 	 }
			//  });
			
			// top.$("#confirmIcoCancelBtn0").click(function(){
			// 	closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// 	if(obj.callBackClFun != null && obj.callBackClFun != "" && obj.callBackClFun != undefined){
			// 		window[obj.callBackClFun](obj.clFunPara);
			// 	}
			// })
		 	// parent.$("#confirmIcoCancelBtn0").click(function(){
			// 	 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// 	 if(obj.callBackClFun != null && obj.callBackClFun != "" && obj.callBackClFun != undefined){
			// 		 window[obj.callBackClFun](obj.clFunPara);
			// 	 }
			//  })
			
			/*top.$("#closeTop").click(function(){
				closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			})*/

			 // top.$("#"+tempPopupDivId).find(".dialog-close").each(function(){
				//  $(this).on("click",function(){
				// 	 closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
				//  })
			 // })
			 // top.$("#"+tempPopupDivId).keyup(function (event) {
				//  // 获取键值
				//  var keyEvent = event || window.event;
				//  var key = keyEvent.keyCode;
				//  //获得当前对象
				//  var input_blur = $(this);
				//  switch (key) {
				// 	 case 27://按下esc键，取消
				// 		 closePopIcoFp(""+tempPopupDivId+"");
				// 		 break;
				//  }
			 // });
			 //
			 // //详情绑定click
			 // top.$(".dialog-more").one("click",function(){
				//  top.$(".mc-dialog").css({"width":"600px","height":"400px"});
				//  top.$(".dialog-content").css("max-width","380px");
				//  top.$(".ico-confirm").css("vertical-align","top");
				//  top.$(".dialog .dialog-txt").html(originStr);
				//  //mc-dialog
				//  var _top = parseInt(top.$(".mc-dialog").css("top"));
				//  var _left = parseInt(top.$(".mc-dialog").css("left"));
				//  top.$(".mc-dialog").css("top",_top-100+"px" );
				//  top.$(".mc-dialog").css("left",_left-150+"px" );
				//  //隐藏详情
				//  $(this).hide();
			 // })
			 //
			 // //滚动条
			 // top.$(".mc-dialog .dialog-content").mCustomScrollbar({
				// 	 axis:"y",
				// 	 snapAmount:80,
				// 	 theme:"minimal-dark",
				// 	 autoExpandScrollbar:true,//鼠标移到滚动条的位置，滚动条的宽度变为原来的2倍
				//  }
			 // );
			 //
			 // //
			 // top.$(".dialog-txt").on("click",function(){
				//  top.$("#"+tempPopupDivId)
			 // })
		 	// parent.$("#"+tempPopupDivId).find(".dialog-close").each(function(){
			// 		$(this).on("click",function(){
			// 			closePopIcoFp(tempPopupDivId,obj.thisObj,obj.isFocus);
			// 		})
			// })
		 	// parent.$("#"+tempPopupDivId).keyup(function (event) {
	        //     // 获取键值
			// 	var keyEvent = event || window.event;
			// 	var key = keyEvent.keyCode;
	        //     //获得当前对象
			// 	var input_blur = $(this);
			// 	switch (key) {
			// 	  case 27://按下esc键，取消
			// 		  closePopIcoFp(""+tempPopupDivId+"");
			// 		break;
			// 	}
			// });
			//
			// //详情绑定click
			//  parent.$(".dialog-more").one("click",function(){
			// 	 parent.$(".mc-dialog").css({"width":"600px","height":"400px"});
			// 	 parent.$(".dialog-content").css("max-width","380px");
			// 	 parent.$(".ico-confirm").css("vertical-align","top");
			// 	 parent.$(".dialog .dialog-txt").html(originStr);
	        // 	//mc-dialog
	        // 	var _top = parseInt(parent.$(".mc-dialog").css("top"));
	        // 	var _left = parseInt(parent.$(".mc-dialog").css("left"));
			// 	 parent.$(".mc-dialog").css("top",_top-100+"px" );
			// 	 parent.$(".mc-dialog").css("left",_left-150+"px" );
	        // 	//隐藏详情
	        // 	$(this).hide();
	        // })
	        //
	        // //滚动条
		 	// parent.$(".mc-dialog .dialog-content").mCustomScrollbar({
			// 	    axis:"y",
			// 		snapAmount:80,
			// 		theme:"minimal-dark",
			// 		autoExpandScrollbar:true,//鼠标移到滚动条的位置，滚动条的宽度变为原来的2倍
			// 	}
			// );
			//
			// //
			//  parent.$(".dialog-txt").on("click",function(){
			// 	 parent.$("#"+tempPopupDivId)
			// })
					
	}

	/**
	 * MC版本：v1.0.12 （初始）
	 * 
	 * 弹出提示信息，入参：要显示的字符串 */
	this.alert = function (msg,backFun,paramObj) {
		if (null == msg || "" == msg) {
			msg = "\u63D0\u793A\u4FE1\u606F info ";//提示信息
		}
		
		var divStr = "<div class=\"dialog dialog-s2\" id=\"alertId0\" style=\"z-index:1101;display:block;top:33%;left:50%\">\n"
						+"<b class=\"top\"></b>\n"
						+"<b class=\"bottom\"></b>\n"
						+"<div class=\"dialog-in\">\n"
						+"<div class=\"text\">"+msg+"</div>\n"
						+"<div class=\"btn-box\">"
						+"<button class=\"btn-add\" style=\"margin-right: 1px;\" id=\"alertOkBtn0\">"+_GLO_VALIDATE_OK+"</button>"//确定
                		+"</div>"
						+"</div>"
						+"</div>";
						//+"<div class=\"dialog-mask\" id=\"alertMaskId0\" style=\"display:block;\"></div>";
		
		if($(".dialog-mask").length == 0){
			divStr += "<div class=\"dialog-mask\" id=\"shadow0\" style=\"z-index:1100;\"></div>";
		}		
		
		var tmpDiv = topDocument.createElement("div");
			tmpDiv.innerHTML = divStr;
		var body = topDocument.getElementsByTagName("body")[0];
			body.appendChild(tmpDiv);
			// top.$(".dialog-mask#shadow0").show();
			// top.$("#alertId0").draggable();
			$(".dialog-mask#shadow0").show();
			$("#alertId0").draggable();
			
			var alertId0 = topDocument.getElementById("alertId0");
			var alertOkBtn0 = topDocument.getElementById("alertOkBtn0");
			//var alertMaskId0 = topDocument.getElementById("alertMaskId0"); 
			alertOkBtn0.focus();//默认选中确定按钮
			alertOkBtn0.onclick = function () {
				//confirmId0.style.display = "none";
				//maskId0.style.display = "none";
				if(null!=backFun && backFun != ""){
					backFun(paramObj);
				}
				$(alertId0).remove();
				// top.$(".dialog-mask#shadow0").hide();
				// top.$(".dialog-mask#shadow0").remove();
				$(".dialog-mask#shadow0").hide();
				$(".dialog-mask#shadow0").remove();
				//top.$(".dialog-close").click();
				//$(alertMaskId0).remove();
			};
			
			$("#alertOkBtn0").keyup(function (event) {
	            // 获取键值
				var keyEvent = event || window.event;
				var key = keyEvent.keyCode;
	            //获得当前对象
				var input_blur = $(this);
				switch (key) {
				  case 27://按下esc键，取消
						$(alertId0).remove();
						// top.$(".dialog-mask#shadow0").hide();
						// top.$(".dialog-mask#shadow0").remove();
						  $(".dialog-mask#shadow0").hide();
						  $(".dialog-mask#shadow0").remove();
						//top.$(".dialog-close").click();
					if(null!=backFun){
						backFun(paramObj);
					}
					break;
				}
			});			
	};	
	
	
	/**
	 * MC版本：v1.0.12 （初始）
	 * 
	 * 列表过长字段弹窗显示更多 */
	this.popRemark = function(callBackFun, msg,paramObj,title){
		// var temp = top.document;
		var temp = document;
		var width = 400;
		var height = 200;
		var iTop=($(temp).height()-height)/6;
		var iLeft=($(temp).width()-width)/2;
		
		var divStr = "<div class=\"dialog dialog-s1\" id=\"confirmId0\" style=\"z-index:"+(zcount+1)+";display:block;margin-left:0px;left:"+iLeft+"px;top:"+iTop+"px;\" >"
					+"   <div class=\"dialog-hd\">";
					if(title != null && title != "" && title != undefined){
						divStr += "		            <h3 class=\"tit\">"+title+"</h3>";
					}
					divStr +="		        </div>"
					+"		        <a class=\"dialog-close\" href=\"javascript:void(0);\" onclick=\"closePopIcoFp('confirmId0');\"></a>"
					+"		        <div class=\"dialog-bd\" style=\"width:"+width+"px;height:"+height+"px;\">"
					//+	msg
					+"<div style=\"padding:15px 10px 15px 10px;height:100%;\">"
					+"<textarea style=\"height:80%;\" readonly class=\"readonly\">"+msg+"</textarea>\n"
					+"</div>"
					+"		        </div>"
					+"		    </div>";
		

			divStr += "<div class=\"dialog-mask\" id=\"shadowConfirmId0\" style=\"z-index:"+zcount+";\"></div>";

		
		var tmpDiv = topDocument.createElement("div");
			tmpDiv.innerHTML = divStr;
		var body = topDocument.getElementsByTagName("body")[0];
			body.appendChild(tmpDiv);
			// top.$(".dialog-mask#shadowConfirmId0").show();
			// top.$("#confirmId0").draggable();
			$(".dialog-mask#shadowConfirmId0").show();
			$("#confirmId0").draggable();
						
	};
	
	/**
	 * MC版本：v1.0.12 （初始）
	 * 
	 * 替换所有的回车换行 */
	this.transferString = function (content)    
	{
	    var string = content;    
	    try{
	    	if(string != "" && string != null){
		        string = string.replace(/\r\n/g,"<br>")    
		        string = string.replace(/\n/g,"<br>");   	    		
	    	}
	    }catch(e){
	        //alert(e.message);
	    }
	    return string;    
	}

	/**
	 * MC版本：v2.1.0
	 * 
	 *  获取当前组织权限 */
	this.getCurrentAuth = function(){
		var _getAuth = _currentAuth;//此变量定义在两个pub_head页面中
		return _getAuth;
	}
	
	/**
	 * MC版本：v2.1.0
	 * 
	 * 字符串过滤掉前后空格 by tangws */ 
	this.trimSpace = function (str){
        return (str||"").replace(/^(\s|\u00A0)+|(\s|\u00A0)+$/g,"");
    }
	
	/**
	 * MC版本：v2.1.0
	 * 
	 * 字符串截取  by tangws */
    this.returnStr = function (str,len){
    	var num = 0;
    	var patt = /[\u4e00-\u9fa5]/i;
    	var s = this.trimSpace(str);
    	originStr = s; //去空格后的原始值并且保存一份到全局
    	for(var i=0; i<s.length; i++){
    		var signStr = s.charAt(i);
    		if( patt.test(signStr) ){
    			num+=2;
    		}else {
    			num+=1;
    		}
    		if(Math.floor(num/2) > len){
    			return str.substr(0,i);
    		}
    	}
    }
    
    /**
     * MC版本：v2.2.0
     * 
     * 调试按钮处理
     * create by hzp 2019.4.9
     * param:className(类全名称)
     * param:codeId(类Id)
     * param:tableName(关联表id)
     * param:tableName(关联表id)
     */
    this.debugPageDetail=function(classNameValue,codeId,codeType){
    	localStorage.codeType=codeType;
    	var classNameclassLength=classNameValue.lastIndexOf(".");//获取类全名长度
    	var packageName=classNameValue.substring(0,classNameclassLength);//包名称
    	var className=classNameValue.substring(classNameclassLength+1,classNameValue.length);//类名
    	localStorage.packageName=packageName;//包名存储本地
    	localStorage.className=className;//类名存储本地
    	localStorage.currentClassName=classNameValue;//类全面存储
    	localStorage.codeId=codeId;//获取codeId
    	$.ajax({
    	    		type : "POST",
    	    		dataType : "text",
    	    		async:false, 
    	    		url : "sys/pageDebugAction_checkOpen.ms",
    	    		data:{
						"paraMap.codeType":codeType,
						"paraMap.callClassName":classNameValue
					},
    	    		success : function(data) {
    	    			data=JSON.parse(data);
    	    			if(data.ajaxMap!=null&&data.ajaxMap.result=="true"){
    	    				window.open("sys/pageDebugAction_pageDebug.ms");
    	    			}else{
    	    				if(data.ajaxMap.message=="otherOpen"){
    	    					utilsFp.alert("其他用户调试中");	
    	    				}else{
    	    					utilsFp.alert("断点界面已打开，请切换断点界面");	
    	    				}
    	    			}
    	    				
    	    				
    	    		},
    	    		error : function(msg) {
    	    			alert();
    	    		}
    	    	});
    }
    
    /**
     * MC版本：v2.2.0
     * 
     * iframe控制弹窗的帮助信息是否显示
     * params: {ifShow: true/false, url:"xxx"}
     */
    this.setHelp = function(obj){
    	//获取弹窗的id
    	var iframeId = window.frameElement.id;
    	var popId = iframeId+'pop';
    	var helpDom;
    	
    	if(obj.ifShow && popId){
    		// helpDom = top.$("#"+popId).find(".dialog-help")[0];
			helpDom = $("#"+popId).find(".dialog-help")[0];
    		$(helpDom).css("display","block");
    	}
    	
    	//给帮助设置方法
    	if(obj.url){
    		$(helpDom).on('click',function(){
        		window.open(obj.url);
        	})
    	}
    }
    
    /**
     * MC版本：v3.0.1
     * 
     * 消息功能
    */
 	this.showHelpMsgMc = function(obj){
      
	  var scrollTop = $(document).scrollTop();
	  //top
	  var _top = $(obj._this).offset().top-scrollTop;
	  //left
	  var _left = $(obj._this).offset().left;
	  //bottom
	  //var _bottom = $(obj._this).parents("body").height() - _top - 15; //15修正bottom的值
	  var _bottom = $(window).height() - _top - 15; //15修正bottom的值
	  //right
	  var _right = $(obj._this).parents("body").width() - _left;
	  
	  //position
	  var positionObj = {
	    left: _left,
	    right: _right,
	    top: _top,
	    bottom: _bottom,
	    scrollTop: scrollTop
	  }
	  //console.log("_left"+_left,"_right"+_right,"_top"+_top,"_bottom"+_bottom);
	  //console.log(utilsFp.getContextPath());
	  //请求数据
	  $.ajax({
	      url:utilsFp.getContextPath() +'/sys/BussModelAction_ajaxuihelpinfo.ms',
		  data: {UI_COMP:obj.id},
		  dataType:'json',
		  success: function(data){
			  if(data.ajaxMap){
				  
			      if(data.ajaxMap.status == '00'){
			          //判断该对象中是否有该属性
					  if(helpMsgObj.hasOwnProperty(obj.id)){
						   if( $('div').hasClass('helpMsg') ){
							   utilsFp.removeHelpMsgDom();
					       }
						   utilsFp.showHelpMsgDom(helpMsgObj[obj.id],positionObj,obj._this);
					  }
					  else {
					       //消息存储进helpMsgObj
					       helpMsgObj[obj.id] = data.ajaxMap['help_info'];
					       if( $('div').hasClass('helpMsg') ){
					    	   utilsFp.removeHelpMsgDom();
					       }
					       utilsFp.showHelpMsgDom(data.ajaxMap['help_info'],positionObj,obj._this);
					  }
				  }
				  if(data.ajaxMap.status == '03' || data.ajaxMap.status == '04' || data.ajaxMap.status == '05') {
				      //消息有误
				      utilsFp.confirmIcon(1,"","","","未配置帮助信息",0,"300","");
				  }
			  }
			  else {
				//消息有误
			      utilsFp.confirmIcon(1,"","","", "请求消息失败",0,"300","");
			  }
		  },
		  error: function(){
		      //消息有误
		      utilsFp.confirmIcon(1,"","","", "请求消息失败",0,"300","");
		  }
	  });
      
    }
 	
    /**
     * MC版本：v3.0.1
     * 
     * 消息功能 N2扩展页面手动配置帮助 调用解析
	*/
	this.showHelpMsg = function(obj){
	
		var scrollTop = $(document).scrollTop();
		//top
		var _top = $(obj._this).offset().top-scrollTop;
		//left
		var _left = $(obj._this).offset().left;
		//bottom
		//var _bottom = $(obj._this).parents("body").height() - _top - 15; //15修正bottom的值
		var _bottom = $(window).height() - _top - 15; //15修正bottom的值
		//right
		var _right = $(obj._this).parents("body").width() - _left;
		
		//position
		var positionObj = {
			left: _left,
			right: _right,
			top: _top,
			bottom: _bottom,
			scrollTop: scrollTop
		}
		//console.log("_left"+_left,"_right"+_right,"_top"+_top,"_bottom"+_bottom);
		//请求数据
		$.ajax({
		 url:utilsFp.getContextPath() +'/sys/BussModelAction_ajaxuihelpinfo.ms',
		 data: {UI_COMP_TYPE:obj.ui_comp_type,FORM_COL_ID:obj.form_col_id},
		 dataType:'json',
		 success: function(data){
			  if(data.ajaxMap){
				  
			      if(data.ajaxMap.status == '00'){
			          //判断该对象中是否有该属性
					  if(helpMsgObj.hasOwnProperty(obj.form_col_id)){
						   if( $('div').hasClass('helpMsg') ){
							   utilsFp.removeHelpMsgDom();
					       }
						   utilsFp.showHelpMsgDom(helpMsgObj[obj.form_col_id],positionObj,obj._this);
					  }
					  else {
					       //消息存储进helpMsgObj
					       helpMsgObj[obj.form_col_id] = data.ajaxMap['help_info'];
					       if( $('div').hasClass('helpMsg') ){
					    	   utilsFp.removeHelpMsgDom();
					       }
					       utilsFp.showHelpMsgDom(data.ajaxMap['help_info'],positionObj,obj._this);
					  }
				  }
				  if(data.ajaxMap.status == '03' || data.ajaxMap.status == '04' || data.ajaxMap.status == '05') {
				      //消息有误
				      utilsFp.confirmIcon(1,"","","","未配置帮助信息",0,"300","");
				  }
			  }
			  else {
				//消息有误
			      utilsFp.confirmIcon(1,"","","", "请求消息失败",0,"300","");
			  }
		 },
		 error: function(){
		     //消息有误
		     utilsFp.confirmIcon(1,"","","", "请求消息失败",0,"300","");
		 }
		});
	
	}
	
	/**
	 * MC版本：v3.0.1
	 * 显示帮助消息
	 *  */
 	this.showHelpMsgDom = function(msg,pos,obj){
 		//console.log(pos);
        $("body").append("<div class='helpMsg'><span class='helpArrow'></span><div class='helpMsgCon'>"+msg+"</div></div>");
        var msgHeight = $(".helpMsg").innerHeight();
        
        //判断是否显示在上方 10是边距要留10px
        if(msgHeight < pos.bottom-10){
            //显示在下面
            if( pos.left < 135 ){
                 $(".helpMsg").css("left","5px").css("top",pos.top+pos.scrollTop+20+"px");
                 $(".helpArrow").css("left",pos.left-5+"px").css("top","-6px");
               
            }
            else{
                if( pos.right > (272 - 20) ){
                    //消息还是正常向右边显示
                    $(".helpMsg").css("left",pos.left-20+"px").css("top",pos.top+pos.scrollTop+20+"px");
                    $(".helpArrow").css("left","20px").css("top","-6px");
                }
                else {
                    //消息要往左边显示
                    $(".helpMsg").css("right","5px").css("top",pos.top+pos.scrollTop+20+"px");
                    $(".helpArrow").css("right",pos.right-5-12+"px").css("top","-6px");
                  
                }
                
            }
        }
        else if( msgHeight < pos.top-10 ){
            //显示在上面    
            if( pos.left < 135 ){
                $(".helpMsg").css("left","5px").css("bottom",pos.bottom-pos.scrollTop+20+"px"); //debugger
                $(".helpArrow").css("transform","rotateZ(180deg)").css("top",msgHeight+"px").css("left",pos.left-5+"px");
            }
            else {
                if( pos.right > (272 - 20) ){
                    $(".helpMsg").css("left",pos.left-20+"px").css("bottom",pos.bottom-pos.scrollTop+20+"px");
                    $(".helpArrow").css("transform","rotateZ(180deg)").css("top",msgHeight+"px").css("left","20px");
                }
                else {
                    $(".helpMsg").css("right","5px").css("bottom",pos.bottom-pos.scrollTop+20+"px");
                    $(".helpArrow").css("transform","rotateZ(180deg)").css("top",msgHeight+"px").css("right",pos.right-5-12+"px");
                }
                
            }
        }
        else {
            //出现滚动条
            if( pos.top < pos.bottom ){
                //显示在下面
                if( pos.left < 135 ){
	                $(".helpMsg").css("left","5px").css("top",pos.top+pos.scrollTop+20+"px");
	                $(".helpMsg").css("height",$(window).height()-pos.top-25+'px');
	                $(".helpMsg .helpMsgCon").css("overflow-y","auto");
	                $(".helpArrow").css("left",pos.left-5+"px").css("top","-6px");
                }
                else {
	                if( pos.right > (272 - 20) ){
	                   $(".helpMsg").css("left",pos.left-20+"px").css("top",pos.top+pos.scrollTop+20+"px");
	                   $(".helpMsg").css("height",$(window).height()-pos.top-25+'px');
	                   $(".helpMsg .helpMsgCon").css("overflow-y","auto");
	                   //$(".helpArrow").css("left",pos.left-10+"px").css("top","-6px");
	                   $(".helpArrow").css("left","20px").css("top","-6px");
	                }
	                else {
	                   $(".helpMsg").css("right","5px").css("top",pos.top+pos.scrollTop+20+"px");
	                   $(".helpMsg").css("height",$(window).height()-pos.top-25+'px');
	                   $(".helpMsg .helpMsgCon").css("overflow-y","auto");
	                   //$(".helpArrow").css("left",pos.left-10+"px").css("top","-6px");
	                   $(".helpArrow").css("right",pos.right-5-12+"px").css("top","-6px");
	                }
                
                }   
            }
            else {
                //显示在上面
                if( pos.left < 135 ){
                    $(".helpMsg").css("left","5px").css("bottom",pos.bottom-pos.scrollTop+20+"px").css("height",pos.top-10+"px");
                    $(".helpMsg .helpMsgCon").css("overflow-y","auto");
                    $(".helpArrow").css("transform","rotateZ(180deg)").css("top",pos.top-10+"px").css("left",pos.left-5+"px");
                }
                else {
                    if( pos.right > (272 - 20) ){
                        $(".helpMsg").css("left",pos.left-20+"px").css("bottom",pos.bottom-pos.scrollTop+20+"px").css("height",pos.top-10+"px");;
                        $(".helpMsg .helpMsgCon").css("overflow-y","auto");
                        $(".helpArrow").css("transform","rotateZ(180deg)").css("top",pos.top-10+"px").css("left","20px");
                    }
                    else {
                        $(".helpMsg").css("right","5px").css("bottom",pos.bottom-pos.scrollTop+20+"px").css("height",pos.top-10+"px");;
                        $(".helpMsg .helpMsgCon").css("overflow-y","auto");
                        $(".helpArrow").css("transform","rotateZ(180deg)").css("top",pos.top-10+"px").css("right",pos.right-5-12+"px");
                    }
                
                }
            }
            
            
        }
        
        $(obj).addClass("active");
        
        //去除冒泡
        $(".helpMsg").on("mousedown",function(){
          return false;
        })
        
        //绑定body
        $("body").on("mousedown",function(){
        	utilsFp.removeHelpMsgDom();
        })
        
        //解决如果有表格的情况下拖动表格里的滚动条让帮助提示信息消失
        try{
        	if($(obj).parents(".datagrid-header-inner").length > 0){
        		$(obj).parents(".datagrid-header-inner").on("scroll",function(){
        			utilsFp.removeHelpMsgDom();
        		})
        	}
        }
        catch(err){
        	console.log(err);
        }
        
        
    }
 	
 	/**
 	 * MC版本：v3.0.1
 	 * 
 	 * 移除提示窗 */
 	this.removeHelpMsgDom = function (){
      $(".helpMsg").remove();
      $(".msgQes").removeClass("active");
    }
 	
 	/**
 	 * MC版本：v3.0.1
 	 * MC版本：v3.1.0 (修改)
 	 * 
 	 * 选中行数量 */
 	this.getCheckedCount = function(formId){
 		var selCount = 0;
		$("#tbody_"+formId).find("tr").each(function(seq) {
			if($(this).find(":checkbox._selectdata").prop("checked")){
				selCount++;
			}
		});
		return selCount;
 	}
 	
 	/**
 	 * MC版本：v3.0.1
 	 * MC版本：v3.1.0 (修改)
 	 * 
 	 * 选中行记录集 */
 	this.getCheckedTrs = function(formId){
 		var _selectedEditTrs=[];
		var index=0;
		$("#tbody_"+formId).find("tr").each(function(seq) {
			if($(this).find(":checkbox._selectdata").prop("checked")){
				_selectedEditTrs[index++] = $(this);
			}
		});
		return _selectedEditTrs;
   }
 	
 	/**
 	 * MC版本：v3.0.1
 	 * 
 	 * 加一个页面上所有控件加载完成的回调事件(2.2) */
    this.addKjPromiseListener = function(obj,callBackFun){
 	   //控件异步加载监听
 	   var type=obj.type;//all:监听所有控件异步加载完成     other:监听kj_name所指定控件的异步加载完成
 	   var kj_names=obj.kj_name.toUpperCase();
        //console.log('type->'+type);
               
        if(type=='all'){
     	 //all 监听所有控件异步加载完成  
     	 //获取当前页面所有的控件名称
     	 $('.kj_name_class').each(function(){
     		 var kj_name_value=$(this).attr('kj_name_value');
     		 if(kj_names==''){
     			 kj_names=kj_name_value;
     		 }else{
     			 kj_names=kj_names+","+kj_name_value;
     		 }
     		 
     	  })
     	 kj_names=kj_names.toUpperCase();
     	   
        }
        
        if(type=='other'){
     	 //other 监听kj_name所指定控件的异步加载完成           

        }
        
        //console.log('kj_names->'+kj_names);
        //console.log(_GLO_SELECT_PROMISE);//mc已经完成了所有下拉框控件异步加载的监听注入 并且存放在该变量
        
        if(kj_names!=null && kj_names!=''){
     	   var select_promise_arr= kj_names.split(",");
     	   
     	   for(var i=0;i<select_promise_arr.length;i++){
     		   var kj_name=select_promise_arr[i];
     		   
     	       kj_name='SELECT_PROMISE_'+kj_name;//SELECT_PROMISE_ + 字段名称
     	       var select_promise=_GLO_SELECT_PROMISE[kj_name];//取得控件监听对象
     	       //console.log('控件名称是'+kj_name+'的promise对象->'+select_promise);
     	       
     	       if(select_promise!=null){
     	    	   select_promise_arr[i]=select_promise;
     	       }else{
     	    	   //console.log('error-01:找不到控件名称是'+kj_name+'的监听...');
     	    	   return "error-01";//obj.kj_name找不到该控件
     	    	   
     	       }
     		   
     	   }
     	   
        }

        if(select_promise_arr!=null && select_promise_arr.length>0){
     	   //Promise.all([select_promise]).then(function(resolve, reject){//通过控件字段名称数组方式注入要监听的控件
     	   Promise.all(select_promise_arr).then(function(resolve, reject){//通过控件字段名称数组方式注入要监听的控件
                //console.log('在这里下拉框控件'+kj_names+'已经完成了异步加载...');
               // console.log('resolve->'+resolve);
                
                callBackFun();//执行监听控件异步加载完成以后的函数
                //console.log('成功执行了监听控件异步加载完成以后的函数...');
                     
             })
                
        }
               
    }
    
    /**
     * MC版本：v3.1.0
     * 
     * 动态设置列表固定列（已有固定列的表格才能使用该功能，没有固定列的表格使用无效）
     * fixedColList：冻结的列信息，对象格式为{name:字段名称,sort:排序}
     * formId：页面表单id
     */
    this.mcSetFixedCol = function(fixedColList,formId){
    	var listType='ajax';
        if($('#datagrid-htable'+formId).length>0){
			listType='ajax';
		}else if($('#datagrid-htable-kz').length>0){
			listType='kz';
		}else if($('#datagrid-htable').length>0){
			listType='syn';
		}
    	if(!$("#left-datagrid-view"+(listType=='ajax'?'-ajax'+formId:(listType=='kz'?'-kz':''))) || $("#left-datagrid-view"+(listType=='ajax'?'-ajax'+formId:(listType=='kz'?'-kz':''))).length==0){
    		return;
    	}
        var matchReg =/.*width\s*:\s*(\d*\.?\d*)px/;
        var widthDisplay =/.*display\s*:\s*(\d+)e/;
        var allTdWidth = 0;
        var colNum = 0;
        var tdNoWidthNum = 0;
        var tdNoWidth = false;
    	for(var i=0;i<fixedColList.length;i++){
            var thead = $("#datagrid-htable"+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).find('tr.datagrid-header-row>td');
            var tbody = $("#datagrid-btable"+(listType=='ajax'?'-ajax'+formId:(listType=='kz'?'-kz':''))).find('tr');
            var leftThead = $("#left-datagrid-htable"+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).find('tr.datagrid-header-row>td');
            var leftTbody = $("#left-datagrid-btable"+(listType=='ajax'?'-ajax'+formId:(listType=='kz'?'-kz':''))).find('tr');
    		var td = getElementByName('noprintset_'+fixedColList[i].name,thead);
    		if(td){
              var styleTd = $(td).attr("style");
              if(styleTd && styleTd.indexOf("display")>-1&&styleTd.match(widthDisplay)!=null&&(styleTd.match(widthDisplay)[1])=="non"){
                  break;
              }
              if(styleTd && styleTd.indexOf("width")>-1){
                  allTdWidth+=parseFloat(styleTd.match(matchReg)[1]);
                  colNum++;
              }
              if(typeof(styleTd) == "undefined" || styleTd.indexOf("width")<0){
                  tdNoWidth = true;
              }
    			var index = fixedColList[i].sort;
    			if(index<0){
    				index = 0;
    			}
    			var index = index+2;
    			if(index>leftThead.length-1){
        			leftThead[leftThead.length-1].after(td);
    			}else{
        			leftThead[index].before(td);
    			}
    			
    			for(var j=0;j<tbody.length;j++){
    				var td = getElementByName('noprintset_'+fixedColList[i].name,$(tbody[j]).find('td'));
    				if(td){
    					if(index>leftThead.length-1){
        					$($(leftTbody[j]).find('td')[leftThead.length-1]).after(td);
    	    			}else{
        					$($(leftTbody[j]).find('td')[index]).before(td);
    	    			}
    				}
    			}
    		}
    	}
    
    	 //左侧表格宽度更新
        var leftTableWidth = $('#leftTable'+(listType=='ajax'?'-ajax'+formId:(listType=='kz'?'-kz':''))).width()+allTdWidth;
        $('#leftTable'+(listType=='ajax'?'-ajax'+formId:(listType=='kz'?'-kz':''))).width(leftTableWidth);

        //右侧表格宽度更新
        $('#contentTable'+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).css('width','calc(100% - '+(leftTableWidth+2)+'px)');
         var leftHeaderWidth = $("#left-datagrid-htable"+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).length>0?$("#left-datagrid-htable"+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).width():0;
         $(".dlist .datagrid-header").not(".left-datagrid-header-ajax,.left-datagrid-header,.left-datagrid-header-kz").width($(window).width() - 4 -leftHeaderWidth);
         $(".dlist .datagrid-body").not(".left-datagrid-body-ajax,.left-datagrid-body,.left-datagrid-body-kz").width($(window).width() - 4 -leftHeaderWidth);

         //滚动条更新
        var mc=$('#contentTable'+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).find('.mCSB_container');
        if(allTdWidth<0){
        	 mc.width(mc.children().outerWidth()+(allTdWidth));
        }else{
        	 mc.width(mc.width()-allTdWidth-4);
        }
        $('#contentTable'+(listType=='ajax'?formId:(listType=='kz'?'-kz':''))).find('mCustomScrollbar').mCustomScrollbar('update');
        
        //对表头拖拉改变列宽重新监听
        if(listType=='ajax'){
			_addDragTableEvent(formId,'ajax');
		}else if(listType=='kz'){
			_addDragTableEvent(formId,'kz');
		}else if(listType=='syn'){
			_addDragTableEvent(formId,'syn');
		}
        
        //通过字段名称获取对应td元素
    	function getElementByName(name,list){
    		if(name == undefined || name == null){
    			return null;
    		}
    		for(var i=0;i<list.length;i++){
    			if(name == $(list[i]).attr('name')){
    				return list[i];
    			}
    		}
    		return null;
    	}
    }

}

var utilsFp = new UtilsFp();

/**
 * MC版本：v3.0.1
 * 
 * 取平台参数 */
function getMemoryMcPara(pname)
{
  var mcPara;
  $.ajax({
			type: "POST",
		    dataType: "json",
		    async:false,		    
		    url: utilsFp.getContextPath() +"/sys/getMemoryMcPara",
		    data: {
		    	
		    	'pname' : pname
		    },
			success: function(data){
			 mcPara= data.ajaxMap.mcPara;
			},
			error: function(msg){
					
				if(msg.readyState!=0){
 					util.closeLoading();
					utilsFp.confirmIcon(3,"","","", "error:"+msg,0,"","");
				}
			  }
			  });	
      return mcPara;
    }
    
 /**
  * MC版本：v3.0.1
  * 
  * 取平台参数VAL */
  function getMemoryMcParaVal(pname)
  {
    var mcPara =getMemoryMcPara(pname);
    if(mcPara!=null) {
      return mcPara.PVALUE;
    }
    return null;
  }
  
  /**
   * MC版本：v3.1.0
   * 
   * 获取div的高度=height+margin+padding */
 function  getHeight(className)
 {
	 if(className){
		 var divHeigth;
		 var divHeigth= $("."+className).outerHeight(true);
		 return divHeigth;
	 }
	 else {
		//获取 top.getHeight
		 return $(window).height();
	 }
 }
 
 /**
  * 当MC被别的系统嵌入的时候 top的获取
  */
 function mcGetTop(){
	try{
		// if(top.EXTSYS_INCLUDE_MC == 'EXTSYS_INCLUDE_MC'){
	 	// 	if(top.document.getElementById("mcIncludeByIframe").contentWindow){
	 	// 		return top.document.getElementById("mcIncludeByIframe").contentWindow;
	 	// 	}
	 	// }
		if(EXTSYS_INCLUDE_MC == 'EXTSYS_INCLUDE_MC'){
			if(document.getElementById("mcIncludeByIframe").contentWindow){
				return document.getElementById("mcIncludeByIframe").contentWindow;
			}
		}
	 	else {
	 		//没有被嵌套 mainFrame.jsp
	 		return top;
	 	}
	}
	catch(err){
		return top;
	}
 }
 
/**
 * 获取当前tab中打开的iframe 中的弹层 zIndex
 */
function getIframePopZIndex(showPosition){
	//判断top是否有 top.popConfig 没有的话top创建一个 适配window.open场景
	// if( !top.popConfig ){
	// 	top.popConfig={
	// 		"mainFrame":{"zIndex":10000,"popIframe":[]}
	// 	};
	// }
	//
	// if(showPosition == "main-top" || showPosition == "tab-top"){
	// 	//return ++top.popConfig["mainFrame"]["zIndex"];
	// 	return ++top.zcount; //统一走 showPopWinFp()的层级
	// }
	//
	// if(showPosition == "tab-in") {
	// 	var cur_iframe_name = getCurTabIfameName();
	// 	for(var key in top.popConfig){
	// 		if(cur_iframe_name == key){
	// 			return ++top.popConfig[cur_iframe_name]["zIndex"];
	// 		}
	// 	}
	// }

	if( !popConfig ){
		popConfig={
			"mainFrame":{"zIndex":10000,"popIframe":[]}
		};
	}

	if(showPosition == "main-top" || showPosition == "tab-top"){
		//return ++top.popConfig["mainFrame"]["zIndex"];
		return ++zcount; //统一走 showPopWinFp()的层级
	}

	if(showPosition == "tab-in") {
		var cur_iframe_name = getCurTabIfameName();
		for(var key in popConfig){
			if(cur_iframe_name == key){
				return ++popConfig[cur_iframe_name]["zIndex"];
			}
		}
	}
}

/**
 * checkbox切换时改变样式
 * @param el
 */
function mcToogleCheckboxClass(el){
	if(el && el.parentElement && el.parentElement.classList.contains('table-checkbox-input-wrapper')){
		if(el.checked){
			$(el.parentElement).addClass('table-checkbox-input-wrapper-checked');
		}else{
			$(el.parentElement).removeClass('table-checkbox-input-wrapper-checked');
		};
	};
}
/**
 * 全选checkbox切换时批量改变表格内容中的checkbox样式
 * @param el
 */
function mcToogleCheckboxClassBatch(filter,type){
	if(filter && filter.length>0){
		if(type && type == 'add'){
			$(filter).parents(".table-checkbox-input-wrapper").addClass('table-checkbox-input-wrapper-checked');
		}else if(type && type == 'remove'){
			$(filter).parents(".table-checkbox-input-wrapper").removeClass('table-checkbox-input-wrapper-checked');
		};
	};
}
/**
 * 表格行选中或取消时改变表行样式
 * @param
 */
function mcToogleTrClass(filter,type){
	console.log('mcToogleTrClass')
	if(filter && filter.length>0){
		if(type && type == 'add'){
			$(filter).addClass('tr-selected');
		}else if(type && type == 'remove'){
			$(filter).removeClass('tr-selected');
		};
	};
}

/**
* ***********************END************************
* **************************************************
*/