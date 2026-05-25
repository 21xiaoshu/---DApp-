<script setup>
import { ref } from 'vue'
import { hexlify, toUtf8Bytes } from 'ethers'
import abi from '@/abis/case2Contr.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('case2Contr')
const { getSigner } = useWeb3()
const text = ref('hi')
const flag = ref(true)
const arrStr = ref('1,2,3')
const out = ref('')
const err = ref('')

async function run() {
  err.value = ''
  out.value = ''
  try {
    const bytes = hexlify(toUtf8Bytes(text.value))
    const arr = arrStr.value
      .split(/[,，\s]+/)
      .filter(Boolean)
      .map((x) => BigInt(x))
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.fun(bytes, flag.value, arr)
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
    <p class="hint"><code>fun(bytes,bool,uint256[])</code> — bytes 由文本 UTF-8 编码。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>文本→bytes</label>
      <input v-model="text" type="text" />
    </div>
    <div class="row">
      <label><input v-model="flag" type="checkbox" /> bool</label>
    </div>
    <div class="row">
      <label>uint[]（逗号分隔）</label>
      <input v-model="arrStr" type="text" />
    </div>
    <button type="button" @click="run">fun</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
