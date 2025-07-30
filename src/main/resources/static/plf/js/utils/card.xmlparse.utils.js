/*
Copyright (c) 2020, more
*/

var CardXML = {
    expressions_cache: { },
    RESERVED_WORDS: 'true,false,NaN,null,undefined,debugger,console,window,in,instanceof,new,function,return,this,typeof,eval,void,Math,RegExp,Array,Object,Date'.split(','),
    //ACTIONS_PRECEDENCE: 'foreach,if,call,set,esc,raw,js,debug,log'.split(','),
    TAG_ACTIONS_PRECEDENCE: 'debug,log'.split(','),
    WORD_REPLACEMENT: {
        'and': '&&',
        'or': '||',
        'gt': '>',
        'gte': '>=',
        'lt': '<',
        'lte': '<='
    },
    VOID_ELEMENTS: 'area,base,br,col,embed,hr,img,input,keygen,link,menuitem,meta,param,source,track,wbr'.split(','),
    tools: {
        //done
        exception: function(message, context) {
            context = context || {};
            var prefix = 'CardXML';
            if (context.template) {
                prefix += " - template['" + context.template + "']";
            }
            throw new Error(prefix + ": " + message);
        },
        //done
        warning : function(message) {
            if (typeof(window) !== 'undefined' && window.console) {
                window.console.warn(message);
            }
        },
        //done
        trim: function(s, mode) {
            switch (mode) {
                case "left":
                    return s.replace(/^\s*/, "");
                case "right":
                    return s.replace(/\s*$/, "");
                default:
                    return s.replace(/^\s*|\s*$/g, "");
            }
        },
        //done
        extend: function(dst, src, exclude) {
            for (var p in src) {
                if (src.hasOwnProperty(p) && !(exclude && this.arrayIndexOf(exclude, p) !== -1)) {
                    dst[p] = src[p];
                }
            }
            return dst;
        },
        //done
        js_escape: function(s, noquotes) {
            return (noquotes ? '' : "'") + s.replace(/\r?\n/g, "\\n").replace(/'/g, "\\'") + (noquotes ? '' : "'");
        },
        //done
        html_escape: function(s, attribute) {
            if (s == null) {
                return '';
            }
        	//s = String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
            //数据从后端获取，不需要处理了,
            /*
        	s = String(s);
        	if(s.indexOf('&amp;') == -1 && s.indexOf('&nbsp;') == -1){
        		s = s.replace(/&/g, '&amp;');
        	}
        	if(s.indexOf('&lt;') == -1){
        		s = s.replace(/</g, '&lt;');
        	}
        	if(s.indexOf('&gt;') == -1){
        		s = s.replace(/>&/g, '&gt;');
        	}
        	if (attribute) {
                s = s.replace(/"/g, '&quot;');
            }
            */
            return s;
        },

        html_escape_preview: function(s, attribute) {
            if (s == null) {
                return '';
            }
            s = String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
            //数据从后端获取，不需要处理了,

        	s = String(s);
        	if(s.indexOf('&amp;') == -1 && s.indexOf('&nbsp;') == -1){
        		s = s.replace(/&/g, '&amp;');
        	}
        	if(s.indexOf('&lt;') == -1){
        		s = s.replace(/</g, '&lt;');
        	}
        	if(s.indexOf('&gt;') == -1){
        		s = s.replace(/>&/g, '&gt;');
        	}
        	if (attribute) {
                s = s.replace(/"/g, '&quot;');
            }

            return s;
        },

        //done
        gen_attribute: function(o) {
            if (o !== null && o !== undefined) {
                if (o.constructor === Array) {
                    if (o[1] !== null && o[1] !== undefined) {
                        return this.format_attribute(o[0], o[1]);
                    }
                } else if (typeof o === 'object') {
                    var r = '';
                    for (var k in o) {
                        if (o.hasOwnProperty(k)) {
                            r += this.gen_attribute([k, o[k]]);
                        }
                    }
                    return r;
                }
            }
            return '';
        },
        //done
        gen_cus_attribute: function(node,o) {

            var self = this;
            if (o !== null && o !== undefined) {
                if (o.constructor === Array) {
                    if (o[1] !== null && o[1] !== undefined) {

                        if(o[0] == 'event'){//
                            var r = '';
                            $.each(o[1].split(";"), function(i, val){
                                var funStrArr = val.split('=');
                                r += self.gen_attribute([funStrArr[0], funStrArr[1]]);
                            });
                            return r;
                        } else {
                            return this.format_attribute(o[0], o[1]);
                        }

                    }
                } else if (typeof o === 'object') {
                    var r = '';
                    for (var k in o) {
                        if (o.hasOwnProperty(k)) {
                            r += this.gen_cus_attribute([k, o[k]]);
                        }
                    }
                    return r;
                }
            }
            return '';
        },
        //mc 获取dom id
        gen_id_attr: function(engine,varName) {
            var val = engine.default_data["ID"];
            return  " id= \"" + varName + "_" + this.html_escape(val, true) + "\"";
        },
        //mc 获取值,aArr['变量名称','自定义函数信息']
        gen_value: function(engine,oArr) {
            if(oArr.constructor != Array){
                return this.exception("error params:" + oArr);
            }

            var val = engine.default_data[oArr[0]];
            if(typeof oArr[1] != 'undefined' && '' !== oArr[1]){
                var funcInfoArr = oArr[1].split(":");
                var funcName = this.trim(funcInfoArr[0]);
                var funcValue = this.trim(funcInfoArr[1]).toLowerCase();
                var funcRes = engine.cus_funcs[funcName](engine.default_data);
                if(funcValue === 'replace'){
                    val = funcRes;
                } else if(funcValue === 'preappend'){
                    val = funcRes + " " + val;
                } else if(funcValue === 'afterappend'){
                    val = val+ " " + funcRes;
                }
            }
            
            //if(null !=val && typeof val != 'undefined' && val.indexOf("<img") === -1){
            //    val = this.html_escape(val, true);
            //}

            if(null == val || "" == val || typeof val == 'undefined'){
                if(engine.review){//预览
                	
                    var reviewVal = oArr[2];
                    var reviewValObj = {};
                    var reviewValArr = reviewVal.split("#");
                    $.each(reviewValArr, function(index, domItem){
                        var itemArr = domItem.split("=");
                        if(itemArr.length == 2){
                            reviewValObj[$.trim(itemArr[0])] = $.trim(itemArr[1]);
                        }
                    });
                    if(reviewValObj['dom_type'] == 'img'){
                        val = "<img src = '"+ reviewValObj['dom_val'] +"' style='"+ reviewValObj['dom_style'] +"' class='"+  reviewValObj['dom_class']  +"'>";
                    } else {//静态文本
                    	var _domDefaultVal = reviewValObj['dom_val'];
                    	if(null == _domDefaultVal || typeof _domDefaultVal == 'undefined')
                    		_domDefaultVal = "";
                        val = "<span style='" + reviewValObj['dom_style'] + "' class='"+ reviewValObj['dom_class'] +"'>" + _domDefaultVal + "</span>";
                    }
                }
            } else if(val.indexOf("<img") === -1){
                val = this.html_escape(val, true);
            }

            return val;
        },
        //获取属性key:value
        gen_attr_value: function(engine,attArr) {
        	if(typeof  eval("engine.default_data."+ attArr[2]) == 'undefined')
        		return "";
            var val = eval("engine.default_data."+ attArr[1]);
            return  this.format_attribute(attArr[0], val);
        },
        //done
        format_attribute: function(name, value) {
            return ' ' + name + '="' + this.html_escape(value, true) + '"';
        },
        //mc
        arrayMatchIndexOf : function(array, item) {
        			
            for (var i = 0, ilen = array.length; i < ilen; i++) {
                if (item.indexOf(array[i]) === 0) {
                    return i;
                    break;
                }
            }
            return -1;
        },
        //done
        arrayIndexOf : function(array, item) {
            for (var i = 0, ilen = array.length; i < ilen; i++) {
                if (array[i] === item) {
                    return i;
                }
            }
            return -1;
        },
        //done
        xml_node_to_string : function(node, childs_only) {
            if (childs_only) {
                var childs = node.childNodes, r = [];
                for (var i = 0, ilen = childs.length; i < ilen; i++) {
                    r.push(this.xml_node_to_string(childs[i]));
                }
                return r.join('');
            } else {
                if (typeof XMLSerializer !== 'undefined') {
                    return (new XMLSerializer()).serializeToString(node);
                } else {
                    switch(node.nodeType) {
                    case 1: return node.outerHTML;
                    case 3: return node.data;
                    case 4: return '<![CDATA[' + node.data + ']]>';
                    case 8: return '<!-- ' + node.data + '-->';
                    }
                    throw new Error('Unknown node type ' + node.nodeType);
                }
            }
        },

        call: function(context, template, old_data, _import, callback) {
            var new_data = this.extend({}, old_data);
            new_data['__caller__'] = old_data['__template__'];
            if (callback) {
                new_data[0] = callback(context, new_data);
            }
            return context.engine._render(template, new_data);
        }
    }
};

CardXML.Element = (function($) {
    function Element(engine, node) {

        this.engine = engine;
        this.node = node;
        this.node_bu_type = "stand";//系统提供的节点类型, stand xml自身标签;stText;jsParam;colTitle;colValue
        this.tag = node.tagName;

        this.attributes = {};
        this.cus_attributes={};

        //this.tag_actions = {};
        this.actions = {};
        this.actions_done = [];

        this.children = [];
        this._top = [];
        this._bottom = [];
        this._indent = 1;
        this.process_children = true;
        this.is_void_element = ~CardXML.tools.arrayIndexOf(this.engine.void_elements, this.tag);

        var childs = this.node.childNodes;
        if (childs) {
            for (var i = 0, ilen = childs.length; i < ilen; i++) {
                this.children.push(new CardXML.Element(this.engine, childs[i]));
            }
        }

        /*
        if(this.tag === this.engine.cus_cont_tag){//bu_text   值标签属性  && this.engine.tools.arrayIndexOf(this.engine.cus_tag_types, name) !== -1
            var self = this;
            $.each(this.engine.cus_tag_types, function(i, item){
                if(typeof(node.attributes[item.toLowerCase()]) != 'undefined' ){
                    self.node_bu_type = item;
                }
            });
        }*/

        var attrs = this.node.attributes;
        if (attrs) {

            for (var j = 0, jlen = attrs.length; j < jlen; j++) {

                var attr = attrs[j];
                var name = attr.name;
                var m = name.match(new RegExp("^" + this.engine.prefix_attr + "(.+)"));
                //var mField = name.match(new RegExp("^" + (this.engine.prefix + "_field_") + "(.+)"));

                if (m) {
                    name = m[1];

                    if(attr.value && '' != attr.value){
                        this.cus_attributes[name] = attr.value;
                    }

                } else {//html dom 属性
                    this.attributes[name] = attr.value;
                }
            }

        }

        //当前标签类型
        if(this.tag === this.engine.cus_cont_tag){//bu_text
            var self = this;
            $.each(this.engine.cus_tag_types, function(i, item){
                if(self.node.attributes[item]){
                    self.node_bu_type = item;
                }
            });
        }

        //if (this.engine.preprocess_node) {
        //    this.engine.preprocess_node.call(this);
        //}
    }

    CardXML.tools.extend(Element.prototype, {

        //标签替换、拼装变量，形成函数体
        compile : function() {
            var r = [],isString = false,
            lines = this._compile().split('\n');
            for (var i = 0, ilen = lines.length; i < ilen; i++) {
                var m, line = lines[i];
                if (m = line.match(/^(\s*)\/\/@string=(.*)/)) {
                    if (isString) {
                        if (this.engine.debug) {
                            // Split string lines in indented r.push arguments
                            r.push((m[2].indexOf("\\n") != -1 ? "',\n\t" + m[1] + "'" : '') + m[2]);
                        } else {
                            r.push(m[2]);
                        }
                    } else {
                        r.push(m[1] + "r.push('" + m[2]);
                        isString = true;
                    }
                } else {
                    if (isString) {
                        r.push("');\n");
                    }
                    isString = false;
                    r.push(line + '\n');
                }
            }
            return r.join('');
        },
        //done
        _compile : function() {
            switch (this.node.nodeType) {
                case 3://Text
                case 4://CDATA Section
                    this.top_string(this.node.data);
                break;
                case 1://Element
                    this.compile_element();
            }
            var r = this._top.join('');
            if (this.process_children) {
                for (var i = 0, ilen = this.children.length; i < ilen; i++) {
                    var child = this.children[i];
                    child._indent = this._indent;
                    r += child._compile();
                }
            }
            r += this._bottom.join('');
            return r;
        },
        compile_element : function() {

            //标签动作
            if(this.engine.tools.arrayIndexOf(this.engine.cus_action_tags, this.tag.toLowerCase()) !== -1){
                this['compile_tagAction_' + this.tag.replace(this.engine.prefix_attr, '')](this.cus_attributes['var']);
            };

            //属性解析
            if (this.engine.tools.arrayIndexOf(this.engine.exclude_tags, this.tag.toLowerCase()) === -1
                && this.tag.toLowerCase() !== this.engine.cus_card_tag) {//html dom
                var tag = "<" + this.tag;
                for (var a in this.attributes) {
                   tag += this.engine.tools.gen_attribute([a, this.attributes[a]]);
                }
                this.top_string(tag);

                if (this.actions.opentag === 'true' || (!this.children.length && this.is_void_element)) {
                   this.top_string("/>");
                } else {
                   this.top_string(">");
                   this.bottom_string("</" + this.tag + ">");
                }
            } else if(this.tag.toLowerCase() === this.engine.cus_card_tag) {//全局卡片标签 'bu_card'

                var self = this;
                var varName = self.cus_attributes['name'] || self.cus_attributes['NAME'];//和值对应的变量名称
                var tag = "<div ";
                for (var a in this.cus_attributes) {
                    if(a !== 'id'){
                        tag += this.engine.tools.gen_cus_attribute(this.node, [a, this.cus_attributes[a]]);
                    }
                }
                this.top_string(tag);
                //dom id
                if(this.cus_attributes["id"]){
                    this.top("r.push(context.engine.tools.gen_id_attr(this,'"+ varName +"'));");
                }
                this.top_string(">");
                
                //添加隐藏域
                this.top_string("<input type=\"hidden\" ");
                if(this.cus_attributes["id"]){
                    this.top("r.push(context.engine.tools.gen_id_attr(this,'DATA_AUTH_ID'));");
                }
                this.top_string(" value=\"");
                this.top("r.push(context.engine.tools.gen_value(this,['DATA_AUTH_ID','" + (this.cus_attributes["func"] || "") + "','"+ (this.engine.tools.html_escape_preview(this.cus_attributes["default"], true) || "") +"']));");
                this.top_string("\">");
                
                this.bottom_string("</div>");
            } else if (this.tag.toLowerCase() === this.engine.cus_cont_tag) {//自定义值标签 'bu_text'
                var self = this;
                var varName = self.cus_attributes['name'];//和值对应的变量名称
                var tag = "<span ";

                for (var a in this.cus_attributes) {
                    if(a !== 'id'){
                        tag += this.engine.tools.gen_cus_attribute(this.node, [a, this.cus_attributes[a]]);
                    }
                }
                
                if(this.node_bu_type === 'stText'){//静态内容
                	tag += " title='" + this.attributes["stText"] +"' ";// 静态文本添加title
                }
                
                this.top_string(tag);

                //dom id
                if(this.cus_attributes["id"]){
                    this.top("r.push(context.engine.tools.gen_id_attr(this,'"+ varName +"'));");
                }
                this.top_string(">");

                //字段值类型处理，嵌入一对<span></span>
                var colValueAttrs = ["class","style","title"];
                
                if(this.node_bu_type === 'colValue'){
                    var _tag = "<span colno='"+varName+"' ";
                    for (var i=0; i< colValueAttrs.length; i++) {
                        //if(typeof this.cus_attributes[varName+"_ui"] != 'undefined')
                           _tag += this.engine.tools.gen_attr_value(this.engine, [colValueAttrs[i], (varName +"_ui['"+ colValueAttrs[i] +"']"),varName +"_ui"]);
                    }
                    this.top_string(_tag);
                    this.top_string(" >");
                    this.top("r.push(context.engine.tools.gen_value(this,['" + varName +"','" + (this.cus_attributes["func"] || "") + "','"+ (this.engine.tools.html_escape_preview(this.cus_attributes["default"], true) || "") +"']));");
                    this.top_string("</span>");

                } else {
                	
                    if(this.node_bu_type === 'stText'){//静态内容
                        this.top_string(this.attributes["stText"]);// 属性小写
                    } else {//动态内容
                        this.top("r.push(context.engine.tools.gen_value(this,['" + varName + "','" + (this.cus_attributes["func"] || "") + "','"+ (this.engine.tools.html_escape_preview(this.cus_attributes["default"], true) || "") +"']));");
                    }
                }
                this.bottom_string("</span>");
            }
       },
        //done
        format_expression : function(e) {
            if (CardXML.expressions_cache[e]) {
              return CardXML.expressions_cache[e];
            }
            var chars = e.split(''),
                isString = '',
                invar = '',
                invar_pos = 0,
                r = '';
            chars.push(' ');
            for (var i = 0, ilen = chars.length; i < ilen; i++) {
                var c = chars[i];
                if (isString.length) {
                    if (c === isString && chars[i - 1] !== "\\") {
                        isString = '';
                    }
                } else if (c === '"' || c === "'") {
                    isString = c;
                } else if (c.match(/[a-zA-Z_\$]/) && !invar.length) {
                    invar = c;
                    invar_pos = i;
                    continue;
                } else if (c.match(/\W/) && invar.length) {
                    // TODO: Should check for possible spaces before dot
                    if (chars[invar_pos - 1] !== '.' && CardXML.tools.arrayIndexOf(this.engine.reserved_words, invar) < 0) {
                        invar = this.engine.word_replacement[invar] || ("data['" + invar + "']");
                    }
                    r += invar;
                    invar = '';
                } else if (invar.length) {
                    invar += c;
                    continue;
                }
                r += c;
            }
            r = r.slice(0, -1);
            CardXML.expressions_cache[e] = r;
            return r;
        },
        format_str: function (e) {
            if (e == '0') {
                return 'data[0]';
            }
            return this.format_expression(e);
        },
        string_interpolation : function(s) {
            var _this = this;
            if (!s) {
              return "''";
            }
            function append_literal(s) {
                s && r.push(_this.engine.tools.js_escape(s));
            }

            var re = /(?:#{(.+?)}|{{(.+?)}})/g, start = 0, r = [], m;
            while (m = re.exec(s)) {
                // extract literal string between previous and current match
                append_literal(s.slice(start, re.lastIndex - m[0].length));
                // extract matched expression
                r.push('(' + this.format_str(m[2] || m[1]) + ')');
                // update position of new matching
                start = re.lastIndex;
            }
            // remaining text after last expression
            append_literal(s.slice(start));

            return r.join(' + ');
        },
        //done
        indent : function() {
            return this._indent++;
        },
        //done
        dedent : function() {
            if (this._indent !== 0) {
                return this._indent--;
            }
        },
        //done
        get_indent : function() {
            return new Array(this._indent + 1).join("\t");
        },
        //done
        top : function(s) {
            return this._top.push(this.get_indent() + s + '\n');
        },
        //done
        top_string : function(s) {
            return this._top.push(this.get_indent() + "//@string=" + this.engine.tools.js_escape(s, true) + '\n');
        },
        //done
        bottom : function(s) {
            return this._bottom.unshift(this.get_indent() + s + '\n');
        },
        bottom_string : function(s) {
            return this._bottom.unshift(this.get_indent() + "//@string=" + this.engine.tools.js_escape(s, true) + '\n');
        },

        compile_tagAction_debug : function(value) {
            this.top("debugger;");
        },
        compile_tagAction_log : function(value) {
        	if(typeof this.engine.default_data[value] != 'undefined'){
        		this.top("console.log(\"" + this.engine.default_data[value] + "\");");
        	} else {
        		this.top("console.log(\"" + value + "\");");
        	}
        	
            //this.top("console.log(\"" + this.format_expression(value) + "\");");
        }

    });
    return Element;
})($);


CardXML.Engine = (function($) {
    function Engine() {
        this.exclude_tags = ['card_template','template','bu','bu_text','bu_debug','bu_log'];//自定义标签,不需要解析
        this.prefix_attr = 'bu_';//自定义属性前缀
        this.cus_cont_tag = 'bu_text';//自定义卡片内容tag
        this.cus_action_tags = ['bu_debug', 'bu_log'];//自定义动作标签
        this.cus_card_tag = 'bu_card';//自定义整体卡片标签
        this.cus_tag_types = ['stText','jsParam','colTitle','colValue'];//自定义tag 类型:静态文本、js变量、字段标题、字段内容
        this.cus_funcs = {};//用户注册的程序池cus_action_tags
        this.debug = false;
        this.review = false;//是否空值预览
        this.review_data = {'blank_image':'card-edit-h.png', "blank_text":'内容区'};
        this.templates_resources = [];
        //this.templates = {};
        this.templateName = 'card_cont_xml';
        this.templates = {};
        this.compiled_templates = {};
        //this.extend_templates = {};
        //this.default_data = {};
        this.default_data = {};
        this.tools = CardXML.tools;
        this.jQuery = $;//window.jQuery;
        this.reserved_words = CardXML.RESERVED_WORDS.slice(0);
        this.actions_precedence = CardXML.TAG_ACTIONS_PRECEDENCE.slice(0);
        this.void_elements = CardXML.VOID_ELEMENTS.slice(0);
        this.word_replacement = CardXML.tools.extend({}, CardXML.WORD_REPLACEMENT);
        this.preprocess_node = null;
        //for (var i = 0; i < arguments.length; i++) {
        //    this.add_template(arguments[i]);
        //}
        if(arguments.length > 0){
            this.add_template(arguments[0]);
            this.review = arguments[1];
        }
    }

    CardXML.tools.extend(Engine.prototype, {
        //done
        add_template : function(template, callback) {

            var self = this;
            this.templates_resources.push(template);
            if (template.constructor === String) {
                return this.load_xml(template, function (err, xDoc) {
                    if (err) {
                        if (callback) {
                            return callback(err);
                        } else {
                            throw err;
                        }
                    }
                    self.add_template(xDoc, callback);
                });
            } else {
                this.templates[this.templateName] = template;
            }

            if (callback) {
                callback(null, template);
            }
            return true;
        },
        //done
        load_xml : function(s, callback) {

            var self = this;
            var async = !!callback;
            s = this.tools.trim(s);
            
            var tpl = this.load_xml_string(s);
            if (callback) {
                callback(null, tpl);
            }
            return tpl;
            //下面不用，直接解析xml字符串
            if (s.charAt(0) === '<') {
                var tpl = this.load_xml_string(s);
                if (callback) {
                    callback(null, tpl);
                }
                return tpl;
            } else {
                var req = this.get_xhr();
                if (this.debug) {
                    s += '?debug=' + (new Date()).getTime(); // TODO fme: do it properly in case there's already url parameters
                }
                req.open('GET', s, async);
                if (async) {
                    req.onreadystatechange = function() {
                        if (req.readyState == 4) {
                            if (req.status == 200) {
                                callback(null, self._parse_from_request(req));
                            } else {
                                callback(new Error("Can't load template, http status " + req.status));
                            }
                        }
                    };
                }
                req.send(null);
                if (!async) {
                    return this._parse_from_request(req);
                }
            }
        },
        //done
        _parse_from_request: function(req) {
            var xDoc = req.responseXML;
            if (xDoc) {
                if (!xDoc.documentElement) {
                    throw new Error("CardXML: This xml document has no root document : " + xDoc.responseText);
                }
                if (xDoc.documentElement.nodeName == "parsererror") {
                    throw new Error("CardXML: Could not parse document :" + xDoc.documentElement.childNodes[0].nodeValue);
                }
                return xDoc;
            } else {
                return this.load_xml_string(req.responseText);
            }
        },
        //done
        load_xml_string : function(s) {

            if (window.DOMParser) {
                var dp = new DOMParser();
                var r = dp.parseFromString(s, "text/xml");
                if (r.body && r.body.firstChild && r.body.firstChild.nodeName == 'parsererror') {
                    throw new Error("CardXML: Could not parse document :" + r.body.innerText);
                }
                return r;
            }
            var xDoc;
            try {
                xDoc = new ActiveXObject("MSXML2.DOMDocument");
            } catch (e) {
                throw new Error("Could not find a DOM Parser: " + e.message);
            }
            xDoc.async = false;
            xDoc.preserveWhiteSpace = true;
            xDoc.loadXML(s);
            return xDoc;
        },
        has_template : function(template) {
            return !!this.templates[template];
        },
        //done
        get_xhr : function() {
            if (window.XMLHttpRequest) {
                return new window.XMLHttpRequest();
            }
            try {
                return new ActiveXObject('MSXML2.XMLHTTP.3.0');
            } catch (e) {
                throw new Error("Could not get XHR");
            }
        },
        //done
        render : function(data) {

            data = data || {};
            CardXML.tools.extend(this.default_data, data);
            var r = this._render(this.templateName, this.default_data);
            return r;
        },
        _render : function(template, data) {
            if (this.compiled_templates[template]) {
                return this.compiled_templates[template].apply(this, [data || {}]);
            } else if (this.templates[template]) {

                var code = this.compile(this.templates[template]), tcompiled;
                        try {
                            tcompiled = new Function(['data'], code);
                        } catch (error) {
                            if (this.debug && window.console) {
                                console.log(code);
                            }
                            this.tools.exception("Error evaluating template: " + error, { template: name });
                        }
                        if (!tcompiled) {
                            this.tools.exception("Error evaluating template: (IE?)" + error, { template: name });
                        }
                        this.compiled_templates[template] = tcompiled;
                        return this.render(data);
                    } else {
                        return this.tools.exception("Template '" + template + "' not found");
                    }
        },
        //done
        compile : function(node) {
            var e = new CardXML.Element(this, node);
            //var template = node.getAttribute(this.prefix + '-name');
            return  "   /* 'this' refers to CardXML.Engine instance */\n" +
                    "   var context = { engine : this, template : " + (this.tools.js_escape(this.templateName)) + " };\n" +
                    "   data = data || {};\n" +
                    "   data['__template__'] = '" + this.templateName + "';\n" +
                    "   var r = [];\n" +
                    "   /* START TEMPLATE */" +
                    (this.debug ? "" : " try {\n") +
                    (e.compile()) + "\n" +
                    "   /* END OF TEMPLATE */" +
                    (this.debug ? "" : " } catch(error) {\n" +
                    "       if (console && console.exception) console.exception(error);\n" +
                    "       context.engine.tools.exception('Runtime Error: ' + error, context);\n") +
                    (this.debug ? "" : "   }\n") +
                    " var res = r.join('');\n" +
                    " return res;";
        },
        //用户程序注册
        registerFunc: function(funcName, func){
            if(typeof funcName === 'undefined' || typeof func === 'undefined'){
                return this.tools.exception(" funcName or funcBody is undefined ");
            }
            this.cus_funcs[funcName] = func;
        },



        extend : function(template, extend_node) {
            var jQuery = this.jQuery;
            if (!jQuery) {
                return this.tools.exception("Can't extend template " + template + " without jQuery");
            }
            var template_dest = this.templates[template];
            for (var i = 0, ilen = extend_node.childNodes.length; i < ilen; i++) {
                var child = extend_node.childNodes[i];
                if (child.nodeType === 1) {
                    var jquery = child.getAttribute(this.prefix + '-jquery'),
                        operation = child.getAttribute(this.prefix + '-operation'),
                        target,
                        error_msg = "Error while extending template '" + template;
                    if (jquery) {
                        target = jQuery(jquery, template_dest);
                        if (!target.length && window.console) {
                            console.debug('Can\'t find "'+jquery+'" when extending template '+template);
                        }
                    } else {
                        this.tools.exception(error_msg + "No expression given");
                    }
                    error_msg += "' (expression='" + jquery + "') : ";
                    if (operation) {
                        var allowed_operations = "append,prepend,before,after,replace,inner,attributes".split(',');
                        if (this.tools.arrayIndexOf(allowed_operations, operation) == -1) {
                            this.tools.exception(error_msg + "Invalid operation : '" + operation + "'");
                        }
                        operation = {'replace' : 'replaceWith', 'inner' : 'html'}[operation] || operation;
                        if (operation === 'attributes') {
                            jQuery('attribute', child).each(function () {
                                var attrib = jQuery(this);
                                target.attr(attrib.attr('name'), attrib.text());
                            });
                        } else {
                            target[operation](child.cloneNode(true).childNodes);
                        }
                    } else {
                        try {
                            var f = new Function(['$', 'document'], this.tools.xml_node_to_string(child, true));
                        } catch(error) {
                            return this.tools.exception("Parse " + error_msg + error);
                        }
                        try {
                            f.apply(target, [jQuery, template_dest.ownerDocument]);
                        } catch(error) {
                            return this.tools.exception("Runtime " + error_msg + error);
                        }
                    }
                }
            }
        }
    });
    return Engine;
})($);

