//loading layer
var loadingIndex;

//search 功能 start====
//搜索初始化
function initSearchFn({keyword,filetype,iswhole}){
	//console.log(keyword,filetype);
	if(keyword || filetype){
		
		//添加loading层
		loadingIndex = layer.load(1, {
		  shade: [0.2,'#000'] //0.1透明度的白色背景
		});
		
		try{
			searchResFn({keyword,filetype,iswhole});
		}
		catch(err){
			try{
				layer.close(loadingIndex);
			}
			catch(err){
				console.log(err)
			}
			
		}
		
	}
}

//搜索查询所有的数据
function searchResFn({keyword,filetype,iswhole}){
	//用于存储当前所有的结果数据
    var str='';
    
	if(!keyword && !filetype){
    	return;
    }
	$("#preKeyword").val(keyword);
	$("#preFileType").val(filetype);
	$("#preIsWhole").val(iswhole);
	$.ajax({
    	type: "POST",  
    	url: util.getContextPath()+"/sys/BussModelAction_queryByText.ms",  
    	contentType: 'application/x-www-form-urlencoded;charset=utf-8',
    	data : {
			"paraMap.text" : keyword,
			"paraMap.type" : filetype,
			"paraMap.isWhole" : iswhole
		},
    	dataType: "json",  
    	success: function(data){
    		if(data.ajaxMap.flag == 'false'){
    			//关闭 loading等待
    			layer.close(loadingIndex);
				str+='<p>'+data.ajaxMap.result+'</p>';
				$(".query-res-list").html(str);
				$(".control-tab[data-control-type='controlSearch']").trigger("click");
    		    return;
    		}
    		
    		if(data.ajaxMap.flag == 'true'){
				//关闭 loading等待
    			layer.close(loadingIndex);
    			
    			var ajaxResult = eval('(' + data.ajaxMap.result + ')');
    			if(ajaxResult.length <= 0){
    				str+='<div>';
    				str+='<p>"'+keyword+'"&nbsp;-&nbsp;0 matches in workspace(.'+filetype+")"
    				str+='</div>'
    				$(".query-res-list").html(str);
					$(".control-tab[data-control-type='controlSearch']").trigger("click");
    				return;
    			}
    		}
    		//关闭 loading等待
			layer.close(loadingIndex);
			
    		resultJson = eval('(' + data.ajaxMap.result + ')');
            //console.log(data);	 
        	for(var i=0; i<resultJson.length; i++){
        		var globalData = resultJson[i]; 
        		//console.log(globalData);
        		str+='<div class="query-res">'
        		str+='<h3 class="query-title"><a onclick=extendTree({id:"'+globalData["id"]+'"})>'+globalData["upId"]+'.'+globalData["className"]+'</a></h3>'
        		str+='<ul class="query-ul">'
        		if(globalData.lines && typeof globalData.lines =='object'){
        			for(var j=0; j<globalData.lines.length; j++){
	        			str+='<li class="query-li"><span class="query-line">'+globalData.lines[j]["lineNum"]+'</span>:<a class="query-li-detail"><span>'+globalData.lines[j]["highLineText"]+'</span><span/></a></li>'
	        		}
        		}
        		str+='</ul>'
        		str+='</div>'
        	}
        	
        	$(".query-res-list").html(str);
        	$(".control-tab[data-control-type='controlSearch']").trigger("click");
        	
    	},  
        error:function(e){  
            console.log(e);  
            
            //关闭 loading等待
			try{
				layer.close(loadingIndex);
			}
			catch(err){
				console.log(err)
			}
        }  
    });
}

//根据id打开对应的tree
function extendTree({id}){
	//console.log({id});
	try{
	    openTree({id});
	}
	catch(err){
		console.log(err);
	}
    
}
//search 功能 end====
function showTabBtn(tag){
	   var  type= $(tag).attr("data-control-type");
	   $(".control-head-right div").hide();
	   $(".control-head-right div[data-control-btn='"+type+"']").show();
	   $(".control-head-right div[data-control-btn='common']").show();
}