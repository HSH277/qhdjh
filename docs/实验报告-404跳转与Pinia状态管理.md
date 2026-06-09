# 实验报告 — 404页面跳转与Pinia购物车状态管理

---

## 一、实验任务与要求

### 1.1 实验任务

在电商前端工程中实现页面跳转优化和全局状态管理。

### 1.2 具体要求

1. **404 页面跳转**: 添加 404 错误页面，实现自动跳转和手动返回功能
2. **下单成功跳转**: 下单成功后跳转到专门的成功页面，展示订单信息
3. **Pinia 状态管理**: 配置 Pinia 风格的全局状态管理，定义购物车 Store
4. **购物车功能**: 实现购物车基本功能（添加、删除、计算总价）并在购物车页面增加"清空购物车"按钮

---

## 二、实验工具

| 工具 | 版本 | 用途 |
|------|------|------|
| HTML5 | - | 页面结构 |
| CSS3 | - | 样式设计 |
| JavaScript (ES6+) | - | 交互逻辑 |
| Pinia (设计模式) | - | 全局状态管理 |
| VS Code | - | 开发工具 |
| Chrome DevTools | - | 调试工具 |

> **说明**: 本项目使用原生 JS 开发，Pinia 作为 Vue.js 的状态管理库无法直接使用。
> 本实验借鉴 Pinia 的 `defineStore` 设计理念，实现了 Pinia 风格的响应式 Store。

---

## 三、实验分析与设计

### 3.1 404 页面设计

```
用户访问不存在的页面
  → 显示 404 错误页面
  → 5 秒倒计时自动跳转到首页
  → 用户可点击按钮立即跳转
```

### 3.2 下单成功跳转设计

```
用户点击"去结算"
  → 调用下单 API
  → 成功 → 跳转 order-success.html?orderNo=xxx&amount=xxx
  → 失败 → 提示错误信息
```

### 3.3 Pinia 状态管理模式

**Pinia 核心概念**:
- **State**: 响应式数据状态
- **Getters**: 计算属性（缓存）
- **Actions**: 业务方法（同步/异步）

**实现方案**: 使用发布-订阅模式实现响应式

```
┌─────────────────────────────────────────────┐
│  useCartStore (Pinia 风格 Store)              │
│                                              │
│  State:                                      │
│    - items: []        购物车商品列表           │
│    - loading: false   加载状态                │
│    - initialized: false 是否已初始化          │
│                                              │
│  Getters:                                    │
│    - totalCount       商品总数量 (计算属性)    │
│    - totalAmount      总金额 (计算属性)        │
│    - isEmpty          是否为空 (计算属性)      │
│                                              │
│  Actions:                                    │
│    - loadCart()       加载购物车              │
│    - addItem()        添加商品                │
│    - updateQuantity() 更新数量                │
│    - removeItem()     删除商品                │
│    - clearCart()      清空购物车              │
│    - checkout()       结算下单                │
│                                              │
│  Subscribe:                                  │
│    - $subscribe()     订阅状态变化            │
│    - $patch()         批量更新状态            │
│    - $reset()         重置状态                │
└──────────────┬──────────────────────────────┘
               │
    ┌──────────▼──────────┐
    │  组件 (cart.html)    │
    │  store.$subscribe()  │
    │  → 自动重新渲染       │
    └─────────────────────┘
```

### 3.4 defineStore 工厂函数

```javascript
function defineStore(id, options) {
  var store = {
    _state: {},        // 状态数据
    _listeners: [],    // 订阅者列表
    _getters: {},      // getter 缓存

    get state() { return this._state; },

    $patch(newState) { /* 批量更新 + 通知 */ },
    $reset() { /* 重置到初始值 */ },
    $subscribe(fn) { /* 订阅状态变化 */ }
  };

  // 绑定 getters (带缓存)
  // 绑定 actions
  return store;
}
```

---

## 四、实验过程

### 4.1 添加 404 页面

**文件**: `404.html`

核心功能:
- 显示 404 错误码和友好提示
- 5 秒倒计时自动跳转到首页
- 提供"返回首页"和"返回上一页"按钮
- 用户点击按钮时取消自动跳转

```javascript
// 自动跳转倒计时
let seconds = 5;
const timer = setInterval(function() {
  seconds--;
  if (seconds <= 0) {
    clearInterval(timer);
    window.location.href = 'index.html';
  }
}, 1000);
```

### 4.2 添加下单成功跳转

**文件**: `order-success.html`

核心功能:
- 显示订单编号、金额、状态、下单时间
- 提供"查看订单"和"继续购物"按钮
- 5 秒后自动跳转到订单页面

```javascript
// 跳转到成功页面
window.location.href = 'order-success.html?orderNo=' + orderId + '&amount=' + totalAmount;
```

### 4.3 实现 Pinia 风格的 Store

**文件**: `store.js`

**(1) defineStore 工厂函数**

```javascript
function defineStore(id, options) {
  var store = {
    _state: {},
    _listeners: [],
    _getters: {},

    // 响应式状态访问
    get state() { return this._state; },

    // 批量更新 + 通知订阅者
    $patch(newState) {
      for (var key in newState) this._state[key] = newState[key];
      this._notify();
    },

    // 订阅状态变化
    $subscribe(listener) {
      this._listeners.push(listener);
      return function() { /* 取消订阅 */ };
    },

    // 通知所有订阅者
    _notify() {
      this._listeners.forEach(fn => fn(this._state));
    }
  };
  return store;
}
```

**(2) 购物车 Store 定义**

```javascript
const useCartStore = defineStore('cart', {
  state: () => ({
    items: [],
    loading: false,
    initialized: false
  }),

  getters: {
    totalCount: (state) => state.items.reduce((sum, item) => sum + item.quantity, 0),
    totalAmount: (state) => state.items.reduce((sum, item) => sum + (item.price * item.quantity), 0),
    isEmpty: (state) => state.items.length === 0
  },

  actions: {
    async loadCart() { ... },
    async addItem(productId, quantity) { ... },
    async updateQuantity(cartId, quantity) { ... },
    async removeItem(cartId) { ... },
    async clearCart() { ... },
    async checkout() { ... }
  }
});
```

### 4.4 实现购物车功能

**文件**: `cart.js`

**(1) 清空购物车功能**

```javascript
async function handleClearCart() {
  if (!confirm('确定要清空购物车吗？')) return;
  var result = await cartStore.clearCart();
  alert(result.message);
  renderCart();
}
```

Store 中的 clearCart 实现:
```javascript
clearCart: async function() {
  var items = this.state.items.slice();
  for (var i = 0; i < items.length; i++) {
    await api.removeCartItem(items[i].id);
  }
  this.$patch({ items: [] });
}
```

**(2) 状态订阅自动渲染**

```javascript
// 订阅状态变化，自动重新渲染
cartStore.$subscribe(function() {
  renderCart();
});
```

**(3) 下单成功跳转**

```javascript
var result = await cartStore.checkout();
if (result.success) {
  window.location.href = 'order-success.html?orderNo=' + result.orderId;
}
```

### 4.5 文件引用顺序

```html
<!-- store.js 必须在 api.js 之前加载 -->
<script src="js/store.js"></script>
<script src="js/api.js"></script>
<script src="js/auth.js"></script>
<script src="js/cart.js"></script>
```

---

## 五、实验总结

### 5.1 实验成果

1. **404 页面**: 实现了友好的 404 错误页面，支持自动跳转和手动返回
2. **下单成功跳转**: 下单成功后跳转到专门的成功页面，展示订单信息
3. **Pinia 状态管理**: 实现了 Pinia 风格的 `defineStore` 工厂函数，支持 state/getters/actions/subscribe
4. **购物车功能**: 完整实现了添加、删除、修改数量、计算总价、清空购物车、结算下单

### 5.2 Pinia 设计模式要点

| 概念 | Pinia 原生 | 本项目实现 |
|------|-----------|-----------|
| State | `ref()` / `reactive()` | 普通对象 + `$patch()` |
| Getters | `computed()` | Object.defineProperty getter + 缓存 |
| Actions | 普通函数 | `bind(store)` 绑定上下文 |
| Subscribe | `$subscribe()` | 发布-订阅模式 |
| 组件绑定 | `useStore()` | `defineStore()` 全局注册 |

### 5.3 状态管理流程

```
用户操作 (添加/删除/清空)
  → 调用 Store Action
  → Action 调用后端 API
  → Action 调用 $patch() 更新 State
  → $patch() 触发 _notify()
  → _notify() 调用所有订阅者
  → 订阅者 (renderCart) 重新渲染页面
```

### 5.4 遇到的问题与解决

| 问题 | 解决方案 |
|------|---------|
| Pinia 依赖 Vue，无法在原生 JS 中使用 | 参考 Pinia 设计理念，实现 defineStore 工厂函数 |
| Getter 缓存需要随状态变化清除 | 在 $subscribe 中清除 _getters 缓存 |
| 清空购物车需要逐个删除 | 使用 for 循环逐个调用 API，最后批量更新状态 |
| 下单成功后购物车状态不同步 | checkout 成功后调用 $patch({ items: [] }) 清空本地状态 |

### 5.5 改进方向

1. 使用 Proxy 实现真正的响应式数据绑定
2. 添加 localStorage 持久化，刷新页面不丢失状态
3. 实现 Pinia 的 `mapState` / `mapActions` 辅助函数
4. 添加购物车商品数量角标实时更新
