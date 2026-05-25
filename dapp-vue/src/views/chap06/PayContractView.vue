<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/PayContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('PayContract')
const { getSigner, readRunner } = useWeb3()
const fundEth = ref('0.01')
const recv = ref('')
const out = ref('')
const err = ref('')

async function refresh() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = '合约余额 wei: ' + (await c.queryBalance()).toString()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function fund() {
  err.value = ''
  try {
    const signer = await getSigner()
    const tx = await signer.sendTransaction({
      to: addr.value.trim(),
      value: parseEther(fundEth.value || '0')
    })
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function payout() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.transEth(recv.value.trim())
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">范例合约 <code>transEth</code> 无权限控制，教学用；主网勿部署。</p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" class="secondary" @click="refresh">queryBalance</button>
    <div class="row">
      <label>充值 ETH</label>
      <input v-model="fundEth" type="text" />
      <button type="button" @click="fund">转入合约</button>
    </div>
    <div class="row">
      <label>收款地址</label>
      <input v-model="recv" type="text" placeholder="0x…" />
      <button type="button" class="secondary" @click="payout">transEth（转走全部余额）</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
