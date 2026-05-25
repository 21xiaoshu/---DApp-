<script setup>
import { ref } from 'vue'
import { parseEther } from 'ethers'
import abi from '@/abis/SupplyChainContract.json'
import WalletHeader from '@/components/WalletHeader.vue'
import { usePersistedAddr } from '@/composables/usePersistedAddr'
import { useWeb3 } from '@/composables/useWeb3'
import { makeContract } from '@/utils/contract.js'

const addr = usePersistedAddr('SupplyChain')
const { getSigner, readRunner } = useWeb3()
const factoryAddr = ref('')
const transNo = ref('T001')
const transMemo = ref('memo')
const supplier = ref('')
const transValue = ref('1000')
const transKey = ref('1')
const loanWei = ref('1000000000000000')
const depositEth = ref('0.1')
const out = ref('')
const err = ref('')

async function refresh() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const [bank, fac, cnt] = await Promise.all([c.bank(), c.queryFactory(), c.transCnt()])
    let bal = '0'
    try {
      bal = (await c.queryBalance()).toString()
    } catch {
      bal = '(仅银行可读)'
    }
    out.value = JSON.stringify({ bank, factory: fac, transCnt: String(cnt), bankBalanceWei: bal }, null, 2)
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function setFactory() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.setFactory(factoryAddr.value.trim())
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function deposit() {
  err.value = ''
  try {
    const signer = await getSigner()
    const tx = await signer.sendTransaction({
      to: addr.value.trim(),
      value: parseEther(depositEth.value || '0')
    })
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function insTrans() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.insSupplyTrans(
      transNo.value,
      transMemo.value,
      supplier.value.trim(),
      BigInt(transValue.value || '0')
    )
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function loan() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await getSigner())
    const tx = await c.loanEth(BigInt(transKey.value || '0'), BigInt(loanWei.value || '0'))
    await tx.wait()
    await refresh()
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}

async function readTrans() {
  err.value = ''
  try {
    const c = makeContract(addr.value, abi, await readRunner())
    const k = BigInt(transKey.value || '0')
    const t = await c.transData(k)
    out.value = JSON.stringify(
      {
        transNo: t.transNo,
        transMemo: t.transMemo,
        supplier: t.supplier,
        transTime: t.transTime.toString(),
        transValue: t.transValue.toString(),
        loanTime: t.loanTime.toString(),
        loanValue: t.loanValue.toString(),
        exist: t.exist
      },
      null,
      2
    )
  } catch (e) {
    err.value = e?.shortMessage || e?.message || String(e)
  }
}
</script>

<template>
  <WalletHeader />
  <div class="card">
    <p class="hint">
      部署者为银行：向合约转 ETH 仅银行地址成功；<code>insSupplyTrans</code> 需制造商；<code>loanEth</code> 为银行放款。
      注意链上范例 <code>loanEth</code> 实现可能对索引有误，以实际部署为准。
    </p>
    <div class="row">
      <label>合约地址</label>
      <input v-model="addr" type="text" placeholder="0x…" />
    </div>
    <button type="button" class="secondary" @click="refresh">刷新</button>
    <div class="row">
      <label>制造商地址</label>
      <input v-model="factoryAddr" type="text" placeholder="0x…" />
      <button type="button" @click="setFactory">setFactory（银行）</button>
    </div>
    <div class="row">
      <label>银行充值 ETH</label>
      <input v-model="depositEth" type="text" />
      <button type="button" class="secondary" @click="deposit">向合约转 ETH（须银行）</button>
    </div>
    <hr style="border-color: var(--border); margin: 1rem 0" />
    <div class="row">
      <label>transNo</label>
      <input v-model="transNo" type="text" />
      <label>supplier</label>
      <input v-model="supplier" type="text" placeholder="0x…" />
      <label>transValue</label>
      <input v-model="transValue" type="text" />
    </div>
    <button type="button" class="secondary" @click="insTrans">insSupplyTrans（制造商）</button>
    <div class="row">
      <label>transKey</label>
      <input v-model="transKey" type="text" />
      <label>loan wei</label>
      <input v-model="loanWei" type="text" />
      <button type="button" class="secondary" @click="loan">loanEth（银行）</button>
      <button type="button" class="secondary" @click="readTrans">读取 transData</button>
    </div>
    <p v-if="err" class="msg err">{{ err }}</p>
    <pre v-if="out" class="out">{{ out }}</pre>
  </div>
</template>
