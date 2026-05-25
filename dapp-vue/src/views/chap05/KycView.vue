<script setup>
import { ref } from 'vue'
import abi from '@/abis/KYC.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('KYC')
const { getSigner, readRunner } = useWeb3()
const id = ref('1')
const name = ref('Alice')
const age = ref('20')
const out = ref('')
const err = ref('')

async function insert() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.doInsert(BigInt(id.value || '0'), name.value, Number(age.value || 0))
    await tx.wait()
    out.value = 'doInsert 已确认'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function query() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const n = await c.queryName(BigInt(id.value || '0'))
    const a = await c.queryAge(BigInt(id.value || '0'))
    out.value = JSON.stringify({ name: n, age: String(a) }, null, 2)
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">KYC 映射 <code>uint =&gt; (name,age)</code>。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>id</label>
      <input v-model="id" type="text" />
      <label>name</label>
      <input v-model="name" type="text" />
      <label>age</label>
      <input v-model="age" type="number" />
    </div>
    <button type="button" @click="insert">doInsert</button>
    <button type="button" class="secondary" @click="query">queryName / queryAge</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
