// CodeMirror, copyright (c) by Marijn Haverbeke and others
// Distributed under an MIT license: https://codemirror.net/LICENSE

// Open simple dialogs on top of an editor. Relies on dialog.css.

(function(mod) {
  if (typeof exports == "object" && typeof module == "object") // CommonJS
    mod(require("../../lib/codemirror"));
  else if (typeof define == "function" && define.amd) // AMD
    define(["../../lib/codemirror"], mod);
  else // Plain browser env
    mod(CodeMirror);
})(function(CodeMirror) {
  function dialogDiv(cm, template, bottom) {
	/*
	 * bug 4387  编辑器快捷搜索框会出现两个叠加在一起
	 * by tangws 20191126
	 */
	var flagDom;
	try {
		flagDom = document.getElementsByClassName("code-search-close");
		if(flagDom && flagDom.length > 0){
			return;
		}
	}
	catch(err){
		console.log(err);
	}
	
    var wrap = cm.getWrapperElement();
    var dialog;
    dialog = wrap.appendChild(document.createElement("div"));
    if (bottom)
      dialog.className = "CodeMirror-dialog CodeMirror-dialog-bottom code-search-dialog";
    else
      dialog.className = "CodeMirror-dialog CodeMirror-dialog-top code-search-dialog";

    if (typeof template == "string") {
      dialog.innerHTML = template;
    } else { // Assuming it's a detached DOM element.
      dialog.appendChild(template);
    }
    CodeMirror.addClass(wrap, 'dialog-opened');
    return dialog;
  }

  function closeNotification(cm, newVal) {
    if (cm.state.currentNotificationClose)
      cm.state.currentNotificationClose();
    cm.state.currentNotificationClose = newVal;
  }

  CodeMirror.defineExtension("openDialog", function(template, callback, options) {
    if (!options) options = {};

    closeNotification(this, null);
    
    var dialog = dialogDiv(this, template, options.bottom);
    var closed = false, me = this;
    function close(newVal) {
      if (typeof newVal == 'string') {
        inp.value = newVal;
      } else {
        if (closed) return;
        closed = true;
        CodeMirror.rmClass(dialog.parentNode, 'dialog-opened');
        dialog.parentNode.removeChild(dialog);
        me.focus();

        if (options.onClose) options.onClose(dialog);
      }
    }

    var inp = dialog.getElementsByTagName("input")[0], button;
    if (inp) {
      inp.focus();
      if (options.value) {
        inp.value = options.value;
        if (options.selectValueOnOpen !== false) {
          inp.select();
        }
      }

      if (options.onInput)
        CodeMirror.on(inp, "input", function(e) { options.onInput(e, inp.value, close);});
      if (options.onKeyUp)
        CodeMirror.on(inp, "keyup", function(e) {options.onKeyUp(e, inp.value, close);});
      
      CodeMirror.on(inp, "keydown", function(e) {
    	 var targetDom = e.target;
    	 var targetDomClassName = targetDom.getAttribute('class');
    	 //搜索input
    	 /*if(targetDomClassName == 'code-search-field'){
    		 
    	 }*/
    	 //跳转到行input
    	 /*if(targetDomClassName =='CodeMirror-search-field'){
    		 
    	 }*/
    	 
        if (options && options.onKeyDown && options.onKeyDown(e, inp.value, close)) { return; }
        /* modify by tangws 20190926
        if (e.keyCode == 27 || (options.closeOnEnter !== false && e.keyCode == 13)) {
          inp.blur();
          CodeMirror.e_stop(e);
          close();
        }
        */
        
        if (options.closeOnEnter !== false && e.keyCode == 13 && targetDomClassName == 'code-search-field') {
            inp.blur();
            CodeMirror.e_stop(e);
            //close();
          }
        
        if (options.closeOnEnter !== false && e.keyCode == 13 && targetDomClassName =='CodeMirror-search-field') {
            inp.blur();
            CodeMirror.e_stop(e);
            close();
          }
        
        //按esc的时候执行关闭窗口
        if (e.keyCode == 27 ){
        	inp.blur();
            CodeMirror.e_stop(e);
            close();
        }
        
        if (e.keyCode == 13) callback(inp.value, e);
      });
      //输入内容时触发查询功能并定位到第一个上 byliul
      var codeObj=this;
      CodeMirror.on(inp, "input", function(e) {  
    	  if(this.value==""){
    		  //内容为空，清除搜索 
    		  codeObj.operation(function() {
    			    var state = codeObj.state.search;
    			    state.lastQuery = state.query;
    			    if (!state.query) return;
    			    state.query = state.queryText = null;
    			    codeObj.removeOverlay(state.overlay);
    			    if (state.annotate) { state.annotate.clear(); state.annotate = null; }
    			  });
    		  document.getElementById("seachResult").innerText="0/0";	 
    	  }else{
    		  callback(inp.value, e);
        	  if(codeObj.state.search.annotate!=null && codeObj.state.search.annotate.matches.length>0){
        		 //设置第一个区域被选中
        		 var from={line:codeObj.state.search.annotate.matches[0].from.line,ch:codeObj.state.search.annotate.matches[0].from.ch};
        		 var to={line:codeObj.state.search.annotate.matches[0].to.line,ch:codeObj.state.search.annotate.matches[0].to.ch};
        		 codeObj.setSelection(from,to);
        		 //改变搜索出来后，当前的位置为第一个 
        		 codeObj.state.search.posFrom=codeObj.state.search.annotate.matches[0].from;
        		 codeObj.state.search.posTo=codeObj.state.search.annotate.matches[0].to;	
        	  } 
    	  }
    	
      })
      /*	
      if (options.closeOnBlur !== false) CodeMirror.on(inp, "blur", close);
      */
    } else if (button = dialog.getElementsByTagName("button")[0]) {
      CodeMirror.on(button, "click", function() {
        close();
        me.focus();
      });
       
      /*
     	if (options.closeOnBlur !== false) CodeMirror.on(button, "blur", close);
	 */
      
      button.focus();
    }
    // 添加上一个 下一个 关闭 功能 modify by tangws 20190905
    var codeSearchClose =  dialog.getElementsByClassName("code-search-close")[0];
    var codeSearchNext =  dialog.getElementsByClassName("code-search-next")[0];
    var codeSearchPrev = dialog.getElementsByClassName("code-search-prev")[0];
    
    //下一个
    if( codeSearchNext){
		CodeMirror.on(codeSearchNext, "click", function() {
			CodeMirror.commands.findPersistentNext(me);
		    me.focus();
		});
    }
    //上一个
    if( codeSearchPrev){
		CodeMirror.on(codeSearchPrev, "click", function() {
			CodeMirror.commands.findPersistentPrev(me);
		    me.focus();
		});
    }
    //关闭
    if( codeSearchClose){
		CodeMirror.on(codeSearchClose, "click", function() {
			me.focus();
			closed = false;
			close();
		});
    }
    //添加 全字匹配 按钮功能 by liul   
    var codeMirMore = dialog.getElementsByClassName("code-mir-more")[0];
    var codeMirSelect = dialog.getElementsByClassName("code-mir-select")[0];
    //更多按钮
    if(codeMirMore){
    	CodeMirror.on(codeMirMore, "click", function() {
    		if($("#codeMirBox").css("display")=="none"){
				$("#codeMirBox").show();
				if($("#codeMirBox p span").html()==""){
					$("#codeMirBox p span").html("Full word matching");
				}
			}else{
				$("#codeMirBox").hide();
			}
		});
    }
    //全字匹配按钮
    if(codeMirSelect){
    	CodeMirror.on(codeMirSelect, "click", function() {
    		if($("#codeMirBox p input").attr("checked")==="checked"){
    			$("#codeMirBox p").addClass("selected");
    			$("#codeMirBox p i").show();
    		}else{
    			$("#codeMirBox p").removeClass("selected");
    			$("#codeMirBox p i").hide();
    		}
		});
    	
    }
    return close;
  });

  CodeMirror.defineExtension("openConfirm", function(template, callbacks, options) {
    closeNotification(this, null);
    var dialog = dialogDiv(this, template, options && options.bottom);
    var buttons = dialog.getElementsByTagName("button");
    var closed = false, me = this, blurring = 1;
    function close() {
      if (closed) return;
      closed = true;
      CodeMirror.rmClass(dialog.parentNode, 'dialog-opened');
      dialog.parentNode.removeChild(dialog);
      me.focus();
    }
    buttons[0].focus();
    for (var i = 0; i < buttons.length; ++i) {
      var b = buttons[i];
      (function(callback) {
        CodeMirror.on(b, "click", function(e) {
          CodeMirror.e_preventDefault(e);
          close();
          if (callback) callback(me);
        });
      })(callbacks[i]);
      CodeMirror.on(b, "blur", function() {
        --blurring;
        setTimeout(function() { if (blurring <= 0) close(); }, 200);
      });
      CodeMirror.on(b, "focus", function() { ++blurring; });
    }
  });

  /*
   * openNotification
   * Opens a notification, that can be closed with an optional timer
   * (default 5000ms timer) and always closes on click.
   *
   * If a notification is opened while another is opened, it will close the
   * currently opened one and open the new one immediately.
   */
  CodeMirror.defineExtension("openNotification", function(template, options) {
    closeNotification(this, close);
    var dialog = dialogDiv(this, template, options && options.bottom);
    var closed = false, doneTimer;
    var duration = options && typeof options.duration !== "undefined" ? options.duration : 5000;

    function close() {
      if (closed) return;
      closed = true;
      clearTimeout(doneTimer);
      CodeMirror.rmClass(dialog.parentNode, 'dialog-opened');
      dialog.parentNode.removeChild(dialog);
    }

    CodeMirror.on(dialog, 'click', function(e) {
      CodeMirror.e_preventDefault(e);
      close();
    });

    if (duration)
      doneTimer = setTimeout(close, duration);

    return close;
  });
});
