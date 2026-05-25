<script setup>
import { ref } from 'vue'
import abi from '@/abis/MySimpleOracle.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('MySimpleOracle')
const { getSigner } = useWeb3()
const id = ref('1')
const msg = ref('hello oracle')
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.myfunc(BigInt(id.value || '0'), msg.value)
    const rec = await tx.wait()
    out.value = '已写入，区块: ' + rec.blockNumber
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">演示事件上链：<code>myfunc(uint256,string)</code>。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>id</label>
      <input v-model="id" type="text" />
      <label>myMsg</label>
      <input v-model="msg" type="text" />
    </div>
    <button type="button" @click="run">myfunc</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
