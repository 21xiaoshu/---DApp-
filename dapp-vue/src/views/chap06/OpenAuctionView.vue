<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/OpenAuction.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('OpenAuction')
const { getSigner, readRunner } = useWeb3()
const durationSec = ref('120')
const bidEth = ref('0.01')
const out = ref('')
const err = ref('')

async function refresh() {
  err.value = ''
  out.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const [ver, startFlg, endFlg, aStart, aLimit, ben, hi, hiAddr] = await Promise.all([
      c.ver(),
      c.startFlg(),
      c.endFlg(),
      c.auctionStart(),
      c.auctionLimit(),
      c.beneficiary(),
      c.highestBid(),
      c.highestBidder()
    ])
    out.value = JSON.stringify(
      {
        ver: String(ver),
        startFlg,
        endFlg,
        auctionStart: String(aStart),
        auctionLimit: String(aLimit),
        beneficiary: ben,
        highestBid: hi.toString(),
        highestBidder: hiAddr
      },
      null,
      2
    )
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function startAuction() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.setAuctionStart(BigInt(durationSec.value || '0'))
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function bid() {
  err.value = ''
  try {
    const signer = await getSigner()
    const tx = await signer.sendTransaction({
      to: addr.value.trim(),
      value: parseEther(bidEth.value || '0')
    })
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function endAuction() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.setAuctionEnd()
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
      <code>setAuctionStart(_timeLimit)</code> 中参数为<strong>持续秒数</strong>；出价向合约转 ETH（需高于当前最高价且拍卖进行中）。
    </p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" class="secondary" @click="refresh">刷新状态</button>
    <div class="row">
      <label>拍卖时长（秒）</label>
      <input v-model="durationSec" type="text" />
      <button type="button" @click="startAuction">setAuctionStart（首次）</button>
    </div>
    <div class="row">
      <label>出价（ETH）</label>
      <input v-model="bidEth" type="text" />
      <button type="button" class="secondary" @click="bid">出价（payable fallback）</button>
    </div>
    <button type="button" class="secondary" @click="endAuction">setAuctionEnd（到期后）</button>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
