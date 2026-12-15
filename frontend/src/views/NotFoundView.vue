<template>
  <div class="not-found">
    <p class="eyebrow">404</p>
    <h1 class="display">页面走丢了</h1>
    <p class="not-found-copy">
      你访问的页面可能已经被移走，或者链接里有一个错字。
      回到首页，或者去曲库里重新找找。
    </p>
    <div class="not-found-actions">
      <router-link class="btn gold" to="/">回到首页</router-link>
      <router-link class="btn" to="/search">搜索曲库</router-link>
    </div>
  </div>
</template>

