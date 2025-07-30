//loading layer
var loadingIndex;

//search 功能 start====
//搜索初始化 
function initSearchFn({keyword,filetype,iswhole,containDeleted}){
	//console.log(keyword,filetype);
	if(keyword || filetype){
		
		//添加loading层
		loadingIndex = layer.load(1, {
		  shade: [0.2,'#000'] //0.1透明度的白色背景
		});
		
		try{
			searchResFn({keyword,filetype,iswhole,containDeleted});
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
function searchResFn({keyword,filetype,iswhole,containDeleted}){
	//用于存储当前所有的结果数据
    var str='';
    
	if(!keyword && !filetype){
    	return;
    }
	$("#preKeyword").val(keyword);
	$("#preFileType").val(filetype);
	$("#preIsWhole").val(iswhole);
	$("#preContainDeleted").val(containDeleted);
	$.ajax({
    	type: "POST",  
    	url: util.getContextPath()+"/sys/bussModel/queryByText",
    	contentType: 'application/x-www-form-urlencoded;charset=utf-8',
    	data : {
			"text" : keyword,
			"type" : filetype,
			"isWhole" : iswhole,
			"containDeleted" : containDeleted
		},
    	dataType: "json",  
    	success: function(data){
    		if(data.data.flag == 'false'){
    			//关闭 loading等待
    			layer.close(loadingIndex);
				str+='<p>'+data.data.result+'</p>';
				$(".query-res-list").html(str);
				$(".control-tab[data-control-type='controlSearch']").trigger("click");
    		    return;
    		}
    		
    		if(data.data.flag == 'true'){
				//关闭 loading等待
    			layer.close(loadingIndex);
    			
    			var ajaxResult = eval('(' + data.data.result + ')');
    			if(ajaxResult.length <= 0){
    				str+='<div>';
    				str+='<p>"'+keyword+'"&nbsp;-&nbsp;0 matches in workspace('+filetype+")"
    				str+='</div>'
    				$(".query-res-list").html(str);
					$(".control-tab[data-control-type='controlSearch']").trigger("click");
    				return;
    			}
    		}
    		//关闭 loading等待
			layer.close(loadingIndex);
			
    		resultJson = eval('(' + data.data.result + ')');
            //console.log(data);	 
			for(var i=0; i<resultJson.length; i++){
				var globalData = resultJson[i];
				// 删除文件，增加删除描述
				var isDel = globalData["isDel"];
				var delDesc ='';
				if (isDel&&isDel=='1'){
					delDesc = '<span style="color:red;padding-left: 10px;">('+globalData["editUserName"]+' '+globalData["editTime"]+' '+delFileLang+')</span>';
				}
				str+='<div class="query-res">'
				str+='<h3 class="query-title"><a onclick=\"extendTree({id:\''+globalData["id"]+'\', path:\''+(globalData["path"]||'')+'\'})\">'+globalData["upId"]+'.'+globalData["className"]+'</a>'+delDesc+'</h3>'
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
function extendTree({id, path}){
	//console.log({id});
	try{
	    openTree({id : id, line:null, path:path});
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