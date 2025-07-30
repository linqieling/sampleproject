
function deptChangeAx(thisObj,formId)
{
	var value = thisObj.options[thisObj.selectedIndex].value;
	fn_reloadByChangePerPageAx(value,formId);
}

function dispErrorPageMsgAx(thisObj, info, formId) {
	var positionTop = thisObj.offsetTop;
	var positionLeft = thisObj.offsetLeft;
	var w = thisObj.offsetWidth;
	var h = thisObj.offsetHeight;
	while (thisObj = thisObj.offsetParent) {//ldg test 需优化
		positionTop += thisObj.offsetTop;
		positionLeft += thisObj.offsetLeft;
	}
	var divPop = document.getElementById("_page_div_pop_ax_"+formId);
	divPop.style.display = "";
	divPop.style.left = positionLeft + "px";
	divPop.style.top = (positionTop + h) + "px";
	divPop.innerHTML = info;
}


var selectPage ;//= $("#pageSelect").html();
function showPageBar(ajaxPage, formId) {
	//selectPage = $("#select_"+formId).html();
	//console.log(selectPage);
	util.initLangMap('["页","上一页","下一页","跳至","共计 %s 条"]');
	var pageI18n= util.getLangShow("页");
	var lastPageI18n= util.getLangShow("上一页");
	var nextPageI18n= util.getLangShow("下一页");
	var turnToPageI18n= util.getLangShow("跳至");
	// selectPage = "<select class=\"dept_select\" onchange=\"deptChangeAx(this,'"+formId+"')\" name=\"dept\">"+$("#select_"+formId).html()+"</select>";
	var bgObj = document.getElementById("bgDiv1");
	var msgObj = document.getElementById("msgDiv1");
	if (null != bgObj) {
		bgObj.style.display = msgObj.style.display = "none";
	}
	util.closeLoading();
	if(!_GLO_FORM_PAGE_MAP){
		_GLO_FORM_PAGE_MAP = {}
	}
	if(!_GLO_FORM_PAGE_MAP[formId]){
		_GLO_FORM_PAGE_MAP[formId] = {isPage:true}
	}
	_GLO_FORM_PAGE_MAP[formId].currentPage = ajaxPage.currentPage;
	_GLO_FORM_PAGE_MAP[formId].pageRecord = ajaxPage.pageRecord;
	_GLO_FORM_PAGE_MAP[formId].totalPage = ajaxPage.totalPage;
	_GLO_FORM_PAGE_MAP[formId].totalPageStr = "a" + ajaxPage.totalPage;
	_GLO_FORM_PAGE_MAP[formId].totalRecord = ajaxPage.totalRecord;
	totalPage = ajaxPage.totalPage;
	var barTable = "";
	// var barTable = " <ul class=\"pagingPop\">";
	// if (_GLO_FORM_PAGE_MAP[formId].totalRecord === 0) {
	// 	barTable += "<li class='home-page'>" + "<a class=\"it\" ></a>" + "</li>";
	// 	barTable += "<li class='pre'>" + "<a class=\"it\" ></a>" + "</li>";
	// 	barTable += "<li class='center'><input type=\"text\" value=\"" + _GLO_FORM_PAGE_MAP[formId].currentPage + "\" id=\"pageNum"+formId+"\" class=\"text\" onkeypress=pageNumPress(\"" + formId + "\",this)><span> / 1 "+ pageI18n +"</span></li>";
	// 	barTable += "<li class='next'>" + "<a class=\"it\" ></a>" + "</li>";
	// 	barTable += "<li class='last-page'>" + "<a class=\"it\" ></a>" + "</li>";
	// 	barTable += "<li class='select'>";
	// 	barTable += selectPage;
	// 	barTable += "<span>" + _GLO_FP_PAGE_AX_LAB_5 + "<span class=\"count\"> 0 </span>  " + _GLO_FP_PAGE_AX_LAB_4;
	// 	barTable += "</span></li>";
	// } else {
	// 	if(1 == _GLO_FORM_PAGE_MAP[formId].currentPage )
	// 	{
	// 		barTable += "<li class='home-page'>" + "<a class=\"it\" ></a>" + "</li>";
	// 		barTable += "<li class='pre'><a class=\"it\" ></a></li>";
	// 	}
	// 	else
	// 	{
	// 		barTable += "<li class='home-page'><a class=\"it\" href=\"javascript:fn_turnPageAx_" + formId + "('1');\"></a></li>";
	// 		barTable += "<li class='pre'><a class=\"it\" href=\"javascript:fn_turnPageAx_" + formId + "('previous');\"></a></li>"
	// 	}
	//
	// 	barTable += "<li class='center'><input type=\"text\" value=\"" + _GLO_FORM_PAGE_MAP[formId].currentPage + "\" id=\"pageNum"+formId+"\" class=\"text\" onkeypress=pageNumPress(\"" + formId + "\",this) onfocus=\"this.select()\"><span> / " + _GLO_FORM_PAGE_MAP[formId].totalPage +" "+ pageI18n +"</span></li>";
	//
	// 	if (_GLO_FORM_PAGE_MAP[formId].currentPage == _GLO_FORM_PAGE_MAP[formId].totalPage)
	// 	{
	// 		barTable += "<li class='next'><a class=\"it\"></a></li>";
	// 		barTable += "<li class='last-page'><a class=\"it\" ></a></li>";
	// 	}
	// 	else
	// 	{
	// 		barTable += "<li class='next'><a class=\"it\" href=\"javascript:fn_turnPageAx_" + formId + "('next');\"></a></li>";
	// 		barTable += "<li class='last-page'><a class=\"it\" href=\"javascript:fn_turnPageAx_" + formId + "('" + _GLO_FORM_PAGE_MAP[formId].totalPage + "');\"></a></li>";
	// 	}
	// 	barTable += "<li class='select'>";
	// 	barTable += selectPage;
	// 	barTable += "<span>" + _GLO_FP_PAGE_AX_LAB_5 + "<span class=\"count\">" + _GLO_FORM_PAGE_MAP[formId].totalRecord + "</span> " + _GLO_FP_PAGE_AX_LAB_4;
	// 	barTable += "</span></li>";
	// }
	//
	// barTable += "</ul>";


	selectPage = "<select class=\"dept_select\" onchange=\"deptChangeAx(this,'"+formId+"')\" name=\"dept\">"+$("#select_"+formId).html()+"</select>";
	var btnList = '';
	if(ajaxPage.totalPage<8){
		for(var i=0;i<ajaxPage.totalPage;i++){
			btnList += '<li title="'+(i+1)+'" class="mc-pagination-item mc-pagination-item-'+(i+1)+(ajaxPage.currentPage == (i+1)?' mc-pagination-item-active':'')+'" tabindex="0" '+(ajaxPage.currentPage == (i+1)?'':'onclick="fn_turnPageAx_'+formId+'('+(i+1)+')"')+'><a rel="nofollow">'+(i+1)+'</a></li>'
		}
	}else{
		var index = 1
		if((ajaxPage.currentPage - 1)<4){
			var totalNum = 4;
			if(ajaxPage.currentPage == 4){
				totalNum = 5;
			}
			for(var i=0;i<totalNum;i++){
				index = i+1
				btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)
			}

			var next5Page = ajaxPage.currentPage + 5;
			if(next5Page>ajaxPage.totalPage){
				next5Page = ajaxPage.totalPage
			}
			btnList += '<li title="Next 5 Pages" tabindex="0" class="mc-pagination-jump-next mc-pagination-jump-next-custom-icon">' +
				'<a class="mc-pagination-item-link">' +
				'<div class="mc-pagination-item-container">' +
				'<span onclick="fn_turnPageAx_'+formId+'('+next5Page+')" role="img" aria-label="double-right" class="anticon anticon-double-right mc-pagination-item-link-icon">' +
				'<svg viewBox="64 64 896 896" focusable="false" data-icon="double-right" width="1em" height="1em" fill="currentColor" aria-hidden="true">' +
				'<path d="M533.2 492.3L277.9 166.1c-3-3.9-7.7-6.1-12.6-6.1H188c-6.7 0-10.4 7.7-6.3 12.9L447.1 512 181.7 851.1A7.98 7.98 0 00188 864h77.3c4.9 0 9.6-2.3 12.6-6.1l255.3-326.1c9.1-11.7 9.1-27.9 0-39.5zm304 0L581.9 166.1c-3-3.9-7.7-6.1-12.6-6.1H492c-6.7 0-10.4 7.7-6.3 12.9L751.1 512 485.7 851.1A7.98 7.98 0 00492 864h77.3c4.9 0 9.6-2.3 12.6-6.1l255.3-326.1c9.1-11.7 9.1-27.9 0-39.5z"></path>' +
				'</svg>' +
				'</span>' +
				'<span class="mc-pagination-item-ellipsis">•••</span>' +
				'</div>' +
				'</a>' +
				'</li>';

			index = ajaxPage.totalPage
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)
		}else if((ajaxPage.totalPage - ajaxPage.currentPage) < 4){
			index = 1
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)

			var prev5Page = ajaxPage.currentPage - 5;
			if(prev5Page<1){
				prev5Page = 1
			}
			btnList += '<li title="Previous 5 Pages" tabindex="0" class="mc-pagination-jump-prev mc-pagination-jump-prev-custom-icon">' +
				'<a class="mc-pagination-item-link">' +
				'<div class="mc-pagination-item-container">' +
				'<span onclick="fn_turnPageAx_'+formId+'('+prev5Page+')" role="img" aria-label="double-left" class="anticon anticon-double-left mc-pagination-item-link-icon">' +
				'<svg viewBox="64 64 896 896" focusable="false" data-icon="double-left" width="1em" height="1em" fill="currentColor" aria-hidden="true">' +
				'<path d="M272.9 512l265.4-339.1c4.1-5.2.4-12.9-6.3-12.9h-77.3c-4.9 0-9.6 2.3-12.6 6.1L186.8 492.3a31.99 31.99 0 000 39.5l255.3 326.1c3 3.9 7.7 6.1 12.6 6.1H532c6.7 0 10.4-7.7 6.3-12.9L272.9 512zm304 0l265.4-339.1c4.1-5.2.4-12.9-6.3-12.9h-77.3c-4.9 0-9.6 2.3-12.6 6.1L490.8 492.3a31.99 31.99 0 000 39.5l255.3 326.1c3 3.9 7.7 6.1 12.6 6.1H836c6.7 0 10.4-7.7 6.3-12.9L576.9 512z"></path>' +
				'</svg>' +
				'</span>' +
				'<span class="mc-pagination-item-ellipsis">•••</span>' +
				'</div>' +
				'</a>' +
				'</li>';

			var startIndex = (ajaxPage.totalPage - 4);
			if(ajaxPage.currentPage == (startIndex+1)){
				startIndex = startIndex - 1;
			}
			for(var i=startIndex;i<ajaxPage.totalPage;i++){
				index = i+1
				btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)
			}
		}else {
			index = 1
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)

			var prev5Page = ajaxPage.currentPage - 5;
			if(prev5Page<1){
				prev5Page = 1
			}
			btnList += '<li title="Previous 5 Pages" tabindex="0" class="mc-pagination-jump-prev mc-pagination-jump-prev-custom-icon">' +
				'<a class="mc-pagination-item-link">' +
				'<div class="mc-pagination-item-container">' +
				'<span onclick="fn_turnPageAx_'+formId+'('+prev5Page+')" role="img" aria-label="double-left" class="anticon anticon-double-left mc-pagination-item-link-icon">' +
				'<svg viewBox="64 64 896 896" focusable="false" data-icon="double-left" width="1em" height="1em" fill="currentColor" aria-hidden="true">' +
				'<path d="M272.9 512l265.4-339.1c4.1-5.2.4-12.9-6.3-12.9h-77.3c-4.9 0-9.6 2.3-12.6 6.1L186.8 492.3a31.99 31.99 0 000 39.5l255.3 326.1c3 3.9 7.7 6.1 12.6 6.1H532c6.7 0 10.4-7.7 6.3-12.9L272.9 512zm304 0l265.4-339.1c4.1-5.2.4-12.9-6.3-12.9h-77.3c-4.9 0-9.6 2.3-12.6 6.1L490.8 492.3a31.99 31.99 0 000 39.5l255.3 326.1c3 3.9 7.7 6.1 12.6 6.1H836c6.7 0 10.4-7.7 6.3-12.9L576.9 512z"></path>' +
				'</svg>' +
				'</span>' +
				'<span class="mc-pagination-item-ellipsis">•••</span>' +
				'</div>' +
				'</a>' +
				'</li>';

			index = ajaxPage.currentPage-1
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)

			index = ajaxPage.currentPage
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)

			index = ajaxPage.currentPage+1
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)

			var next5Page = ajaxPage.currentPage + 5;
			if(next5Page>ajaxPage.totalPage){
				next5Page = ajaxPage.totalPage
			}
			btnList += '<li title="Next 5 Pages" tabindex="0" class="mc-pagination-jump-next mc-pagination-jump-next-custom-icon">' +
				'<a class="mc-pagination-item-link">' +
				'<div class="mc-pagination-item-container">' +
				'<span onclick="fn_turnPageAx_'+formId+'('+next5Page+')" role="img" aria-label="double-right" class="anticon anticon-double-right mc-pagination-item-link-icon">' +
				'<svg viewBox="64 64 896 896" focusable="false" data-icon="double-right" width="1em" height="1em" fill="currentColor" aria-hidden="true">' +
				'<path d="M533.2 492.3L277.9 166.1c-3-3.9-7.7-6.1-12.6-6.1H188c-6.7 0-10.4 7.7-6.3 12.9L447.1 512 181.7 851.1A7.98 7.98 0 00188 864h77.3c4.9 0 9.6-2.3 12.6-6.1l255.3-326.1c9.1-11.7 9.1-27.9 0-39.5zm304 0L581.9 166.1c-3-3.9-7.7-6.1-12.6-6.1H492c-6.7 0-10.4 7.7-6.3 12.9L751.1 512 485.7 851.1A7.98 7.98 0 00492 864h77.3c4.9 0 9.6-2.3 12.6-6.1l255.3-326.1c9.1-11.7 9.1-27.9 0-39.5z"></path>' +
				'</svg>' +
				'</span>' +
				'<span class="mc-pagination-item-ellipsis">•••</span>' +
				'</div>' +
				'</a>' +
				'</li>';

			index = ajaxPage.totalPage
			btnList += getPageButtonByIndex(formId,index,ajaxPage.currentPage)
		}
	}

	var totalPageI18n= util.getLangShow("共计 %s 条",_GLO_FORM_PAGE_MAP[formId].totalRecord);
	barTable = '<ul class="mc-pagination" unselectable="unselectable">' +
		'<li class="mc-pagination-total-text">' + totalPageI18n + '</li>' +
		'<li title="'+lastPageI18n+'" class="mc-pagination-prev'+(ajaxPage.first?' mc-pagination-disabled':'')+'" aria-disabled="true">' +
		(ajaxPage.first?'<button class="mc-pagination-item-link" type="button" tabindex="-1" disabled>':'<button class="mc-pagination-item-link" type="button" tabindex="-1" onclick="fn_turnPageAx_'+formId+'(\'previous\')">') +
		'<span role="img" aria-label="left" class="anticon anticon-left">' +
		'<svg viewBox="64 64 896 896" focusable="false" class="" data-icon="left" width="1em" height="1em" fill="currentColor" aria-hidden="true">' +
		'<path d="M724 218.3V141c0-6.7-7.7-10.4-12.9-6.3L260.3 486.8a31.86 31.86 0 000 50.3l450.8 352.1c5.3 4.1 12.9.4 12.9-6.3v-77.3c0-4.9-2.3-9.6-6.1-12.6l-360-281 360-281.1c3.8-3 6.1-7.7 6.1-12.6z"></path>' +
		'</svg>' +
		'</span>' +
		'</button>' +
		'</li>' +
		btnList +
		'<li title="'+nextPageI18n+'" class="mc-pagination-next' + (ajaxPage.last ?' mc-pagination-disabled':'')+'" aria-disabled="false" tabindex="0">' +
		(ajaxPage.last?'<button class="mc-pagination-item-link" type="button" tabindex="-1" disabled>':'<button class="mc-pagination-item-link" type="button" tabindex="-1" onclick="fn_turnPageAx_'+formId+'(\'next\')">') +
		'<span role="img" aria-label="right" class="anticon anticon-right">' +
		'<svg viewBox="64 64 896 896" focusable="false" class="" data-icon="right" width="1em" height="1em" fill="currentColor" aria-hidden="true">' +
		'<path d="M765.7 486.8L314.9 134.7A7.97 7.97 0 00302 141v77.3c0 4.9 2.3 9.6 6.1 12.6l360 281.1-360 281.1c-3.9 3-6.1 7.7-6.1 12.6V883c0 6.7 7.7 10.4 12.9 6.3l450.8-352.1a31.96 31.96 0 000-50.4z"></path>' +
		'</svg>' +
		'</span>' +
		'</button>' +
		'</li>' +
		'<li class="mc-pagination-options">' +
		'<div class="mc-select-container">' +
		selectPage +
		'</div>' +
		(ajaxPage.totalPage>1?'<div class="mc-pagination-options-quick-jumper">'+turnToPageI18n+'<input type="text" onblur="this.value=this.value.replace(/\\D/g,\'\')" onkeyup="this.value=this.value.replace(/\\D/g,\'\')" data-max="'+ajaxPage.totalPage+'" value="" onkeypress="pageNumPress('+'\'formId1\''+',this)">'+pageI18n+'</div>':"") +
		'</li>' +
		'</ul>';
	$("#_page_bar_table_" + formId).html(barTable);
	$(".mc-pagination .dept_select").val(_GLO_FORM_PAGE_MAP[formId].pageRecord);
	//$("#pageSelect_"+formId).chosen("destroy");
	//$("#pageSelect_"+formId).chosen("destroy");
	$(".mc-pagination .dept_select").chosen({width:"auto"});

	var pageNum = document.getElementById("pageNum"+formId);
	if(_GLO_FORM_PAGE_MAP[formId].totalRecord!=0 && pageNum){
		if(pageNum.attachEvent)
		{
			pageNum.attachEvent("input",function()
			{
				$("#pageNum"+formId).attr("value",$("#pageNum"+formId).attr("value").replace(/\D+/g,""));
			});
		}
		else
		{
			pageNum.addEventListener("input",function()
			{
				$("#pageNum"+formId).attr("value",$("#pageNum"+formId).attr("value").replace(/\D+/g,""));
			});
		}
	}
}
function getPageButtonByIndex(formId,index,currentPage){
	return '<li title="'+index+'" class="mc-pagination-item mc-pagination-item-'+index+(currentPage == index?' mc-pagination-item-active':'')+'" tabindex="0" '+(currentPage == index?'':'onclick="fn_turnPageAx_'+formId+'('+index+')"')+'><a rel="nofollow">'+index+'</a></li>'
}
function hidePageBar(formId) {
	$("#_page_bar_table_" + formId).html("");
}

function pageNumPress(formId,e)
{
	if(event.keyCode == 13)
	{
		if(false)
		{

		}
		else
		{
			var max=Number($(e).attr("data-max"));
			var num=Number(e.value);
			if(!isNaN(num)){
				var page=num<1?1:(num>max?max:num);
				var str = "javascript:fn_turnPageAx_" +formId + "('" + page + "')";
				location.href = str;
			}else{
				e.value='';
			}

		}
	}
}


//分页方法
function pageFun(ajaxPage,formId){
	var ajaxPage1 = new Object();
	ajaxPage1.currentPage = parseInt(ajaxPage.currentPage);
	ajaxPage1.pageRecord = parseInt(ajaxPage.pageRecord);
	ajaxPage1.totalRecord = parseInt(ajaxPage.totalRecord);
	ajaxPage1.totalPage = parseInt(Math.ceil(ajaxPage1.totalRecord/ajaxPage.pageRecord));
	// ajaxPage1.totalPage = ajaxPage.totalPage);
	ajaxPage1.first = ajaxPage1.currentPage==1?true:false;
	ajaxPage1.last = ajaxPage1.currentPage==ajaxPage1.totalPage?true:false;
	showPageBar(ajaxPage1,formId);
}



function fn_reloadByChangePerPageAx(icount,formId){
	if(icount == _GLO_FORM_PAGE_MAP[formId].pageRecord){
		return false;
	}

	_GLO_FORM_PAGE_MAP[formId].pageRecord = icount;
	//fn_turnPageAx_${param.formId}(1);
	new methodCall("fn_turnPageAx_"+formId).func();

}

//把变量名转为实体方法
function methodCall(methodName){
	this.func = new Function(methodName+"(1);");
}
