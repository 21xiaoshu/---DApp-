<script setup>
import { ref } from 'vue'
import abi from '@/abis/stateAdder2.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('stateAdder2')
const { getSigner, readRunner } = useWeb3()
const n = ref('1')
const out = ref('')
const err = ref('')

async function readMy() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = 'myInt = ' + String(await c.myInt())
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function run() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.appendAdd(BigInt(n.value || '0'))
    await tx.wait()
    await readMy()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint"><code>myInt</code> 为 public，可直接读取。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>加数</label>
      <input v-model="n" type="text" />
    </div>
    <button type="button" class="secondary" @click="readMy">读取 myInt</button>
    <button type="button" @click="run">appendAdd</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
