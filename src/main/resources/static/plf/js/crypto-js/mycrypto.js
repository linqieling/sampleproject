/**
 * 生成sign
 * @param appKey
 * @param paramMap
 * @returns
 */
function getSignature(appKey,paramMap){
	var arrayObj=Array.from(paramMap);
	arrayObj.sort(function(a,b){return a[0].localeCompare(b[0])});
	var result = new Map(arrayObj.map(i => [i[0], i[1]]));
	var baseString = "";
	result.forEach(function(value,key){
	if(value!=null&&key!=null&&"sign"!=key.trim()){
		baseString = baseString + key.trim() + "=" + encodeURI(value, "UTF-8") +"&";
	}
	});
	if(baseString!=""){
		baseString = baseString + "app_key=" +appKey;
    }
	return CryptoJS.MD5(baseString).toString().toUpperCase();
}

/**
 * 生成随机或者指定位数的英文数字组合
 * @param {boolean} randomFlag	是否是随机生成位数
 * @param {number} min 			生成随机位数的最小数
 * @param {number} max			生成随机位数的最大数
 * @return {string}				返回生成的英文数字组合
*/
function randomWord(randomFlag, min, max){
	let str = '',
		range = min,	// 默认赋值为第二个参数，如果是随机产生位数会通过下面的if改变。
		arr = ['0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'];

	// 随机产生
	if (randomFlag) {
		range = Math.round(Math.random() * (max - min)) + min;
	}
	for (let i = 0; i < range; i++) {
		let index = Math.round(Math.random() * (arr.length - 1));
		str += arr[index];
	}
	return str;
}


/**
 * 获取秒级的时间戳
 *
 * @param date
 * @return
 */
function getSecondTimestamp()
{
	return Date.parse(new Date())/1000;
}
        