<script setup>
import { ref } from 'vue'
import abi from '@/abis/ageContr.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('ageContr')
const { readRunner } = useWeb3()
const age = ref('21')
const bypass = ref(false)
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const r = await c.isAdult(Number(age.value || 0), bypass.value)
    out.value = String(r)
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint"><code>isAdult(uint32,bool)</code> — age&gt;20 或 bool 为真。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>年龄</label>
      <input v-model="age" type="number" />
      <label><input v-model="bypass" type="checkbox" /> 第二参数 true</label>
    </div>
    <button type="button" @click="run">查询</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
