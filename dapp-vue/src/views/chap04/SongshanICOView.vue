<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/SongshanICOContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('SongshanICO')
const { getSigner, readRunner } = useWeb3()
const err = ref('')
const info = ref('')
const balAddr = ref('')

async function refresh() {
  err.value = ''
  info.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const [name, symbol, total, ownerEth, owner] = await Promise.all([
      c.name(),
      c.symbol(),
      c.totalSupply(),
      c.contractETH(),
      c.owner()
    ])
    let bal = ''
    if (balAddr.value.trim()) {
      bal = String(await c.balanceOf(balAddr.value.trim()))
    }
    info.value = JSON.stringify(
      { name, symbol, totalSupply: String(total), contractETH: ownerEth.toString(), owner, balance: bal || undefined },
      null,
      2
    )
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function buyIco() {
  err.value = ''
  try {
    const signer = await getSigner()
    const tx = await signer.sendTransaction({
      to: addr.value.trim(),
      value: parseEther('1')
    })
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function endIco() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.icoEnding()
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
    <p class="hint">
      ICO：向合约发送恰好 <strong>1 ETH</strong>（fallback），且每个地址最多买 1 份。仅 owner 可调用
      <code>icoEnding()</code> 取走合约余额。
    </p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <div class="row">
      <label>balanceOf 查询地址</label>
      <input v-model="balAddr" type="text" placeholder="可选" />
    </div>
    <div class="row">
      <button type="button" class="secondary" @click="refresh">刷新链上信息</button>
      <button type="button" @click="buyIco">购买（1 ETH）</button>
      <button type="button" class="secondary" @click="endIco">icoEnding（owner）</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="info" class="out">{{ info }}</pre>
  </div>
</template>
