<script setup>
import { ref } from 'vue'
import abi from '@/abis/StoreMyState.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('StoreMyState')
const { getSigner, readRunner } = useWeb3()
const val = ref('0')
const out = ref('')
const err = ref('')

async function load() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = String(await c.get())
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function save() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.set(BigInt(val.value || '0'))
    await tx.wait()
    await load()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint"><code>set(uint)</code> 需钱包；<code>get()</code> 只读。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>新值</label>
      <input v-model="val" type="text" />
    </div>
    <button type="button" class="secondary" @click="load">读取 get()</button>
    <button type="button" @click="save">写入 set()</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out !== ''" class="out">当前值: {{ out }}</pre>
  </div>
</template>
