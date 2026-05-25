<script setup>
import { ref } from 'vue'
import { FixedNumber } from 'ethers'
import abi from '@/abis/fun2Contr.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('fun2Contr')
const { getSigner } = useWeb3()
const x0 = ref('0')
const x1 = ref('0')
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const a0 = FixedNumber.fromString(x0.value || '0', 'fixed128x80')
    const a1 = FixedNumber.fromString(x1.value || '0', 'fixed128x80')
    const tuple = [a0, a1]
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.fun2(tuple)
    const rec = await tx.wait()
    out.value = 'OK block ' + rec.blockNumber
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint"><code>fun2(fixed128x80[2])</code> — 使用 ethers FixedNumber 编码。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>值[0]</label>
      <input v-model="x0" type="text" />
      <label>值[1]</label>
      <input v-model="x1" type="text" />
    </div>
    <button type="button" @click="run">fun2</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
