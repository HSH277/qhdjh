/**
 * 促销标签子组件 (PromotionTag)
 *
 * 功能:
 * 1. 接收父组件传入的促销信息 (promotion 对象)
 * 2. 根据促销类型显示不同样式的标签
 * 3. 支持多种促销类型: 满减、折扣、秒杀、新品
 *
 * 父子传值方式:
 * - 父组件通过 HTML 属性 data-promotion 传递 JSON 字符串
 * - 子组件通过 attributeChangedCallback 监听属性变化
 * - 也可以通过 JS 直接调用 component.setData(obj) 传值
 */
class PromotionTag extends HTMLElement {

  // 监听的属性列表
  static get observedAttributes() {
    return ['data-promotion'];
  }

  constructor() {
    super();
    this._promotion = null;
    this.attachShadow({ mode: 'open' });
  }

  /**
   * 组件挂载到 DOM 时触发
   * 父组件传值后，子组件在此渲染
   */
  connectedCallback() {
    this.render();
  }

  /**
   * 属性变化时触发 (父组件通过属性传值)
   * @param {string} name - 属性名
   * @param {string} oldValue - 旧值
   * @param {string} newValue - 新值
   */
  attributeChangedCallback(name, oldValue, newValue) {
    if (name === 'data-promotion' && newValue) {
      try {
        this._promotion = JSON.parse(newValue);
        this.render();
      } catch (e) {
        console.error('[PromotionTag] 解析促销数据失败:', e);
      }
    }
  }

  /**
   * 父组件直接调用此方法传值 (JS 方式)
   * @param {object} promotion - 促销信息对象
   */
  setData(promotion) {
    this._promotion = promotion;
    this.render();
  }

  /**
   * 渲染组件
   * 根据促销类型显示不同标签
   */
  render() {
    if (!this._promotion) {
      this.shadowRoot.innerHTML = '';
      return;
    }

    const promo = this._promotion;
    const type = promo.type || 'default';
    const text = promo.text || '促销';
    const detail = promo.detail || '';

    // 不同促销类型的样式配置
    const styles = {
      discount:  { bg: '#fee2e2', color: '#dc2626', icon: '🏷️', label: '折扣' },
      fullcut:   { bg: '#dbeafe', color: '#2563eb', icon: '🎫', label: '满减' },
      flashsale: { bg: '#fef3c7', color: '#d97706', icon: '⚡', label: '秒杀' },
      new:       { bg: '#dcfce7', color: '#16a34a', icon: '🆕', label: '新品' },
      default:   { bg: '#f3e8ff', color: '#7c3aed', icon: '🎉', label: '优惠' }
    };

    const style = styles[type] || styles.default;

    this.shadowRoot.innerHTML = `
      <style>
        :host {
          display: inline-block;
          margin-bottom: 12px;
        }
        .promo-tag {
          display: inline-flex;
          align-items: center;
          gap: 6px;
          padding: 6px 14px;
          border-radius: 20px;
          font-size: 13px;
          font-weight: 600;
          background: ${style.bg};
          color: ${style.color};
          border: 1px solid ${style.color}33;
          animation: slideIn 0.3s ease;
        }
        .promo-tag .icon {
          font-size: 14px;
        }
        .promo-tag .detail {
          font-weight: 400;
          opacity: 0.8;
          font-size: 12px;
        }
        @keyframes slideIn {
          from { opacity: 0; transform: translateY(-8px); }
          to { opacity: 1; transform: translateY(0); }
        }
      </style>
      <div class="promo-tag">
        <span class="icon">${style.icon}</span>
        <span class="label">${text}</span>
        ${detail ? '<span class="detail">| ' + detail + '</span>' : ''}
      </div>
    `;
  }
}

// 注册自定义元素
customElements.define('promotion-tag', PromotionTag);
