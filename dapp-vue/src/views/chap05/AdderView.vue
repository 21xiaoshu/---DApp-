<script setup>
import { ref } from 'vue'
import abi from '@/abis/Adder.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('Adder')
const { readRunner } = useWeb3()
const a = ref('1')
const b = ref('2')
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = String(await c.doAdd(BigInt(a.value || '0'), BigInt(b.value || '0')))
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint"><code>doAdd</code> pure。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>in01</label>
      <input v-model="a" type="text" />
      <label>in02</label>
      <input v-model="b" type="text" />
    </div>
    <button type="button" @click="run">doAdd</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
