<script setup>
import { ref } from 'vue'
import abi from '@/abis/TimeContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('TimeContract')
const { readRunner } = useWeb3()
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const t = await c.getBlockTime()
    out.value = `block.timestamp = ${t} （${new Date(Number(t) * 1000).toLocaleString()}）`
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">读取 <code>block.timestamp</code>。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" @click="run">getBlockTime</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
