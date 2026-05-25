<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/DigitalAssetContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('DigitalAsset')
const { getSigner, readRunner } = useWeb3()
const owner = ref('')
const license = ref('LIC-001')
const qOwner = ref('')
const out = ref('')
const err = ref('')

async function buy() {
  err.value = ''
  try {
    const signer = await getSigner()
    const tx = await signer.sendTransaction({ to: addr.value.trim(), value: parseEther('1') })
    await tx.wait()
    out.value = '已发送 1 ETH（fallback）'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function setOwner() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.setOwner(owner.value.trim(), license.value)
    await tx.wait()
    out.value = 'setOwner 已确认'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function query() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const lic = await c.queryByOwner(qOwner.value.trim())
    out.value = lic || '(空)'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">恰好 1 ETH 触发购买事件；<code>setOwner</code> 写入证书映射。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <button type="button" @click="buy">发送 1 ETH（购买）</button>
    </div>
    <hr style="border-color: var(--border); margin: 1rem 0" />
    <div class="row">
      <label>setOwner 地址</label>
      <input v-model="owner" type="text" placeholder="0x…" />
      <label>license</label>
      <input v-model="license" type="text" />
      <button type="button" class="secondary" @click="setOwner">setOwner</button>
    </div>
    <div class="row">
      <label>query 地址</label>
      <input v-model="qOwner" type="text" placeholder="0x…" />
      <button type="button" class="secondary" @click="query">queryByOwner</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
