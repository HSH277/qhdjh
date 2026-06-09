# 组件传值 — AI 提问内容记录

## 第一轮：需求确认

**提问:**
> 为商品详情页（父组件）添加"促销标签"和"倒计时"子组件，
> 实现父组件向子组件传值（商品促销信息）

**AI 回复摘要:**
- 采用 Web Components（Custom Elements）实现原生 JS 组件化
- 两种传值方式：HTML 属性传值 + JS 方法传值
- Shadow DOM 实现样式隔离
- 倒计时组件需在 disconnectedCallback 中清除定时器

---

## 第二轮：代码生成

**AI 执行内容:**

1. **创建 `js/components/promotion-tag.js`** — 促销标签子组件
   - 自定义元素 `PromotionTag extends HTMLElement`
   - `observedAttributes` 监听 `data-promotion` 属性
   - `attributeChangedCallback` 接收父组件传值
   - `setData()` 方法支持 JS 直接传值
   - 4 种促销类型样式（折扣/满减/秒杀/新品）

2. **创建 `js/components/countdown.js`** — 倒计时子组件
   - 自定义元素 `CountdownTimer extends HTMLElement`
   - 接收 `data-end-time` 结束时间戳
   - 每秒更新显示，秒数跳动动画
   - `disconnectedCallback` 清除定时器
   - 倒计时结束触发 `countdown-end` 自定义事件

3. **改造 `product.html`** — 父组件传值
   - `promotionMap` 定义各商品的促销信息
   - 渲染时通过 `data-promotion` 属性传值给促销标签
   - 渲染时通过 `data-end-time` 属性传值给倒计时
   - 有促销时显示原价删除线 + 促销价

4. **创建文档**
   - `docs/6-组件传值实现思路.md`
   - `docs/7-组件传值AI提问记录.md`

---

## AI 工具使用总结

| 场景 | 说明 |
|------|------|
| 技术选型 | Web Components 实现原生 JS 组件化 |
| 架构设计 | 父子组件关系、传值方式、生命周期 |
| 代码生成 | 两个子组件 + 父组件改造 |
| 样式隔离 | Shadow DOM 封装子组件样式 |
