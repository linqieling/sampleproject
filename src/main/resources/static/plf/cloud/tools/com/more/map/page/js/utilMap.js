var mcMap;
var map_code;
var opts = {
			width : 200,     // 信息窗口宽度
			height: 80,     // 信息窗口高度
			title : "信息窗口" , // 信息窗口标题
			enableMessage:true//设置允许信息窗发送短息
		};
function UtilMap(){
	loadProperties();
	this.initMapKey=function (mapKey){
		document.write("<script type='text/javascript' src='http://api.map.baidu.com/api?v=2.0&ak="+map_code+"'></script>");
		document.write("<script type='text/javascript' src='http://api.map.baidu.com/library/CurveLine/1.5/src/CurveLine.min.js'></script>");
	}
	/**
	*地图轨迹加载
	*/
	this.trajectory=function (setting,showData){
		clickMethod=setting.onclick;
		var container=setting.divContainer;
		mcMap=new BMap.Map(container);
		mcMap.centerAndZoom(new BMap.Point(118.454,32.955),6);
		mcMap.enableScrollWheelZoom();
		var pointMapArray=new Array();
		for(var i=0;i<showData.length;i++){
			var pointMap=new BMap.Point(showData[i].lng,showData[i].lat);
			pointMapArray.push(pointMap);
			var marker = new BMap.Marker(pointMap);  // 创建标注
			mcMap.addOverlay(marker);               // 将标注添加到地图中
			addClickHandler(showData[i],marker);
		}
		var curve = new BMapLib.CurveLine(pointMapArray, {strokeColor:"blue", strokeWeight:3, strokeOpacity:0.5}); //创建弧线对象
		mcMap.addOverlay(curve); //添加到地图中
	}
	
}
/**
	*添加点击事件
*/
function addClickHandler(content,marker){
		marker.addEventListener("click",function(event){
			onclickCallBack(event,content);
			openInfoModal(content.title,event);
		});
	}
/**
*打开信息
*/
function openInfoModal(content,event){
		var p = event.target;
		var point = new BMap.Point(p.getPosition().lng, p.getPosition().lat);
		var infoWindow = new BMap.InfoWindow(content,opts);  // 创建信息窗口对象 
		mcMap.openInfoWindow(infoWindow,point); //开启信息窗口
	}
/**
*加载properties文件
*/
function loadProperties(){  
    jQuery.i18n.properties({// 加载properties文件  
    name:'mcMap', // properties文件名称  
    path:'', // properties文件路径  
    mode:'map', // 用 Map 的方式使用资源文件中的值  
    callback: function() {// 加载成功后设置显示内容  
        map_code=$.i18n.prop("map_code");
    }  
    });  
}  
var utilMap=new UtilMap();
utilMap.initMapKey(11);