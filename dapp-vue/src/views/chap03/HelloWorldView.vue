<script setup>
import { ref } from 'vue'
import abi from '@/abis/HelloWorld.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('HelloWorld')
const { readRunner } = useWeb3()
const out = ref('')
const err = ref('')

async function callGreet() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = await c.greet()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">合约路径：<code>chap03/helloworld/HelloWorld.sol</code> — 调用 <code>greet()</code>（view）。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" autocomplete="off" />
    </div>
    <button type="button" @click="callGreet">读取 greet()</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
