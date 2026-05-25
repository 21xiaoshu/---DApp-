<script setup>
import { useWeb3 } from '@/composables/useWeb3'

const { account, connect } = useWeb3()

async function onConnect() {
  try {
    await connect()
  } catch (e) {
    alert(e?.message || String(e))
  }
}
</script>

<template>
  <div class="wallet-bar card">
    <button type="button" class="secondary" @click="onConnect">连接钱包</button>
    <span v-if="account">已连接：<code>{{ account }}</code></span>
    <span v-else class="hint" style="margin: 0">未连接（写入链上数据前请先连接）</span>
  </div>
</template>
