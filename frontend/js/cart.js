/**
 * 购物车模块 (用于 cart.html)
 *
 * 使用 Pinia 风格的 useCartStore 管理全局状态
 * 功能: 列表展示、数量修改、删除、清空购物车、结算下单
 */

// 获取购物车 Store 实例
var cartStore = useCartStore;

// ==================== 渲染 ====================

/** 渲染购物车列表 */
function renderCart() {
  var container = document.getElementById('cartContent');
  var summary = document.getElementById('cartSummary');

  // 加载中
  if (cartStore.state.loading) {
    container.innerHTML = '<div style="text-align:center;padding:40px;color:#999;">加载中...</div>';
    return;
  }

  // 空购物车
  if (cartStore.isEmpty) {
    container.innerHTML = '<div class="cart-empty">' +
      '<div class="icon">🛒</div>' +
      '<p>购物车是空的</p>' +
      '<a href="index.html" style="color:var(--primary);">去逛逛</a>' +
    '</div>';
    summary.style.display = 'none';
    return;
  }

  // 渲染商品列表
  var items = cartStore.state.items;
  var html = '<div class="cart-table"><table>' +
    '<thead><tr><th>商品</th><th>单价</th><th>数量</th><th>小计</th><th>操作</th></tr></thead>' +
    '<tbody>';

  items.forEach(function(item) {
    var subtotal = Number(item.price) * item.quantity;
    html += '<tr data-id="' + item.id + '">' +
      '<td><strong>' + item.name + '</strong>' +
        (item.stock < 10 ? ' <span class="badge badge-danger">库存紧张</span>' : '') +
      '</td>' +
      '<td>¥' + Number(item.price).toFixed(2) + '</td>' +
      '<td><input type="number" class="qty-input" value="' + item.quantity + '" min="1" max="' + item.stock + '" ' +
        'onchange="handleUpdateQty(' + item.id + ', this.value)" style="width:70px;"></td>' +
      '<td>¥' + subtotal.toFixed(2) + '</td>' +
      '<td><button class="btn btn-danger btn-sm" onclick="handleRemoveItem(' + item.id + ')">删除</button></td>' +
    '</tr>';
  });

  html += '</tbody></table></div>';
  container.innerHTML = html;

  // 更新合计 (使用 getter)
  document.getElementById('totalAmount').textContent = '¥' + cartStore.totalAmount.toFixed(2);
  document.getElementById('cartCount').textContent = cartStore.totalCount;
  summary.style.display = '';
}

// ==================== 事件处理 ====================

/** 更新数量 */
async function handleUpdateQty(cartId, qty) {
  var num = parseInt(qty);
  if (isNaN(num) || num < 1) {
    alert('数量不合法');
    renderCart();
    return;
  }
  var result = await cartStore.updateQuantity(cartId, num);
  if (!result.success) {
    alert(result.message);
  }
  renderCart();
}

/** 删除商品 */
async function handleRemoveItem(cartId) {
  if (!confirm('确定要移除该商品吗？')) return;
  await cartStore.removeItem(cartId);
  renderCart();
}

/** 清空购物车 */
async function handleClearCart() {
  if (!confirm('确定要清空购物车吗？此操作不可撤销。')) return;

  var btn = document.getElementById('btnClearCart');
  btn.disabled = true;
  btn.textContent = '清空中...';

  var result = await cartStore.clearCart();
  alert(result.message);

  btn.disabled = false;
  btn.textContent = '清空购物车';
  renderCart();
}

/** 结算下单 */
async function handleCheckout() {
  if (cartStore.isEmpty) {
    alert('购物车为空');
    return;
  }
  if (!confirm('确认提交订单吗？')) return;

  var btn = document.getElementById('btnCheckout');
  btn.disabled = true;
  btn.textContent = '提交中...';

  var result = await cartStore.checkout();

  if (result.success) {
    // 下单成功，跳转到成功页面
    window.location.href = 'order-success.html?orderNo=' + result.orderId + '&amount=' + result.totalAmount;
  } else {
    alert(result.message);
    btn.disabled = false;
    btn.textContent = '去结算';
  }
}

// ==================== 初始化 ====================

document.addEventListener('DOMContentLoaded', async function() {
  // 登录守卫
  if (typeof requireAuth === 'function') {
    if (!await requireAuth()) return;
  }

  // 订阅状态变化，自动重新渲染
  cartStore.$subscribe(function() {
    renderCart();
  });

  // 加载购物车数据
  await cartStore.loadCart();
  renderCart();
});
