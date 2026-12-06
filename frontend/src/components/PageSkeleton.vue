<template>
  <div :aria-busy="true" aria-label="加载中">
    <template v-if="variant === 'home'">
      <div class="sk-hero">
        <div class="sk-hero-copy">
          <SkeletonBlock width="120px" height="10px" />
          <SkeletonBlock width="90%" height="64px" />
          <SkeletonBlock width="70%" height="64px" />
          <SkeletonBlock width="min(100%, 430px)" height="14px" />
          <SkeletonBlock width="min(80%, 360px)" height="14px" />
          <SkeletonBlock width="190px" height="42px" />
        </div>
        <SkeletonBlock width="100%" height="340px" />
      </div>
      <div class="sk-rows">
        <SkeletonBlock v-for="n in 6" :key="n" height="64px" />
      </div>
      <div class="sk-grid">
        <div v-for="n in 4" :key="n">
          <SkeletonBlock height="200px" />
          <SkeletonBlock width="70%" height="13px" />
          <SkeletonBlock width="45%" height="11px" />
        </div>
      </div>
    </template>

    <template v-else-if="variant === 'detail'">
      <div class="sk-detail">
        <SkeletonBlock height="300px" />
        <div class="sk-detail-copy">
          <SkeletonBlock width="90px" height="10px" />
          <SkeletonBlock width="min(100%, 460px)" height="56px" />
          <SkeletonBlock width="min(70%, 280px)" height="12px" />
          <SkeletonBlock width="min(100%, 420px)" height="12px" />
          <SkeletonBlock width="210px" height="42px" />
        </div>
      </div>
      <div class="sk-rows">
        <SkeletonBlock v-for="n in 6" :key="n" height="58px" />
      </div>
    </template>

    <template v-else-if="variant === 'grid'">
      <div class="sk-head">
        <SkeletonBlock width="110px" height="10px" />
        <SkeletonBlock width="min(70%, 420px)" height="46px" />
        <SkeletonBlock width="min(55%, 320px)" height="12px" />
      </div>
      <div class="sk-grid">
        <div v-for="n in 8" :key="n">
          <SkeletonBlock height="220px" />
          <SkeletonBlock width="75%" height="13px" />
          <SkeletonBlock width="50%" height="11px" />
        </div>
      </div>
    </template>

    <template v-else>
      <div class="sk-head">
        <SkeletonBlock width="110px" height="10px" />
        <SkeletonBlock width="min(70%, 480px)" height="46px" />
        <SkeletonBlock width="min(55%, 340px)" height="12px" />
      </div>
      <div class="sk-rows">
        <SkeletonBlock v-for="n in 8" :key="n" height="58px" />
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import SkeletonBlock from './SkeletonBlock.vue'

withDefaults(defineProps<{ variant?: 'home' | 'list' | 'grid' | 'detail' }>(), {
  variant: 'list'
})
</script>

<style scoped>
.sk-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(260px, 0.7fr);
  gap: 64px;
  align-items: center;
  margin-bottom: 56px;
}

.sk-hero-copy {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sk-hero-copy > :nth-child(4),
.sk-hero-copy > :nth-child(5) {
  margin-top: 8px;
}

.sk-head {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 32px;
}

.sk-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(190px, 1fr));
  gap: 22px 18px;
  margin-top: 34px;
}

.sk-grid > div {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sk-rows {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 20px;
}

.sk-detail {
  display: grid;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 56px;
  align-items: end;
  margin-bottom: 40px;
}

.sk-detail-copy {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.sk-detail-copy > :last-child {
  margin-top: 10px;
}

@media (max-width: 900px) {
  .sk-hero {
    grid-template-columns: 1fr;
    gap: 32px;
  }

  .sk-hero > :last-child {
    display: none;
  }

  .sk-detail {
    grid-template-columns: 180px minmax(0, 1fr);
    gap: 28px;
    align-items: start;
  }
}

@media (max-width: 680px) {
  .sk-detail {
    grid-template-columns: 1fr;
  }

  .sk-detail > :first-child {
    width: min(70vw, 280px);
  }
}
</style>
