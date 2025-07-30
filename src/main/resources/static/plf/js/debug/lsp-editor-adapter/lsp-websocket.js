const WS_CONFIG = {
  /**最大重连次数 */
  reconnectLimit: Infinity,
  /**接受最大ping次数，还没响应就断掉 */
  rePingLimit: 3,
  /**每次重连间隔 */
  reconnectInterval: 5 * 1000,
  /**心跳间隔 */
  heartbeatInterval: 30 * 1000,
  /**心跳超时时间 */
  heartbeatTimeout: 20 * 1000,
};

const CLOSE_REASON = 'forceExit';

const { reconnectInterval, heartbeatInterval, reconnectLimit, heartbeatTimeout, rePingLimit } = WS_CONFIG;


class McWebSocket {
  /**ws地址 */
  url;

  /**ws协议 */
  protocols;

  /**ws实例 */
  socket;

  /** 回调列表 */
  callbackMap;

  /**当前重连数量 */
  reconnectCount = 1;

  /**心跳定时器 */
  heartbeatIntervalRef = null;

  /**心跳超时定时 */
  heartbeatTimeoutRef = null;

  /**心跳重试次数 */
  pingTryCount = 1;

  /**心跳数据内容 */
  pingData;

  _onopen;

  _onmessage;

  _onerror;

  _onClose;

  constructor(...args) {
    const pingData = args.pop();
    const [url, protocols] = args;
    this.url = url;
    this.protocols = protocols;
    this.callbackMap = {};
    this.pingData = pingData;

    this.init();
  }

  /**获取ws连接状态 */
  get readyState() {
    return this.socket?.readyState;
  }

  get OPEN() {
    return this.socket.OPEN;
  }

  get CLOSING() {
    return this.socket.CLOSING;
  }

  get CONNECTING() {
    return this.socket.CONNECTING;
  }

  get CLOSED() {
    return this.socket.CLOSED;
  }

  get onopen() {
    return this._onopen;
  }

  set onopen(cb) {
    this._onopen = cb;
  }

  get onmessage() {
    return this._onmessage;
  }

  set onmessage(cb) {
    this._onmessage = cb;
  }

  get onerror() {
    return this._onerror;
  }

  set onerror(cb) {
    this._onerror = cb;
  }

  get onclose() {
    return this._onClose;
  }

  set onclose(cb) {
    this._onClose = cb;
  }

  bindFn(ns) {
    return (...args) => {
      this.callbackMap[ns]?.forEach((fn) => fn(...args));
    };
  }

  init() {
    this.socket = new WebSocket(this.url, this.protocols);
    /**监听ws关闭 */
    this.socket.addEventListener('close', (event) => {
      console.log('ws is closed', event);
      this.bindFn('close')(event);
      this._onClose?.(event);
      /**reason===CLOSE_REASON 不在重连 */
      event.reason !== CLOSE_REASON && this.reconnect();
    });

    /**监听ws成功连接 */
    this.socket.addEventListener('open', (event) => {
      console.log('ws open success');
      this.bindFn('open')(event);
      this._onopen?.(event);
      this.startHeartBeat();
    });

    /**监听响应 */
    this.socket.addEventListener('error', (event) => {
      console.log('ws is error', event);
      this.bindFn('error')(event);
      this._onerror?.(event);
    });

    /**监听响应 */
    this.socket.addEventListener('message', (event) => {
      try {
        const res = JSON.parse(event.data);
        const type = res?.payload?.type;
        if (type !== 'heartbeat') {
          this.bindFn('message')(event);
          this._onmessage?.(event);
        }
      } finally {
        clearTimeout(this.heartbeatTimeoutRef);
        this.heartbeatTimeoutRef = null;
        this.pingTryCount = 1;
      }
    });

    this.reconnectCount = 1;
  }

  addEventListener(targetNamespace, callback) {

    if (!this.callbackMap?.[targetNamespace]) {
      this.callbackMap[targetNamespace] = [];
    }
    const index = this.callbackMap?.[targetNamespace].push(callback);

    return {
      clean: () => {
        const recentCallbacks = this.callbackMap?.[targetNamespace];
        recentCallbacks?.splice(index - 1, 1);
        callback = null;
      },
    };
  }

  /**重连 */
  reconnect() {
    this.stopHeartBeat();
    if (this.reconnectCount <= reconnectLimit) {
      this.reconnectCount++;
      setTimeout(() => {
        this.init();
      }, reconnectInterval);
    } else {
      console.log(`reconnect limit ${reconnectLimit}, current count is ${this.reconnectCount}, not allow reconnect`);
    }
  }

  /**停止心跳 */
  stopHeartBeat() {
    if (this.heartbeatIntervalRef) {
      clearInterval(this.heartbeatIntervalRef);
      this.heartbeatIntervalRef = null;
    }
    if (this.heartbeatTimeoutRef) {
      clearTimeout(this.heartbeatTimeoutRef);
      this.heartbeatTimeoutRef = null;
    }
  }

  /**开始心跳 */
  startHeartBeat() {
    this.heartbeatIntervalRef = setInterval(() => {
      const data = this.pingData;
      if (this.socket.readyState === 1 && data) {
        this.socket.send(data);
        this.heartbeatTimeoutRef = setTimeout(() => {
          if (this.pingTryCount >= rePingLimit) {
            this.stopHeartBeat();
            this.socket.close();
          } else {
            this.pingTryCount++;
          }
        }, heartbeatTimeout);
      }
    }, heartbeatInterval);
  }

  /**关闭 */
  close() {
    this.socket.close(1000, CLOSE_REASON);
  }

  /**消息发送 */
  send(response) {
    this.socket.send(response);
  }
}

window['McWebSocket']=McWebSocket;