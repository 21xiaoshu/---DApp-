<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/EthPump.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('EthPump')
const { getSigner, readRunner } = useWeb3()
const stick = ref('BOOK')
const pledgeEth = ref('0.01')
const inx = ref('1')
const avail = ref(true)
const out = ref('')
const err = ref('')

async function bal() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    out.value = '合约 wei: ' + (await c.queryBalance()).toString()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function addStick() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.addSticker(stick.value)
    await tx.wait()
    out.value = 'addSticker OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function addGood() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const wei = parseEther(pledgeEth.value || '0')
    const tx = await c.addGoods(stick.value, wei, avail.value)
    const rec = await tx.wait()
    out.value = 'addGoods OK block ' + rec.blockNumber
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function setStatus() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.setGoodsStatus(stick.value, BigInt(inx.value || '0'), avail.value)
    await tx.wait()
    out.value = 'setGoodsStatus OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function borrow() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const cRead = makeContract(addr.value, abi, await readRunner())
    const g = await cRead['isGoodExist'](stick.value, BigInt(inx.value || '0')).catch(() => false)
    if (!g) {
      err.value = '物品不存在或未部署该索引'
      return
    }
    const wei = await readPledge()
    const tx = await c.borrowGoods(stick.value, BigInt(inx.value || '0'), { value: wei })
    await tx.wait()
    out.value = 'borrowGoods OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function readPledge() {
  const c = makeContract(addr.value, abi, await readRunner())
  const ex = await c.isGoodExist(stick.value, BigInt(inx.value || '0'))
  if (!ex) return 0n
  return parseEther(pledgeEth.value || '0')
}

async function ret() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.doGoodsReturn(stick.value, BigInt(inx.value || '0'))
    await tx.wait()
    out.value = 'doGoodsReturn OK'
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function qBorrower() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const b = await c.queryBorrower(stick.value, BigInt(inx.value || '0'))
    out.value = 'borrower = ' + b
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">
      流程：host <code>addSticker</code> → 出借人 <code>addGoods</code>（押金 wei）→ 借阅人付<strong>等额押金</strong>
      <code>borrowGoods</code> → 出借人 <code>doGoodsReturn</code> 退还押金。
    </p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" class="secondary" @click="bal">queryBalance</button>
    <div class="row">
      <label>分类名 stickName</label>
      <input v-model="stick" type="text" />
      <button type="button" @click="addStick">addSticker（host）</button>
    </div>
    <div class="row">
      <label>押金（ETH，用于 addGoods / borrow）</label>
      <input v-model="pledgeEth" type="text" />
      <label><input v-model="avail" type="checkbox" /> 上架 available</label>
      <button type="button" class="secondary" @click="addGood">addGoods</button>
    </div>
    <div class="row">
      <label>物品索引 inx</label>
      <input v-model="inx" type="text" />
      <button type="button" class="secondary" @click="setStatus">setGoodsStatus</button>
      <button type="button" class="secondary" @click="borrow">borrowGoods</button>
      <button type="button" class="secondary" @click="ret">doGoodsReturn（owner）</button>
      <button type="button" class="secondary" @click="qBorrower">queryBorrower</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
