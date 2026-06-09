/**
 * 倒计时子组件 (CountdownTimer)
 *
 * 功能:
 * 1. 接收父组件传入的结束时间 (endTime)
 * 2. 实时显示倒计时 (天:时:分:秒)
 * 3. 倒计时结束时显示"已结束"并触发事件
 * 4. 组件销毁时自动清除定时器
 *
 * 父子传值方式:
 * - 父组件通过 HTML 属性 data-end-time 传递结束时间戳
 * - 子组件通过 attributeChangedCallback 监听属性变化
 * - 也可以通过 JS 直接调用 component.setEndTime(timestamp) 传值
 */
class CountdownTimer extends HTMLElement {

  // 监听的属性列表
  static get observedAttributes() {
    return ['data-end-time'];
  }

  constructor() {
    super();
    this._endTime = null;
    this._timer = null;
    this.attachShadow({ mode: 'open' });
  }

  /**
   * 组件挂载到 DOM 时触发
   */
  connectedCallback() {
    this.render();
    if (this._endTime) {
      this.startCountdown();
    }
  }

  /**
   * 组件从 DOM 移除时触发
   * 清除定时器，防止内存泄漏
   */
  disconnectedCallback() {
    this.stopCountdown();
  }

  /**
   * 属性变化时触发 (父组件通过属性传值)
   */
  attributeChangedCallback(name, oldValue, newValue) {
    if (name === 'data-end-time' && newValue) {
      this._endTime = parseInt(newValue);
      this.startCountdown();
    }
  }

  /**
   * 父组件直接调用此方法传值 (JS 方式)
   * @param {number} endTime - 结束时间戳 (毫秒)
   */
  setEndTime(endTime) {
    this._endTime = endTime;
    this.startCountdown();
  }

  /**
   * 启动倒计时
   */
  startCountdown() {
    this.stopCountdown(); // 先清除旧的定时器
    this.updateDisplay(); // 立即更新一次

    // 每秒更新
    this._timer = setInterval(() => {
      this.updateDisplay();
    }, 1000);
  }

  /**
   * 停止倒计时
   */
  stopCountdown() {
    if (this._timer) {
      clearInterval(this._timer);
      this._timer = null;
    }
  }

  /**
   * 计算剩余时间
   * @returns {object} { days, hours, minutes, seconds, expired }
   */
  calcRemaining() {
    const now = Date.now();
    const diff = this._endTime - now;

    if (diff <= 0) {
      return { days: 0, hours: 0, minutes: 0, seconds: 0, expired: true };
    }

    return {
      days: Math.floor(diff / (1000 * 60 * 60 * 24)),
      hours: Math.floor((diff / (1000 * 60 * 60)) % 24),
      minutes: Math.floor((diff / (1000 * 60)) % 60),
      seconds: Math.floor((diff / 1000) % 60),
      expired: false
    };
  }

  /**
   * 补零
   */
  pad(n) {
    return n.toString().padStart(2, '0');
  }

  /**
   * 更新显示
   */
  updateDisplay() {
    const r = this.calcRemaining();

    if (r.expired) {
      this.stopCountdown();
      this.renderExpired();
      // 触发自定义事件，通知父组件倒计时结束
      this.dispatchEvent(new CustomEvent('countdown-end', { bubbles: true }));
      return;
    }

    const container = this.shadowRoot.querySelector('.countdown');
    if (!container) {
      this.render();
      return;
    }

    // 更新各个时间块
    const daysEl = container.querySelector('.days');
    const hoursEl = container.querySelector('.hours');
    const minutesEl = container.querySelector('.minutes');
    const secondsEl = container.querySelector('.seconds');

    if (daysEl) daysEl.textContent = this.pad(r.days);
    if (hoursEl) hoursEl.textContent = this.pad(r.hours);
    if (minutesEl) minutesEl.textContent = this.pad(r.minutes);
    if (secondsEl) secondsEl.textContent = this.pad(r.seconds);

    // 秒数块添加跳动动画
    const secBlock = container.querySelector('.time-block.seconds');
    if (secBlock) {
      secBlock.classList.remove('tick');
      void secBlock.offsetWidth; // 触发重绘
      secBlock.classList.add('tick');
    }
  }

  /**
   * 渲染倒计时
   */
  render() {
    const r = this.calcRemaining();

    this.shadowRoot.innerHTML = `
      <style>
        :host {
          display: inline-block;
          margin-bottom: 16px;
        }
        .countdown {
          display: flex;
          align-items: center;
          gap: 4px;
        }
        .countdown .label {
          font-size: 13px;
          color: #92400e;
          margin-right: 8px;
          font-weight: 600;
        }
        .time-block {
          display: inline-flex;
          align-items: center;
          justify-content: center;
          min-width: 40px;
          height: 40px;
          background: #1f2937;
          color: #fff;
          border-radius: 6px;
          font-size: 18px;
          font-weight: 700;
          font-family: 'Courier New', monospace;
        }
        .time-block.tick {
          animation: tick 0.3s ease;
        }
        .separator {
          font-size: 18px;
          font-weight: 700;
          color: #1f2937;
          margin: 0 2px;
        }
        .time-unit {
          font-size: 11px;
          color: #6b7280;
          text-align: center;
          margin-top: 2px;
        }
        .block-group {
          display: flex;
          flex-direction: column;
          align-items: center;
        }
        .expired {
          color: #dc2626;
          font-weight: 600;
          font-size: 14px;
        }
        @keyframes tick {
          0% { transform: scale(1); }
          50% { transform: scale(1.1); }
          100% { transform: scale(1); }
        }
      </style>
      <div class="countdown">
        <span class="label">⏱️ 倒计时</span>
        <div class="block-group">
          <span class="time-block days">${this.pad(r.days)}</span>
          <span class="time-unit">天</span>
        </div>
        <span class="separator">:</span>
        <div class="block-group">
          <span class="time-block hours">${this.pad(r.hours)}</span>
          <span class="time-unit">时</span>
        </div>
        <span class="separator">:</span>
        <div class="block-group">
          <span class="time-block minutes">${this.pad(r.minutes)}</span>
          <span class="time-unit">分</span>
        </div>
        <span class="separator">:</span>
        <div class="block-group">
          <span class="time-block seconds">${this.pad(r.seconds)}</span>
          <span class="time-unit">秒</span>
        </div>
      </div>
    `;
  }

  /**
   * 渲染已结束状态
   */
  renderExpired() {
    this.shadowRoot.innerHTML = `
      <style>
        :host { display: inline-block; margin-bottom: 16px; }
        .expired {
          color: #dc2626;
          font-weight: 600;
          font-size: 14px;
          padding: 8px 16px;
          background: #fee2e2;
          border-radius: 6px;
        }
      </style>
      <div class="expired">⏰ 活动已结束</div>
    `;
  }
}

// 注册自定义元素
customElements.define('countdown-timer', CountdownTimer);
