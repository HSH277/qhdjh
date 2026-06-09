/**
 * store.js — Pinia 风格的全局状态管理
 *
 * 设计理念:
 * - 借鉴 Pinia 的 defineStore 模式
 * - 使用发布-订阅模式实现响应式
 * - 支持 state / getters / actions 三要素
 * - 支持多组件共享状态
 *
 * Pinia 核心概念:
 * 1. State: 响应式数据状态
 * 2. Getters: 计算属性 (缓存)
 * 3. Actions: 业务方法 (同步/异步)
 */

// ==================== Store 工厂函数 ====================

/**
 * 创建一个 Pinia 风格的 Store
 * @param {string} id - Store 唯一标识
 * @param {object} options - { state, getters, actions }
 * @returns {object} Store 实例
 */
function defineStore(id, options) {
  // 存储所有 Store 实例
  if (!window.__stores__) window.__stores__ = {};

  // 如果已创建，直接返回
  if (window.__stores__[id]) return window.__stores__[id];

  const store = {
    _id: id,
    _state: {},
    _listeners: [],
    _getters: {},

    // ==================== State ====================
    /**
     * 获取 state (响应式)
     * 外部通过 store.state 访问
     */
    get state() {
      return this._state;
    },

    /**
     * 批量更新 state
     * @param {object} newState - 新状态
     */
    $patch(newState) {
      for (const key in newState) {
        if (newState.hasOwnProperty(key)) {
          this._state[key] = newState[key];
        }
      }
      this._notify();
    },

    /**
     * 重置 state 到初始值
     */
    $reset() {
      const initialState = options.state ? options.state() : {};
      for (const key in initialState) {
        this._state[key] = initialState[key];
      }
      this._notify();
    },

    // ==================== 订阅 ====================
    /**
     * 订阅状态变化
     * @param {function} listener - 回调函数
     * @returns {function} 取消订阅函数
     */
    $subscribe(listener) {
      this._listeners.push(listener);
      return function () {
        const idx = this._listeners.indexOf(listener);
        if (idx > -1) this._listeners.splice(idx, 1);
      }.bind(this);
    },

    /**
     * 通知所有订阅者
     */
    _notify() {
      this._listeners.forEach(function (fn) {
        fn(this._state);
      }.bind(this));
    },

    // ==================== Getters (计算属性) ====================
    /**
     * 获取 getter 值 (带缓存)
     */
    _getGetter(name) {
      if (!this._getters[name]) {
        var getterFn = options.getters[name];
        if (getterFn) {
          this._getters[name] = getterFn.call(this, this._state);
        }
      }
      return this._getters[name];
    }
  };

  // 初始化 state
  var initialState = options.state ? options.state() : {};
  for (var key in initialState) {
    if (initialState.hasOwnProperty(key)) {
      store._state[key] = initialState[key];
    }
  }

  // 绑定 getters 到 store (带缓存清除)
  if (options.getters) {
    for (var getterName in options.getters) {
      if (options.getters.hasOwnProperty(getterName)) {
        (function (name) {
          Object.defineProperty(store, name, {
            get: function () {
              // 每次状态变化时清除 getter 缓存
              return this._getGetter(name);
            }.bind(store)
          });
        })(getterName);
      }
    }

    // 状态变化时清除 getter 缓存
    store.$subscribe(function () {
      store._getters = {};
    });
  }

  // 绑定 actions 到 store
  if (options.actions) {
    for (var actionName in options.actions) {
      if (options.actions.hasOwnProperty(actionName)) {
        store[actionName] = options.actions[actionName].bind(store);
      }
    }
  }

  // 注册到全局
  window.__stores__[id] = store;
  return store;
}

// ==================== 购物车 Store ====================

const useCartStore = defineStore('cart', {

  // ==================== State ====================
  state: function () {
    return {
      items: [],        // 购物车商品列表
      loading: false,   // 加载状态
      initialized: false // 是否已初始化
    };
  },

  // ==================== Getters ====================
  getters: {
    /** 购物车商品数量 */
    totalCount: function (state) {
      return state.items.reduce(function (sum, item) {
        return sum + item.quantity;
      }, 0);
    },

    /** 购物车总金额 */
    totalAmount: function (state) {
      return state.items.reduce(function (sum, item) {
        return sum + (Number(item.price) * item.quantity);
      }, 0);
    },

    /** 购物车是否为空 */
    isEmpty: function (state) {
      return state.items.length === 0;
    }
  },

  // ==================== Actions ====================
  actions: {

    /** 加载购物车数据 (从后端获取) */
    loadCart: async function () {
      this.$patch({ loading: true });
      try {
        var res = await api.getCart();
        if (res.code === 200) {
          this.$patch({ items: res.data || [], loading: false, initialized: true });
        } else {
          this.$patch({ items: [], loading: false, initialized: true });
        }
      } catch (e) {
        this.$patch({ items: [], loading: false, initialized: true });
      }
    },

    /** 添加商品到购物车 */
    addItem: async function (productId, quantity) {
      quantity = quantity || 1;
      var res = await api.addToCart({ product_id: productId, quantity: quantity });
      if (res.code === 200) {
        await this.loadCart(); // 重新加载
        return { success: true, message: '已添加到购物车' };
      }
      return { success: false, message: res.message };
    },

    /** 更新商品数量 */
    updateQuantity: async function (cartId, quantity) {
      if (quantity < 1) return { success: false, message: '数量不合法' };
      var res = await api.updateCartItem(cartId, { quantity: quantity });
      if (res.code === 200) {
        await this.loadCart();
        return { success: true };
      }
      return { success: false, message: res.message };
    },

    /** 删除单个商品 */
    removeItem: async function (cartId) {
      var res = await api.removeCartItem(cartId);
      if (res.code === 200) {
        await this.loadCart();
        return { success: true };
      }
      return { success: false, message: res.message };
    },

    /** 清空购物车 */
    clearCart: async function () {
      this.$patch({ loading: true });
      var items = this.state.items.slice(); // 复制数组
      var allSuccess = true;

      for (var i = 0; i < items.length; i++) {
        var res = await api.removeCartItem(items[i].id);
        if (res.code !== 200) {
          allSuccess = false;
        }
      }

      this.$patch({ items: [], loading: false });
      return { success: allSuccess, message: allSuccess ? '购物车已清空' : '部分商品删除失败' };
    },

    /** 结算下单 */
    checkout: async function () {
      this.$patch({ loading: true });
      var res = await api.createOrder();
      this.$patch({ loading: false });

      if (res.code === 200) {
        this.$patch({ items: [] });
        return { success: true, orderId: res.data.order_id, totalAmount: res.data.total_amount };
      }
      return { success: false, message: res.message };
    }
  }
});
