<template>
  <div class="not-found">
    <p class="eyebrow">404 · Off the record</p>
    <h1 class="display">这张唱片<br />不在架上。</h1>
    <p class="not-found-copy">
      你访问的页面可能被移走了，或者链接里混进了一个错字。
      回到首页，或者去曲库里重新找找。
    </p>
    <div class="not-found-actions">
      <router-link class="btn gold" to="/">回到首页</router-link>
      <router-link class="btn" to="/search">搜索曲库</router-link>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
  min-height: 56vh;
  max-width: 620px;
}

.not-found h1 {
  margin: 22px 0 0;
  font-size: clamp(48px, 7vw, 88px);
}

.not-found-copy {
  max-width: 440px;
  margin: 22px 0 0;
  color: var(--muted);
  font-size: 14px;
  line-height: 1.9;
}

.not-found-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 30px;
}
</style>
