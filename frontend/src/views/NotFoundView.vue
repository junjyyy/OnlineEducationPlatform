<template>
  <main class="not-found">
    <h1>404</h1>
    <p>页面不存在</p>
    <router-link to="/">返回首页</router-link>
  </main>
</template>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
}

.not-found h1 {
  margin: 0;
  font-size: 72px;
  color: #409eff;
}

.not-found p {
  margin: 8px 0 20px;
  color: #909399;
}
</style>
