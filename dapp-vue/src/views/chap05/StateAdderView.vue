<script setup>
import { ref } from 'vue'
import abi from '@/abis/stateAdder.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('stateAdder')
const { getSigner } = useWeb3()
const n = ref('1')
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.appendAdd(BigInt(n.value || '0'))
    const rec = await tx.wait()
    out.value = `交易已确认，区块: ${rec.blockNumber}，tx: ${rec.hash}`
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">链上状态累加；需连接钱包发送交易。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>加数</label>
      <input v-model="n" type="text" />
    </div>
    <button type="button" @click="run">appendAdd</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
